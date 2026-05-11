<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" class="setting-tabs">
      <el-tab-pane label="基础信息" name="basic">
        <div class="card-container">
          <el-form 
            :model="basicForm" 
            :rules="basicRules" 
            ref="basicFormRef"
            label-width="120px"
            class="setting-form"
          >
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="门店名称" prop="storeName">
                  <el-input v-model="basicForm.storeName" placeholder="请输入门店名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话" prop="phone">
                  <el-input v-model="basicForm.phone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="24">
                <el-form-item label="门店地址" prop="address">
                  <el-input v-model="basicForm.address" placeholder="请输入门店地址" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="经度" prop="longitude">
                  <el-input v-model="basicForm.longitude" placeholder="请输入经度" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="纬度" prop="latitude">
                  <el-input v-model="basicForm.latitude" placeholder="请输入纬度" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="24">
                <el-form-item label="门店Logo">
                  <el-upload
                    class="logo-uploader"
                    :show-file-list="false"
                    :before-upload="beforeLogoUpload"
                    accept="image/*"
                  >
                    <el-image 
                      v-if="basicForm.logo" 
                      :src="basicForm.logo" 
                      fit="cover"
                      class="logo-image"
                    />
                    <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
                  </el-upload>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="24">
                <el-form-item label="门店简介">
                  <el-input 
                    v-model="basicForm.description" 
                    type="textarea" 
                    :rows="4" 
                    placeholder="请输入门店简介" 
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" @click="saveBasic">保存设置</el-button>
              <el-button @click="resetBasic">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="营业时间" name="time">
        <div class="card-container">
          <el-form 
            :model="timeForm" 
            label-width="120px"
            class="setting-form"
          >
            <el-form-item label="营业时间">
              <el-time-picker
                v-model="timeForm.businessHours"
                is-range
                value-format="HH:mm"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                style="width: 280px"
              />
            </el-form-item>
            <el-form-item label="休息时间">
              <el-time-picker
                v-model="timeForm.breakHours"
                is-range
                value-format="HH:mm"
                range-separator="至"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                style="width: 280px"
              />
            </el-form-item>
            <el-form-item label="营业状态">
              <el-switch 
                v-model="timeForm.isOpen" 
                active-text="营业中"
                inactive-text="休息中"
                inline-prompt
              />
            </el-form-item>
            <el-form-item label="休息日设置">
              <el-checkbox-group v-model="timeForm.restDays">
                <el-checkbox label="1">周一</el-checkbox>
                <el-checkbox label="2">周二</el-checkbox>
                <el-checkbox label="3">周三</el-checkbox>
                <el-checkbox label="4">周四</el-checkbox>
                <el-checkbox label="5">周五</el-checkbox>
                <el-checkbox label="6">周六</el-checkbox>
                <el-checkbox label="7">周日</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="营业公告">
              <el-input 
                v-model="timeForm.notice" 
                type="textarea" 
                :rows="3" 
                placeholder="营业公告将展示给顾客" 
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveTime">保存设置</el-button>
              <el-button @click="resetTime">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="费用设置" name="fee">
        <div class="card-container">
          <el-form 
            :model="feeForm" 
            label-width="150px"
            class="setting-form"
          >
            <el-form-item label="打包费用">
              <el-input-number 
                v-model="feeForm.packingFee" 
                :min="0" 
                :precision="2" 
                :step="0.5"
                style="width: 200px"
              />
              <span class="form-tip">元/份</span>
            </el-form-item>
            <el-form-item label="免打包费门槛">
              <el-input-number 
                v-model="feeForm.freePackingAmount" 
                :min="0" 
                :precision="2" 
                :step="10"
                style="width: 200px"
              />
              <span class="form-tip">元（订单金额达到该值免打包费）</span>
            </el-form-item>
            <el-form-item label="配送费">
              <el-input-number 
                v-model="feeForm.deliveryFee" 
                :min="0" 
                :precision="2" 
                :step="1"
                style="width: 200px"
              />
              <span class="form-tip">元</span>
            </el-form-item>
            <el-form-item label="起送价">
              <el-input-number 
                v-model="feeForm.minOrderAmount" 
                :min="0" 
                :precision="2" 
                :step="10"
                style="width: 200px"
              />
              <span class="form-tip">元（低于此价格无法下单）</span>
            </el-form-item>
            <el-form-item label="免配送费门槛">
              <el-input-number 
                v-model="feeForm.freeDeliveryAmount" 
                :min="0" 
                :precision="2" 
                :step="20"
                style="width: 200px"
              />
              <span class="form-tip">元</span>
            </el-form-item>
            <el-form-item label="配送范围">
              <el-input-number 
                v-model="feeForm.deliveryRadius" 
                :min="0" 
                :step="0.5"
                :precision="1"
                style="width: 200px"
              />
              <span class="form-tip">公里</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveFee">保存设置</el-button>
              <el-button @click="resetFee">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="打印设置" name="print">
        <div class="card-container">
          <el-form 
            :model="printForm" 
            label-width="150px"
            class="setting-form"
          >
            <el-form-item label="打印机IP地址">
              <el-input v-model="printForm.printerIp" placeholder="请输入打印机IP地址" style="width: 280px" />
            </el-form-item>
            <el-form-item label="打印机端口">
              <el-input v-model="printForm.printerPort" placeholder="默认9100" style="width: 280px" />
            </el-form-item>
            <el-form-item label="小票标题">
              <el-input v-model="printForm.title" placeholder="小票标题" style="width: 280px" />
            </el-form-item>
            <el-form-item label="小票底部">
              <el-input 
                v-model="printForm.footer" 
                type="textarea" 
                :rows="2" 
                placeholder="小票底部欢迎语" 
                style="width: 400px"
              />
            </el-form-item>
            <el-form-item label="打印联数">
              <el-radio-group v-model="printForm.copyCount">
                <el-radio :label="1">1联</el-radio>
                <el-radio :label="2">2联</el-radio>
                <el-radio :label="3">3联</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="自动打印">
              <el-switch 
                v-model="printForm.autoPrint" 
                active-text="开启"
                inactive-text="关闭"
              />
            </el-form-item>
            <el-form-item label="打印时机">
              <el-checkbox-group v-model="printForm.printEvents">
                <el-checkbox label="payment">支付成功</el-checkbox>
                <el-checkbox label="make">开始制作</el-checkbox>
                <el-checkbox label="complete">制作完成</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePrint">保存设置</el-button>
              <el-button @click="testPrint">测试打印</el-button>
              <el-button @click="resetPrint">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="系统参数" name="system">
        <div class="card-container">
          <el-form 
            :model="systemForm" 
            label-width="180px"
            class="setting-form"
          >
            <el-form-item label="订单自动取消时间">
              <el-input-number 
                v-model="systemForm.orderCancelTime" 
                :min="5" 
                :max="60"
                style="width: 160px"
              />
              <span class="form-tip">分钟（支付超时自动取消）</span>
            </el-form-item>
            <el-form-item label="订单自动完成时间">
              <el-input-number 
                v-model="systemForm.orderCompleteTime" 
                :min="1" 
                :max="24"
                style="width: 160px"
              />
              <span class="form-tip">小时（制作完成后自动确认）</span>
            </el-form-item>
            <el-form-item label="订单提醒铃声">
              <el-switch 
                v-model="systemForm.orderRing" 
                active-text="开启"
                inactive-text="关闭"
              />
            </el-form-item>
            <el-form-item label="新订单语音播报">
              <el-switch 
                v-model="systemForm.orderVoice" 
                active-text="开启"
                inactive-text="关闭"
              />
            </el-form-item>
            <el-form-item label="积分规则">
              <el-input-number 
                v-model="systemForm.pointsPerYuan" 
                :min="1" 
                :max="100"
                style="width: 160px"
              />
              <span class="form-tip">分/元（每消费1元获得的积分）</span>
            </el-form-item>
            <el-form-item label="积分有效期">
              <el-input-number 
                v-model="systemForm.pointsValidDays" 
                :min="30" 
                :max="730"
                style="width: 160px"
              />
              <span class="form-tip">天</span>
            </el-form-item>
            <el-form-item label="会员折扣优惠">
              <el-switch 
                v-model="systemForm.memberDiscount" 
                active-text="开启"
                inactive-text="关闭"
              />
            </el-form-item>
            <el-form-item label="普通会员折扣">
              <el-input-number 
                v-model="systemForm.normalDiscount" 
                :min="0" 
                :max="10"
                :step="0.1"
                :precision="1"
                style="width: 160px"
              />
              <span class="form-tip">折（9折即输入9）</span>
            </el-form-item>
            <el-form-item label="银卡会员折扣">
              <el-input-number 
                v-model="systemForm.silverDiscount" 
                :min="0" 
                :max="10"
                :step="0.1"
                :precision="1"
                style="width: 160px"
              />
              <span class="form-tip">折</span>
            </el-form-item>
            <el-form-item label="金卡会员折扣">
              <el-input-number 
                v-model="systemForm.goldDiscount" 
                :min="0" 
                :max="10"
                :step="0.1"
                :precision="1"
                style="width: 160px"
              />
              <span class="form-tip">折</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSystem">保存设置</el-button>
              <el-button @click="resetSystem">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('basic')
