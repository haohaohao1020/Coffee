<template>
	<view class="page">
		<view class="search-bar">
			<view class="search-input-wrap">
				<text class="search-icon">🔍</text>
				<input 
					class="search-input" 
					v-model="keyword" 
					placeholder="搜索商品" 
					@confirm="handleSearch"
					@input="handleInput"
				/>
			</view>
		</view>
		
		<view class="main-content">
			<scroll-view scroll-y class="category-nav">
				<view 
					v-for="cat in categories" 
					:key="cat.id"
					class="category-item"
					:class="{ active: currentCategoryId === cat.id }"
					@click="selectCategory(cat.id)"
				>
					<text class="category-icon">{{ cat.icon }}</text>
					<text class="category-name">{{ cat.name }}</text>
				</view>
			</scroll-view>
			
			<scroll-view scroll-y class="goods-list" @scrolltolower="loadMore">
				<view v-if="goodsList.length === 0" class="empty-wrap">
					<EmptyState 
						text="暂无相关商品" 
						:showButton="false"
					></EmptyState>
				</view>
				
				<view v-else>
					<view 
						v-for="goods in goodsList" 
						:key="goods.id" 
						class="goods-item"
						:class="{ disabled: goods.status === 0 }"
					>
						<view class="goods-image-wrap" @click="goDetail(goods.id)">
							<image class="goods-image" :src="goods.image" mode="aspectFill"></image>
							<view v-if="goods.status === 0" class="sold-out-overlay">
								<text class="sold-out-text">售罄</text>
							</view>
						</view>
						<view class="goods-info">
							<view class="goods-header" @click="goDetail(goods.id)">
								<text class="goods-name">{{ goods.name }}</text>
								<view class="goods-tags">
									<text v-if="goods.isHot" class="tag hot">热销</text>
									<text v-if="goods.isNew" class="tag new">新品</text>
								</view>
							</view>
							<text class="goods-desc" @click="goDetail(goods.id)">{{ goods.description }}</text>
							<view class="goods-meta">
								<text class="sales">月销{{ goods.sales }}</text>
								<text v-if="goods.stock < 50 && goods.stock > 0" class="stock">仅剩{{ goods.stock }}份</text>
							</view>
							<view class="goods-footer">
								<view class="price-wrap">
									<text class="price">¥{{ goods.price }}</text>
									<text v-if="goods.originalPrice" class="original-price">¥{{ goods.originalPrice }}</text>
								</view>
								<view v-if="goods.status === 1" class="add-cart-btn" @click="handleAdd(goods)">
									<text class="add-icon">+</text>
								</view>
							</view>
						</view>
					</view>
				</view>
			</scroll-view>
		</view>
		
		<view v-if="cartCount > 0" class="cart-bar safe-area-bottom">
			<view class="cart-info" @click="goCart">
				<view class="cart-icon-wrap">
					<text class="cart-icon">🛒</text>
					<view class="cart-badge">{{ cartCount }}</view>
				</view>
				<view class="cart-price">
					<text class="price-label">合计：</text>
					<text class="price-value">¥{{ cartTotal.toFixed(2) }}</text>
				</view>
			</view>
			<view class="go-checkout" @click="goCart">去结算</view>
		</view>
		
		<up-popup v-model:show="showSpecsPopup" mode="bottom" border-radius="32">
			<view class="specs-popup">
				<view class="popup-header">
					<view class="popup-goods-info">
						<image class="popup-goods-image" :src="currentGoods.image" mode="aspectFill"></image>
						<view class="popup-goods-detail">
							<text class="popup-goods-name">{{ currentGoods.name }}</text>
							<text class="popup-goods-price">¥{{ currentPrice }}</text>
						</view>
					</view>
					<view class="popup-close" @click="showSpecsPopup = false">
						<text class="close-icon">×</text>
					</view>
				</view>
				
				<scroll-view scroll-y class="specs-content">
					<SpecsSelector 
						ref="specsSelector"
						:goods="currentGoods"
						@priceChange="handlePriceChange"
					></SpecsSelector>
				</scroll-view>
				
				<view class="specs-footer safe-area-bottom">
					<view class="quantity-control">
						<text class="quantity-label">数量</text>
						<view class="quantity-btns">
							<view class="qty-btn" @click="decreaseQty">
								<text class="qty-icon">−</text>
							</view>
							<text class="qty-value">{{ quantity }}</text>
							<view class="qty-btn" @click="increaseQty">
								<text class="qty-icon">+</text>
							</view>
						</view>
					</view>
					<view class="add-btn" @click="confirmAddCart">加入购物车</view>
				</view>
			</view>
		</up-popup>
	</view>
