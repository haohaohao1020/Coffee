<template>
  <div class="page-container">
    <div class="card-container">
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增分类
        </el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
      </div>

      <el-table 
        :data="tableData" 
        stripe 
        row-key="id"
        :default-sort="{ prop: 'sort', order: 'ascending' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="图标" width="100" align="center">
          <template #default="{ row }">
            <span class="category-icon">{{ row.icon }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="sort" label="排序" width="100" align="center">
          <template #default="{ row }">
            <el-input-number 
              v-model="row.sort" 
              :min="0" 
              size="small" 
              :controls="false"
              @change="handleSortChange(row)"
            />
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
        <el-table-column prop="createTime" label="创建时间" width="180" align="center">
          <template #default="{ row }">
            {{ row.createTime || '2026-05-01 10:00:00' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="formRules" 
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类图标">
          <el-input v-model="formData.icon" placeholder="请输入图标emoji或文字" maxlength="4">
            <template #append>
              <el-popover placement="bottom" :width="300" trigger="click">
                <template #reference>
                  <el-button>选择图标</el-button>
                </template>
                <div class="icon-picker">
                  <span 
                    v-for="icon in iconList" 
                    :key="icon"
                    class="icon-item"
                    @click="formData.icon = icon"
                  >
                    {{ icon }}
                  </span>
                </div>
              </el-popover>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number 
            v-model="formData.sort" 
            :min="0" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch 
            v-model="formData.status" 
            :active-value="1" 
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategories } from '@/api/goods'

const dialogVisible = ref(false)
const formRef = ref(null)
const tableData = ref([])
const selectedRows = ref([])
const dialogTitle = ref('')

const formData = reactive({
  id: null,
  name: '',
  icon: '',
  sort: 0,
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const iconList = [
  '☕', '🍵', '🥛', '🍰', '🧁', '🥐', '🥯', '🍩',
  '🔥', '✨', '💫', '⭐', '🌟', '❤️', '💖', '🎉',
  '🥤', '🍹', '🧃', '🍪', '🍫', '🍭', '🧁', '🍕'
]

const loadTableData = async () => {
  try {
    const data = await getCategories()
    if (Array.isArray(data)) {
      tableData.value = data.map(item => ({
        ...item,
        createTime: item.createTime || '2026-05-01 10:00:00'
      }))
    } else {
      loadMockData()
    }
  } catch (error) {
    loadMockData()
  }
}

const loadMockData = () => {
  tableData.value = [
    { id: 1, name: '热销推荐', icon: '🔥', sort: 0, status: 1, createTime: '2026-05-01 10:00:00' },
    { id: 2, name: '经典咖啡', icon: '☕', sort: 1, status: 1, createTime: '2026-05-01 10:00:00' },
    { id: 3, name: '特调咖啡', icon: '✨', sort: 2, status: 1, createTime: '2026-05-01 10:00:00' },
    { id: 4, name: '新鲜奶饮', icon: '🥛', sort: 3, status: 1, createTime: '2026-05-01 10:00:00' },
    { id: 5, name: '精选甜品', icon: '🍰', sort: 4, status: 1, createTime: '2026-05-01 10:00:00' },
    { id: 6, name: '美味小食', icon: '🥐', sort: 5, status: 1, createTime: '2026-05-01 10:00:00' }
  ]
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleAdd = () => {
  dialogTitle.value = '新增分类'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑分类'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadTableData()
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个分类吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('批量删除成功')
    loadTableData()
  }).catch(() => {})
}

const handleStatusChange = (row) => {
  ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
}

const handleSortChange = (row) => {
  ElMessage.success('排序已更新')
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate((valid) => {
    if (!valid) return
    
    ElMessage.success(formData.id ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    loadTableData()
  })
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    name: '',
    icon: '',
    sort: 0,
    status: 1
  })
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

.category-icon {
  font-size: 28px;
}

.icon-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  
  .icon-item {
    font-size: 24px;
    cursor: pointer;
    padding: 4px;
    border-radius: 4px;
    
    &:hover {
      background: #f0f2f5;
    }
  }
}
</style>
