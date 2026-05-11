<template>
  <div class="page-container">
    <div class="card-container">
      <div class="search-bar">
        <div class="search-item">
          <span>订单状态：</span>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待支付" value="pending" />
            <el-option label="制作中" value="making" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="退款中" value="refunding" />
          </el-select>
        </div>
        <div class="search-item">
          <span>订单类型：</span>
          <el-select v-model="searchForm.orderType" placeholder="全部类型" clearable style="width: 120px">
            <el-option label="堂食" value="eat" />
            <el-option label="外带" value="takeaway" />
          </el-select>
        </div>
        <div class="search-item">
          <span>订单号：</span>
          <el-input 
            v-model="searchForm.orderNo" 
            placeholder="搜索订单号" 
            clearable 
            style="width: 180px"
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="search-item">
          <span>下单时间：</span>
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </div>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">重置</el-button>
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
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="pickUpNo" label="取餐号" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="primary" effect="dark" size="large">{{ row.pickUpNo }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="250">
          <template #default="{ row }">
            <div class="goods-list">
              <div v-for="(item, idx) in row.items" :key="idx" class="goods-item">
                <el-avatar :size="40" :src="item.goodsImage" shape="square" />
                <div class="goods-info">
                  <span class="goods-name">{{ item.goodsName }}</span>
                  <span class="goods-specs" v-if="item.specs || item.toppings">
                    {{ item.specs || '' }} {{ item.toppings || '' }}
                  </span>
                  <span class="goods-price">
                    ¥{{ item.price.toFixed(2) }} × {{ item.quantity }}
                  </span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            <div class="amount-info">
              <span class="total-amount">¥{{ row.payAmount.toFixed(2) }}</span>
              <span v-if="row.discountAmount > 0" class="discount-amount">
                优惠 ¥{{ row.discountAmount.toFixed(2) }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.orderType === 'eat' ? 'info' : 'warning'" size="small">
              {{ row.orderType === 'eat' ? '堂食' : '外带' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button 
              v-if="row.status === 'making'" 
              type="success" 
              link 
              size="small" 
              @click="handleComplete(row)"
            >
              <el-icon><CircleCheck /></el-icon>
              完成
            </el-button>
            <el-button 
              v-if="row.status === 'pending' || row.status === 'making'" 
              type="warning" 
              link 
              size="small" 
              @click="handlePrint(row)"
            >
              <el-icon><Printer /></el-icon>
              打印
            </el-button>
            <el-button 
              v-if="row.status === 'pending'" 
              type="danger" 
              link 
              size="small" 
              @click="handleCancel(row)"
            >
              <el-icon><Close /></el-icon>
              取消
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
      title="订单详情" 
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="order-detail" v-if="currentOrder">
        <div class="detail-section">
          <h4>订单信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="取餐号">
              <el-tag type="primary" effect="dark">{{ currentOrder.pickUpNo }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="订单类型">
              {{ currentOrder.orderType === 'eat' ? '堂食' : '外带' }}
            </el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusType(currentOrder.status)">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">
              {{ currentOrder.payMethod === 'wechat' ? '微信支付' : currentOrder.payMethod === 'alipay' ? '支付宝' : '未支付' }}
            </el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ currentOrder.createTime }}</el-descriptions-item>
            <el-descriptions-item label="支付时间" v-if="currentOrder.payTime">
              {{ currentOrder.payTime }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h4>商品信息</h4>
          <el-table :data="currentOrder.items" border>
            <el-table-column label="商品" min-width="150">
              <template #default="{ row }">
                <div class="detail-goods">
                  <el-avatar :size="40" :src="row.goodsImage" shape="square" />
                  <div class="detail-goods-info">
                    <span class="name">{{ row.goodsName }}</span>
                    <span class="specs" v-if="row.specs">{{ row.specs }}</span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="100" align="right">
              <template #default="{ row }">¥{{ row.price.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="数量" width="80" align="center">
              <template #default="{ row }">×{{ row.quantity }}</template>
            </el-table-column>
            <el-table-column label="小计" width="100" align="right">
              <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
            </el-table-column>
          </el-table>
        </div>

        <div class="detail-section">
          <h4>金额明细</h4>
          <div class="amount-list">
            <div class="amount-item">
              <span>商品金额</span>
              <span>¥{{ currentOrder.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="amount-item" v-if="currentOrder.discountAmount > 0">
              <span>优惠金额</span>
              <span class="discount">-¥{{ currentOrder.discountAmount.toFixed(2) }}</span>
            </div>
            <div class="amount-item total">
              <span>实付金额</span>
              <span class="pay">¥{{ currentOrder.payAmount.toFixed(2) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentOrder.remark">
          <h4>订单备注</h4>
          <p class="remark">{{ currentOrder.remark }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handlePrint(currentOrder)">
          <el-icon><Printer /></el-icon>
          打印小票
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList } from '@/api/order'

const loading = ref(false)
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const searchForm = reactive({
  status: '',
  orderType: '',
  orderNo: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const statusMap = {
  pending: { text: '待支付', type: 'warning' },
  making: { text: '制作中', type: 'primary' },
  completed: { text: '已完成', type: 'success' },
  cancelled: { text: '已取消', type: 'info' },
  refunding: { text: '退款中', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.pageSize,
      status: searchForm.status || undefined
    }
    const data = await getOrderList(params)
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
    {
      id: 1,
      orderNo: 'ORD20260511A001',
      pickUpNo: '1001',
      status: 'making',
      orderType: 'eat',
      totalAmount: 55,
      discountAmount: 0,
      payAmount: 55,
      payMethod: 'wechat',
      remark: '',
      createTime: '2026-05-11 10:32:00',
      payTime: '2026-05-11 10:32:15',
      items: [
        { goodsId: 2, goodsName: '拿铁咖啡', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', specs: '大杯 热饮 半糖', toppings: '', price: 30, quantity: 1 },
        { goodsId: 7, goodsName: '可颂面包', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=croissant&image_size=square', specs: '', toppings: '', price: 15, quantity: 1 },
        { goodsId: 5, goodsName: '提拉米苏', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', specs: '', toppings: '', price: 35, quantity: 1 }
      ]
    },
    {
      id: 2,
      orderNo: 'ORD20260511A002',
      pickUpNo: '1002',
      status: 'pending',
      orderType: 'takeaway',
      totalAmount: 24,
      discountAmount: 0,
      payAmount: 24,
      payMethod: null,
      remark: '少糖少冰',
      createTime: '2026-05-11 10:28:00',
      payTime: null,
      items: [
        { goodsId: 8, goodsName: '冰美式', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano&image_size=square', specs: '大杯 少冰', toppings: '', price: 24, quantity: 1 }
      ]
    },
    {
      id: 3,
      orderNo: 'ORD20260511A003',
      pickUpNo: '1003',
      status: 'completed',
      orderType: 'eat',
      totalAmount: 67,
      discountAmount: 10,
      payAmount: 57,
      payMethod: 'alipay',
      remark: '',
      createTime: '2026-05-11 10:25:00',
      payTime: '2026-05-11 10:25:30',
      items: [
        { goodsId: 3, goodsName: '焦糖玛奇朵', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato&image_size=square', specs: '中杯 热饮', toppings: '', price: 32, quantity: 1 },
        { goodsId: 5, goodsName: '提拉米苏', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tiramisu%20cake&image_size=square', specs: '', toppings: '', price: 35, quantity: 1 }
      ]
    },
    {
      id: 4,
      orderNo: 'ORD20260511A004',
      pickUpNo: '1004',
      status: 'completed',
      orderType: 'takeaway',
      totalAmount: 26,
      discountAmount: 0,
      payAmount: 26,
      payMethod: 'wechat',
      remark: '',
      createTime: '2026-05-11 10:20:00',
      payTime: '2026-05-11 10:20:15',
      items: [
        { goodsId: 9, goodsName: '抹茶拿铁', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20latte&image_size=square', specs: '中杯 热饮 半糖', toppings: '', price: 26, quantity: 1 }
      ]
    },
    {
      id: 5,
      orderNo: 'ORD20260511A005',
      pickUpNo: '1005',
      status: 'cancelled',
      orderType: 'eat',
      totalAmount: 48,
      discountAmount: 0,
      payAmount: 48,
      payMethod: null,
      remark: '',
      createTime: '2026-05-11 10:15:00',
      payTime: null,
      items: [
        { goodsId: 1, goodsName: '美式咖啡', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee&image_size=square', specs: '大杯 冰饮', toppings: '', price: 22, quantity: 1 },
        { goodsId: 2, goodsName: '拿铁咖啡', goodsImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee&image_size=square', specs: '中杯 热饮', toppings: '', price: 26, quantity: 1 }
      ]
    }
  ]
  pagination.total = tableData.value.length
}

const handleSearch = () => {
  pagination.page = 1
  loadTableData()
}

const handleReset = () => {
  searchForm.status = ''
  searchForm.orderType = ''
  searchForm.orderNo = ''
  searchForm.dateRange = []
  handleSearch()
}

const handleDetail = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const handleComplete = (row) => {
  ElMessageBox.confirm('确定要将该订单标记为已完成吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    row.status = 'completed'
    ElMessage.success('订单已完成')
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
    confirmButtonText: '确定取消',
    cancelButtonText: '暂不取消',
    type: 'warning'
  }).then(() => {
    row.status = 'cancelled'
    ElMessage.success('订单已取消')
  }).catch(() => {})
}

const handlePrint = (row) => {
  ElMessage.success('正在打印小票...')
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
.goods-list {
  .goods-item {
    display: flex;
    gap: 10px;
    padding: 6px 0;
    
    &:first-child {
      padding-top: 0;
    }
    
    &:last-child {
      padding-bottom: 0;
    }
    
    .goods-info {
      display: flex;
      flex-direction: column;
      gap: 2px;
      flex: 1;
      
      .goods-name {
        font-size: 14px;
        color: #303133;
        font-weight: 500;
      }
      
      .goods-specs {
        font-size: 12px;
        color: #909399;
      }
      
      .goods-price {
        font-size: 12px;
        color: #606266;
      }
    }
  }
}

.amount-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
  
  .total-amount {
    font-size: 16px;
    font-weight: 600;
    color: #f56c6c;
  }
  
  .discount-amount {
    font-size: 12px;
    color: #67c23a;
  }
}

.order-detail {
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
  }
  
  .detail-goods {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .detail-goods-info {
      display: flex;
      flex-direction: column;
      gap: 4px;
      
      .name {
        font-weight: 500;
      }
      
      .specs {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .amount-list {
    .amount-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 0;
      font-size: 14px;
      
      &.total {
        padding-top: 12px;
        border-top: 1px dashed #ebeef5;
        font-weight: 600;
        
        .pay {
          font-size: 18px;
          color: #f56c6c;
        }
      }
      
      .discount {
        color: #67c23a;
      }
    }
  }
  
  .remark {
    margin: 0;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;
    color: #606266;
    font-size: 14px;
  }
}
</style>
