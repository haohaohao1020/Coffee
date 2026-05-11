<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>类型：</span>
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 120px">
            <el-option label="满减券" value="discount" />
            <el-option label="折扣券" value="percent" />
            <el-option label="买赠券" value="gift" />
          </el-select>
        </div>
        <div class="search-item">
          <span>状态：</span>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="进行中" :value="1" />
            <el-option label="未开始" :value="0" />
            <el-option label="已结束" :value="-1" />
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
            <span v-else-if="row.type === 'percent'">{{ (row.value * 10).toFixed(0) }}折优惠券</span>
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
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="usedCount" label="已发放" width="80" align="center" />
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
            <el-button 
              type="warning" 
              link 
              size="small" 
              v-if="row.status === 1"
              @click="handleDisable(row)"
            >
              <el-icon><SwitchButton /></el-icon>
              禁用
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
                <el-option label="买赠券" value="gift" />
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
      width="500px"
    >
      <el-form label-width="100px">
        <el-form-item label="发放对象">
          <el-radio-group v-model="issueForm.type">
            <el-radio value="all">全部会员</el-radio>
            <el-radio value="select">指定会员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="选择会员" v-if="issueForm.type === 'select'">
          <el-select v-model="issueForm.memberIds" multiple placeholder="请选择会员" style="width: 100%">
            <el-option 
              v-for="member in memberList" 
              :key="member.id" 
              :label="`${member.nickname} (${member.phone})`" 
              :value="member.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="发放数量">
          <el-input-number v-model="issueForm.count" :min="1" :max="999" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const issueDialogVisible = ref(false)
const formRef = ref(null)
const dialogTitle = ref('')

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
  dateRange: []
})

const formRules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择优惠券类型', trigger: 'change' }],
  value: [{ required: true, message: '请输入优惠值', trigger: 'blur' }],
  dateRange: [{ required: true, message: '请选择有效期', trigger: 'change' }]
}

const issueForm = reactive({
  type: 'all',
  memberIds: [],
  count: 1
})

const memberList = ref([
  { id: 1, nickname: '咖啡爱好者', phone: '138****8888' },
  { id: 2, nickname: '拿铁控', phone: '139****1234' },
  { id: 3, nickname: '冰美式', phone: '150****5678' }
])

const couponTypeMap = {
  discount: { name: '满减券', type: 'danger' },
  percent: { name: '折扣券', type: 'success' },
  gift: { name: '买赠券', type: 'warning' }
}

const statusMap = {
  1: { text: '进行中', type: 'success' },
  0: { text: '未开始', type: 'warning' },
  '-1': { text: '已结束', type: 'info' }
}

const getCouponTypeName = (type) => couponTypeMap[type]?.name || type
const getCouponTypeType = (type) => couponTypeMap[type]?.type || 'info'
const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { id: 1, name: '新人专享券', type: 'discount', value: 10, minAmount: 30, description: '满30减10', startTime: '2026-05-01 00:00:00', endTime: '2026-12-31 23:59:59', status: 1, usedCount: 156 },
    { id: 2, name: '满50减15', type: 'discount', value: 15, minAmount: 50, description: '满50减15', startTime: '2026-05-01 00:00:00', endTime: '2026-06-30 23:59:59', status: 1, usedCount: 89 },
    { id: 3, name: '8折优惠券', type: 'percent', value: 0.8, minAmount: 20, description: '全场8折', startTime: '2026-05-01 00:00:00', endTime: '2026-05-31 23:59:59', status: 0, usedCount: 0 },
    { id: 4, name: '买一送一券', type: 'gift', value: 0, minAmount: 0, description: '指定商品买一送一', startTime: '2026-04-01 00:00:00', endTime: '2026-04-30 23:59:59', status: -1, usedCount: 234 }
  ]
  pagination.total = tableData.value.length
  loading.value = false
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

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该优惠券吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadTableData()
  }).catch(() => {})
}

const handleDisable = (row) => {
  ElMessageBox.confirm('确定要禁用该优惠券吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = -1
    ElMessage.success('已禁用')
  }).catch(() => {})
}

const handleIssue = (row) => {
  issueForm.type = 'all'
  issueForm.memberIds = []
  issueForm.count = 1
  issueDialogVisible.value = true
}

const submitIssue = () => {
  ElMessage.success('发放成功')
  issueDialogVisible.value = false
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

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    name: '',
    type: 'discount',
    value: 0,
    minAmount: 0,
    description: '',
    dateRange: []
  })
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
.date-range {
  color: #303133;
}

.date-divider {
  color: #909399;
  margin: 0 8px;
}
</style>
