<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>统计周期：</span>
          <el-radio-group v-model="periodType" size="default">
            <el-radio-button label="day">按日</el-radio-button>
            <el-radio-button label="week">按周</el-radio-button>
            <el-radio-button label="month">按月</el-radio-button>
          </el-radio-group>
        </div>
        <div class="search-item">
          <span>时间范围：</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </div>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出 Excel
        </el-button>
      </div>
    </div>

    <div class="stats-overview">
      <el-col :span="6">
        <div class="overview-card">
          <p class="overview-label">总销售额</p>
          <p class="overview-value">¥{{ formatMoney(summary.totalSales) }}</p>
          <p class="overview-trend up">
            <el-icon><Top /></el-icon>
            +{{ summary.salesGrowth }}%
          </p>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="overview-card">
          <p class="overview-label">总订单数</p>
          <p class="overview-value">{{ summary.totalOrders }}</p>
          <p class="overview-trend up">
            <el-icon><Top /></el-icon>
            +{{ summary.orderGrowth }}%
          </p>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="overview-card">
          <p class="overview-label">客单价</p>
          <p class="overview-value">¥{{ summary.avgOrderPrice }}</p>
          <p class="overview-trend flat">持平</p>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="overview-card">
          <p class="overview-label">会员订单占比</p>
          <p class="overview-value">{{ summary.memberRate }}%</p>
          <p class="overview-trend up">
            <el-icon><Top /></el-icon>
            +{{ summary.memberGrowth }}%
          </p>
        </div>
      </el-col>
    </div>

    <div class="charts-row">
      <div class="card-container">
        <div class="card-header">
          <h3 class="card-title">销售趋势</h3>
        </div>
        <div ref="trendChartRef" class="chart-container"></div>
      </div>
    </div>

    <div class="charts-row">
      <el-col :span="12">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">时段销售分布</h3>
          </div>
          <div ref="hourChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">订单类型占比</h3>
          </div>
          <div ref="typeChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </div>

    <div class="card-container">
      <div class="card-header">
        <h3 class="card-title">销售明细</h3>
      </div>
      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="date" label="日期" width="140" />
        <el-table-column prop="orderCount" label="订单数" width="120" align="right" />
        <el-table-column prop="memberOrderCount" label="会员订单" width="120" align="right" />
        <el-table-column label="销售额" width="140" align="right">
          <template #default="{ row }">¥{{ row.sales.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="客单价" width="120" align="right">
          <template #default="{ row }">¥{{ row.avgPrice.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="退款金额" width="140" align="right">
          <template #default="{ row }">¥{{ row.refundAmount.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="净销售额" width="140" align="right">
          <template #default="{ row }">
            <span class="net-sales">¥{{ (row.sales - row.refundAmount).toFixed(2) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { formatMoney } from '@/utils'

const loading = ref(false)
const trendChartRef = ref(null)
const hourChartRef = ref(null)
const typeChartRef = ref(null)
let trendChart = null
let hourChart = null
let typeChart = null

const periodType = ref('day')
const dateRange = ref([])

const summary = reactive({
  totalSales: 185680,
  totalOrders: 2580,
  avgOrderPrice: 72,
  memberRate: 68,
  salesGrowth: 12.5,
  orderGrowth: 8.3,
  memberGrowth: 5.2
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const mockDayData = () => {
  const dates = []
  const sales = []
  const orders = []
  
  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    sales.push(Math.floor(Math.random() * 8000 + 6000))
    orders.push(Math.floor(Math.random() * 80 + 80))
  }
  
  return { dates, sales, orders }
}

const mockWeekData = () => {
  return {
    dates: ['第1周', '第2周', '第3周', '第4周'],
    sales: [45000, 52000, 48000, 62000],
    orders: [620, 720, 680, 900]
  }
}

const mockMonthData = () => {
  return {
    dates: ['1月', '2月', '3月', '4月', '5月'],
    sales: [158000, 172000, 165000, 185000, 195000],
    orders: [2100, 2300, 2200, 2500, 2650]
  }
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  let data
  if (periodType.value === 'day') {
    data = mockDayData()
  } else if (periodType.value === 'week') {
    data = mockWeekData()
  } else {
    data = mockMonthData()
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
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
        data: data.dates
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        axisLabel: {
          formatter: '{value}'
        }
      },
      {
        type: 'value',
        name: '订单数'
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: data.sales,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '订单数',
        type: 'line',
        yAxisIndex: 1,
        data: data.orders,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          color: '#ff6b6b',
          width: 3
        },
        itemStyle: {
          color: '#ff6b6b'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

const initHourChart = () => {
  if (!hourChartRef.value) return
  
  hourChart = echarts.init(hourChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: ['7点', '8点', '9点', '10点', '11点', '12点', '13点', '14点', '15点', '16点', '17点', '18点', '19点', '20点', '21点']
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        type: 'line',
        data: [15, 35, 68, 92, 85, 120, 105, 78, 65, 52, 78, 95, 88, 72, 45],
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        },
        lineStyle: {
          color: '#667eea',
          width: 2
        },
        itemStyle: {
          color: '#667eea'
        }
      }
    ]
  }
  
  hourChart.setOption(option)
}

const initTypeChart = () => {
  if (!typeChartRef.value) return
  
  typeChart = echarts.init(typeChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 0
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 52, name: '门店自提', itemStyle: { color: '#667eea' } },
          { value: 28, name: '堂食', itemStyle: { color: '#f5576c' } },
          { value: 15, name: '外卖配送', itemStyle: { color: '#43e97b' } },
          { value: 5, name: '其他', itemStyle: { color: '#f093fb' } }
        ]
      }
    ]
  }
  
  typeChart.setOption(option)
}

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { date: '2026-05-11', orderCount: 156, memberOrderCount: 108, sales: 12580, avgPrice: 80.64, refundAmount: 0 },
    { date: '2026-05-10', orderCount: 148, memberOrderCount: 98, sales: 11820, avgPrice: 79.86, refundAmount: 68 },
    { date: '2026-05-09', orderCount: 162, memberOrderCount: 110, sales: 13260, avgPrice: 81.85, refundAmount: 0 },
    { date: '2026-05-08', orderCount: 135, memberOrderCount: 85, sales: 10680, avgPrice: 79.11, refundAmount: 128 },
    { date: '2026-05-07', orderCount: 178, memberOrderCount: 125, sales: 14240, avgPrice: 80.00, refundAmount: 0 },
    { date: '2026-05-06', orderCount: 128, memberOrderCount: 82, sales: 9860, avgPrice: 77.03, refundAmount: 32 }
  ]
  pagination.total = 30
  loading.value = false
}

const handleSearch = () => {
  initTrendChart()
  loadTableData()
}

const handleReset = () => {
  periodType.value = 'day'
  dateRange.value = []
  handleSearch()
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadTableData()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  loadTableData()
}

const handleResize = () => {
  trendChart?.resize()
  hourChart?.resize()
  typeChart?.resize()
}

watch(periodType, () => {
  initTrendChart()
})

onMounted(() => {
  initTrendChart()
  initHourChart()
  initTypeChart()
  loadTableData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  hourChart?.dispose()
  typeChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.stats-overview {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  
  :deep(.el-col) {
    flex: 1;
  }
}

.overview-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  text-align: center;
  
  .overview-label {
    margin: 0 0 8px 0;
    font-size: 14px;
    color: #909399;
  }
  
  .overview-value {
    margin: 0 0 8px 0;
    font-size: 28px;
    font-weight: 600;
    color: #303133;
  }
  
  .overview-trend {
    margin: 0;
    font-size: 13px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
    
    &.up {
      color: #67c23a;
    }
    
    &.flat {
      color: #909399;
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

.net-sales {
  color: #67c23a;
  font-weight: 600;
}
</style>
