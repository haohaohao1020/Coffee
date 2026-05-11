<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>统计周期：</span>
          <el-radio-group v-model="periodType" size="default">
            <el-radio-button label="day">今日</el-radio-button>
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
          </el-radio-group>
        </div>
        <div class="search-item">
          <span>商品分类：</span>
          <el-select v-model="categoryId" placeholder="全部分类" clearable style="width: 140px">
            <el-option label="经典咖啡" :value="1" />
            <el-option label="特调咖啡" :value="2" />
            <el-option label="新鲜奶饮" :value="3" />
            <el-option label="精选甜品" :value="4" />
            <el-option label="美味小食" :value="5" />
          </el-select>
        </div>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出 Excel
        </el-button>
      </div>
    </div>

    <div class="stats-overview">
      <el-col :span="4">
        <div class="overview-card">
          <p class="overview-label">热销商品数</p>
          <p class="overview-value">{{ summary.hotCount }}</p>
          <p class="overview-trend">
            <el-tag type="success" effect="dark" size="small">销量>100</el-tag>
          </p>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card">
          <p class="overview-label">滞销商品数</p>
          <p class="overview-value">{{ summary.slowCount }}</p>
          <p class="overview-trend">
            <el-tag type="warning" effect="dark" size="small">销量<10</el-tag>
          </p>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card">
          <p class="overview-label">平均转化率</p>
          <p class="overview-value">{{ summary.avgConversion }}%</p>
          <p class="overview-trend up">
            <el-icon><Top /></el-icon>
            +2.3%
          </p>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card">
          <p class="overview-label">退货率</p>
          <p class="overview-value">{{ summary.returnRate }}%</p>
          <p class="overview-trend down">
            <el-icon><Bottom /></el-icon>
            -0.5%
          </p>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card">
          <p class="overview-label">最受欢迎</p>
          <p class="overview-value small">{{ summary.mostPopular }}</p>
          <p class="overview-trend">
            <el-tag type="primary" effect="dark" size="small">TOP1</el-tag>
          </p>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card">
          <p class="overview-label">单品最高</p>
          <p class="overview-value">¥{{ summary.maxRevenue }}</p>
          <p class="overview-trend">
            <el-tag type="danger" effect="dark" size="small">销售额</el-tag>
          </p>
        </div>
      </el-col>
    </div>

    <div class="charts-row">
      <el-col :span="12">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">分类销量占比</h3>
          </div>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card-container">
          <div class="card-header">
            <h3 class="card-title">商品销量 TOP 10</h3>
          </div>
          <div ref="rankingChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </div>

    <div class="card-container">
      <div class="card-header">
        <h3 class="card-title">商品销售明细</h3>
      </div>
      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column label="排名" width="80" align="center">
          <template #default="{ $index }">
            <span :class="['rank-badge', $index < 3 ? 'top-' + ($index + 1) : '']">
              {{ $index + 1 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="180" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="售价" width="100" align="right">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="salesCount" label="销量" width="100" align="right">
          <template #default="{ row }">
            <span class="sales-count">{{ row.salesCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="销售额" width="120" align="right">
          <template #default="{ row }">
            <span class="revenue">¥{{ (row.price * row.salesCount).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="avgDaily" label="日均销量" width="100" align="right" />
        <el-table-column label="占比" width="120" align="center">
          <template #default="{ row }">
            <el-progress 
              :percentage="row.rate" 
              :stroke-width="10"
              :show-text="true"
            />
          </template>
        </el-table-column>
        <el-table-column label="趋势" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.trend > 0" type="success" size="small">
              <el-icon><Top /></el-icon> {{ row.trend }}%
            </el-tag>
            <el-tag v-else-if="row.trend < 0" type="danger" size="small">
              <el-icon><Bottom /></el-icon> {{ Math.abs(row.trend) }}%
            </el-tag>
            <el-tag v-else type="info" size="small">持平</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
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
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const categoryChartRef = ref(null)
const rankingChartRef = ref(null)
let categoryChart = null
let rankingChart = null

const periodType = ref('week')
const categoryId = ref('')

const summary = reactive({
  hotCount: 15,
  slowCount: 3,
  avgConversion: 68.5,
  returnRate: 1.2,
  mostPopular: '拿铁咖啡',
  maxRevenue: 58525
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  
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
        radius: ['45%', '70%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n{d}%'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 35, name: '经典咖啡', itemStyle: { color: '#667eea' } },
          { value: 25, name: '特调咖啡', itemStyle: { color: '#f5576c' } },
          { value: 15, name: '新鲜奶饮', itemStyle: { color: '#43e97b' } },
          { value: 15, name: '精选甜品', itemStyle: { color: '#f093fb' } },
          { value: 10, name: '美味小食', itemStyle: { color: '#fa709a' } }
        ]
      }
    ]
  }
  
  categoryChart.setOption(option)
}

const initRankingChart = () => {
  if (!rankingChartRef.value) return
  
  rankingChart = echarts.init(rankingChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: ['抹茶拿铁', '焦糖玛奇朵', '美式咖啡', '冰美式', '拿铁咖啡'].reverse(),
      axisLabel: {
        width: 80,
        overflow: 'truncate'
      }
    },
    series: [
      {
        type: 'bar',
        data: [
          { value: 789, itemStyle: { color: '#667eea' } },
          { value: 892, itemStyle: { color: '#764ba2' } },
          { value: 1256, itemStyle: { color: '#f5576c' } },
          { value: 1543, itemStyle: { color: '#f093fb' } },
          { value: 2341, itemStyle: { color: '#43e97b' } }
        ].reverse(),
        barWidth: '50%',
        itemStyle: {
          borderRadius: [0, 4, 4, 0]
        },
        label: {
          show: true,
          position: 'right',
          formatter: '{c}件'
        }
      }
    ]
  }
  
  rankingChart.setOption(option)
}

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { name: '拿铁咖啡(大杯)', categoryName: '经典咖啡', price: 28, salesCount: 2341, avgDaily: 82, rate: 25, trend: 12 },
    { name: '冰美式(大杯)', categoryName: '经典咖啡', price: 24, salesCount: 1543, avgDaily: 54, rate: 18, trend: 8 },
    { name: '美式咖啡', categoryName: '经典咖啡', price: 18, salesCount: 1256, avgDaily: 44, rate: 15, trend: -3 },
    { name: '焦糖玛奇朵', categoryName: '特调咖啡', price: 32, salesCount: 892, avgDaily: 31, rate: 12, trend: 15 },
    { name: '抹茶拿铁', categoryName: '新鲜奶饮', price: 26, salesCount: 789, avgDaily: 27, rate: 10, trend: 5 },
    { name: '卡布奇诺', categoryName: '经典咖啡', price: 26, salesCount: 654, avgDaily: 23, rate: 8, trend: 2 },
    { name: '提拉米苏', categoryName: '精选甜品', price: 35, salesCount: 432, avgDaily: 15, rate: 6, trend: -5 },
    { name: '可颂面包', categoryName: '美味小食', price: 12, salesCount: 321, avgDaily: 11, rate: 4, trend: 0 },
    { name: '芝士蛋糕', categoryName: '精选甜品', price: 28, salesCount: 234, avgDaily: 8, rate: 3, trend: 10 }
  ]
  pagination.total = 48
  loading.value = false
}

const handleSearch = () => {
  loadTableData()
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
  categoryChart?.resize()
  rankingChart?.resize()
}

onMounted(() => {
  initCategoryChart()
  initRankingChart()
  loadTableData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  categoryChart?.dispose()
  rankingChart?.dispose()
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
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  text-align: center;
  
  .overview-label {
    margin: 0 0 8px 0;
    font-size: 13px;
    color: #909399;
  }
  
  .overview-value {
    margin: 0 0 8px 0;
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    
    &.small {
      font-size: 16px;
    }
  }
  
  .overview-trend {
    margin: 0;
    font-size: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
    
    &.up {
      color: #67c23a;
    }
    
    &.down {
      color: #f56c6c;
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

.sales-count {
  color: #667eea;
  font-weight: 600;
}

.revenue {
  color: #f56c6c;
  font-weight: 600;
}
</style>
