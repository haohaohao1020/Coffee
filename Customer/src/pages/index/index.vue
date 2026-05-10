<template>
	<view class="page">
		<view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
			<view class="header-content" :style="{ height: navBarHeight + 'px' }">
				<view class="store-info">
					<image class="store-logo" :src="storeInfo.logo" mode="aspectFill"></image>
					<view class="store-text">
						<text class="store-name">{{ storeInfo.name }}</text>
						<text class="store-hours">营业时间：{{ storeInfo.businessHours }}</text>
					</view>
				</view>
				<view class="header-right">
					<view class="search-btn" @click="goSearch">
						<text class="search-icon">🔍</text>
					</view>
					<view class="cart-btn" @click="goCart">
						<text class="cart-icon">🛒</text>
						<view v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</view>
					</view>
				</view>
			</view>
		</view>
		
		<scroll-view scroll-y class="content" :style="{ paddingTop: (statusBarHeight + navBarHeight) + 'px' }">
			<view v-if="storeInfo.announcement" class="announcement">
				<text class="announcement-icon">📢</text>
				<text class="announcement-text">{{ storeInfo.announcement }}</text>
			</view>
			
			<view class="section categories">
				<view class="category-list">
					<view 
						v-for="cat in categories" 
						:key="cat.id" 
						class="category-item"
						@click="goCategory(cat)"
					>
						<text class="category-icon">{{ cat.icon }}</text>
						<text class="category-name">{{ cat.name }}</text>
					</view>
				</view>
			</view>
			
			<view v-if="hotGoods.length > 0" class="section">
				<view class="section-header">
					<text class="section-title">🔥 热销推荐</text>
					<text class="section-more" @click="goCategory({ id: 1 })">查看更多 ›</text>
				</view>
				<scroll-view scroll-x class="goods-scroll">
					<view class="hot-goods-list">
						<view 
							v-for="goods in hotGoods" 
							:key="goods.id" 
							class="hot-goods-item"
							@click="goDetail(goods.id)"
						>
							<image class="goods-image" :src="goods.image" mode="aspectFill"></image>
							<view class="goods-info">
								<text class="goods-name">{{ goods.name }}</text>
								<text class="goods-price">¥{{ goods.price }}</text>
							</view>
						</view>
					</view>
				</scroll-view>
			</view>
			
			<view v-if="newGoods.length > 0" class="section">
				<view class="section-header">
					<text class="section-title">✨ 新品上市</text>
					<text class="section-more" @click="goCategory({ id: 3 })">查看更多 ›</text>
				</view>
				<view class="new-goods-grid">
					<GoodsCard 
						v-for="goods in newGoods" 
						:key="goods.id" 
						:goods="goods"
						@add="handleAddGoods"
					></GoodsCard>
				</view>
			</view>
			
			<view class="bottom-space"></view>
		</scroll-view>
		
		<up-popup v-model:show="showActivity" mode="center" border-radius="24" :closeable="true">
			<view class="activity-popup">
				<image class="activity-image" :src="activity.image" mode="aspectFill"></image>
				<view class="activity-content">
					<text class="activity-title">{{ activity.title }}</text>
					<text class="activity-desc">{{ activity.content }}</text>
				</view>
			</view>
		</up-popup>
	</view>
</template>

