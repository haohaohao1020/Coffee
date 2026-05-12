<template>
  <div class="dashboard-container">
    <div class="stats-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon">
            <el-icon :size="40"><Money /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ formatMoney(summaryData.todayRevenue) }}</p>
            <p class="stat-label">今日营收</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-orange">
          <div class="stat-icon">
            <el-icon :size="40"><Tickets /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ summaryData.todayOrders }}</p>
            <p class="stat-label">今日订单</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-green">
          <div class="stat-icon">
            <el-icon :size="40"><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ summaryData.newMembers }}</p>
            <p class="stat-label">新增会员</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card card-blue">
          <div class="stat-icon">
            <el-icon :size="40"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ summaryData.totalGoods }}</p>
            <p class="stat-label">在售商品</p>
          </div>
        </div>
      </el-col>
    </div>

    <div class="charts-row">
      <el-col :span="16">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">销售趋势</h3>
            <el-radio-group v-model="trendType" size="small">
              <el-radio-button label="week">本周</el-radio-button>
              <el-radio-button label="month">本月</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="salesChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">品类占比</h3>
          </div>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </div>

    <div class="bottom-row">
      <el-col :span="12">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">热销商品 TOP 10</h3>
            <el-link type="primary" @click="goToGoods">查看全部</el-link>
          </div>
          <el-table :data="hotGoods" stripe style="width: 100%" v-loading="loadingHotGoods">
            <el-table-column type="index" label="排名" width="80" align="center">
              <template #default="{ $index }">
                <span :class="['rank-badge', $index < 3 ? 'top-' + ($index + 1) : '']">
                  {{ $index + 1 }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="商品名称" />
            <el-table-column prop="quantity" label="销量" align="right" />
            <el-table-column label="销售额" align="right">
              <template #default="{ row }">
                {{ formatMoney(row.amount) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">原料库存预警</h3>
            <el-tag type="warning" effect="dark">{{ lowStockList.length }} 种预警</el-tag>
          </div>
          <el-table :data="lowStockList" stripe style="width: 100%" v-loading="loadingLowStock">
            <el-table-column prop="name" label="原料名称" />
            <el-table-column label="当前库存" align="right">
              <template #default="{ row }">
                <span class="stock-warning">{{ row.currentStock }}{{ row.unit }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="minStock" label="最低阈值" align="right">
              <template #default="{ row }">
                {{ row.minStock }}{{ row.unit }}
              </template>
            </el-table-column>
            <el-table-column label="状态" align="center">
              <template #default="{ row }">
                <el-tag type="danger" size="small">库存不足</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </div>

    <div class="orders-row">
      <div class="card-container">
        <div class="card-header">
          <h3 class="card-title">最新订单</h3>
          <el-link type="primary" @click="goToOrders">查看全部</el-link>
        </div>
        <el-table :data="recentOrders" stripe style="width: 100%" v-loading="loadingOrders">
          <el-table-column prop="orderNo" label="订单号" min-width="180" />
          <el-table-column label="金额" align="right">
            <template #default="{ row }">
              {{ formatMoney(row.totalAmount) }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="下单时间" width="180" />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { formatMoney } from '@/utils'
import { getDashboardStats, getTopGoods, getWarningList, getCategoryStats, getSalesTrend } from '@/api/statistics'
import { getOrderList } from '@/api/order'

const router = useRouter()

const salesChartRef = ref(null)
const categoryChartRef = ref(null)
let salesChart = null
let categoryChart = null

const trendType = ref('week')

const loadingHotGoods = ref(false)
const loadingLowStock = ref(false)
const loadingOrders = ref(false)

const summaryData = reactive({
  todayRevenue: 0,
  todayOrders: 0,
  newMembers: 0,
  totalGoods: 0
})

const hotGoods = ref([])
const lowStockList = ref([])
const recentOrders = ref([])

const getStatusType = (status) => {
  const map = {
    pending: 'warning',
    making: 'primary',
    completed: 'success',
    cancelled: 'info',
    refunding: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    pending: '待支付',
    making: '制作中',
    completed: '已完成',
    cancelled: '已取消',
    refunding: '退款中'
  }
  return map[status] || '未知'
}

const fetchDashboardStats = async () => {
  try {
    const data = await getDashboardStats()
    if (data) {
      summaryData.todayRevenue = data.todayRevenue || 0
      summaryData.todayOrders = data.todayOrders || 0
      summaryData.newMembers = data.newMembers || 0
      summaryData.totalGoods = data.totalGoods || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchHotGoods = async () => {
  loadingHotGoods.value = true
  try {
    const data = await getTopGoods()
    if (data && Array.isArray(data)) {
      hotGoods.value = data.slice(0, 10)
    }
  } catch (error) {
    console.error('获取热销商品失败:', error)
    hotGoods.value = []
  } finally {
    loadingHotGoods.value = false
  }
}

const fetchLowStock = async () => {
  loadingLowStock.value = true
  try {
    const data = await getWarningList()
    if (data && Array.isArray(data)) {
      lowStockList.value = data
    }
  } catch (error) {
    console.error('获取库存预警失败:', error)
    lowStockList.value = []
  } finally {
    loadingLowStock.value = false
  }
}

const fetchRecentOrders = async () => {
  loadingOrders.value = true
  try {
    const data = await getOrderList({ page: 1, size: 5 })
    if (data && data.records && Array.isArray(data.records)) {
      recentOrders.value = data.records
    }
  } catch (error) {
    console.error('获取最新订单失败:', error)
    recentOrders.value = []
  } finally {
    loadingOrders.value = false
  }
}

const initSalesChart = async () => {
  if (!salesChartRef.value) return
  
  if (!salesChart) {
    salesChart = echarts.init(salesChartRef.value)
  }
  
  let dates = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  let sales = [0, 0, 0, 0, 0, 0, 0]
  let orders = [0, 0, 0, 0, 0, 0, 0]
  
  try {
    const result = await getSalesTrend({ period: trendType.value })
    if (result) {
      let list = []
      if (result.data && Array.isArray(result.data)) {
        list = result.data
      } else if (result.revenueTrend && Array.isArray(result.revenueTrend)) {
        list = result.revenueTrend
        sales = list.map(item => item.value || item.revenue || 0)
        orders = result.orderTrend?.map(item => item.value || item.orders || 0) || []
        dates = result.dates || []
        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              crossStyle: {
                color: '#999'
              }
            }
          },
          legend: {
            data: ['销售额', '订单数'],
            top: 0
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true,
            top: 50
          },
          xAxis: [
            {
              type: 'category',
              data: dates,
              axisPointer: {
                type: 'shadow'
              }
            }
          ],
          yAxis: [
            {
              type: 'value',
              name: '销售额',
              min: 0,
              axisLabel: {
                formatter: '{value}'
              }
            },
            {
              type: 'value',
              name: '订单数',
              min: 0
            }
          ],
          series: [
            {
              name: '销售额',
              type: 'bar',
              data: sales,
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#83bff6' },
                  { offset: 0.5, color: '#188df0' },
                  { offset: 1, color: '#188df0' }
                ])
              }
            },
            {
              name: '订单数',
              type: 'line',
              yAxisIndex: 1,
              data: orders,
              smooth: true,
              itemStyle: {
                color: '#ff6b6b'
              }
            }
          ]
        }
        
        salesChart.setOption(option, true)
        return
      } else if (Array.isArray(result)) {
        list = result
      }
      
      if (list.length > 0) {
        dates = list.map(item => {
          const d = item.date || item.day || ''
          return d.length > 5 ? d.substring(5) : d
        })
        sales = list.map(item => item.amount || item.sales || item.revenue || 0)
        orders = list.map(item => item.orderCount || item.orders || 0)
      }
    }
  } catch (error) {
    console.error('获取销售趋势失败:', error)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
      }
    },
    legend: {
      data: ['销售额', '订单数'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true,
      top: 50
    },
    xAxis: [
      {
        type: 'category',
        data: dates,
        axisPointer: {
          type: 'shadow'
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        min: 0,
        axisLabel: {
          formatter: '{value}'
        }
      },
      {
        type: 'value',
        name: '订单数',
        min: 0
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: sales,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      },
      {
        name: '订单数',
        type: 'line',
        yAxisIndex: 1,
        data: orders,
        smooth: true,
        itemStyle: {
          color: '#ff6b6b'
        }
      }
    ]
  }
  
  salesChart.setOption(option, true)
}

const initCategoryChart = async () => {
  if (!categoryChartRef.value) return
  
  if (!categoryChart) {
    categoryChart = echarts.init(categoryChartRef.value)
  }
  
  let categoryData = []
  
  try {
    const data = await getCategoryStats()
    if (data && Array.isArray(data)) {
      const colors = ['#8B4513', '#A0522D', '#D2B48C', '#DEB887', '#CD853F', '#DAA520', '#BC8F8F']
      categoryData = data.map((item, index) => ({
        value: item.sales || item.amount || 0,
        name: item.name || '未命名',
        itemStyle: { color: colors[index % colors.length] }
      }))
    }
  } catch (error) {
    console.error('获取品类占比失败:', error)
  }
  
  if (categoryData.length === 0) {
    categoryData = [
      { value: 1, name: '暂无数据', itemStyle: { color: '#ccc' } }
    ]
  }
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: categoryData
      }
    ]
  }
  
  categoryChart.setOption(option, true)
}

