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
                v-for="(item, idx) in (row.ingredientList || [])" 
                :key="idx" 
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
            <span class="cost">¥{{ (row.totalCost || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="售价" width="100" align="right">
          <template #default="{ row }">
            ¥{{ (row.goodsPrice || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="毛利率" width="100" align="right">
          <template #default="{ row }">
            <span :class="['margin-rate', (row.marginRate || 0) >= 0.6 ? 'high' : '']">
              {{ ((row.marginRate || 0) * 100).toFixed(1) }}%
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
            <el-option 
              v-for="item in goodsList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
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

    <el-dialog 
      v-model="detailDialogVisible" 
      title="配方详情" 
      width="600px"
    >
      <div v-if="currentFormula" class="formula-detail">
        <div class="detail-header">
          <el-avatar :size="64" :src="currentFormula.goodsImage" shape="square" />
          <div class="detail-info">
            <h3>{{ currentFormula.goodsName }}</h3>
            <div class="detail-meta">
              <span>售价：¥{{ (currentFormula.goodsPrice || 0).toFixed(2) }}</span>
              <span>原料成本：¥{{ (currentFormula.totalCost || 0).toFixed(2) }}</span>
              <span>毛利率：{{ ((currentFormula.marginRate || 0) * 100).toFixed(1) }}%</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>原料配比</h4>
          <el-table :data="(currentFormula.ingredientList || [])" border size="small">
            <el-table-column label="原料名称" prop="name" />
            <el-table-column label="用量" width="150" align="center">
              <template #default="{ row }">
                {{ row.amount }}{{ row.unit }}
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <div class="detail-section" v-if="currentFormula.remark">
          <h4>制作说明</h4>
          <p>{{ currentFormula.remark }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getFormulaList,
  getFormulaDetail,
  addFormula,
  updateFormula,
  deleteFormula
} from '@/api/formula'
import { getGoodsList } from '@/api/goods'

const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const dialogTitle = ref('')
const currentFormula = ref(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const goodsList = ref([])
const materialList = ref([])

const formData = reactive({
  id: null,
  goodsId: '',
  ingredients: [],
  remark: ''
})

const loadGoodsList = async () => {
  try {
    const data = await getGoodsList({ page: 1, size: 100 })
    if (data && data.records) {
      goodsList.value = data.records
    } else if (Array.isArray(data)) {
      goodsList.value = data
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
    goodsList.value = []
  }
}

const loadTableData = async () => {
  loading.value = true
  try {
    const data = await getFormulaList({})
    if (Array.isArray(data)) {
      tableData.value = data
      pagination.total = data.length
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载配方列表失败:', error)
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增配方'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑配方'
  formData.id = row.id
  formData.goodsId = row.goodsId
  formData.ingredients = JSON.parse(JSON.stringify(row.ingredientList || row.ingredients || []))
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

const handleDetail = async (row) => {
  try {
    const data = await getFormulaDetail(row.id)
    if (data) {
      currentFormula.value = data
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载配方详情失败:', error)
    ElMessage.error('加载详情失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该配方吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteFormula(row.id)
      ElMessage.success('删除成功')
      loadTableData()
    } catch (error) {
      console.error('删除配方失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleStatusChange = async (row) => {
  try {
    await updateFormula({ id: row.id, status: row.status })
    ElMessage.success(row.status === 1 ? '配方已启用' : '配方已禁用')
  } catch (error) {
    console.error('切换状态失败:', error)
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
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

const handleSubmit = async () => {
  if (!formData.goodsId) {
    ElMessage.warning('请选择商品')
    return
  }
  if (formData.ingredients.length === 0) {
    ElMessage.warning('请添加至少一种原料')
    return
  }
  
  try {
    const ingredientsStr = JSON.stringify(formData.ingredients)
    const data = {
      id: formData.id,
      goodsId: formData.goodsId,
      ingredients: ingredientsStr,
      remark: formData.remark,
      totalCost: 0
    }
    
    if (formData.id) {
      await updateFormula(data)
      ElMessage.success('编辑成功')
    } else {
      await addFormula(data)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('保存配方失败:', error)
    ElMessage.error('保存失败')
  }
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
  loadGoodsList()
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

.formula-detail {
  .detail-header {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .detail-info {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      h3 {
        margin: 0;
        font-size: 18px;
        font-weight: 600;
      }
      
      .detail-meta {
        display: flex;
        gap: 20px;
        color: #606266;
        font-size: 14px;
      }
    }
  }
  
  .detail-section {
    margin-bottom: 20px;
    
    h4 {
      margin: 0 0 12px 0;
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      padding-bottom: 8px;
      border-bottom: 1px solid #ebeef5;
    }
    
    p {
      margin: 0;
      color: #606266;
      line-height: 1.6;
    }
  }
}
</style>
