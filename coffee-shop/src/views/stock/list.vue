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
        <el-button type="info" @click="handleCheck">
          <el-icon><DocumentChecked /></el-icon>
          预警列表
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
            ¥{{ (row.price || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" width="150" />
        <el-table-column prop="lastInboundTime" label="最近入库" width="180" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="success" link size="small" @click="handleQuickIn(row)">
              <el-icon><Plus /></el-icon>
              入库
            </el-button>
            <el-button type="warning" link size="small" @click="handleQuickOut(row)">
              <el-icon><Minus /></el-icon>
              出库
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
      v-model="materialDialogVisible" 
      :title="dialogTitle" 
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="materialFormRef" 
        :model="materialForm" 
        :rules="materialRules" 
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="原料名称" prop="name">
              <el-input v-model="materialForm.name" placeholder="请输入原料名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原料类别" prop="category">
              <el-select v-model="materialForm.category" placeholder="请选择类别" style="width: 100%">
                <el-option label="咖啡豆" value="beans" />
                <el-option label="牛奶/奶制品" value="milk" />
                <el-option label="糖浆/酱料" value="syrup" />
                <el-option label="杯具/包装" value="packaging" />
                <el-option label="其他原料" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="materialForm.unit" placeholder="请输入单位，如：kg, L, 个" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前库存" prop="currentStock">
              <el-input-number 
                v-model="materialForm.currentStock" 
                :min="0" 
                :precision="2" 
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全库存" prop="minStock">
              <el-input-number 
                v-model="materialForm.minStock" 
                :min="0" 
                :precision="2" 
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入库单价" prop="price">
              <el-input-number 
                v-model="materialForm.price" 
                :min="0" 
                :precision="2" 
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-input v-model="materialForm.supplier" placeholder="请输入供应商" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input 
                v-model="materialForm.remark" 
                type="textarea" 
                :rows="2" 
                placeholder="请输入备注"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="materialDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMaterial">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="inboundDialogVisible" 
      :title="inboundTitle" 
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="inboundFormRef" 
        :model="inboundForm" 
        :rules="inboundRules" 
        label-width="100px"
      >
        <el-form-item label="原料名称">
          <span>{{ currentStock?.name }}</span>
        </el-form-item>
        <el-form-item label="当前库存">
          <span>{{ currentStock?.currentStock }}{{ currentStock?.unit }}</span>
        </el-form-item>
        <el-form-item label="变动数量" prop="quantity">
          <el-input-number 
            v-model="inboundForm.quantity" 
            :min="0.01" 
            :precision="2" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="isInbound" label="入库单价">
          <el-input-number 
            v-model="inboundForm.price" 
            :min="0" 
            :precision="2" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input 
            v-model="inboundForm.remark" 
            type="textarea" 
            :rows="2" 
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inboundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInbound">确认{{ isInbound ? '入库' : '出库' }}</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="warningDialogVisible" 
      title="库存预警列表" 
      width="800px"
    >
      <el-table 
        :data="warningList" 
        stripe 
        style="width: 100%"
        v-loading="loadingWarning"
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
            <span class="stock-value stock-empty">
              {{ row.currentStock }}{{ row.unit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="安全库存" width="100" align="right">
          <template #default="{ row }">
            {{ row.minStock }}{{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" width="150" />
      </el-table>
      <template #footer>
        <el-button @click="warningDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getStockList,
  getWarningList,
  addStock,
  updateStock,
  deleteStock,
  stockIn,
  stockOut
} from '@/api/stock'

const loading = ref(false)
const loadingWarning = ref(false)
const materialDialogVisible = ref(false)
const inboundDialogVisible = ref(false)
const warningDialogVisible = ref(false)
const materialFormRef = ref(null)
const inboundFormRef = ref(null)
const currentStock = ref(null)
const isInbound = ref(true)
const warningList = ref([])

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

const dialogTitle = computed(() => {
  return materialForm.value.id ? '编辑原料' : '新增原料'
})

const inboundTitle = computed(() => {
  return isInbound.value ? '原料入库' : '原料出库'
})

const materialForm = reactive({
  id: null,
  name: '',
  category: '',
  unit: '',
  currentStock: 0,
  minStock: 0,
  price: 0,
  supplier: '',
  remark: '',
  status: 1
})

const materialRules = {
  name: [
    { required: true, message: '请输入原料名称', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择原料类别', trigger: 'change' }
  ],
  unit: [
    { required: true, message: '请输入单位', trigger: 'blur' }
  ],
  currentStock: [
    { required: true, message: '请输入当前库存', trigger: 'blur' }
  ],
  minStock: [
    { required: true, message: '请输入安全库存', trigger: 'blur' }
  ]
}

const inboundForm = reactive({
  quantity: 0,
  price: 0,
  remark: ''
})

const inboundRules = {
  quantity: [
    { required: true, message: '请输入数量', trigger: 'blur' }
  ]
}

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

const filterByStockStatus = (data) => {
  if (!searchForm.status) return data
  return data.filter(row => {
    if (searchForm.status === 'normal') return row.currentStock >= row.minStock
    if (searchForm.status === 'low') return row.currentStock > 0 && row.currentStock < row.minStock
    if (searchForm.status === 'empty') return row.currentStock <= 0
    return true
  })
}

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize
    }
    
    if (searchForm.category) {
      params.category = searchForm.category
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const pageData = await getStockList(params)
    if (pageData && pageData.records) {
      let records = pageData.records
      if (searchForm.status) {
        records = filterByStockStatus(records)
      }
      tableData.value = records
      pagination.total = searchForm.status ? records.length : pageData.total
    } else if (Array.isArray(pageData)) {
      let records = pageData
      if (searchForm.status) {
        records = filterByStockStatus(records)
      }
      tableData.value = records
      pagination.total = records.length
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载原料列表失败:', error)
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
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
  materialForm.id = null
  materialForm.name = ''
  materialForm.category = ''
  materialForm.unit = ''
  materialForm.currentStock = 0
  materialForm.minStock = 0
  materialForm.price = 0
  materialForm.supplier = ''
  materialForm.remark = ''
  materialDialogVisible.value = true
}

const handleEdit = (row) => {
  materialForm.id = row.id
  materialForm.name = row.name
  materialForm.category = row.category
  materialForm.unit = row.unit
  materialForm.currentStock = row.currentStock
  materialForm.minStock = row.minStock
  materialForm.price = row.price
  materialForm.supplier = row.supplier
  materialForm.remark = row.remark
  materialForm.status = row.status
  materialDialogVisible.value = true
}

const handleSaveMaterial = async () => {
  if (!materialFormRef.value) return
  
  try {
    await materialFormRef.value.validate()
  } catch (error) {
    return
  }
  
  try {
    const data = { ...materialForm }
    
    if (materialForm.id) {
      await updateStock(data)
      ElMessage.success('更新成功')
    } else {
      await addStock(data)
      ElMessage.success('新增成功')
    }
    
    materialDialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('保存原料失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除原料"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteStock(row.id)
      ElMessage.success('删除成功')
      loadTableData()
    } catch (error) {
      console.error('删除原料失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleQuickIn = (row) => {
  currentStock.value = row
  isInbound.value = true
  inboundForm.quantity = 0
  inboundForm.price = row.price
  inboundForm.remark = ''
  inboundDialogVisible.value = true
}

const handleQuickOut = (row) => {
  currentStock.value = row
  isInbound.value = false
  inboundForm.quantity = 0
  inboundForm.price = row.price
  inboundForm.remark = ''
  inboundDialogVisible.value = true
}

const submitInbound = async () => {
  if (!currentStock.value) return
  
  if (inboundForm.quantity <= 0) {
    ElMessage.warning('请输入数量')
    return
  }
  
  if (!isInbound.value && inboundForm.quantity > currentStock.value.currentStock) {
    ElMessage.warning('出库数量不能超过当前库存')
    return
  }
  
  try {
    const params = {
      materialId: currentStock.value.id,
      quantity: inboundForm.quantity,
      unitPrice: inboundForm.price,
      remark: inboundForm.remark
    }
    
    if (isInbound.value) {
      await stockIn(params)
      ElMessage.success(`入库成功：${inboundForm.quantity}${currentStock.value.unit}`)
    } else {
      await stockOut(params)
      ElMessage.success(`出库成功：${inboundForm.quantity}${currentStock.value.unit}`)
    }
    
    inboundDialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleCheck = async () => {
  loadingWarning.value = true
  try {
    const data = await getWarningList()
    if (data && Array.isArray(data)) {
      warningList.value = data
    } else {
      warningList.value = []
    }
    warningDialogVisible.value = true
  } catch (error) {
    console.error('加载预警列表失败:', error)
    warningList.value = []
    warningDialogVisible.value = true
  } finally {
    loadingWarning.value = false
  }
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
.page-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.card-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  margin-bottom: 20px;
  
  .search-item {
    display: flex;
    align-items: center;
    gap: 8px;
    
    span {
      color: #606266;
      font-size: 14px;
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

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