const handleResize = () => {
  salesChart?.resize()
  categoryChart?.resize()
}

const goToGoods = () => {
  router.push('/goods/list')
}

const goToOrders = () => {
  router.push('/order/list')
}

watch(trendType, () => {
  initSalesChart()
})

const fetchAllData = async () => {
  await Promise.all([
    fetchDashboardStats(),
    fetchHotGoods(),
    fetchLowStock(),
    fetchRecentOrders(),
    initSalesChart(),
    initCategoryChart()
  ])
}

onMounted(() => {
  fetchAllData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  salesChart?.dispose()
  categoryChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.stats-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  
  :deep(.el-col) {
    flex: 1;
  }
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 24px;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  overflow: hidden;
  
  &.card-orange {
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  }
  
  &.card-green {
    background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  }
  
  &.card-blue {
    background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  }
  
  .stat-icon {
    opacity: 0.8;
  }
  
  .stat-info {
    flex: 1;
    
    .stat-value {
      font-size: 28px;
      font-weight: 600;
      margin: 0 0 4px 0;
    }
    
    .stat-label {
      font-size: 14px;
      opacity: 0.9;
      margin: 0;
    }
  }
}

.charts-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  
  :deep(.el-col) {
    flex: 1;
  }
  
  :deep(.el-col:first-child) {
    flex: 2;
  }
}

.bottom-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  
  :deep(.el-col) {
    flex: 1;
  }
}

.card-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .card-title {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.chart-container {
  height: 320px;
  width: 100%;
}

.rank-badge {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  border-radius: 50%;
  background: #f0f2f5;
  font-weight: 600;
  font-size: 12px;
  color: #606266;
  
  &.top-1 {
    background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
    color: #fff;
  }
  
  &.top-2 {
    background: linear-gradient(135deg, #c0c0c0 0%, #a0a0a0 100%);
    color: #fff;
  }
  
  &.top-3 {
    background: linear-gradient(135deg, #cd7f32 0%, #b87333 100%);
    color: #fff;
  }
}

.stock-warning {
  color: #f56c6c;
  font-weight: 600;
}

.orders-row {
  .card-container {
    width: 100%;
  }
}
</style>
