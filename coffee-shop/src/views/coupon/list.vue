<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>类型：</span>
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 120px">
            <el-option label="满减券" value="discount" />
            <el-option label="折扣券" value="percent" />
          </el-select>
        </div>
        <div class="search-item">
          <span>状态：</span>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </div>
        <div class="search-item">
          <span>关键词：</span>
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索优惠券名称" 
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
          新增优惠券
        </el-button>
      </div>

      <el-table 
        :data="tableData" 
        stripe 
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="优惠券名称" min-width="150" />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getCouponTypeType(row.type)" size="small">
              {{ getCouponTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠内容" min-width="180">
          <template #default="{ row }">
            <span v-if="row.type === 'discount'">满{{ row.minAmount }}减{{ row.value }}</span>
            <span v-else-if="row.type === 'percent'">{{ (row.value * 100).toFixed(0) }}折优惠券</span>
            <span v-else>{{ row.description }}</span>
          </template>
        </el-table-column>
        <el-table-column label="有效期" min-width="280">
          <template #default="{ row }">
            <span class="date-range">{{ row.startTime }}</span>
            <span class="date-divider">至</span>
            <span class="date-range">{{ row.endTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch 
              v-model="row.status" 
              :active-value="1" 
              :inactive-value="0"
              @change="handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="usedCount" label="已发放" width="80" align="center">
          <template #default="{ row }">
            {{ row.issuedCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="success" link size="small" @click="handleIssue(row)">
              <el-icon><Promotion /></el-icon>
              发放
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
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="formRules" 
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="优惠券名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入优惠券名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优惠券类型" prop="type">
              <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%">
                <el-option label="满减券" value="discount" />
                <el-option label="折扣券" value="percent" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优惠值" prop="value">
              <el-input-number 
                v-model="formData.value" 
                :min="0" 
                :precision="formData.type === 'percent' ? 2 : 0" 
                style="width: 100%" 
              />
              <span class="form-hint">
                {{ formData.type === 'percent' ? '0.8表示8折' : '减多少元' }}
              </span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最低消费" prop="minAmount">
              <el-input-number 
                v-model="formData.minAmount" 
                :min="0" 
                :precision="2" 
                style="width: 100%" 
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="有效期" prop="dateRange">
              <el-date-picker
                v-model="formData.dateRange"
                type="datetimerange"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="使用说明">
              <el-input 
                v-model="formData.description" 
                type="textarea" 
                :rows="3" 
                placeholder="请输入使用说明"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="issueDialogVisible" 
      title="发放优惠券" 
      width="550px"
    >
      <el-form ref="issueFormRef" :model="issueForm" :rules="issueRules" label-width="100px">
        <el-form-item label="优惠券">
          <span>{{ currentCoupon?.name }}</span>
        </el-form-item>
        <el-form-item label="发放对象" prop="userIds">
          <el-select 
            v-model="issueForm.userIds" 
            multiple 
            filterable
            placeholder="请选择会员" 
            style="width: 100%"
          >
            <el-option 
              v-for="user in userList" 
              :key="user.id" 
              :label="`${user.nickname || user.phone} (${user.phone})`" 
              :value="user.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="issueForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="issueDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitIssue">确认发放</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getCouponList,
  getCouponDetail,
  addCoupon,
  updateCoupon,
  deleteCoupon,
  toggleCoupon,
  issueCoupon
} from '@/api/coupon'
import { getMemberList } from '@/api/member'

const loading = ref(false)
const dialogVisible = ref(false)
const issueDialogVisible = ref(false)
const formRef = ref(null)
const issueFormRef = ref(null)
const dialogTitle = ref('')
const currentCoupon = ref(null)
const userList = ref([])

const searchForm = reactive({
  type: '',
  status: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const formData = reactive({
  id: null,
  name: '',
  type: 'discount',
  value: 0,
  minAmount: 0,
  description: '',
  dateRange: [],
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择优惠券类型', trigger: 'change' }],
  value: [{ required: true, message: '请输入优惠值', trigger: 'blur' }],
  dateRange: [{ required: true, message: '请选择有效期', trigger: 'change' }]
}

const issueForm = reactive({
  userIds: [],
  remark: ''
})

const issueRules = {
  userIds: [{ required: true, message: '请选择要发放的会员', trigger: 'change' }]
}

const couponTypeMap = {
  discount: { name: '满减券', type: 'danger' },
  percent: { name: '折扣券', type: 'success' },
  gift: { name: '买赠券', type: 'warning' }
}

const getCouponTypeName = (type) => couponTypeMap[type]?.name || type
const getCouponTypeType = (type) => couponTypeMap[type]?.type || 'info'

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize
    }
    
    if (searchForm.type) {
      params.type = searchForm.type
    }
    if (searchForm.status !== null && searchForm.status !== '') {
      params.status = searchForm.status
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const pageData = await getCouponList(params)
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
    console.error('加载优惠券列表失败:', error)
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

const loadUserList = async () => {
  try {
    const data = await getMemberList({ page: 1, size: 100 })
    if (data && data.records) {
      userList.value = data.records
    } else if (Array.isArray(data)) {
      userList.value = data
    }
  } catch (error) {
    console.error('加载会员列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadTableData()
}

const handleReset = () => {
  searchForm.type = ''
  searchForm.status = ''
  searchForm.keyword = ''
  handleSearch()
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    name: '',
    type: 'discount',
    value: 0,
    minAmount: 0,
    description: '',
    dateRange: [],
    status: 1
  })
}

const handleAdd = () => {
  dialogTitle.value = '新增优惠券'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑优惠券'
  Object.assign(formData, {
    ...row,
    dateRange: [row.startTime, row.endTime]
  })
  dialogVisible.value = true
}

const handleToggleStatus = async (row) => {
  try {
    await toggleCoupon(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch (error) {
    console.error('切换状态失败:', error)
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该优惠券吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCoupon(row.id)
      ElMessage.success('删除成功')
      loadTableData()
    } catch (error) {
      console.error('删除优惠券失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleIssue = (row) => {
  currentCoupon.value = row
  issueForm.userIds = []
  issueForm.remark = ''
  loadUserList()
  issueDialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }
  
  try {
    const data = {
      id: formData.id,
      name: formData.name,
      type: formData.type,
      value: formData.value,
      minAmount: formData.minAmount,
      description: formData.description,
      status: formData.status
    }
    
    if (formData.dateRange && formData.dateRange.length === 2) {
      data.startTime = formData.dateRange[0]
      data.endTime = formData.dateRange[1]
    }
    
    if (formData.id) {
      await updateCoupon(data)
      ElMessage.success('编辑成功')
    } else {
      await addCoupon(data)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('保存优惠券失败:', error)
    ElMessage.error('保存失败')
  }
}

const submitIssue = async () => {
  if (!issueFormRef.value) return
  
  try {
    await issueFormRef.value.validate()
  } catch (error) {
    return
  }
  
  try {
    let successCount = 0
    let failCount = 0
    
    for (const userId of issueForm.userIds) {
      try {
        await issueCoupon(currentCoupon.value.id, userId, issueForm.remark)
        successCount++
      } catch (e) {
        failCount++
      }
    }
    
    if (failCount === 0) {
      ElMessage.success(`发放成功，共发放 ${successCount} 张`)
    } else {
      ElMessage.warning(`发放完成，成功 ${successCount} 张，失败 ${failCount} 张`)
    }
    
    issueDialogVisible.value = false
  } catch (error) {
    console.error('发放优惠券失败:', error)
    ElMessage.error('发放失败')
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

.date-range {
  color: #303133;
}

.date-divider {
  color: #909399;
  margin: 0 8px;
}

.form-hint {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