</template>

<script>
	import EmptyState from '@/components/EmptyState/EmptyState.vue'
	import SpecsSelector from '@/components/SpecsSelector/SpecsSelector.vue'
	import mockApi from '@/mock/mock'
	
	export default {
		components: {
			EmptyState,
			SpecsSelector
		},
		data() {
			return {
				keyword: '',
				categories: [],
				currentCategoryId: 1,
				goodsList: [],
				cartList: [],
				showSpecsPopup: false,
				currentGoods: {},
				currentPrice: 0,
				quantity: 1
			}
		},
		computed: {
			cartCount() {
				return this.cartList.reduce((count, item) => count + item.quantity, 0)
			},
			cartTotal() {
				return this.cartList.reduce((total, item) => total + item.quantity * item.price, 0)
			}
		},
		onLoad(options) {
			if (options.categoryId) {
				this.currentCategoryId = Number(options.categoryId)
			}
			this.loadCart()
			this.loadCategories()
		},
		onShow() {
			this.loadCart()
		},
		watch: {
			currentCategoryId() {
				this.loadGoods()
			}
		},
		methods: {
			loadCart() {
				this.cartList = uni.getStorageSync('cartList') || []
			},
			async loadCategories() {
				try {
					const res = await mockApi.getCategories()
					if (res.code === 200) {
						this.categories = res.data
						if (this.categories.length > 0 && !this.currentCategoryId) {
							this.currentCategoryId = this.categories[0].id
						}
						this.loadGoods()
					}
				} catch (e) {
					console.error(e)
				}
			},
			async loadGoods() {
				try {
					const params = {}
					if (this.currentCategoryId) {
						params.categoryId = this.currentCategoryId
					}
					if (this.keyword) {
						params.keyword = this.keyword
					}
					const res = await mockApi.getGoodsList(params)
					if (res.code === 200) {
						this.goodsList = res.data
					}
				} catch (e) {
					console.error(e)
				}
			},
			selectCategory(id) {
				this.currentCategoryId = id
			},
			handleSearch() {
				this.loadGoods()
			},
			handleInput() {
				if (!this.keyword) {
					this.loadGoods()
				}
			},
			goDetail(id) {
				uni.navigateTo({ url: `/pages/goods/detail?id=${id}` })
			},
			handleAdd(goods) {
				if (goods.specs && Object.keys(goods.specs).length > 0) {
					this.currentGoods = goods
					this.currentPrice = goods.price
					this.quantity = 1
					this.showSpecsPopup = true
				} else {
					this.simpleAddCart(goods)
				}
			},
			simpleAddCart(goods) {
				const cartList = uni.getStorageSync('cartList') || []
				const cartId = `goods_${goods.id}_no_spec`
				const existItem = cartList.find(c => c.cartId === cartId)
				
				if (existItem) {
					existItem.quantity++
				} else {
					cartList.push({
						cartId,
						goodsId: goods.id,
						name: goods.name,
						image: goods.image,
						price: goods.price,
						quantity: 1,
						specs: '',
						toppings: ''
					})
				}
				
				uni.setStorageSync('cartList', cartList)
				this.loadCart()
				
				uni.showToast({ title: '已加入购物车', icon: 'success' })
			},
			handlePriceChange(price) {
				this.currentPrice = price
			},
			decreaseQty() {
				if (this.quantity > 1) {
					this.quantity--
				}
			},
			increaseQty() {
				if (this.quantity < 99) {
					this.quantity++
				}
			},
			confirmAddCart() {
				const selector = this.$refs.specsSelector
				const specsText = selector ? selector.getSpecsText() : ''
				const toppingsText = selector ? selector.getToppingsText() : ''
				
				const cartList = uni.getStorageSync('cartList') || []
				const cartId = `goods_${this.currentGoods.id}_${specsText}_${toppingsText}`
				const existItem = cartList.find(c => c.cartId === cartId)
				
				if (existItem) {
					existItem.quantity += this.quantity
				} else {
					cartList.push({
						cartId,
						goodsId: this.currentGoods.id,
						name: this.currentGoods.name,
						image: this.currentGoods.image,
						price: this.currentPrice,
						quantity: this.quantity,
						specs: specsText,
						toppings: toppingsText
					})
				}
				
				uni.setStorageSync('cartList', cartList)
				this.loadCart()
				this.showSpecsPopup = false
				
				uni.showToast({ title: '已加入购物车', icon: 'success' })
			},
			goCart() {
				uni.navigateTo({ url: '/pages/cart/cart' })
			},
			loadMore() {
				console.log('加载更多')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		height: 100vh;
		background: #F7F8FA;
		display: flex;
		flex-direction: column;
	}
	
	.search-bar {
		padding: 20rpx 24rpx;
		background: #FFFFFF;
		
		.search-input-wrap {
			display: flex;
			align-items: center;
			background: #F7F8FA;
			border-radius: 32rpx;
			padding: 16rpx 24rpx;
			
			.search-icon {
				font-size: 28rpx;
				margin-right: 12rpx;
			}
			
			.search-input {
				flex: 1;
				font-size: 28rpx;
				color: #303133;
			}
		}
	}
	
	.main-content {
		flex: 1;
		display: flex;
		overflow: hidden;
		
		.category-nav {
			width: 180rpx;
			height: 100%;
			background: #F7F8FA;
			
			.category-item {
				display: flex;
				flex-direction: column;
				align-items: center;
				padding: 32rpx 16rpx;
				position: relative;
				
				&.active {
					background: #FFFFFF;
					
					.category-name {
						color: #8B5A2B;
						font-weight: bold;
					}
					
					&::before {
						content: '';
						position: absolute;
						left: 0;
						top: 50%;
						transform: translateY(-50%);
						width: 6rpx;
						height: 40rpx;
						background: #8B5A2B;
						border-radius: 0 6rpx 6rpx 0;
					}
				}
				
				.category-icon {
					font-size: 36rpx;
				}
				
				.category-name {
					font-size: 24rpx;
					color: #606266;
					margin-top: 8rpx;
					text-align: center;
				}
			}
		}
		
		.goods-list {
			flex: 1;
			height: 100%;
			background: #FFFFFF;
			padding: 0 24rpx;
			
			.empty-wrap {
				padding-top: 200rpx;
			}
			
			.goods-item {
				display: flex;
				padding: 32rpx 0;
				border-bottom: 1rpx solid #F7F8FA;
				
				&.disabled {
					opacity: 0.6;
				}
				
				.goods-image-wrap {
					position: relative;
					width: 200rpx;
					height: 200rpx;
					border-radius: 16rpx;
					overflow: hidden;
					flex-shrink: 0;
					
					.goods-image {
						width: 100%;
						height: 100%;
					}
					
					.sold-out-overlay {
						position: absolute;
						top: 0;
						left: 0;
						right: 0;
						bottom: 0;
						background: rgba(0, 0, 0, 0.5);
						display: flex;
						align-items: center;
						justify-content: center;
						
						.sold-out-text {
							font-size: 28rpx;
							color: #FFFFFF;
							font-weight: bold;
						}
					}
				}
				
				.goods-info {
					flex: 1;
					margin-left: 24rpx;
					display: flex;
					flex-direction: column;
					
					.goods-header {
						display: flex;
						align-items: center;
						justify-content: space-between;
						
						.goods-name {
							font-size: 30rpx;
							font-weight: 600;
							color: #303133;
						}
						
						.goods-tags {
							display: flex;
							gap: 8rpx;
							
							.tag {
								font-size: 20rpx;
								padding: 4rpx 10rpx;
								border-radius: 4rpx;
								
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
						font-size: 24rpx;
						color: #909399;
						margin-top: 8rpx;
						overflow: hidden;
						text-overflow: ellipsis;
						white-space: nowrap;
					}
					
					.goods-meta {
						margin-top: 12rpx;
						display: flex;
						gap: 20rpx;
						
						.sales {
							font-size: 22rpx;
							color: #C0C4CC;
						}
						
						.stock {
							font-size: 22rpx;
							color: #E6A23C;
						}
					}
					
					.goods-footer {
						display: flex;
						align-items: center;
						justify-content: space-between;
						margin-top: auto;
						
						.price-wrap {
							display: flex;
							align-items: baseline;
							
							.price {
								font-size: 36rpx;
								font-weight: bold;
								color: #8B5A2B;
							}
							
							.original-price {
								font-size: 24rpx;
								color: #C0C4CC;
								text-decoration: line-through;
								margin-left: 12rpx;
							}
						}
						
						.add-cart-btn {
							width: 56rpx;
							height: 56rpx;
							background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
							border-radius: 50%;
							display: flex;
							align-items: center;
							justify-content: center;
							position: relative;
							z-index: 10;
							pointer-events: auto;
							
							.add-icon {
								font-size: 36rpx;
								color: #FFFFFF;
								line-height: 1;
								pointer-events: none;
							}
						}
					}
				}
			}
		}
	}
	
	.cart-bar {
		position: fixed;
		left: 24rpx;
		right: 24rpx;
		bottom: 120rpx;
		height: 100rpx;
		background: #303133;
		border-radius: 50rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 8rpx 0 16rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.3);
		z-index: 100;
		
		.cart-info {
			display: flex;
			align-items: center;
			
			.cart-icon-wrap {
				position: relative;
				width: 84rpx;
				height: 84rpx;
				background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-top: -20rpx;
				
				.cart-icon {
					font-size: 40rpx;
				}
				
				.cart-badge {
					position: absolute;
					top: -4rpx;
					right: 0;
					min-width: 36rpx;
					height: 36rpx;
					background: #E64340;
					border-radius: 18rpx;
					font-size: 22rpx;
					color: #FFFFFF;
					display: flex;
					align-items: center;
					justify-content: center;
					padding: 0 10rpx;
				}
			}
			
			.cart-price {
				margin-left: 20rpx;
				
				.price-label {
					font-size: 24rpx;
					color: rgba(255, 255, 255, 0.7);
				}
				
				.price-value {
					font-size: 36rpx;
					font-weight: bold;
					color: #FFFFFF;
				}
			}
		}
		
		.go-checkout {
			height: 84rpx;
			line-height: 84rpx;
			padding: 0 48rpx;
			background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
			border-radius: 42rpx;
			font-size: 30rpx;
			color: #FFFFFF;
			font-weight: bold;
		}
	}
	
	.specs-popup {
		background: #FFFFFF;
		border-radius: 32rpx 32rpx 0 0;
		max-height: 80vh;
		display: flex;
		flex-direction: column;
		
		.popup-header {
			display: flex;
			align-items: flex-start;
			justify-content: space-between;
			padding: 32rpx;
			border-bottom: 1rpx solid #F7F8FA;
			
			.popup-goods-info {
				display: flex;
				
				.popup-goods-image {
					width: 160rpx;
					height: 160rpx;
					border-radius: 16rpx;
				}
				
				.popup-goods-detail {
					margin-left: 24rpx;
					display: flex;
					flex-direction: column;
					justify-content: center;
					
					.popup-goods-name {
						font-size: 32rpx;
						font-weight: 600;
						color: #303133;
					}
					
					.popup-goods-price {
						font-size: 40rpx;
						font-weight: bold;
						color: #8B5A2B;
						margin-top: 16rpx;
					}
				}
			}
			
			.popup-close {
				width: 48rpx;
				height: 48rpx;
				background: #F7F8FA;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				
				.close-icon {
					font-size: 36rpx;
					color: #909399;
					line-height: 1;
				}
			}
		}
		
		.specs-content {
			flex: 1;
			padding: 32rpx;
			max-height: 50vh;
		}
		
		.specs-footer {
			border-top: 1rpx solid #F7F8FA;
			padding: 24rpx 32rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			background: #FFFFFF;
			
			.quantity-control {
				display: flex;
				align-items: center;
				
				.quantity-label {
					font-size: 28rpx;
					color: #606266;
					margin-right: 24rpx;
				}
				
				.quantity-btns {
					display: flex;
					align-items: center;
					
					.qty-btn {
						width: 56rpx;
						height: 56rpx;
						background: #F7F8FA;
						border-radius: 8rpx;
						display: flex;
						align-items: center;
						justify-content: center;
						
						.qty-icon {
							font-size: 32rpx;
							color: #606266;
						}
					}
					
					.qty-value {
						width: 80rpx;
						text-align: center;
						font-size: 32rpx;
						font-weight: 600;
						color: #303133;
					}
				}
			}
			
			.add-btn {
				padding: 20rpx 60rpx;
				background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
				border-radius: 40rpx;
				font-size: 30rpx;
				color: #FFFFFF;
				font-weight: bold;
			}
		}
	}
</style>
