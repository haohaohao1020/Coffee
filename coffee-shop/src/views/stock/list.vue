<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>原料类别：</span>
          <el-select v-model="searchForm.category" placeholder="全部类别" clearable style="width: 140px">
            <el-option label="咖啡豆" value="beans" />
            <el-option label="牛奶/奶制品" value="milk" />
            <el-option label="糖浆/酱料" value="syrup" />
            <el-option label="杯具/包装" value="packaging" />
            <el-option label="其他原料" value="other" />
          </el-select>
        </div>
        <div class="search-item">
          <span>库存状态：</span>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="库存充足" value="normal" />
            <el-option label="库存不足" value="low" />
            <el-option label="库存为0" value="empty" />
          </el-select>
        </div>
        <div class="search-item">
          <span>关键词：</span>
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索原料名称" 
            clearable 
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </div>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增原料
        </el-button>
        <el-button type="primary" @click="handleInbound">
          <el-icon><Upload /></el-icon>
          入库
        </el-button>
        <el-button type="warning" @click="handleOutbound">
          <el-icon><Download /></el-icon>
          出库
        </el-button>
        <el-button type="info" @click="handleCheck">
          <el-icon><DocumentChecked /></el-icon>
          盘点
        </el-button>
        <el-button type="warning" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>

      <el-table 
        :data="tableData" 
        stripe 
        style="width: 100%"
        v-loading="loading"
        :row-class-name="getTableRowClass"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="原料名称" min-width="150" />
        <el-table-column label="类别" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)" size="small">
              {{ getCategoryName(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="当前库存" width="130" align="right">
          <template #default="{ row }">
            <span :class="['stock-value', getStockClass(row)]">
              {{ row.currentStock }}{{ row.unit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="安全库存" width="100" align="right">
          <template #default="{ row }">
            {{ row.minStock }}{{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStockStatusType(row)" size="small">
              {{ getStockStatusText(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="入库单价" width="100" align="right">
          <template #default="{ row }">
            ¥{{ row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" width="150" />
        <el-table-column prop="lastInbound" label="最近入库" width="180" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="success" link size="small" @click="handleQuickIn(row)">
              <el-icon><Plus /></el-icon>
              快速入库
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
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

    <el-dialog 
      v-model="inboundDialogVisible" 
      title="原料入库" 
      width="500px"
    >
      <el-form label-width="100px">
        <el-form-item label="原料名称">
          <span>{{ currentStock?.name }}</span>
        </el-form-item>
        <el-form-item label="入库数量">
          <el-input-number v-model="inboundForm.quantity" :min="1" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="入库单价">
          <el-input-number v-model="inboundForm.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="inboundForm.supplier" placeholder="请输入供应商" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="inboundForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inboundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInbound">确认入库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const inboundDialogVisible = ref(false)
const currentStock = ref(null)

const searchForm = reactive({
  category: '',
  status: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const inboundForm = reactive({
  quantity: 0,
  price: 0,
  supplier: '',
  remark: ''
})

const categoryMap = {
  beans: { name: '咖啡豆', type: 'warning' },
  milk: { name: '牛奶/奶制品', type: 'success' },
  syrup: { name: '糖浆/酱料', type: 'info' },
  packaging: { name: '杯具/包装', type: 'primary' },
  other: { name: '其他原料', type: '' }
}

const getCategoryName = (category) => categoryMap[category]?.name || '其他'
const getCategoryType = (category) => categoryMap[category]?.type || 'info'

const getStockClass = (row) => {
  if (row.currentStock <= 0) return 'stock-empty'
  if (row.currentStock < row.minStock) return 'stock-low'
  return ''
}

const getStockStatusType = (row) => {
  if (row.currentStock <= 0) return 'danger'
  if (row.currentStock < row.minStock) return 'warning'
  return 'success'
}

const getStockStatusText = (row) => {
  if (row.currentStock <= 0) return '已售罄'
  if (row.currentStock < row.minStock) return '库存不足'
  return '库存充足'
}

const getTableRowClass = ({ row }) => {
  if (row.currentStock <= 0) return 'row-empty'
  if (row.currentStock < row.minStock) return 'row-warning'
  return ''
}

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { id: 1, name: '浓缩咖啡豆(意式)', category: 'beans', currentStock: 5, unit: 'kg', minStock: 10, price: 85, supplier: '某咖啡豆供应商', lastInbound: '2026-05-08 10:30:00' },
    { id: 2, name: '全脂牛奶', category: 'milk', currentStock: 20, unit: 'L', minStock: 50, price: 12, supplier: '某牛奶供应商', lastInbound: '2026-05-10 08:00:00' },
    { id: 3, name: '焦糖糖浆', category: 'syrup', currentStock: 3, unit: '瓶', minStock: 5, price: 45, supplier: '某糖浆供应商', lastInbound: '2026-05-05 14:20:00' },
    { id: 4, name: '一次性纸杯(中)', category: 'packaging', currentStock: 500, unit: '个', minStock: 200, price: 0.5, supplier: '某包装供应商', lastInbound: '2026-05-01 09:00:00' },
    { id: 5, name: '一次性纸杯(大)', category: 'packaging', currentStock: 380, unit: '个', minStock: 200, price: 0.6, supplier: '某包装供应商', lastInbound: '2026-05-01 09:00:00' },
    { id: 6, name: '奶盖粉', category: 'milk', currentStock: 12, unit: 'kg', minStock: 10, price: 68, supplier: '某原料供应商', lastInbound: '2026-05-06 11:00:00' },
    { id: 7, name: '抹茶粉', category: 'other', currentStock: 0, unit: 'kg', minStock: 5, price: 120, supplier: '某原料供应商', lastInbound: '2026-04-20 15:30:00' },
    { id: 8, name: '拿铁艺术咖啡豆', category: 'beans', currentStock: 25, unit: 'kg', minStock: 10, price: 95, supplier: '某咖啡豆供应商', lastInbound: '2026-05-09 10:00:00' }
  ]
  pagination.total = tableData.value.length
  loading.value = false
}

const handleSearch = () => {
  pagination.page = 1
  loadTableData()
}

const handleReset = () => {
  searchForm.category = ''
  searchForm.status = ''
  searchForm.keyword = ''
  handleSearch()
}

const handleAdd = () => {
  ElMessage.info('新增原料功能开发中')
}

const handleEdit = (row) => {
  ElMessage.info('编辑原料功能开发中')
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该原料吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadTableData()
  }).catch(() => {})
}

const handleQuickIn = (row) => {
  currentStock.value = row
  inboundForm.quantity = 0
  inboundForm.price = row.price
  inboundForm.supplier = row.supplier
  inboundForm.remark = ''
  inboundDialogVisible.value = true
}

const handleInbound = () => {
  ElMessage.info('批量入库功能开发中')
}

const handleOutbound = () => {
  ElMessage.info('原料出库功能开发中')
}

const handleCheck = () => {
  ElMessage.info('库存盘点功能开发中')
}

const submitInbound = () => {
  if (inboundForm.quantity <= 0) {
    ElMessage.warning('请输入入库数量')
    return
  }
  ElMessage.success(`入库成功：${inboundForm.quantity}${currentStock.value?.unit}`)
  inboundDialogVisible.value = false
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

onMounted(() => {
  loadTableData()
})
</script>

<style lang="scss" scoped>
.stock-value {
  font-weight: 600;
  
  &.stock-low {
    color: #e6a23c;
  }
  
  &.stock-empty {
    color: #f56c6c;
  }
}

:deep(.el-table .row-warning) {
  background-color: #fdf6ec;
}

:deep(.el-table .row-empty) {
  background-color: #fef0f0;
}
</style>
