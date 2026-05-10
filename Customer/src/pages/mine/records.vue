<template>
	<view class="page">
		<view class="stats-header">
			<view class="stats-item">
				<text class="stats-value">{{ totalAmount }}</text>
				<text class="stats-label">累计消费(元)</text>
			</view>
			<view class="stats-divider"></view>
			<view class="stats-item">
				<text class="stats-value">{{ totalCount }}</text>
				<text class="stats-label">消费次数</text>
			</view>
			<view class="stats-divider"></view>
			<view class="stats-item">
				<text class="stats-value">{{ totalPoints }}</text>
				<text class="stats-label">获得积分</text>
			</view>
		</view>

		<view class="content">
			<view class="section-title">
				<text class="title-text">消费明细</text>
			</view>

			<empty-state v-if="records.length === 0" text="暂无消费记录" icon="📋"></empty-state>

			<view v-else class="record-list">
				<view 
					class="record-card" 
					v-for="(item, index) in records" 
					:key="index"
					@click="viewDetail(item)"
				>
					<view class="record-header">
						<view class="record-info">
							<text class="record-title">{{ item.title }}</text>
							<text class="record-time">{{ item.time }}</text>
						</view>
						<view class="record-amount">
							<text class="amount-text">-¥{{ item.amount }}</text>
						</view>
					</view>

					<view class="record-content">
						<view class="goods-preview">
							<image 
								class="goods-img" 
								v-for="(img, idx) in item.images" 
								:key="idx"
								:src="img" 
								mode="aspectFill"
							/>
							<view v-if="item.moreCount > 0" class="more-goods">
								<text class="more-text">+{{ item.moreCount }}</text>
							</view>
						</view>
						<view class="record-meta">
							<text class="order-no">订单号：{{ item.orderNo }}</text>
							<view class="record-status">
								<text class="status-dot"></text>
								<text class="status-text">{{ item.statusText }}</text>
							</view>
						</view>
					</view>

					<view v-if="item.points > 0" class="points-row">
						<text class="points-icon">⭐</text>
						<text class="points-text">获得 {{ item.points }} 积分</text>
					</view>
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
				totalAmount: 3680,
				totalCount: 42,
				totalPoints: 2580,
				records: [
					{
						title: '咖啡时光旗舰店',
						time: '2026-05-08 10:30',
						amount: 58,
						points: 58,
						orderNo: 'ORD20260508ABC12345',
						statusText: '已完成',
						status: 'completed',
						images: [
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square'
						],
						moreCount: 0
					},
					{
						title: '咖啡时光旗舰店',
						time: '2026-05-07 15:20',
						amount: 86,
						points: 86,
						orderNo: 'ORD20260507DEF67890',
						statusText: '已完成',
						status: 'completed',
						images: [
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano%20coffee%20with%20ice%20cubes%20refreshing%20summer%20drink&image_size=square',
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20tiramisu%20cake%20slice%20with%20cocoa%20powder%20dessert%20photography&image_size=square',
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20golden%20croissant%20buttery%20flaky%20pastry%20bakery&image_size=square'
						],
						moreCount: 1
					},
					{
						title: '咖啡时光旗舰店',
						time: '2026-05-05 09:15',
						amount: 32,
						points: 32,
						orderNo: 'ORD20260505GHI12345',
						statusText: '已完成',
						status: 'completed',
						images: [
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato%20coffee%20with%20caramel%20drizzle%20professional%20photo&image_size=square'
						],
						moreCount: 0
					},
					{
						title: '咖啡时光旗舰店',
						time: '2026-05-03 18:45',
						amount: 64,
						points: 64,
						orderNo: 'ORD20260503JKL67890',
						statusText: '已完成',
						status: 'completed',
						images: [
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20green%20tea%20latte%20in%20glass%20cup%20healthy%20beverage&image_size=square',
							'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=creamy%20cheesecake%20slice%20with%20fresh%20strawberries%20dessert&image_size=square'
						],
						moreCount: 0
					}
				]
			}
		},
		methods: {
			viewDetail(item) {
				uni.navigateTo({ url: `/pages/order/detail?id=${item.orderNo}` })
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F8FA;
	}

	.stats-header {
		background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
		padding: 48rpx 32rpx;
		display: flex;
		align-items: center;

		.stats-item {
			flex: 1;
			display: flex;
			flex-direction: column;
			align-items: center;

			.stats-value {
				font-size: 48rpx;
				font-weight: bold;
				color: #FFFFFF;
			}

			.stats-label {
				font-size: 24rpx;
				color: rgba(255, 255, 255, 0.8);
				margin-top: 8rpx;
			}
		}

		.stats-divider {
			width: 1rpx;
			height: 60rpx;
			background: rgba(255, 255, 255, 0.3);
		}
	}

	.content {
		padding: 24rpx;

		.section-title {
			margin-bottom: 24rpx;

			.title-text {
				font-size: 30rpx;
				font-weight: bold;
				color: #303133;
			}
		}

		.record-list {
			.record-card {
				background: #FFFFFF;
				border-radius: 16rpx;
				padding: 24rpx;
				margin-bottom: 24rpx;

				.record-header {
					display: flex;
					justify-content: space-between;
					align-items: flex-start;

					.record-info {
						.record-title {
							display: block;
							font-size: 30rpx;
							font-weight: bold;
							color: #303133;
						}

						.record-time {
							display: block;
							font-size: 24rpx;
							color: #909399;
							margin-top: 8rpx;
						}
					}

					.record-amount {
						.amount-text {
							font-size: 32rpx;
							font-weight: bold;
							color: #E64340;
						}
					}
				}

				.record-content {
					margin-top: 24rpx;

					.goods-preview {
						display: flex;
						position: relative;

						.goods-img {
							width: 120rpx;
							height: 120rpx;
							border-radius: 12rpx;
							margin-right: 12rpx;
							background: #F7F8FA;
						}

						.more-goods {
							width: 120rpx;
							height: 120rpx;
							border-radius: 12rpx;
							background: #F7F8FA;
							display: flex;
							align-items: center;
							justify-content: center;

							.more-text {
								font-size: 28rpx;
								color: #909399;
							}
						}
					}

					.record-meta {
						display: flex;
						justify-content: space-between;
						align-items: center;
						margin-top: 20rpx;

						.order-no {
							font-size: 22rpx;
							color: #C0C4CC;
						}

						.record-status {
							display: flex;
							align-items: center;

							.status-dot {
								width: 12rpx;
								height: 12rpx;
								border-radius: 50%;
								background: #67C23A;
								margin-right: 8rpx;
							}

							.status-text {
								font-size: 24rpx;
								color: #67C23A;
							}
						}
					}
				}

				.points-row {
					margin-top: 20rpx;
					padding-top: 20rpx;
					border-top: 1rpx solid #F7F8FA;
					display: flex;
					align-items: center;

					.points-icon {
						font-size: 28rpx;
						margin-right: 8rpx;
					}

					.points-text {
						font-size: 24rpx;
						color: #F59E0B;
					}
				}
			}
		}
	}
</style>
