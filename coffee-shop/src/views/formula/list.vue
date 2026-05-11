<template>
  <div class="page-container">
    <div class="card-container">
      <div class="toolbar">
        <el-button type="success" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增配方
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
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="商品图片" width="100" align="center">
          <template #default="{ row }">
            <el-avatar :size="48" :src="row.goodsImage" shape="square" />
          </template>
        </el-table-column>
        <el-table-column prop="goodsName" label="商品名称" min-width="150" />
        <el-table-column label="原料配比" min-width="400">
          <template #default="{ row }">
            <div class="ingredients-list">
              <el-tag 
                v-for="item in row.ingredients" 
                :key="item.id" 
                type="info" 
                size="small"
                style="margin-right: 8px; margin-bottom: 4px;"
              >
                {{ item.name }}: {{ item.amount }}{{ item.unit }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="原料成本" width="120" align="right">
          <template #default="{ row }">
            <span class="cost">¥{{ row.totalCost.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="售价" width="100" align="right">
          <template #default="{ row }">
            ¥{{ row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="毛利率" width="100" align="right">
          <template #default="{ row }">
            <span :class="['margin-rate', row.marginRate >= 0.6 ? 'high' : '']">
              {{ (row.marginRate * 100).toFixed(1) }}%
            </span>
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
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="success" link size="small" @click="handleDetail(row)">
              <el-icon><View /></el-icon>
              详情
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
          :page-sizes="[10, 20, 50]"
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
    >
      <el-form label-width="100px">
        <el-form-item label="选择商品">
          <el-select v-model="formData.goodsId" placeholder="请选择商品" style="width: 100%">
            <el-option label="拿铁咖啡" :value="1" />
            <el-option label="美式咖啡" :value="2" />
            <el-option label="焦糖玛奇朵" :value="3" />
            <el-option label="抹茶拿铁" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="原料配比">
          <div class="ingredients-editor">
            <el-table :data="formData.ingredients" border size="small">
              <el-table-column label="原料" width="180">
                <template #default="{ row }">
                  <el-select v-model="row.id" placeholder="选择原料" size="small" style="width: 100%">
                    <el-option label="浓缩咖啡豆" :value="1" />
                    <el-option label="全脂牛奶" :value="2" />
                    <el-option label="焦糖糖浆" :value="3" />
                    <el-option label="奶盖粉" :value="4" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="用量" width="150">
                <template #default="{ row }">
                  <el-input-number v-model="row.amount" :min="0" :precision="2" size="small" controls-position="right" />
                </template>
              </el-table-column>
              <el-table-column label="单位" width="100">
                <template #default="{ row }">
                  <el-select v-model="row.unit" size="small" style="width: 100%">
                    <el-option label="g" value="g" />
                    <el-option label="kg" value="kg" />
                    <el-option label="ml" value="ml" />
                    <el-option label="L" value="L" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="{ $index }">
                  <el-button type="danger" link size="small" @click="removeIngredient($index)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" link style="margin-top: 12px;" @click="addIngredient">
              <el-icon><Plus /></el-icon>
              添加原料
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入制作说明或备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const formData = reactive({
  id: null,
  goodsId: '',
  ingredients: [],
  remark: ''
})

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { 
      id: 1, 
      goodsName: '拿铁咖啡', 
      goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square',
      price: 25,
      status: 1,
      ingredients: [
        { id: 1, name: '浓缩咖啡豆', amount: 18, unit: 'g' },
        { id: 2, name: '全脂牛奶', amount: 200, unit: 'ml' }
      ],
      totalCost: 3.93,
      marginRate: 0.84
    },
    { 
      id: 2, 
      goodsName: '美式咖啡', 
      goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee&image_size=square',
      price: 18,
      status: 1,
      ingredients: [
        { id: 1, name: '浓缩咖啡豆', amount: 18, unit: 'g' }
      ],
      totalCost: 1.53,
      marginRate: 0.915
    },
    { 
      id: 3, 
      goodsName: '焦糖玛奇朵', 
      goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square',
      price: 32,
      status: 1,
      ingredients: [
        { id: 1, name: '浓缩咖啡豆', amount: 18, unit: 'g' },
        { id: 2, name: '全脂牛奶', amount: 200, unit: 'ml' },
        { id: 3, name: '焦糖糖浆', amount: 20, unit: 'ml' }
      ],
      totalCost: 5.73,
      marginRate: 0.821
    },
    { 
      id: 4, 
      goodsName: '抹茶拿铁', 
      goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20latte&image_size=square',
      price: 26,
      status: 1,
      ingredients: [
        { id: 5, name: '抹茶粉', amount: 15, unit: 'g' },
        { id: 2, name: '全脂牛奶', amount: 250, unit: 'ml' }
      ],
      totalCost: 4.8,
      marginRate: 0.815
    },
    { 
      id: 5, 
      goodsName: '冰美式', 
      goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano&image_size=square',
      price: 20,
      status: 1,
      ingredients: [
        { id: 1, name: '浓缩咖啡豆', amount: 18, unit: 'g' }
      ],
      totalCost: 1.53,
      marginRate: 0.924
    },
    { 
      id: 6, 
      goodsName: '燕麦拿铁', 
      goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte&image_size=square',
      price: 28,
      status: 0,
      ingredients: [
        { id: 1, name: '浓缩咖啡豆', amount: 18, unit: 'g' },
        { id: 6, name: '燕麦奶', amount: 200, unit: 'ml' }
      ],
      totalCost: 4.53,
      marginRate: 0.838
    }
  ]
  pagination.total = tableData.value.length
  loading.value = false
}

const handleAdd = () => {
  dialogTitle.value = '新增配方'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑配方'
  formData.id = row.id
  formData.goodsId = row.id
  formData.ingredients = JSON.parse(JSON.stringify(row.ingredients))
  formData.remark = ''
  dialogVisible.value = true
}

const handleDetail = (row) => {
  ElMessage.info('配方详情功能开发中')
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该配方吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadTableData()
  }).catch(() => {})
}

const handleStatusChange = (row) => {
  ElMessage.success(row.status === 1 ? '配方已启用' : '配方已禁用')
}

const addIngredient = () => {
  formData.ingredients.push({
    id: '',
    name: '',
    amount: 0,
    unit: 'g'
  })
}

const removeIngredient = (index) => {
  formData.ingredients.splice(index, 1)
}

const handleSubmit = () => {
  if (!formData.goodsId) {
    ElMessage.warning('请选择商品')
    return
  }
  if (formData.ingredients.length === 0) {
    ElMessage.warning('请添加至少一种原料')
    return
  }
  ElMessage.success(formData.id ? '编辑成功' : '新增成功')
  dialogVisible.value = false
  loadTableData()
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    goodsId: '',
    ingredients: [],
    remark: ''
  })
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
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.ingredients-list {
  display: flex;
  flex-wrap: wrap;
}

.cost {
  color: #f56c6c;
  font-weight: 600;
}

.margin-rate {
  color: #67c23a;
  font-weight: 600;
  
  &.high {
    color: #409eff;
  }
}

.ingredients-editor {
  width: 100%;
}
</style>
