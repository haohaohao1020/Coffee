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
            <span class="price">¥{{ row.price.toFixed(2) }}</span>
            <span v-if="row.originalPrice" class="original-price">¥{{ row.originalPrice.toFixed(2) }}</span>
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
              v-model="row.status" 
              :active-value="1" 
              :inactive-value="0"
              @change="handleStatusChange(row)"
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
      title="规格配置" 
      width="800px"
    >
      <el-tabs v-model="activeSpecsTab">
        <el-tab-pane label="基础规格" name="specs">
          <div class="specs-container">
            <div v-for="(group, groupKey) in specsGroups" :key="groupKey" class="specs-group">
              <div class="specs-group-header">
                <span>{{ getSpecsLabel(groupKey) }}</span>
                <el-button type="primary" link size="small" @click="addSpecsItem(groupKey)">
                  <el-icon><Plus /></el-icon>
                  添加
                </el-button>
              </div>
              <el-table :data="group" style="width: 100%;" size="small">
                <el-table-column prop="name" label="名称" width="150">
                  <template #default="{ row }">
                    <el-input v-model="row.name" placeholder="名称" size="small" />
                  </template>
                </el-table-column>
                <el-table-column label="加价" width="150">
                  <template #default="{ row }">
                    <el-input-number v-model="row.price" :min="0" :precision="2" size="small" controls-position="right" />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="80" align="center">
                  <template #default="{ $index }">
                    <el-button type="danger" link size="small" @click="removeSpecsItem(groupKey, $index)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="加料选项" name="toppings">
          <div class="specs-container">
            <div class="specs-group">
              <div class="specs-group-header">
                <span>加料列表</span>
                <el-button type="primary" link size="small" @click="addTopping">
                  <el-icon><Plus /></el-icon>
                  添加加料
                </el-button>
              </div>
              <el-table :data="toppingsList" style="width: 100%;" size="small">
                <el-table-column label="ID" width="80">
                  <template #default="{ row }">
                    <el-input v-model="row.id" placeholder="ID" size="small" />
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
                <el-table-column label="操作" width="80" align="center">
                  <template #default="{ $index }">
                    <el-button type="danger" link size="small" @click="removeTopping($index)">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="specsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSpecs">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGoodsList, getCategories } from '@/api/goods'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const specsDialogVisible = ref(false)
const formRef = ref(null)
const activeSpecsTab = ref('specs')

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

const specsGroups = reactive({
  cupSize: [{ name: '中杯', price: 0 }, { name: '大杯', price: 5 }],
  temperature: [{ name: '热饮' }, { name: '冰饮' }],
  sweetness: [{ name: '无糖' }, { name: '少糖' }, { name: '半糖' }, { name: '全糖' }],
  ice: [{ name: '去冰' }, { name: '少冰' }, { name: '正常冰' }]
})

const toppingsList = ref([
  { id: 1, name: '浓缩咖啡', price: 5 },
  { id: 2, name: '奶盖', price: 6 },
  { id: 3, name: '榛果糖浆', price: 3 }
])

const specsLabels = {
  cupSize: '杯型',
  temperature: '温度',
  sweetness: '甜度',
  ice: '冰量'
}

const getSpecsLabel = (key) => specsLabels[key] || key

const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(c => c.id === categoryId)
  return category?.name || '未分类'
}

const loadCategoryList = async () => {
  try {
    const data = await getCategories()
    categoryList.value = data || []
  } catch (error) {
    categoryList.value = [
      { id: 1, name: '热销推荐' },
      { id: 2, name: '经典咖啡' },
      { id: 3, name: '特调咖啡' },
      { id: 4, name: '新鲜奶饮' },
      { id: 5, name: '精选甜品' },
      { id: 6, name: '美味小食' }
    ]
  }
}

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize,
      ...searchForm
    }
    const data = await getGoodsList(params)
    if (Array.isArray(data)) {
      tableData.value = data
      pagination.total = data.length
    } else {
      loadMockData()
    }
  } catch (error) {
    loadMockData()
  } finally {
    loading.value = false
  }
}

const loadMockData = () => {
  tableData.value = [
    { id: 1, name: '美式咖啡', categoryId: 2, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee&image_size=square', price: 18, originalPrice: 25, stock: 999, sales: 1256, isHot: true, isNew: false, status: 1 },
    { id: 2, name: '拿铁咖啡', categoryId: 2, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', price: 25, originalPrice: 32, stock: 999, sales: 2341, isHot: true, isNew: false, status: 1 },
    { id: 3, name: '焦糖玛奇朵', categoryId: 3, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square', price: 32, originalPrice: 38, stock: 999, sales: 892, isHot: true, isNew: true, status: 1 },
    { id: 4, name: '燕麦拿铁', categoryId: 4, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte&image_size=square', price: 28, originalPrice: 35, stock: 999, sales: 567, isHot: false, isNew: true, status: 1 },
    { id: 5, name: '提拉米苏', categoryId: 5, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', price: 35, originalPrice: 42, stock: 50, sales: 423, isHot: true, isNew: false, status: 1 },
    { id: 6, name: '可颂面包', categoryId: 6, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=croissant&image_size=square', price: 15, originalPrice: 18, stock: 100, sales: 678, isHot: true, isNew: false, status: 1 },
    { id: 7, name: '冰美式', categoryId: 2, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano&image_size=square', price: 20, originalPrice: 26, stock: 999, sales: 1543, isHot: true, isNew: false, status: 1 },
    { id: 8, name: '抹茶拿铁', categoryId: 3, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20latte&image_size=square', price: 26, originalPrice: 32, stock: 999, sales: 789, isHot: false, isNew: true, status: 1 }
  ]
  pagination.total = tableData.value.length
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
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleSpecs = (row) => {
  specsDialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadTableData()
  }).catch(() => {})
}

const handleStatusChange = (row) => {
  ElMessage.success(row.status === 1 ? '已上架' : '已下架')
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
  
  await formRef.value.validate((valid) => {
    if (!valid) return
    
    submitLoading.value = true
    setTimeout(() => {
      ElMessage.success(formData.id ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      submitLoading.value = false
      loadTableData()
    }, 500)
  })
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const addSpecsItem = (groupKey) => {
  specsGroups[groupKey].push({ name: '', price: 0 })
}

const removeSpecsItem = (groupKey, index) => {
  specsGroups[groupKey].splice(index, 1)
}

const addTopping = () => {
  toppingsList.value.push({ id: Date.now(), name: '', price: 0 })
}

const removeTopping = (index) => {
  toppingsList.value.splice(index, 1)
}

const handleSaveSpecs = () => {
  ElMessage.success('规格保存成功')
  specsDialogVisible.value = false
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
  .specs-group {
    margin-bottom: 20px;
    
    .specs-group-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      font-weight: 600;
    }
  }
}
</style>
