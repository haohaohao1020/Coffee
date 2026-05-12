<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>分类：</span>
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 150px">
            <el-option label="全部分类" :value="" />
            <el-option 
              v-for="item in categoryList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
          </el-select>
        </div>
        <div class="search-item">
          <span>关键词：</span>
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索商品名称" 
            clearable 
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="search-item">
          <span>状态：</span>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </div>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增商品
        </el-button>
      </div>

      <el-table 
        :data="tableData" 
        stripe 
        style="width: 100%"
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="商品图片" width="100" align="center">
          <template #default="{ row }">
            <el-image 
              :src="row.image" 
              fit="cover" 
              :preview-src-list="[row.image]"
              style="width: 60px; height: 60px; border-radius: 4px;"
            />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="150" />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100" align="right">
          <template #default="{ row }">
            <span class="price">¥{{ formatPrice(row.price) }}</span>
            <span v-if="row.originalPrice > 0" class="original-price">¥{{ formatPrice(row.originalPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" align="center" />
        <el-table-column prop="sales" label="销量" width="80" align="center" />
        <el-table-column label="标签" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.isHot" type="danger" effect="dark" size="small" style="margin-right: 4px;">热销</el-tag>
            <el-tag v-if="row.isNew" type="success" effect="dark" size="small">新品</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch 
              :model-value="row.status === 1" 
              :active-value="true" 
              :inactive-value="false"
              @change="handleStatusChange(row, $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="success" link size="small" @click="handleSpecs(row)">
              <el-icon><Setting /></el-icon>
              规格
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
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="formRules" 
        label-width="100px"
        class="goods-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option 
                  v-for="item in categoryList" 
                  :key="item.id" 
                  :label="item.name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售价" prop="price">
              <el-input-number 
                v-model="formData.price" 
                :min="0" 
                :precision="2" 
                style="width: 100%" 
                placeholder="请输入售价"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价">
              <el-input-number 
                v-model="formData.originalPrice" 
                :min="0" 
                :precision="2" 
                style="width: 100%" 
                placeholder="请输入原价"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number 
                v-model="formData.stock" 
                :min="0" 
                style="width: 100%" 
                placeholder="请输入库存"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品图片">
              <el-upload
                class="avatar-uploader"
                action="#"
                :show-file-list="false"
                :auto-upload="false"
              >
                <img v-if="formData.image" :src="formData.image" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品描述">
          <el-input 
            v-model="formData.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入商品描述"
          />
        </el-form-item>
        <el-form-item label="商品标签">
          <el-checkbox v-model="formData.isHot">热销商品</el-checkbox>
          <el-checkbox v-model="formData.isNew" style="margin-left: 20px;">新品推荐</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="specsDialogVisible" 
      :title="`规格配置 - ${currentGoods?.name || ''}`" 
      width="800px"
    >
      <el-tabs v-model="activeSpecsTab">
        <el-tab-pane label="基础规格" name="specs">
          <div class="specs-container">
            <el-table :data="specsList" style="width: 100%;" size="small">
              <el-table-column prop="name" label="规格组" width="150">
                <template #default="{ row }">
                  <el-input v-model="row.name" placeholder="规格组名称" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="选项" width="450">
                <template #default="{ row }">
                  <div class="options-container">
                    <div v-for="(opt, idx) in row.options" :key="idx" class="option-item">
                      <el-input v-model="opt.name" placeholder="选项名" size="small" style="width: 100px;" />
                      <el-input-number v-model="opt.price" :min="0" :precision="2" size="small" controls-position="right" style="width: 80px;" />
                      <el-button type="danger" link size="small" @click="removeOption(row, idx)">删除</el-button>
                    </div>
                    <el-button type="primary" link size="small" @click="addOption(row)">添加选项</el-button>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center">
                <template #default="{ $index }">
                  <el-button type="danger" link size="small" @click="removeSpecsGroup($index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" link @click="addSpecsGroup" style="margin-top: 10px;">
              <el-icon><Plus /></el-icon>
              添加规格组
            </el-button>
          </div>
        </el-tab-pane>
        <el-tab-pane label="加料选项" name="toppings">
          <div class="specs-container">
            <el-table :data="toppingsList" style="width: 100%;" size="small">
              <el-table-column label="ID" width="80">
                <template #default="{ row }">
                  <span>{{ row.id || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="名称" width="200">
                <template #default="{ row }">
                  <el-input v-model="row.name" placeholder="加料名称" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="价格" width="150">
                <template #default="{ row }">
                  <el-input-number v-model="row.price" :min="0" :precision="2" size="small" controls-position="right" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center">
                <template #default="{ $index }">
                  <el-button type="danger" link size="small" @click="removeTopping($index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </el-table-column>
              </el-table-column>
            </el-table>
            <el-button type="primary" link @click="addTopping" style="margin-top: 10px;">
              <el-icon><Plus /></el-icon>
              添加加料
            </el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="specsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSpecs" :loading="specsLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getGoodsList, 
  getCategories, 
  addGoods, 
  updateGoods, 
  deleteGoods, 
  toggleGoods,
  getSpecList,
  saveSpec,
  getToppingList,
  saveTopping
} from '@/api/goods'

const loading = ref(false)
const submitLoading = ref(false)
const specsLoading = ref(false)
const dialogVisible = ref(false)
const specsDialogVisible = ref(false)
const formRef = ref(null)
const activeSpecsTab = ref('specs')

const currentGoods = ref(null)

const searchForm = reactive({
  categoryId: '',
  keyword: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const categoryList = ref([])
const selectedRows = ref([])

const dialogTitle = ref('')
const formData = reactive({
  id: null,
  name: '',
  categoryId: '',
  price: 0,
  originalPrice: 0,
  stock: 999,
  image: '',
  description: '',
  isHot: false,
  isNew: false,
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const specsList = ref([])
const toppingsList = ref([])

const formatPrice = (price) => {
  if (price == null || price === '') return '0.00'
  return parseFloat(price).toFixed(2)
}

const getCategoryName = (categoryId) => {
  if (!categoryId) return '未分类'
  const category = categoryList.value.find(c => c.id === categoryId)
  return category?.name || '未分类'
}

const loadCategoryList = async () => {
  try {
    const data = await getCategories()
    categoryList.value = data || []
  } catch (error) {
    console.error('加载分类失败:', error)
    categoryList.value = []
  }
}

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize
    }
    
    if (searchForm.categoryId) {
      params.categoryId = searchForm.categoryId
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    if (searchForm.status !== '') {
      params.status = searchForm.status
    }
    
    const pageData = await getGoodsList(params)
    if (pageData && pageData.records) {
      tableData.value = pageData.records
      pagination.total = pageData.total
    } else if (Array.isArray(pageData)) {
      tableData.value = pageData
      pagination.total = pageData.length
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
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
  searchForm.categoryId = ''
  searchForm.keyword = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '新增商品'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑商品'
  Object.assign(formData, {
    id: row.id,
    name: row.name || '',
    categoryId: row.categoryId || '',
    price: row.price || 0,
    originalPrice: row.originalPrice || 0,
    stock: row.stock || 0,
    image: row.image || '',
    description: row.description || '',
    isHot: row.isHot === true || row.isHot === 1,
    isNew: row.isNew === true || row.isNew === 1,
    status: row.status
  })
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除商品「${row.name}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteGoods(row.id)
      ElMessage.success('删除成功')
      loadTableData()
    } catch (error) {
      console.error('删除商品失败:', error)
    }
  }).catch(() => {})
}

const handleStatusChange = async (row, val) => {
  try {
    const newStatus = val ? 1 : 0
    await toggleGoods(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  } catch (error) {
    console.error('状态切换失败:', error)
    row.status = val ? 0 : 1
  }
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadTableData()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  loadTableData()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    submitLoading.value = true
    
    const submitData = {
      ...formData,
      isHot: formData.isHot ? 1 : 0,
      isNew: formData.isNew ? 1 : 0
    }
    
    if (formData.id) {
      await updateGoods(submitData)
      ElMessage.success('编辑成功')
    } else {
      await addGoods(submitData)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    loadTableData()
  } catch (error) {
    if (error !== '校验失败') {
      console.error('保存商品失败:', error)
    }
  } finally {
    submitLoading.value = false
  }
}

const handleSpecs = async (row) => {
  currentGoods.value = row
  specsDialogVisible.value = true
  specsList.value = []
  toppingsList.value = []
  
  try {
    const specsData = await getSpecList(row.id)
    if (specsData && Array.isArray(specsData)) {
      specsList.value = specsData
    }
    
    const toppingsData = await getToppingList(row.id)
    if (toppingsData && Array.isArray(toppingsData)) {
      toppingsList.value = toppingsData
    }
  } catch (error) {
    console.error('加载规格失败:', error)
  }
}

const addSpecsGroup = () => {
  specsList.value.push({
    name: '',
    options: [{ name: '', price: 0 }]
  })
}

const removeSpecsGroup = (index) => {
  specsList.value.splice(index, 1)
}

const addOption = (row) => {
  if (!row.options) row.options = []
  row.options.push({ name: '', price: 0 })
}

const removeOption = (row, index) => {
  row.options.splice(index, 1)
}

const addTopping = () => {
  toppingsList.value.push({
    name: '',
    price: 0
  })
}

const removeTopping = (index) => {
  toppingsList.value.splice(index, 1)
}

const handleSaveSpecs = async () => {
  if (!currentGoods.value) return
  
  specsLoading.value = true
  try {
    await saveSpec(currentGoods.value.id, specsList.value)
    await saveTopping(currentGoods.value.id, toppingsList.value)
    ElMessage.success('规格保存成功')
    specsDialogVisible.value = false
  } catch (error) {
    console.error('保存规格失败:', error)
  } finally {
    specsLoading.value = false
  }
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    name: '',
    categoryId: '',
    price: 0,
    originalPrice: 0,
    stock: 999,
    image: '',
    description: '',
    isHot: false,
    isNew: false,
    status: 1
  })
}

onMounted(() => {
  loadCategoryList()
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

.price {
  color: #f56c6c;
  font-weight: 600;
}

.original-price {
  color: #909399;
  text-decoration: line-through;
  font-size: 12px;
  margin-left: 4px;
}

.goods-form {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
    
    &:hover {
      border-color: var(--el-color-primary);
    }
  }
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 80px;
  height: 80px;
  text-align: center;
  line-height: 80px;
}

.avatar {
  width: 80px;
  height: 80px;
  display: block;
  object-fit: cover;
}

.specs-container {
  .options-container {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  
  .option-item {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}
</style>
