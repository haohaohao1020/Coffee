<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>分类：</span>
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 150px">
            <el-option 
              v-for="item in categoryList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
          </el-select>
        </div>
        <div class="search-item">
          <span>状态：</span>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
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
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100" align="center">
          <template #default="{ row }">
            <el-avatar :size="60" :src="row.image" shape="square" fit="cover" />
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
            ¥{{ formatPrice(row.price) }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" align="center" />
        <el-table-column prop="sales" label="销量" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch 
              v-model="row.status" 
              :active-value="1" 
              :inactive-value="0"
              active-text="上架"
              inactive-text="下架"
              @change="handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="warning" link size="small" @click="handleSpec(row)">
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
      v-model="goodsDialogVisible" 
      :title="dialogTitle" 
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="goodsFormRef" 
        :model="goodsForm" 
        :rules="goodsRules" 
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="goodsForm.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="goodsForm.categoryId" placeholder="请选择分类" style="width: 100%">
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
            <el-form-item label="商品状态" prop="status">
              <el-radio-group v-model="goodsForm.status">
                <el-radio :value="1">上架</el-radio>
                <el-radio :value="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售价" prop="price">
              <el-input-number 
                v-model="goodsForm.price" 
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
                v-model="goodsForm.originalPrice" 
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
                v-model="goodsForm.stock" 
                :min="0" 
                style="width: 100%"
                placeholder="请输入库存"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销量">
              <el-input-number 
                v-model="goodsForm.sales" 
                :min="0" 
                style="width: 100%"
                placeholder="请输入销量"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="商品图片">
              <el-input v-model="goodsForm.image" placeholder="请输入图片URL" />
              <div class="image-preview" v-if="goodsForm.image">
                <el-avatar :size="80" :src="goodsForm.image" shape="square" fit="cover" />
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="商品描述">
              <el-input 
                v-model="goodsForm.description" 
                type="textarea" 
                :rows="3" 
                placeholder="请输入商品描述"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="goodsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveGoods">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="specDialogVisible" 
      title="规格配置" 
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="spec-container" v-if="currentGoods">
        <h4>当前商品：{{ currentGoods.name }}</h4>
        <el-tabs v-model="specTab">
          <el-tab-pane label="基础规格" name="spec">
            <div class="spec-list">
              <div v-for="(spec, sIdx) in specList" :key="sIdx" class="spec-item">
                <div class="spec-header">
                  <el-input 
                    v-model="spec.name" 
                    placeholder="规格名称（如：杯型）" 
                    style="width: 120px"
                  />
                  <el-button 
                    type="danger" 
                    link 
                    size="small" 
                    @click="removeSpec(sIdx)"
                  >删除</el-button>
                </div>
                <div class="spec-options">
                  <div v-for="(opt, oIdx) in spec.options" :key="oIdx" class="option-item">
                    <el-input 
                      v-model="opt.name" 
                      placeholder="选项名称" 
                      style="width: 100px"
                    />
                    <span class="price-label">加</span>
                    <el-input-number 
                      v-model="opt.price" 
                      :min="0" 
                      :precision="2"
                      style="width: 100px"
                    />
                    <span class="price-label">元</span>
                    <el-button 
                      type="danger" 
                      link 
                      size="small"
                      @click="removeOption(sIdx, oIdx)"
                    >删除</el-button>
                  </div>
                  <el-button type="primary" link size="small" @click="addOption(sIdx)">
                    + 添加选项
                  </el-button>
                </div>
              </div>
              <el-button type="primary" plain @click="addSpec">
                <el-icon><Plus /></el-icon>
                添加规格
              </el-button>
            </div>
          </el-tab-pane>
          <el-tab-pane label="加料选项" name="topping">
            <div class="topping-list">
              <div v-for="(topping, idx) in toppingList" :key="idx" class="topping-item">
                <el-input 
                  v-model="topping.name" 
                  placeholder="加料名称" 
                  style="width: 150px"
                />
                <span class="price-label">加</span>
                <el-input-number 
                  v-model="topping.price" 
                  :min="0" 
                  :precision="2"
                  style="width: 100px"
                />
                <span class="price-label">元</span>
                <el-switch 
                  v-model="topping.status" 
                  :active-value="1" 
                  :inactive-value="0"
                />
                <el-button 
                  type="danger" 
                  link 
                  size="small"
                  @click="removeTopping(idx)"
                >删除</el-button>
              </div>
              <el-button type="primary" plain @click="addTopping">
                <el-icon><Plus /></el-icon>
                添加加料
              </el-button>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <el-button @click="specDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSpec">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getGoodsList, 
  getCategories,
  addGoods,
  updateGoods,
  deleteGoods,
  toggleGoods,
  getSpecList,
  getToppingList,
  saveSpec,
  saveTopping
} from '@/api/goods'

const loading = ref(false)
const goodsDialogVisible = ref(false)
const specDialogVisible = ref(false)
const goodsFormRef = ref(null)
const currentGoods = ref(null)
const specTab = ref('spec')
const specList = ref([])
const toppingList = ref([])

