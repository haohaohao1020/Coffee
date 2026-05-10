<template>
	<view class="page">
		<NavBar title="商品详情"></NavBar>
		
		<scroll-view scroll-y class="content">
			<view class="goods-header">
				<image class="goods-image" :src="goods.image" mode="aspectFill"></image>
				<view class="goods-info">
					<view class="goods-title">
						<text class="goods-name">{{ goods.name }}</text>
						<view class="goods-tags">
							<text v-if="goods.isHot" class="tag hot">热销</text>
							<text v-if="goods.isNew" class="tag new">新品</text>
						</view>
					</view>
					<text class="goods-desc">{{ goods.description }}</text>
					<view class="goods-price-wrap">
						<text class="goods-price">¥{{ currentPrice }}</text>
						<text v-if="goods.originalPrice" class="original-price">¥{{ goods.originalPrice }}</text>
					</view>
					<view class="goods-meta">
						<text class="meta-item">月销{{ goods.sales }}</text>
						<text v-if="goods.stock > 0" class="meta-item">库存{{ goods.stock }}</text>
						<text v-else class="meta-item">已售罄</text>
					</view>
				</view>
			</view>
			
			<SpecsSelector 
				ref="specsSelector"
				:goods="goods"
				@priceChange="handlePriceChange"
			></SpecsSelector>
			
			<view class="goods-detail-section">
				<view class="section-title">商品详情</view>
				<view class="detail-content">
					<text class="detail-text">{{ goods.description }}</text>
					<image class="detail-image" :src="goods.image" mode="aspectFill"></image>
				</view>
			</view>
			
			<view class="bottom-space"></view>
		</scroll-view>
		
		<view class="footer-bar safe-area-bottom">
			<view class="footer-actions">
				<view class="action-item" @click="goHome">
					<text class="action-icon">🏠</text>
					<text class="action-text">首页</text>
				</view>
				<view class="action-item" @click="goCart">
					<view class="cart-wrap">
						<text class="action-icon">🛒</text>
						<view v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</view>
					</view>
					<text class="action-text">购物车</text>
				</view>
			</view>
			<view class="footer-btns">
				<view class="btn add-cart" @click="handleAddCart" :class="{ disabled: goods.status === 0 }">加入购物车</view>
				<view class="btn buy-now" @click="handleBuyNow" :class="{ disabled: goods.status === 0 }">立即购买</view>
			</view>
		</view>
	</view>
</template>

