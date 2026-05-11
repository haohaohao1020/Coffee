<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>关键词：</span>
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索角色名称" 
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
          新增角色
        </el-button>
      </div>

      <el-table 
        :data="tableData" 
        stripe 
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="description" label="角色描述" />
        <el-table-column label="权限数量" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="primary" effect="light" size="small">{{ row.permissions?.length || 0 }} 个</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handlePermission(row)">
              <el-icon><Key /></el-icon>
              权限
            </el-button>
            <el-button type="success" link size="small" @click="handleEdit(row)">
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
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef"
        label-width="80px"
      >
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="permissionVisible" 
      title="权限配置" 
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="permission-tree">
        <el-tree
          ref="treeRef"
          :data="permissionTree"
          show-checkbox
          node-key="id"
          :props="{ label: 'name', children: 'children' }"
          default-expand-all
          :default-checked-keys="checkedKeys"
        />
      </div>
      <template #footer>
        <el-button @click="permissionVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermission">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const permissionVisible = ref(false)
const formRef = ref(null)
const treeRef = ref(null)
const isEdit = ref(false)

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])
const checkedKeys = ref([])
const currentRole = ref(null)

const dialogTitle = computed(() => isEdit.value ? '编辑角色' : '新增角色')

const form = reactive({
  id: '',
  name: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const permissionTree = ref([
  {
    id: 1,
    name: '数据控制台',
    children: [
      { id: 11, name: '查看数据' },
      { id: 12, name: '导出报表' }
    ]
  },
  {
    id: 2,
    name: '商品管理',
    children: [
      { id: 21, name: '商品列表查看' },
      { id: 22, name: '商品新增/编辑' },
      { id: 23, name: '商品删除' },
      { id: 24, name: '分类管理' }
    ]
  },
  {
    id: 3,
    name: '订单管理',
    children: [
      { id: 31, name: '订单查看' },
      { id: 32, name: '订单处理' },
      { id: 33, name: '订单退款' },
      { id: 34, name: '小票打印' }
    ]
  },
  {
    id: 4,
    name: '会员管理',
    children: [
      { id: 41, name: '会员查看' },
      { id: 42, name: '会员编辑' },
      { id: 43, name: '会员充值' },
      { id: 44, name: '积分管理' }
    ]
  },
  {
    id: 5,
    name: '优惠券管理',
    children: [
      { id: 51, name: '优惠券查看' },
      { id: 52, name: '优惠券创建' },
      { id: 53, name: '优惠券发放' }
    ]
  },
  {
    id: 6,
    name: '库存管理',
    children: [
      { id: 61, name: '库存查看' },
      { id: 62, name: '入库/出库' },
      { id: 63, name: '库存盘点' }
    ]
  },
  {
    id: 7,
    name: '配方管理',
    children: [
      { id: 71, name: '配方查看' },
      { id: 72, name: '配方编辑' }
    ]
  },
  {
    id: 8,
    name: '员工管理',
    children: [
      { id: 81, name: '员工查看' },
      { id: 82, name: '员工新增/编辑' },
      { id: 83, name: '角色管理' },
      { id: 84, name: '权限配置' }
    ]
  },
  {
    id: 9,
    name: '数据统计',
    children: [
      { id: 91, name: '销售统计' },
      { id: 92, name: '商品统计' },
      { id: 93, name: '数据导出' }
    ]
  },
  {
    id: 10,
    name: '门店设置',
    children: [
      { id: 101, name: '基础设置' }
    ]
  }
])

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { 
      id: 1, 
      name: '店长', 
      description: '拥有所有权限', 
      permissions: [1, 11, 12, 2, 21, 22, 23, 24, 3, 31, 32, 33, 34, 4, 41, 42, 43, 44, 5, 51, 52, 53, 6, 61, 62, 63, 7, 71, 72, 8, 81, 82, 83, 84, 9, 91, 92, 93, 10, 101],
      createTime: '2025-01-01 10:00:00' 
    },
    { 
      id: 2, 
      name: '店员', 
      description: '商品、订单、库存管理', 
      permissions: [1, 11, 2, 21, 22, 3, 31, 32, 6, 61, 62],
      createTime: '2025-02-15 10:00:00' 
    },
    { 
      id: 3, 
      name: '收银员', 
      description: '订单、会员管理', 
      permissions: [1, 11, 3, 31, 32, 34, 4, 41, 43],
      createTime: '2025-03-01 10:00:00' 
    }
  ]
  pagination.total = tableData.value.length
  loading.value = false
}

const handleSearch = () => {
  pagination.page = 1
  loadTableData()
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  form.id = ''
  form.name = ''
  form.description = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.description = row.description
  dialogVisible.value = true
}

const handlePermission = (row) => {
  currentRole.value = row
  checkedKeys.value = row.permissions || []
  permissionVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除角色【${row.name}】吗？`,
    '删除提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    tableData.value = tableData.value.filter(item => item.id !== row.id)
    pagination.total--
    ElMessage.success('删除成功')
  })
}

const submitForm = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        ElMessage.success('编辑成功')
      } else {
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadTableData()
    }
  })
}

const submitPermission = () => {
  const checked = treeRef.value.getCheckedKeys(false)
  const halfChecked = treeRef.value.getHalfCheckedKeys()
  const allKeys = [...checked, ...halfChecked]
  
  const index = tableData.value.findIndex(item => item.id === currentRole.value.id)
  if (index > -1) {
    tableData.value[index].permissions = allKeys
  }
  
  ElMessage.success('权限配置保存成功')
  permissionVisible.value = false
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
.permission-tree {
  max-height: 500px;
  overflow-y: auto;
}
</style>
