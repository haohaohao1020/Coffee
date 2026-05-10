<template>
	<view class="page">
		<NavBar title="订单详情"></NavBar>
		
		<scroll-view scroll-y class="content" :style="{ paddingTop: navBarHeight + 'px' }">
			<view v-if="order" class="order-detail">
				<view class="status-card">
					<view class="status-header">
						<text class="status-text">{{ getStatusText(order.status) }}</text>
						<text class="status-desc">{{ getStatusDesc(order.status) }}</text>
					</view>
					
					<view v-if="order.pickUpNo" class="pickup-info">
						<text class="pickup-label">取餐号</text>
						<text class="pickup-number">{{ order.pickUpNo }}</text>
					</view>
					
					<view class="progress-bar">
						<view 
							v-for="(step, index) in progressSteps" 
							:key="index"
							class="progress-step"
							:class="{ active: index <= currentStep }"
						>
							<view class="step-dot"></view>
							<text class="step-text">{{ step }}</text>
						</view>
					</view>
				</view>
				
				<view class="info-card">
					<view class="info-item">
						<text class="info-label">取餐方式</text>
						<text class="info-value">{{ order.orderType === 'eat' ? '堂食' : '外带' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">订单编号</text>
						<text class="info-value">{{ order.id }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">下单时间</text>
						<text class="info-value">{{ order.createTime }}</text>
					</view>
					<view v-if="order.remark" class="info-item">
						<text class="info-label">订单备注</text>
						<text class="info-value">{{ order.remark }}</text>
					</view>
				</view>
				
				<view class="goods-card">
					<view class="card-title">商品明细</view>
					<view class="goods-list">
						<view 
							v-for="(item, index) in order.items" 
							:key="index"
							class="goods-item"
						>
							<image class="goods-image" :src="item.image" mode="aspectFill"></image>
							<view class="goods-info">
								<text class="goods-name">{{ item.name }}</text>
								<text class="goods-specs">{{ item.specs }}</text>
								<view class="goods-footer">
									<text class="goods-price">¥{{ item.price }}</text>
									<text class="goods-qty">×{{ item.quantity }}</text>
								</view>
							</view>
						</view>
					</view>
				</view>
				
				<view class="price-card">
					<view class="price-row">
						<text class="price-label">商品金额</text>
						<text class="price-value">¥{{ order.totalAmount.toFixed(2) }}</text>
					</view>
					<view v-if="order.discountAmount > 0" class="price-row">
						<text class="price-label">优惠金额</text>
						<text class="price-value discount">-¥{{ order.discountAmount.toFixed(2) }}</text>
					</view>
					<view class="price-row total">
						<text class="price-label">实付金额</text>
						<text class="price-value">¥{{ order.payAmount.toFixed(2) }}</text>
					</view>
				</view>
				
				<view v-if="order.payMethod" class="pay-card">
					<view class="pay-row">
						<text class="pay-label">支付方式</text>
						<text class="pay-value">{{ order.payMethod === 'wechat' ? '微信支付' : '支付宝' }}</text>
					</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	import NavBar from '@/components/NavBar/NavBar.vue'
	import mockApi from '@/mock/mock'
	
	export default {
		components: {
			NavBar
		},
		data() {
			return {
				navBarHeight: 88,
				order: null,
				progressSteps: ['下单', '制作中', '已完成'],
				currentStep: 0
			}
		},
		onLoad(options) {
			const systemInfo = uni.getSystemInfoSync()
			const statusBarHeight = systemInfo.statusBarHeight || 20
			const navHeight = systemInfo.platform === 'ios' ? 44 : 48
			this.navBarHeight = statusBarHeight + navHeight
			
			if (options.id) {
				this.loadOrderDetail(options.id)
			}
		},
		methods: {
			async loadOrderDetail(id) {
				try {
					const res = await mockApi.getOrderDetail(id)
					if (res.code === 200) {
						this.order = res.data
						this.setProgressStep()
					}
				} catch (e) {
					console.error(e)
				}
			},
			getStatusText(status) {
				const map = {
					pending: '待支付',
					making: '制作中',
					completed: '已完成',
					cancelled: '已取消'
				}
				return map[status] || status
			},
			getStatusDesc(status) {
				const map = {
					pending: '请尽快完成支付',
					making: '我们正在为您制作',
					completed: '订单已完成，请凭取餐号取餐',
					cancelled: '订单已取消'
				}
				return map[status] || ''
			},
			setProgressStep() {
				const stepMap = {
					pending: 0,
					making: 1,
					completed: 2,
					cancelled: -1
				}
				this.currentStep = stepMap[this.order.status] || 0
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F8FA;
	}
	
	.content {
		height: calc(100vh - 88rpx);
		
		.order-detail {
			padding: 24rpx;
			
			.status-card {
				background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
				border-radius: 24rpx;
				padding: 40rpx;
				margin-bottom: 24rpx;
				
				.status-header {
					text-align: center;
					
					.status-text {
						display: block;
						font-size: 40rpx;
						font-weight: bold;
						color: #FFFFFF;
					}
					
					.status-desc {
						display: block;
						font-size: 26rpx;
						color: rgba(255, 255, 255, 0.8);
						margin-top: 12rpx;
					}
				}
				
				.pickup-info {
					display: flex;
					align-items: center;
					justify-content: center;
					margin-top: 32rpx;
					
					.pickup-label {
						font-size: 28rpx;
						color: rgba(255, 255, 255, 0.8);
						margin-right: 16rpx;
					}
					
					.pickup-number {
						font-size: 64rpx;
						font-weight: bold;
						color: #FFFFFF;
					}
				}
				
				.progress-bar {
					display: flex;
					justify-content: space-between;
					margin-top: 48rpx;
					padding: 0 20rpx;
					
					.progress-step {
						display: flex;
						flex-direction: column;
						align-items: center;
						position: relative;
						
						.step-dot {
							width: 24rpx;
							height: 24rpx;
							background: rgba(255, 255, 255, 0.4);
							border-radius: 50%;
							position: relative;
							z-index: 1;
						}
						
						.step-text {
							font-size: 22rpx;
							color: rgba(255, 255, 255, 0.6);
							margin-top: 12rpx;
						}
						
						&.active {
							.step-dot {
								background: #FFFFFF;
								box-shadow: 0 0 0 8rpx rgba(255, 255, 255, 0.3);
							}
							
							.step-text {
								color: #FFFFFF;
							}
						}
						
						&:not(:last-child)::after {
							content: '';
							position: absolute;
							top: 12rpx;
							left: 50%;
							width: calc(100% + 100rpx);
							height: 4rpx;
							background: rgba(255, 255, 255, 0.3);
							z-index: 0;
						}
					}
				}
			}
			
			.info-card,
			.goods-card,
			.price-card,
			.pay-card {
				background: #FFFFFF;
				border-radius: 16rpx;
				padding: 24rpx;
				margin-bottom: 24rpx;
				
				.card-title {
					font-size: 30rpx;
					font-weight: bold;
					color: #303133;
					margin-bottom: 20rpx;
				}
			}
			
			.info-card {
				.info-item {
					display: flex;
					justify-content: space-between;
					padding: 16rpx 0;
					
					&:not(:last-child) {
						border-bottom: 1rpx solid #F7F8FA;
					}
					
					.info-label {
						font-size: 28rpx;
						color: #909399;
					}
					
					.info-value {
						font-size: 28rpx;
						color: #303133;
					}
				}
			}
			
			.goods-card {
				.goods-list {
					.goods-item {
						display: flex;
						padding: 20rpx 0;
						border-bottom: 1rpx solid #F7F8FA;
						
						&:last-child {
							border-bottom: none;
						}
						
						.goods-image {
							width: 140rpx;
							height: 140rpx;
							border-radius: 12rpx;
							flex-shrink: 0;
						}
						
						.goods-info {
							flex: 1;
							margin-left: 20rpx;
							
							.goods-name {
								display: block;
								font-size: 30rpx;
								font-weight: 600;
								color: #303133;
							}
							
							.goods-specs {
								display: block;
								font-size: 24rpx;
								color: #909399;
								margin-top: 8rpx;
							}
							
							.goods-footer {
								display: flex;
								align-items: center;
								justify-content: space-between;
								margin-top: auto;
								
								.goods-price {
									font-size: 32rpx;
									font-weight: bold;
									color: #8B5A2B;
								}
								
								.goods-qty {
									font-size: 28rpx;
									color: #909399;
								}
							}
						}
					}
				}
			}
			
			.price-card {
				.price-row {
					display: flex;
					justify-content: space-between;
					padding: 12rpx 0;
					
					.price-label {
						font-size: 28rpx;
						color: #606266;
					}
					
					.price-value {
						font-size: 28rpx;
						color: #303133;
						
						&.discount {
							color: #67C23A;
						}
					}
					
					&.total {
						padding-top: 20rpx;
						border-top: 1rpx solid #F7F8FA;
						margin-top: 12rpx;
						
						.price-label {
							font-size: 30rpx;
							font-weight: 600;
							color: #303133;
						}
						
						.price-value {
							font-size: 36rpx;
							font-weight: bold;
							color: #E64340;
						}
					}
				}
			}
			
			.pay-card {
				.pay-row {
					display: flex;
					justify-content: space-between;
					
					.pay-label {
						font-size: 28rpx;
						color: #606266;
					}
					
					.pay-value {
						font-size: 28rpx;
						color: #303133;
					}
				}
			}
		}
	}
</style>
