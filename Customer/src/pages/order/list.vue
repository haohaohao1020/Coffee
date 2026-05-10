<template>
	<view class="page">
		<view class="tabs">
			<view 
				v-for="tab in tabs" 
				:key="tab.value"
				class="tab-item"
				:class="{ active: currentTab === tab.value }"
				@click="switchTab(tab.value)"
			>
				<text class="tab-text">{{ tab.label }}</text>
				<view v-if="currentTab === tab.value" class="tab-line"></view>
			</view>
		</view>
		
		<scroll-view scroll-y class="content" @scrolltolower="loadMore">
			<view v-if="orderList.length === 0" class="empty-wrap">
				<EmptyState 
					:text="emptyText"
					:showButton="true"
					buttonText="去点单"
					@click="goGoods"
				></EmptyState>
			</view>
			
			<view v-else class="order-list">
				<view 
					v-for="order in orderList" 
					:key="order.id"
					class="order-card"
					@click="goDetail(order.id)"
				>
					<view class="order-header">
						<text class="order-no">订单号：{{ order.id }}</text>
						<text class="order-status" :class="order.status">{{ getStatusText(order.status) }}</text>
					</view>
					
					<view v-if="order.pickUpNo" class="pickup-no">
						<text class="pickup-label">取餐号</text>
						<text class="pickup-number">{{ order.pickUpNo }}</text>
					</view>
					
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
					
					<view class="order-footer">
						<view class="order-time">
							<text class="time-text">{{ order.createTime }}</text>
						</view>
						<view class="order-amount">
							<text class="amount-label">共{{ getTotalQty(order.items) }}件 实付 </text>
							<text class="amount-value">¥{{ order.payAmount }}</text>
						</view>
					</view>
					
					<view v-if="order.status === 'pending' || order.status === 'completed'" class="order-actions">
						<view 
							v-if="order.status === 'pending'" 
							class="action-btn cancel"
							@click.stop="cancelOrder(order.id)"
						>
							取消订单
						</view>
						<view 
							v-if="order.status === 'pending'" 
							class="action-btn primary"
							@click.stop="payOrder(order.id)"
						>
							去支付
						</view>
						<view 
							v-if="order.status === 'completed'" 
							class="action-btn refund"
							@click.stop="applyRefund(order.id)"
						>
							申请退款
						</view>
					</view>
				</view>
			</view>
			
			<view class="bottom-space"></view>
		</scroll-view>
	</view>
</template>