<script>
	import GoodsCard from '@/components/GoodsCard/GoodsCard.vue'
	import mockApi from '@/mock/mock'
	
	export default {
		components: {
			GoodsCard
		},
		data() {
			return {
				statusBarHeight: 20,
				navBarHeight: 44,
				storeInfo: {
					name: '',
					logo: '',
					businessHours: '',
					announcement: ''
				},
				categories: [],
				hotGoods: [],
				newGoods: [],
				showActivity: false,
				activity: {},
				cartList: []
			}
		},
		computed: {
			cartCount() {
				return this.cartList.reduce((count, item) => count + item.quantity, 0)
			}
		},
		onShow() {
			this.loadCart()
		},
		onLoad() {
			this.initNavBar()
			this.loadData()
		},
		methods: {
			initNavBar() {
				const systemInfo = uni.getSystemInfoSync()
				this.statusBarHeight = systemInfo.statusBarHeight || 20
				this.navBarHeight = systemInfo.platform === 'ios' ? 44 : 48
			},
			loadCart() {
				this.cartList = uni.getStorageSync('cartList') || []
			},
			async loadData() {
				try {
					const [storeInfo, categories, hotGoods, newGoods, activity] = await Promise.all([
						mockApi.getStoreInfo(),
						mockApi.getCategories(),
						mockApi.getHotGoods(),
						mockApi.getNewGoods(),
						mockApi.getActivity()
					])
					
					if (storeInfo.code === 200) this.storeInfo = storeInfo.data
					if (categories.code === 200) this.categories = categories.data
					if (hotGoods.code === 200) this.hotGoods = hotGoods.data
					if (newGoods.code === 200) this.newGoods = newGoods.data
					if (activity.code === 200) {
						this.activity = activity.data
						const hasShown = uni.getStorageSync('activityShown')
						if (!hasShown) {
							this.showActivity = true
							uni.setStorageSync('activityShown', true)
						}
					}
				} catch (e) {
					console.error('加载数据失败', e)
				}
			},
			goSearch() {
				uni.navigateTo({ url: '/pages/goods/list' })
			},
			goCart() {
				uni.navigateTo({ url: '/pages/cart/cart' })
			},
			goCategory(cat) {
				uni.navigateTo({ url: `/pages/goods/list?categoryId=${cat.id}` })
			},
			goDetail(id) {
				uni.navigateTo({ url: `/pages/goods/detail?id=${id}` })
			},
			handleAddGoods(goods) {
				uni.navigateTo({ url: `/pages/goods/detail?id=${goods.id}` })
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F8FA;
	}
	
	.header {
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		z-index: 100;
		background: linear-gradient(180deg, #8B5A2B 0%, #A67C52 100%);
		
		.header-content {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 0 24rpx;
			
			.store-info {
				display: flex;
				align-items: center;
				
				.store-logo {
					width: 80rpx;
					height: 80rpx;
					border-radius: 16rpx;
					background: #FFFFFF;
				}
				
				.store-text {
					margin-left: 16rpx;
					display: flex;
					flex-direction: column;
					
					.store-name {
						font-size: 32rpx;
						font-weight: bold;
						color: #FFFFFF;
					}
					
					.store-hours {
						font-size: 22rpx;
						color: rgba(255, 255, 255, 0.8);
						margin-top: 4rpx;
					}
				}
			}
			
			.header-right {
				display: flex;
				align-items: center;
				gap: 24rpx;
				
				.search-btn,
				.cart-btn {
					position: relative;
					width: 64rpx;
					height: 64rpx;
					background: rgba(255, 255, 255, 0.2);
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					
					.search-icon,
					.cart-icon {
						font-size: 32rpx;
					}
					
					.cart-badge {
						position: absolute;
						top: -4rpx;
						right: -4rpx;
						min-width: 32rpx;
						height: 32rpx;
						background: #E64340;
						border-radius: 16rpx;
						font-size: 20rpx;
						color: #FFFFFF;
						display: flex;
						align-items: center;
						justify-content: center;
						padding: 0 8rpx;
					}
				}
			}
		}
	}
	
	.content {
		height: 100vh;
		
		.announcement {
			display: flex;
			align-items: center;
			padding: 20rpx 24rpx;
			background: #FFF8E7;
			
			.announcement-icon {
				font-size: 28rpx;
				margin-right: 12rpx;
			}
			
			.announcement-text {
				flex: 1;
				font-size: 24rpx;
				color: #C98822;
				line-height: 1.5;
			}
		}
		
		.section {
			margin-bottom: 32rpx;
			
			&.categories {
				background: #FFFFFF;
				padding: 32rpx 24rpx;
				
				.category-list {
					display: flex;
					flex-wrap: wrap;
					
					.category-item {
						width: 20%;
						display: flex;
						flex-direction: column;
						align-items: center;
						margin-bottom: 24rpx;
						
						.category-icon {
							font-size: 48rpx;
						}
						
						.category-name {
							font-size: 24rpx;
							color: #606266;
							margin-top: 8rpx;
						}
					}
				}
			}
			
			.section-header {
				display: flex;
				align-items: center;
				justify-content: space-between;
				padding: 0 24rpx;
				margin-bottom: 24rpx;
				
				.section-title {
					font-size: 32rpx;
					font-weight: bold;
					color: #303133;
				}
				
				.section-more {
					font-size: 24rpx;
					color: #909399;
				}
			}
			
			.goods-scroll {
				white-space: nowrap;
				padding-left: 24rpx;
				
				.hot-goods-list {
					display: inline-flex;
					gap: 24rpx;
					padding-right: 24rpx;
					
					.hot-goods-item {
						width: 200rpx;
						background: #FFFFFF;
						border-radius: 16rpx;
						overflow: hidden;
						box-shadow: 0 4rpx 16rpx rgba(139, 90, 43, 0.08);
						
						.goods-image {
							width: 200rpx;
							height: 200rpx;
						}
						
						.goods-info {
							padding: 16rpx;
							
							.goods-name {
								display: block;
								font-size: 24rpx;
								color: #303133;
								overflow: hidden;
								text-overflow: ellipsis;
								white-space: nowrap;
							}
							
							.goods-price {
								display: block;
								font-size: 28rpx;
								font-weight: bold;
								color: #8B5A2B;
								margin-top: 8rpx;
							}
						}
					}
				}
			}
			
			.new-goods-grid {
				padding: 0 24rpx;
				display: grid;
				grid-template-columns: repeat(2, 1fr);
				gap: 24rpx;
			}
		}
		
		.bottom-space {
			height: 40rpx;
		}
	}
	
	.activity-popup {
		width: 560rpx;
		overflow: hidden;
		border-radius: 24rpx;
		
		.activity-image {
			width: 100%;
			height: 320rpx;
		}
		
		.activity-content {
			background: #FFFFFF;
			padding: 32rpx;
			
			.activity-title {
				display: block;
				font-size: 36rpx;
				font-weight: bold;
				color: #303133;
				text-align: center;
			}
			
			.activity-desc {
				display: block;
				font-size: 26rpx;
				color: #606266;
				line-height: 1.8;
				margin-top: 20rpx;
				text-align: center;
				white-space: pre-line;
			}
		}
	}
</style>
