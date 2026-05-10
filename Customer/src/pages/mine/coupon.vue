<template>
	<view class="page">
		<view class="tabs">
			<view 
				class="tab-item" 
				:class="{ active: currentTab === 'available' }"
				@click="currentTab = 'available'"
			>
				<text class="tab-text">可使用</text>
				<view v-if="currentTab === 'available'" class="tab-indicator"></view>
			</view>
			<view 
				class="tab-item" 
				:class="{ active: currentTab === 'used' }"
				@click="currentTab = 'used'"
			>
				<text class="tab-text">已使用</text>
				<view v-if="currentTab === 'used'" class="tab-indicator"></view>
			</view>
			<view 
				class="tab-item" 
				:class="{ active: currentTab === 'expired' }"
				@click="currentTab = 'expired'"
			>
				<text class="tab-text">已过期</text>
				<view v-if="currentTab === 'expired'" class="tab-indicator"></view>
			</view>
		</view>

		<view class="content">
			<empty-state v-if="couponList.length === 0" text="暂无优惠券" icon="🎫"></empty-state>

			<view v-else class="coupon-list">
				<view 
					class="coupon-card" 
					:class="{ disabled: currentTab !== 'available' }"
					v-for="item in couponList" 
					:key="item.id"
				>
					<view class="coupon-left">
						<view class="coupon-value">
							<text v-if="item.type === 'discount'" class="value-symbol">¥</text>
							<text v-else class="value-symbol"></text>
							<text class="value-num">{{ item.type === 'discount' ? item.value : (item.value * 10) }}</text>
							<text v-if="item.type === 'percent'" class="value-unit">折</text>
						</view>
						<view class="coupon-condition">
							<text class="condition-text">满{{ item.minAmount }}可用</text>
						</view>
					</view>

					<view class="coupon-right">
						<view class="coupon-info">
							<text class="coupon-name">{{ item.name }}</text>
							<text class="coupon-desc">{{ item.description }}</text>
							<text class="coupon-time">有效期：{{ item.startTime }} 至 {{ item.endTime }}</text>
						</view>
						<view v-if="currentTab === 'available'" class="coupon-action">
							<view class="use-btn" @click="useCoupon(item)">
								<text class="use-text">立即使用</text>
							</view>
						</view>
						<view v-else class="coupon-status">
							<text class="status-text">{{ currentTab === 'used' ? '已使用' : '已过期' }}</text>
						</view>
					</view>

					<view class="coupon-circle left-circle"></view>
					<view class="coupon-circle right-circle"></view>
				</view>
			</view>
		</view>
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
				currentTab: 'available',
				couponList: []
			}
		},
		onLoad() {
			this.loadCoupons()
		},
		watch: {
			currentTab() {
				this.loadCoupons()
			}
		},
		methods: {
			async loadCoupons() {
				try {
					if (this.currentTab === 'available') {
						this.couponList = await this.$api.getCoupons({ status: 'available' })
					} else if (this.currentTab === 'used') {
						this.couponList = [
							{
								id: 101,
								name: '首次下单立减',
								type: 'discount',
								value: 5,
								minAmount: 20,
								description: '满20减5',
								startTime: '2026-04-01',
								endTime: '2026-04-30',
								status: 'used'
							}
						]
					} else {
						this.couponList = [
							{
								id: 102,
								name: '会员日专享',
								type: 'percent',
								value: 0.9,
								minAmount: 0,
								description: '全场9折',
								startTime: '2026-03-01',
								endTime: '2026-03-31',
								status: 'expired'
							}
						]
					}
				} catch (e) {
					this.couponList = []
				}
			},
			useCoupon(item) {
				uni.switchTab({ url: '/pages/goods/list' })
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F8FA;
	}

	.tabs {
		display: flex;
		background: #FFFFFF;
		padding: 0 24rpx;
		position: sticky;
		top: 0;
		z-index: 10;

		.tab-item {
			flex: 1;
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 28rpx 0;

			.tab-text {
				font-size: 30rpx;
				color: #909399;
			}

			.tab-indicator {
				width: 40rpx;
				height: 6rpx;
				background: #8B5A2B;
				border-radius: 3rpx;
				margin-top: 12rpx;
			}

			&.active {
				.tab-text {
					color: #8B5A2B;
					font-weight: bold;
				}
			}
		}
	}

	.content {
		padding: 24rpx;
	}

	.coupon-list {
		.coupon-card {
			display: flex;
			background: #FFFFFF;
			border-radius: 16rpx;
			margin-bottom: 24rpx;
			position: relative;
			overflow: hidden;

			&.disabled {
				opacity: 0.6;
			}

			.coupon-left {
				width: 220rpx;
				background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
				display: flex;
				flex-direction: column;
				align-items: center;
				justify-content: center;
				padding: 32rpx 0;
				position: relative;

				.coupon-value {
					display: flex;
					align-items: baseline;

					.value-symbol {
						font-size: 28rpx;
						color: #FFFFFF;
						font-weight: bold;
					}

					.value-num {
						font-size: 56rpx;
						font-weight: bold;
						color: #FFFFFF;
						line-height: 1;
					}

					.value-unit {
						font-size: 28rpx;
						color: #FFFFFF;
						font-weight: bold;
						margin-left: 4rpx;
					}
				}

				.coupon-condition {
					margin-top: 12rpx;

					.condition-text {
						font-size: 22rpx;
						color: rgba(255, 255, 255, 0.9);
					}
				}
			}

			.coupon-right {
				flex: 1;
				padding: 24rpx;
				display: flex;
				flex-direction: column;
				justify-content: space-between;

				.coupon-info {
					.coupon-name {
						display: block;
						font-size: 30rpx;
						font-weight: bold;
						color: #303133;
					}

					.coupon-desc {
						display: block;
						font-size: 24rpx;
						color: #909399;
						margin-top: 8rpx;
					}

					.coupon-time {
						display: block;
						font-size: 22rpx;
						color: #C0C4CC;
						margin-top: 8rpx;
					}
				}

				.coupon-action {
					margin-top: 16rpx;
					display: flex;
					justify-content: flex-end;

					.use-btn {
						padding: 12rpx 32rpx;
						background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
						border-radius: 32rpx;

						.use-text {
							font-size: 24rpx;
							color: #FFFFFF;
						}
					}
				}

				.coupon-status {
					margin-top: 16rpx;
					display: flex;
					justify-content: flex-end;

					.status-text {
						font-size: 24rpx;
						color: #909399;
					}
				}
			}

			.coupon-circle {
				position: absolute;
				width: 24rpx;
				height: 24rpx;
				background: #F7F8FA;
				border-radius: 50%;

				&.left-circle {
					left: 208rpx;
					top: -12rpx;
				}

				&.right-circle {
					left: 208rpx;
					bottom: -12rpx;
				}
			}
		}
	}
</style>
