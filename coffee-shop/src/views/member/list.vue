<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>会员等级：</span>
          <el-select v-model="searchForm.level" placeholder="全部等级" clearable style="width: 140px">
            <el-option label="普通会员" :value="1" />
            <el-option label="银卡会员" :value="2" />
            <el-option label="金卡会员" :value="3" />
          </el-select>
        </div>
        <div class="search-item">
          <span>关键词：</span>
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="搜索手机号/昵称" 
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
          新增会员
        </el-button>
      </div>

      <el-table 
        :data="tableData" 
        stripe 
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column label="头像" width="80" align="center">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="会员等级" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.memberLevel)" effect="dark" size="small">
              {{ getLevelIcon(row.memberLevel) }} {{ row.memberLevelName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" align="right">
          <template #default="{ row }">
            <span class="points">{{ row.points || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="100" align="right">
          <template #default="{ row }">
            <span class="balance">¥{{ formatPrice(row.balance) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="累计消费" width="120" align="right">
          <template #default="{ row }">
            <span class="total-spent">¥{{ formatPrice(row.totalSpent) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="joinDate" label="注册时间" width="180" />
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button type="success" link size="small" @click="handleRecharge(row)">
              <el-icon><Wallet /></el-icon>
              充值
            </el-button>
            <el-button type="warning" link size="small" @click="handlePoints(row)">
              <el-icon><Promotion /></el-icon>
              积分
            </el-button>
            <el-button type="info" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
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
      v-model="detailDialogVisible" 
      title="会员详情" 
      width="700px"
    >
      <div v-if="currentMember" class="member-detail">
        <div class="member-header">
          <el-avatar :size="80" :src="currentMember.avatar">
            <el-icon :size="40"><UserFilled /></el-icon>
          </el-avatar>
          <div class="member-info">
            <h3>{{ currentMember.nickname || '未设置昵称' }}</h3>
            <p>{{ currentMember.phone }}</p>
            <el-tag :type="getLevelType(currentMember.memberLevel)" effect="dark">
              {{ getLevelIcon(currentMember.memberLevel) }} {{ currentMember.memberLevelName }}
            </el-tag>
          </div>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="注册时间">{{ currentMember.joinDate }}</el-descriptions-item>
          <el-descriptions-item label="当前余额">¥{{ formatPrice(currentMember.balance) }}</el-descriptions-item>
          <el-descriptions-item label="当前积分">{{ currentMember.points || 0 }}</el-descriptions-item>
          <el-descriptions-item label="累计消费">¥{{ formatPrice(currentMember.totalSpent) }}</el-descriptions-item>
          <el-descriptions-item label="会员等级">{{ currentMember.memberLevelName }}</el-descriptions-item>
        </el-descriptions>

        <div class="section-title">消费记录</div>
        <el-table :data="memberOrders" size="small" border v-loading="loadingOrders">
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column label="金额" width="100" align="right">
            <template #default="{ row }">¥{{ formatPrice(row.totalAmount) }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="消费时间" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="getOrderStatusType(row.status)" size="small">
                {{ getOrderStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog 
      v-model="rechargeDialogVisible" 
      title="会员充值" 
      width="450px"
    >
      <el-form ref="rechargeFormRef" :model="rechargeForm" :rules="rechargeRules" label-width="80px">
        <el-form-item label="会员">
          <span>{{ currentMember?.nickname || currentMember?.phone }}</span>
        </el-form-item>
        <el-form-item label="当前余额">
          <span class="current-balance">¥{{ formatPrice(currentMember?.balance) }}</span>
        </el-form-item>
        <el-form-item label="充值金额" prop="amount">
          <el-input-number v-model="rechargeForm.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="赠送金额">
          <el-input-number v-model="rechargeForm.bonusAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="赠送积分">
          <el-input-number v-model="rechargeForm.points" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="rechargeForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="pointsDialogVisible" 
      title="积分调整" 
      width="400px"
    >
      <el-form ref="pointsFormRef" :model="pointsForm" :rules="pointsRules" label-width="80px">
        <el-form-item label="会员">
          <span>{{ currentMember?.nickname || currentMember?.phone }}</span>
        </el-form-item>
        <el-form-item label="调整方式">
          <el-radio-group v-model="pointsForm.type">
            <el-radio value="add">增加积分</el-radio>
            <el-radio value="subtract">扣减积分</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="积分数值" prop="points">
          <el-input-number v-model="pointsForm.points" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="pointsForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPoints">确认调整</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="editDialogVisible" 
      :title="editDialogTitle" 
      width="500px"
    >
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="会员等级" prop="memberLevel">
          <el-select v-model="editForm.memberLevel" placeholder="请选择等级" style="width: 100%">
            <el-option label="普通会员" :value="1" />
            <el-option label="银卡会员" :value="2" />
            <el-option label="金卡会员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="头像">
          <el-input v-model="editForm.avatar" placeholder="请输入头像URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getMemberList, 
  getMemberDetail, 
  addMember,
  updateMember,
  rechargeMember,
  adjustPoints,
  getMemberOrders
} from '@/api/member'

const loading = ref(false)
const loadingOrders = ref(false)
const detailDialogVisible = ref(false)
const rechargeDialogVisible = ref(false)
const pointsDialogVisible = ref(false)
const editDialogVisible = ref(false)
const rechargeFormRef = ref(null)
const pointsFormRef = ref(null)
const editFormRef = ref(null)
const currentMember = ref(null)
const memberOrders = ref([])

const searchForm = reactive({
  level: null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const rechargeForm = reactive({
  amount: 0,
  bonusAmount: 0,
  points: 0,
  remark: ''
})

const rechargeRules = {
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }]
}

const pointsForm = reactive({
  type: 'add',
  points: 0,
  remark: ''
})

const pointsRules = {
  points: [{ required: true, message: '请输入积分数值', trigger: 'blur' }]
}

const editForm = reactive({
  id: null,
  nickname: '',
  phone: '',
  memberLevel: 1,
  avatar: ''
})

const editRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  memberLevel: [{ required: true, message: '请选择会员等级', trigger: 'change' }]
}

const editDialogTitle = computed(() => {
  return editForm.id ? '编辑会员' : '新增会员'
})

const levelMap = {
  1: { name: '普通会员', icon: '🥉', type: 'info' },
  2: { name: '银卡会员', icon: '🥈', type: 'warning' },
  3: { name: '金卡会员', icon: '🥇', type: 'success' }
}

const orderStatusMap = {
  pending: { text: '待支付', type: 'warning' },
  making: { text: '制作中', type: 'primary' },
  completed: { text: '已完成', type: 'success' },
  cancelled: { text: '已取消', type: 'info' },
  refunding: { text: '退款中', type: 'danger' }
}

const getLevelName = (level) => levelMap[level]?.name || '普通会员'
const getLevelIcon = (level) => levelMap[level]?.icon || '🥉'
const getLevelType = (level) => levelMap[level]?.type || 'info'
const getOrderStatusText = (status) => orderStatusMap[status]?.text || '未知'
const getOrderStatusType = (status) => orderStatusMap[status]?.type || 'info'

const formatPrice = (price) => {
  if (price == null || price === '') return '0.00'
  return parseFloat(price).toFixed(2)
}

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize
    }
    
    if (searchForm.level) {
      params.level = searchForm.level
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const pageData = await getMemberList(params)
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
    console.error('加载会员列表失败:', error)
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
  searchForm.level = null
  searchForm.keyword = ''
  handleSearch()
}

const handleAdd = () => {
  editForm.id = null
  editForm.nickname = ''
  editForm.phone = ''
  editForm.memberLevel = 1
  editForm.avatar = ''
  editDialogVisible.value = true
}

const handleEdit = (row) => {
  editForm.id = row.id
  editForm.nickname = row.nickname || ''
  editForm.phone = row.phone || ''
  editForm.memberLevel = row.memberLevel || 1
  editForm.avatar = row.avatar || ''
  editDialogVisible.value = true
}

const handleDetail = async (row) => {
  currentMember.value = row
  detailDialogVisible.value = true
  memberOrders.value = []
  
  loadingOrders.value = true
  try {
    const data = await getMemberOrders(row.id, 1, 20)
    if (Array.isArray(data)) {
      memberOrders.value = data
    }
  } catch (error) {
    console.error('加载会员订单失败:', error)
    memberOrders.value = []
  } finally {
    loadingOrders.value = false
  }
}

const handleRecharge = (row) => {
  currentMember.value = row
  rechargeForm.amount = 0
  rechargeForm.bonusAmount = 0
  rechargeForm.points = 0
  rechargeForm.remark = ''
  rechargeDialogVisible.value = true
}

const handlePoints = (row) => {
  currentMember.value = row
  pointsForm.type = 'add'
  pointsForm.points = 0
  pointsForm.remark = ''
  pointsDialogVisible.value = true
}

const submitRecharge = async () => {
  if (!rechargeFormRef.value) return
  
  try {
    await rechargeFormRef.value.validate()
  } catch (error) {
    return
  }
  
  if (rechargeForm.amount <= 0) {
    ElMessage.warning('请输入大于0的充值金额')
    return
  }
  
  try {
    await rechargeMember(currentMember.value.id, rechargeForm.amount, rechargeForm.bonusAmount, rechargeForm.remark)
    ElMessage.success(`充值成功：¥${rechargeForm.amount}`)
    rechargeDialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值失败')
  }
}

const submitPoints = async () => {
  if (!pointsFormRef.value) return
  
  try {
    await pointsFormRef.value.validate()
  } catch (error) {
    return
  }
  
  if (pointsForm.points <= 0) {
    ElMessage.warning('请输入大于0的积分数值')
    return
  }
  
  try {
    const points = pointsForm.type === 'add' ? pointsForm.points : -pointsForm.points
    await adjustPoints(currentMember.value.id, points, pointsForm.remark)
    ElMessage.success(pointsForm.type === 'add' ? '积分增加成功' : '积分扣减成功')
    pointsDialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('积分调整失败:', error)
    ElMessage.error('积分调整失败')
  }
}

const submitEdit = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
  } catch (error) {
    return
  }
  
  try {
    const data = {
      id: editForm.id,
      nickname: editForm.nickname,
      phone: editForm.phone,
      memberLevel: editForm.memberLevel,
      avatar: editForm.avatar
    }
    
    if (editForm.id) {
      await updateMember(data)
      ElMessage.success('编辑成功')
    } else {
      await addMember(data)
      ElMessage.success('新增成功')
    }
    
    editDialogVisible.value = false
    loadTableData()
  } catch (error) {
    console.error('保存会员失败:', error)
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

.points {
  color: #e6a23c;
  font-weight: 600;
}

.total-spent {
  color: #f56c6c;
  font-weight: 600;
}

.member-detail {
  .member-header {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .member-info {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      h3 {
        margin: 0;
        font-size: 18px;
        font-weight: 600;
      }
      
      p {
        margin: 0;
        color: #606266;
      }
    }
  }
  
  .section-title {
    margin: 20px 0 12px;
    font-weight: 600;
    color: #303133;
  }
}
</style>
