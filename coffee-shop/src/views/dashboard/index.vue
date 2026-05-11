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
          <div class="stat-trend up">
            <el-icon><Top /></el-icon>
            <span>+12.5%</span>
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
          <div class="stat-trend up">
            <el-icon><Top /></el-icon>
            <span>+8.3%</span>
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
          <div class="stat-trend up">
            <el-icon><Top /></el-icon>
            <span>+5.2%</span>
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
          <div class="stat-trend flat">
            <span>正常</span>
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
            <h3 class="card-title">热销商品 TOP 5</h3>
            <el-link type="primary" @click="goToGoods">查看全部</el-link>
          </div>
          <el-table :data="hotGoods" stripe style="width: 100%">
            <el-table-column type="index" label="排名" width="80" align="center">
              <template #default="{ $index }">
                <span :class="['rank-badge', $index < 3 ? 'top-' + ($index + 1) : '']">
                  {{ $index + 1 }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="商品名称" />
            <el-table-column prop="sales" label="销量" align="right" />
            <el-table-column label="销售额" align="right">
              <template #default="{ row }">
                {{ formatMoney(row.price * row.sales) }}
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
          <el-table :data="lowStockList" stripe style="width: 100%">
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
        <el-table :data="recentOrders" stripe style="width: 100%">
          <el-table-column prop="orderNo" label="订单号" min-width="180" />
          <el-table-column label="商品" min-width="200">
            <template #default="{ row }">
              <span v-for="(item, idx) in row.items" :key="idx">
                {{ item.name }}
                <span v-if="idx < row.items.length - 1">、</span>
              </span>
            </template>
          </el-table-column>
          <el-table-column label="金额" align="right">
            <template #default="{ row }">
              {{ formatMoney(row.payAmount) }}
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

const router = useRouter()

const salesChartRef = ref(null)
const categoryChartRef = ref(null)
let salesChart = null
let categoryChart = null

const trendType = ref('week')

const summaryData = reactive({
  todayRevenue: 12580,
  todayOrders: 156,
  newMembers: 23,
  totalGoods: 48
})

const hotGoods = ref([
  { name: '拿铁咖啡', sales: 2341, price: 25 },
  { name: '冰美式', sales: 1543, price: 20 },
  { name: '美式咖啡', sales: 1256, price: 18 },
  { name: '焦糖玛奇朵', sales: 892, price: 32 },
  { name: '抹茶拿铁', sales: 789, price: 26 }
])

const lowStockList = ref([
  { name: '浓缩咖啡豆', currentStock: 5, unit: 'kg', minStock: 10 },
  { name: '全脂牛奶', currentStock: 20, unit: 'L', minStock: 50 },
  { name: '焦糖糖浆', currentStock: 3, unit: '瓶', minStock: 5 }
])

const recentOrders = ref([
  {
    orderNo: 'ORD20260511A001',
    items: [{ name: '拿铁咖啡(大杯)' }, { name: '可颂面包' }],
    payAmount: 45,
    createTime: '2026-05-11 10:32:00',
    status: 'making'
  },
  {
    orderNo: 'ORD20260511A002',
    items: [{ name: '冰美式(大杯)' }],
    payAmount: 24,
    createTime: '2026-05-11 10:28:00',
    status: 'pending'
  },
  {
    orderNo: 'ORD20260511A003',
    items: [{ name: '焦糖玛奇朵' }, { name: '提拉米苏' }],
    payAmount: 67,
    createTime: '2026-05-11 10:25:00',
    status: 'completed'
  },
  {
    orderNo: 'ORD20260511A004',
    items: [{ name: '抹茶拿铁' }],
    payAmount: 26,
    createTime: '2026-05-11 10:20:00',
    status: 'completed'
  }
])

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

const initSalesChart = () => {
  if (!salesChartRef.value) return
  
  salesChart = echarts.init(salesChartRef.value)
  
  const weekData = {
    dates: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    sales: [8200, 9320, 9010, 9340, 12900, 15330, 13200],
    orders: [120, 132, 101, 134, 90, 230, 210]
  }
  
  const monthData = {
    dates: ['第1周', '第2周', '第3周', '第4周'],
    sales: [65000, 72000, 68000, 85000],
    orders: [850, 920, 880, 1100]
  }
  
  const data = trendType.value === 'week' ? weekData : monthData
  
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
        data: data.dates,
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
        data: data.sales,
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
        data: data.orders,
        smooth: true,
        itemStyle: {
          color: '#ff6b6b'
        }
      }
    ]
  }
  
  salesChart.setOption(option)
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  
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
        data: [
          { value: 35, name: '经典咖啡', itemStyle: { color: '#8B4513' } },
          { value: 25, name: '特调咖啡', itemStyle: { color: '#A0522D' } },
          { value: 15, name: '新鲜奶饮', itemStyle: { color: '#D2B48C' } },
          { value: 15, name: '精选甜品', itemStyle: { color: '#DEB887' } },
          { value: 10, name: '美味小食', itemStyle: { color: '#CD853F' } }
        ]
      }
    ]
  }
  
  categoryChart.setOption(option)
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

onMounted(() => {
  initSalesChart()
  initCategoryChart()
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
  
  .stat-trend {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    
    &.up {
      color: #a8ffd7;
    }
    
    &.flat {
      color: rgba(255, 255, 255, 0.8);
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
