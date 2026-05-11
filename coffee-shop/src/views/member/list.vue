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
            <span class="points">{{ row.points }}</span>
          </template>
        </el-table-column>
        <el-table-column label="累计消费" width="120" align="right">
          <template #default="{ row }">
            <span class="total-spent">¥{{ row.totalSpent.toFixed(2) }}</span>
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
            <h3>{{ currentMember.nickname }}</h3>
            <p>{{ currentMember.phone }}</p>
            <el-tag :type="getLevelType(currentMember.memberLevel)" effect="dark">
              {{ getLevelIcon(currentMember.memberLevel) }} {{ currentMember.memberLevelName }}
            </el-tag>
          </div>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="注册时间">{{ currentMember.joinDate }}</el-descriptions-item>
          <el-descriptions-item label="累计消费">¥{{ currentMember.totalSpent.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="当前积分">{{ currentMember.points }}</el-descriptions-item>
          <el-descriptions-item label="会员等级">{{ currentMember.memberLevelName }}</el-descriptions-item>
        </el-descriptions>

        <div class="section-title">消费记录</div>
        <el-table :data="currentMember.orders" size="small" border>
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column label="金额" width="100" align="right">
            <template #default="{ row }">¥{{ row.amount.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="date" label="消费时间" />
          <el-table-column prop="points" label="获得积分" width="100" align="center">
            <template #default="{ row }">+{{ row.points }}</template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog 
      v-model="rechargeDialogVisible" 
      title="会员充值" 
      width="400px"
    >
      <el-form label-width="80px">
        <el-form-item label="会员">
          <span>{{ currentMember?.nickname }}</span>
        </el-form-item>
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeForm.amount" :min="0" :precision="2" style="width: 100%" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const detailDialogVisible = ref(false)
const rechargeDialogVisible = ref(false)
const currentMember = ref(null)

const searchForm = reactive({
  level: '',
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
  points: 0,
  remark: ''
})

const levelMap = {
  1: { name: '普通会员', icon: '🥉', type: 'info' },
  2: { name: '银卡会员', icon: '🥈', type: 'warning' },
  3: { name: '金卡会员', icon: '🥇', type: 'success' }
}

const getLevelName = (level) => levelMap[level]?.name || '普通会员'
const getLevelIcon = (level) => levelMap[level]?.icon || '🥉'
const getLevelType = (level) => levelMap[level]?.type || 'info'

const loadTableData = () => {
  loading.value = true
  tableData.value = [
    { id: 1, nickname: '咖啡爱好者', phone: '138****8888', avatar: '', memberLevel: 3, memberLevelName: '金卡会员', points: 2580, totalSpent: 3680, joinDate: '2025-08-15' },
    { id: 2, nickname: '拿铁控', phone: '139****1234', avatar: '', memberLevel: 2, memberLevelName: '银卡会员', points: 1280, totalSpent: 1860, joinDate: '2025-10-20' },
    { id: 3, nickname: '冰美式', phone: '150****5678', avatar: '', memberLevel: 1, memberLevelName: '普通会员', points: 320, totalSpent: 520, joinDate: '2026-01-10' },
    { id: 4, nickname: '摩卡小姐', phone: '158****9012', avatar: '', memberLevel: 2, memberLevelName: '银卡会员', points: 980, totalSpent: 1450, joinDate: '2025-12-05' },
    { id: 5, nickname: '卡布奇诺', phone: '186****3456', avatar: '', memberLevel: 1, memberLevelName: '普通会员', points: 150, totalSpent: 280, joinDate: '2026-03-15' },
    { id: 6, nickname: '浓缩先生', phone: '137****7890', avatar: '', memberLevel: 3, memberLevelName: '金卡会员', points: 5200, totalSpent: 8500, joinDate: '2025-05-20' }
  ]
  pagination.total = tableData.value.length
  loading.value = false
}

const handleSearch = () => {
  pagination.page = 1
  loadTableData()
}

const handleReset = () => {
  searchForm.level = ''
  searchForm.keyword = ''
  handleSearch()
}

const handleAdd = () => {
  ElMessage.info('新增会员功能开发中')
}

const handleEdit = (row) => {
  ElMessage.info('编辑会员功能开发中')
}

const handleDetail = (row) => {
  currentMember.value = {
    ...row,
    orders: [
      { orderNo: 'ORD20260510A001', amount: 68, date: '2026-05-10 14:30:00', points: 68 },
      { orderNo: 'ORD20260508A003', amount: 45, date: '2026-05-08 10:20:00', points: 45 },
      { orderNo: 'ORD20260505A007', amount: 32, date: '2026-05-05 16:45:00', points: 32 }
    ]
  }
  detailDialogVisible.value = true
}

const handleRecharge = (row) => {
  currentMember.value = row
  rechargeForm.amount = 0
  rechargeForm.points = 0
  rechargeForm.remark = ''
  rechargeDialogVisible.value = true
}

const handlePoints = (row) => {
  ElMessage.info('积分变动功能开发中')
}

const submitRecharge = () => {
  if (rechargeForm.amount <= 0) {
    ElMessage.warning('请输入充值金额')
    return
  }
  ElMessage.success(`充值成功：¥${rechargeForm.amount}`)
  rechargeDialogVisible.value = false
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