const basicFormRef = ref(null)

const basicForm = reactive({
  storeName: '咖啡时光(精品店)',
  phone: '400-8888-9999',
  address: '北京市朝阳区建国路88号SOHO现代城',
  longitude: '116.4074',
  latitude: '39.9042',
  logo: '',
  description: '精选全球优质咖啡豆，现场现磨制作，为您带来纯正的咖啡体验。店内提供舒适的休息环境，支持堂食、外带和外卖服务。'
})

const basicRules = {
  storeName: [{ required: true, message: '请输入门店名称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^(\d{3,4}-)?\d{7,8}$|^1[3-9]\d{9}$/, message: '请输入正确的电话', trigger: 'blur' }
  ],
  address: [{ required: true, message: '请输入门店地址', trigger: 'blur' }]
}

const timeForm = reactive({
  businessHours: ['07:00', '22:00'],
  breakHours: ['14:00', '15:00'],
  isOpen: true,
  restDays: [],
  notice: '欢迎光临咖啡时光！我们精选全球优质咖啡豆，为您现磨现做每一杯咖啡。'
})

const feeForm = reactive({
  packingFee: 2,
  freePackingAmount: 50,
  deliveryFee: 5,
  minOrderAmount: 20,
  freeDeliveryAmount: 80,
  deliveryRadius: 3
})

const printForm = reactive({
  printerIp: '192.168.1.100',
  printerPort: '9100',
  title: '咖啡时光',
  footer: '感谢您的光临，欢迎再次惠顾！',
  copyCount: 1,
  autoPrint: true,
  printEvents: ['payment', 'complete']
})

const systemForm = reactive({
  orderCancelTime: 15,
  orderCompleteTime: 12,
  orderRing: true,
  orderVoice: true,
  pointsPerYuan: 1,
  pointsValidDays: 365,
  memberDiscount: true,
  normalDiscount: 9.5,
  silverDiscount: 9,
  goldDiscount: 8.5
})

const beforeLogoUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
  }
  return isImage && isLt2M
}

const saveBasic = () => {
  basicFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('基础信息保存成功')
    }
  })
}

const resetBasic = () => {
  ElMessage.info('已重置')
}

const saveTime = () => {
  ElMessage.success('营业时间设置保存成功')
}

const resetTime = () => {
  ElMessage.info('已重置')
}

const saveFee = () => {
  ElMessage.success('费用设置保存成功')
}

const resetFee = () => {
  ElMessage.info('已重置')
}

const savePrint = () => {
  ElMessage.success('打印设置保存成功')
}

const testPrint = () => {
  ElMessage.success('测试打印任务已发送')
}

const resetPrint = () => {
  ElMessage.info('已重置')
}

const saveSystem = () => {
  ElMessage.success('系统参数保存成功')
}

const resetSystem = () => {
  ElMessage.info('已重置')
}
</script>

<style lang="scss" scoped>
.setting-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
}

.setting-form {
  max-width: 800px;
  padding: 20px;
}

.form-tip {
  margin-left: 12px;
  color: #909399;
  font-size: 13px;
}

.logo-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    
    &:hover {
      border-color: #409eff;
    }
  }
}

.logo-image {
  width: 120px;
  height: 120px;
  display: block;
}

.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