<script>
	import EmptyState from '@/components/EmptyState/EmptyState.vue'
	
	export default {
		components: {
			EmptyState
		},
		data() {
			return {
				tabs: [
					{ label: '全部', value: 'all' },
					{ label: '待支付', value: 'pending' },
					{ label: '制作中', value: 'making' },
					{ label: '已完成', value: 'completed' },
					{ label: '已取消', value: 'cancelled' }
				],
				currentTab: 'all',
				orderList: []
			}
		},
		computed: {
			emptyText() {
				const textMap = {
					all: '暂无订单',
					pending: '暂无待支付订单',
					making: '暂无制作中订单',
					completed: '暂无已完成订单',
					cancelled: '暂无已取消订单'
				}
				return textMap[this.currentTab]
			}
		},
		onShow() {
			if (uni.getStorageSync('token')) {
				this.loadOrders()
			} else {
				this.orderList = []
			}
		},
		methods: {
			async loadOrders() {
				if (!uni.getStorageSync('token')) {
					this.orderList = []
					return
				}
				try {
					const params = {}
					if (this.currentTab !== 'all') {
						params.status = this.currentTab
					}
					const res = await this.$api.getOrders(params)
					if (res) {
						this.orderList = res
					}
				} catch (e) {
					console.error(e)
				}
			},
			switchTab(tab) {
				this.currentTab = tab
				this.loadOrders()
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
			getTotalQty(items) {
				return items.reduce((sum, item) => sum + item.quantity, 0)
			},
			goDetail(id) {
				uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
			},
			goGoods() {
				uni.switchTab({ url: '/pages/goods/list' })
			},
			async cancelOrder(id) {
				const confirmed = await this.$utils.showModal('确定要取消该订单吗？')
				if (confirmed) {
					try {
						const res = await this.$api.cancelOrder(id)
						if (res) {
							uni.showToast({ title: '订单已取消', icon: 'success' })
							this.loadOrders()
						}
					} catch (e) {
						console.error(e)
					}
				}
			},
			async payOrder(id) {
				try {
					const res = await this.$api.payOrder(id, 'wechat')
					if (res) {
						uni.showToast({ title: '支付成功', icon: 'success' })
						this.loadOrders()
					}
				} catch (e) {
					console.error(e)
				}
			},
			async applyRefund(id) {
				const reason = await this.$utils.showModal('确定要申请退款吗？')
				if (reason) {
					try {
						const res = await this.$api.applyRefund(id, '不需要了')
						if (res) {
							uni.showToast({ title: '退款申请已提交', icon: 'success' })
						}
					} catch (e) {
						console.error(e)
					}
				}
			},
			loadMore() {
				console.log('加载更多')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F8FA;
		display: flex;
		flex-direction: column;
	}
	
	.tabs {
		display: flex;
		background: #FFFFFF;
		padding: 0 16rpx;
		
		.tab-item {
			flex: 1;
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 24rpx 0;
			position: relative;
			
			.tab-text {
				font-size: 28rpx;
				color: #606266;
			}
			
			&.active {
				.tab-text {
					color: #8B5A2B;
					font-weight: bold;
				}
				
				.tab-line {
					position: absolute;
					bottom: 0;
					width: 48rpx;
					height: 6rpx;
					background: #8B5A2B;
					border-radius: 3rpx;
				}
			}
		}
	}
	
	.content {
		flex: 1;
		
		.empty-wrap {
			padding-top: 200rpx;
		}
		
		.order-list {
			padding: 24rpx;
			
			.order-card {
				background: #FFFFFF;
				border-radius: 16rpx;
				margin-bottom: 24rpx;
				overflow: hidden;
				
				.order-header {
					display: flex;
					align-items: center;
					justify-content: space-between;
					padding: 24rpx;
					border-bottom: 1rpx solid #F7F8FA;
					
					.order-no {
						font-size: 24rpx;
						color: #909399;
					}
					
					.order-status {
						font-size: 26rpx;
						font-weight: 600;
						
						&.pending {
							color: #E6A23C;
						}
						
						&.making {
							color: #409EFF;
						}
						
						&.completed {
							color: #67C23A;
						}
						
						&.cancelled {
							color: #909399;
						}
					}
				}
				
				.pickup-no {
					display: flex;
					align-items: center;
					padding: 20rpx 24rpx;
					background: linear-gradient(135deg, #FFF7F0 0%, #FFFFFF 100%);
					
					.pickup-label {
						font-size: 26rpx;
						color: #8B5A2B;
						margin-right: 16rpx;
					}
					
					.pickup-number {
						font-size: 40rpx;
						font-weight: bold;
						color: #8B5A2B;
					}
				}
				
				.goods-list {
					.goods-item {
						display: flex;
						padding: 20rpx 24rpx;
						border-bottom: 1rpx solid #F7F8FA;
						
						&:last-child {
							border-bottom: none;
						}
						
						.goods-image {
							width: 120rpx;
							height: 120rpx;
							border-radius: 12rpx;
							flex-shrink: 0;
						}
						
						.goods-info {
							flex: 1;
							margin-left: 20rpx;
							
							.goods-name {
								display: block;
								font-size: 28rpx;
								font-weight: 600;
								color: #303133;
							}
							
							.goods-specs {
								display: block;
								font-size: 24rpx;
								color: #909399;
								margin-top: 6rpx;
							}
							
							.goods-footer {
								display: flex;
								align-items: center;
								justify-content: space-between;
								margin-top: auto;
								
								.goods-price {
									font-size: 28rpx;
									font-weight: bold;
									color: #8B5A2B;
								}
								
								.goods-qty {
									font-size: 26rpx;
									color: #909399;
								}
							}
						}
					}
				}
				
				.order-footer {
					display: flex;
					align-items: center;
					justify-content: space-between;
					padding: 20rpx 24rpx;
					background: #FAFAFA;
					
					.order-time {
						.time-text {
							font-size: 24rpx;
							color: #C0C4CC;
						}
					}
					
					.order-amount {
						display: flex;
						align-items: baseline;
						
						.amount-label {
							font-size: 24rpx;
							color: #909399;
						}
						
						.amount-value {
							font-size: 32rpx;
							font-weight: bold;
							color: #E64340;
						}
					}
				}
				
				.order-actions {
					display: flex;
					justify-content: flex-end;
					padding: 20rpx 24rpx;
					gap: 16rpx;
					
					.action-btn {
						padding: 12rpx 32rpx;
						border-radius: 24rpx;
						font-size: 26rpx;
						
						&.cancel {
							background: #F7F8FA;
							color: #606266;
						}
						
						&.refund {
							background: #F7F8FA;
							color: #606266;
						}
						
						&.primary {
							background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
							color: #FFFFFF;
						}
					}
				}
			}
		}
		
		.bottom-space {
			height: 40rpx;
		}
	}
</style>