const searchForm = reactive({
  categoryId: null,
  status: null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const categoryList = ref([])

const goodsForm = reactive({
  id: null,
  name: '',
  categoryId: null,
  price: 0,
  originalPrice: null,
  stock: 100,
  sales: 0,
  status: 1,
  image: '',
  description: ''
})

const dialogTitle = computed(() => {
  return goodsForm.id ? '编辑商品' : '新增商品'
})

const goodsRules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const formatPrice = (price) => {
  if (price == null || price === '') return '0.00'
  return parseFloat(price).toFixed(2)
}

const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(c => c.id === categoryId)
  return category ? category.name : '未分类'
}

const loadCategoryList = async () => {
  try {
    const data = await getCategories()
    if (data && Array.isArray(data)) {
      categoryList.value = data
    }
  } catch (error) {
    console.error('加载分类失败:', error)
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
    if (searchForm.status !== null && searchForm.status !== '') {
      params.status = searchForm.status
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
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
  searchForm.categoryId = null
  searchForm.status = null
  searchForm.keyword = ''
  handleSearch()
}

const handleAdd = () => {
  goodsForm.id = null
  goodsForm.name = ''
  goodsForm.categoryId = null
  goodsForm.price = 0
  goodsForm.originalPrice = null
  goodsForm.stock = 100
  goodsForm.sales = 0
  goodsForm.status = 1
  goodsForm.image = ''
  goodsForm.description = ''
  goodsDialogVisible.value = true
}

const handleEdit = (row) => {
  goodsForm.id = row.id
  goodsForm.name = row.name
  goodsForm.categoryId = row.categoryId
  goodsForm.price = row.price
  goodsForm.originalPrice = row.originalPrice
  goodsForm.stock = row.stock
  goodsForm.sales = row.sales
  goodsForm.status = row.status
  goodsForm.image = row.image
  goodsForm.description = row.description
  goodsDialogVisible.value = true
}

const handleSaveGoods = async () => {
  if (!goodsFormRef.value) return
  
  try {
    await goodsFormRef.value.validate()
  } catch (error) {
    return
  }
  
  try {
    const data = { ...goodsForm }
    
    if (goodsForm.id) {
      await updateGoods(data)
      ElMessage.success('更新成功')
    } else {
      await addGoods(data)
      ElMessage.success('新增成功')
    }
    
    goodsDialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('保存商品失败:', error)
    ElMessage.error('保存失败')
  }
}

const handleToggleStatus = async (row) => {
  try {
    await toggleGoods(row.id, row.status)
    ElMessage.success('状态已更新')
  } catch (error) {
    console.error('切换状态失败:', error)
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除商品"${row.name}"吗？`, '提示', {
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
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSpec = async (row) => {
  currentGoods.value = row
  specTab.value = 'spec'
  specDialogVisible.value = true
  
  try {
    const [specData, toppingData] = await Promise.all([
      getSpecList(row.id),
      getToppingList(row.id)
    ])
    
    if (specData && Array.isArray(specData)) {
      specList.value = specData
    } else {
      specList.value = []
    }
    
    if (toppingData && Array.isArray(toppingData)) {
      toppingList.value = toppingData
    } else {
      toppingList.value = []
    }
  } catch (error) {
    console.error('加载规格失败:', error)
    specList.value = []
    toppingList.value = []
  }
}

const addSpec = () => {
  specList.value.push({
    name: '',
    options: [{ name: '', price: 0 }]
  })
}

const removeSpec = (idx) => {
  specList.value.splice(idx, 1)
}

const addOption = (sIdx) => {
  specList.value[sIdx].options.push({ name: '', price: 0 })
}

const removeOption = (sIdx, oIdx) => {
  specList.value[sIdx].options.splice(oIdx, 1)
}

const addTopping = () => {
  toppingList.value.push({
    name: '',
    price: 0,
    status: 1
  })
}

const removeTopping = (idx) => {
  toppingList.value.splice(idx, 1)
}

const handleSaveSpec = async () => {
  if (!currentGoods.value) return
  
  try {
    await Promise.all([
      saveSpec(currentGoods.value.id, specList.value),
      saveTopping(currentGoods.value.id, toppingList.value)
    ])
    
    ElMessage.success('规格保存成功')
    specDialogVisible.value = false
  } catch (error) {
    console.error('保存规格失败:', error)
    ElMessage.error('保存失败')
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

.image-preview {
  margin-top: 10px;
}

.spec-container {
  h4 {
    margin: 0 0 15px 0;
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}

.spec-list, .topping-list {
  .spec-item, .topping-item {
    padding: 15px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 15px;
  }
  
  .spec-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
  }
  
  .spec-options {
    padding-left: 20px;
  }
  
  .option-item, .topping-item {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
    
    .price-label {
      color: #909399;
      font-size: 13px;
    }
  }
}
</style>