<script>
	import NavBar from '@/components/NavBar/NavBar.vue'
	import SpecsSelector from '@/components/SpecsSelector/SpecsSelector.vue'
	import mockApi from '@/mock/mock'
	
	export default {
		components: {
			NavBar,
			SpecsSelector
		},
		data() {
			return {
				goods: {
					image: '',
					name: '',
					description: '',
					price: 0,
					originalPrice: 0,
					sales: 0,
					stock: 0,
					status: 1,
					specs: {},
					toppings: []
				},
				currentPrice: 0,
				cartList: [],
				quantity: 1
			}
		},
		computed: {
			cartCount() {
				return this.cartList.reduce((count, item) => count + item.quantity, 0)
			}
		},
		onLoad(options) {
			this.loadCart()
			if (options.id) {
				this.loadGoodsDetail(options.id)
			}
		},
		onShow() {
			this.loadCart()
		},
		methods: {
			loadCart() {
				this.cartList = uni.getStorageSync('cartList') || []
			},
			async loadGoodsDetail(id) {
				try {
					const res = await mockApi.getGoodsDetail(Number(id))
					if (res.code === 200) {
						this.goods = res.data
						this.currentPrice = this.goods.price
					}
				} catch (e) {
					console.error(e)
				}
			},
			handlePriceChange(price) {
				this.currentPrice = price
			},
			goHome() {
				uni.switchTab({ url: '/pages/index/index' })
			},
			goCart() {
				uni.navigateTo({ url: '/pages/cart/cart' })
			},
			handleAddCart() {
				if (this.goods.status === 0) {
					uni.showToast({ title: '该商品已售罄', icon: 'none' })
					return
				}
				
				const selector = this.$refs.specsSelector
				const specsText = selector ? selector.getSpecsText() : ''
				const toppingsText = selector ? selector.getToppingsText() : ''
				
				const cartList = uni.getStorageSync('cartList') || []
				const cartId = `goods_${this.goods.id}_${specsText}_${toppingsText}`
				const existItem = cartList.find(c => c.cartId === cartId)
				
				if (existItem) {
					existItem.quantity += this.quantity
				} else {
					cartList.push({
						cartId,
						goodsId: this.goods.id,
						name: this.goods.name,
						image: this.goods.image,
						price: this.currentPrice,
						quantity: this.quantity,
						specs: specsText,
						toppings: toppingsText
					})
				}
				
				uni.setStorageSync('cartList', cartList)
				this.loadCart()
				
				uni.showToast({ title: '已加入购物车', icon: 'success' })
			},
			handleBuyNow() {
				if (this.goods.status === 0) {
					uni.showToast({ title: '该商品已售罄', icon: 'none' })
					return
				}
				
				this.handleAddCart()
				setTimeout(() => {
					uni.navigateTo({ url: '/pages/order/checkout' })
				}, 500)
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
		height: calc(100vh - 140rpx);
		padding-top: 88rpx;
		
		.goods-header {
			background: #FFFFFF;
			
			.goods-image {
				width: 100%;
				height: 600rpx;
			}
			
			.goods-info {
				padding: 32rpx;
				
				.goods-title {
					display: flex;
					align-items: center;
					justify-content: space-between;
					
					.goods-name {
						font-size: 36rpx;
						font-weight: bold;
						color: #303133;
						flex: 1;
					}
					
					.goods-tags {
						display: flex;
						gap: 12rpx;
						margin-left: 20rpx;
						
						.tag {
							font-size: 22rpx;
							padding: 6rpx 16rpx;
							border-radius: 6rpx;
							
							&.hot {
								background: #FFECE8;
								color: #E64340;
							}
							
							&.new {
								background: #E8F5E9;
								color: #67C23A;
							}
						}
					}
				}
				
				.goods-desc {
					display: block;
					font-size: 28rpx;
					color: #909399;
					margin-top: 16rpx;
					line-height: 1.6;
				}
				
				.goods-price-wrap {
					margin-top: 24rpx;
					
					.goods-price {
						font-size: 48rpx;
						font-weight: bold;
						color: #8B5A2B;
					}
					
					.original-price {
						font-size: 28rpx;
						color: #C0C4CC;
						text-decoration: line-through;
						margin-left: 16rpx;
					}
				}
				
				.goods-meta {
					margin-top: 20rpx;
					
					.meta-item {
						font-size: 26rpx;
						color: #C0C4CC;
						margin-right: 32rpx;
					}
				}
			}
		}
		
		.goods-detail-section {
			background: #FFFFFF;
			margin-top: 20rpx;
			padding: 32rpx;
			
			.section-title {
				font-size: 32rpx;
				font-weight: bold;
				color: #303133;
				margin-bottom: 24rpx;
			}
			
			.detail-content {
				.detail-text {
					font-size: 28rpx;
					color: #606266;
					line-height: 1.8;
				}
				
				.detail-image {
					width: 100%;
					height: 400rpx;
					border-radius: 16rpx;
					margin-top: 24rpx;
				}
			}
		}
		
		.bottom-space {
			height: 200rpx;
		}
	}
	
	.footer-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		background: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 16rpx 24rpx;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
		z-index: 100;
		
		.footer-actions {
			display: flex;
			gap: 40rpx;
			
			.action-item {
				display: flex;
				flex-direction: column;
				align-items: center;
				
				.cart-wrap {
					position: relative;
					
					.action-icon {
						font-size: 44rpx;
					}
					
					.cart-badge {
						position: absolute;
						top: -8rpx;
						right: -12rpx;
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
				
				.action-text {
					font-size: 22rpx;
					color: #909399;
					margin-top: 4rpx;
				}
			}
		}
		
		.footer-btns {
			display: flex;
			gap: 20rpx;
			
			.btn {
				height: 80rpx;
				line-height: 80rpx;
				padding: 0 40rpx;
				border-radius: 40rpx;
				font-size: 30rpx;
				font-weight: bold;
				
				&.add-cart {
					background: #FFF7F0;
					color: #8B5A2B;
				}
				
				&.buy-now {
					background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
					color: #FFFFFF;
				}
				
				&.disabled {
					opacity: 0.5;
				}
			}
		}
	}
</style>
