<template>
	<view class="page">
		<view class="content">
			<view v-if="cartList.length === 0" class="empty-wrap">
				<EmptyState 
					text="购物车还是空的"
					:showButton="true"
					buttonText="去点单"
					@click="goGoods"
				></EmptyState>
			</view>
			
			<view v-else class="cart-content">
				<view class="cart-list">
					<view 
						v-for="item in cartList" 
						:key="item.cartId"
						class="cart-item"
					>
						<image class="goods-image" :src="item.image" mode="aspectFill"></image>
						<view class="goods-info">
							<view class="goods-header">
								<text class="goods-name">{{ item.name }}</text>
								<view class="delete-btn" @click="handleDelete(item.cartId)">
									<text class="delete-icon">🗑️</text>
								</view>
							</view>
							<text class="goods-specs" v-if="item.specs">{{ item.specs }}</text>
							<text class="goods-toppings" v-if="item.toppings">加料：{{ item.toppings }}</text>
							<view class="goods-footer">
								<text class="goods-price">¥{{ item.price }}</text>
								<view class="quantity-control">
									<view class="qty-btn" @click="decreaseQty(item)">
										<text class="qty-icon">−</text>
									</view>
									<text class="qty-value">{{ item.quantity }}</text>
									<view class="qty-btn" @click="increaseQty(item)">
										<text class="qty-icon">+</text>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
				
				<view class="remark-section">
					<view class="section-title">订单备注</view>
					<textarea 
						class="remark-input"
						v-model="remark"
						placeholder="请输入备注信息（选填）"
						maxlength="100"
					></textarea>
				</view>
				
				<view class="coupon-section" @click="selectCoupon">
					<view class="section-title">优惠券</view>
					<view class="coupon-content">
						<text class="coupon-text">
							{{ selectedCoupon 
								? `已选：${selectedCoupon.description} (-${selectedCoupon.type === 'discount' ? selectedCoupon.value + '元' : (selectedCoupon.value * 10 + '折')})`
								: '暂无可用优惠券' }}
						</text>
						<text class="arrow">›</text>
					</view>
				</view>
			</view>
		</view>
		
		<view v-if="cartList.length > 0" class="footer-bar safe-area-bottom">
			<view class="total-info">
				<view class="total-row">
					<text class="total-label">商品合计</text>
					<text class="total-value">¥{{ totalAmount.toFixed(2) }}</text>
				</view>
				<view class="total-row discount" v-if="discountAmount > 0">
					<text class="total-label">优惠</text>
					<text class="total-value discount">-¥{{ discountAmount.toFixed(2) }}</text>
				</view>
				<view class="total-row final">
					<text class="total-label">实付</text>
					<text class="total-value final">¥{{ payAmount.toFixed(2) }}</text>
				</view>
			</view>
			<view class="checkout-btn" @click="goCheckout">去结算</view>
		</view>
		
		<up-popup v-model:show="showCouponPopup" mode="bottom" border-radius="32">
			<view class="coupon-popup">
				<view class="popup-header">
					<text class="popup-title">选择优惠券</text>
					<view class="popup-close" @click="showCouponPopup = false">
						<text class="close-icon">×</text>
					</view>
				</view>
				<scroll-view scroll-y class="coupon-list">
					<view 
						v-if="availableCoupons.length === 0" class="no-coupon">
						<text class="no-coupon-text">暂无可用优惠券</text>
					</view>
					<view 
						v-for="coupon in availableCoupons" 
						:key="coupon.id"
						class="coupon-item"
						:class="{ selected: selectedCouponId === coupon.id }"
						@click="selectCouponItem(coupon)"
					>
						<view class="coupon-left">
							<text class="coupon-value">
								{{ coupon.type === 'discount' ? coupon.value : (coupon.value * 10 + '折') }}
							</text>
							<text class="coupon-unit">
								{{ coupon.type === 'discount' ? '元' : '' }}
							</text>
						</view>
						<view class="coupon-right">
							<text class="coupon-name">{{ coupon.name }}</text>
							<text class="coupon-desc">{{ coupon.description }}</text>
							<text class="coupon-time">有效期至 {{ coupon.endTime }}</text>
						</view>
					</view>
					<view class="no-use" @click="noUseCoupon">不使用优惠券</view>
				</scroll-view>
			</view>
		</up-popup>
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
				cartList: [],
				remark: '',
				showCouponPopup: false,
				availableCoupons: [],
				selectedCouponId: null,
				selectedCoupon: null
			}
		},
		computed: {
			totalAmount() {
				return this.cartList.reduce((total, item) => total + item.quantity * item.price, 0)
			},
			discountAmount() {
				if (!this.selectedCoupon) return 0
				
				if (this.selectedCoupon.type === 'discount') {
					return this.selectedCoupon.value
				} else {
					return this.totalAmount * (1 - this.selectedCoupon.value)
				}
			},
			payAmount() {
				return Math.max(0, this.totalAmount - this.discountAmount)
			}
		},
		onShow() {
			this.loadCart()
			if (uni.getStorageSync('token')) {
				this.loadCoupons()
			}
		},
		methods: {
			loadCart() {
				this.cartList = uni.getStorageSync('cartList') || []
			},
			async loadCoupons() {
				if (!uni.getStorageSync('token')) {
					return
				}
				try {
					const res = await this.$api.getAvailableCoupons(this.totalAmount)
					if (res) {
						this.availableCoupons = res
					}
				} catch (e) {
					console.error(e)
				}
			},
			goGoods() {
				uni.switchTab({ url: '/pages/goods/list' })
			},
			decreaseQty(item) {
				if (item.quantity > 1) {
					item.quantity--
					this.saveCart()
				} else {
					this.handleDelete(item.cartId)
				}
			},
			increaseQty(item) {
				if (item.quantity < 99) {
					item.quantity++
					this.saveCart()
				}
			},
			saveCart() {
				uni.setStorageSync('cartList', this.cartList)
			},
			async handleDelete(cartId) {
				const confirmed = await this.$utils.showModal('确定要删除该商品吗？')
				if (confirmed) {
					this.cartList = this.cartList.filter(c => c.cartId !== cartId)
					this.saveCart()
				}
			},
			selectCoupon() {
				if (this.availableCoupons.length > 0) {
					this.showCouponPopup = true
				}
			},
			selectCouponItem(coupon) {
				this.selectedCouponId = coupon.id
				this.selectedCoupon = coupon
				this.showCouponPopup = false
			},
			noUseCoupon() {
				this.selectedCouponId = null
				this.selectedCoupon = null
				this.showCouponPopup = false
			},
			goCheckout() {
				uni.navigateTo({
					url: `/pages/order/checkout?remark=${encodeURIComponent(this.remark)}&couponId=${this.selectedCouponId || ''}`
				})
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
		padding-bottom: 300rpx;
		
		.empty-wrap {
			padding-top: 200rpx;
		}
		
		.cart-content {
			.cart-list {
				background: #FFFFFF;
				margin: 24rpx;
				border-radius: 16rpx;
				overflow: hidden;
				
				.cart-item {
					display: flex;
					padding: 24rpx;
					border-bottom: 1rpx solid #F7F8FA;
					
					&:last-child {
						border-bottom: none;
					}
					
					.goods-image {
						width: 160rpx;
						height: 160rpx;
						border-radius: 12rpx;
						flex-shrink: 0;
					}
					
					.goods-info {
						flex: 1;
						margin-left: 20rpx;
						display: flex;
						flex-direction: column;
						
						.goods-header {
							display: flex;
							align-items: flex-start;
							justify-content: space-between;
							
							.goods-name {
								font-size: 30rpx;
								font-weight: 600;
								color: #303133;
								flex: 1;
							}
							
							.delete-btn {
								.delete-icon {
									font-size: 32rpx;
								}
							}
						}
						
						.goods-specs,
						.goods-toppings {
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
							
							.quantity-control {
								display: flex;
								align-items: center;
								
								.qty-btn {
									width: 48rpx;
									height: 48rpx;
									background: #F7F8FA;
									border-radius: 8rpx;
									display: flex;
									align-items: center;
									justify-content: center;
									
									.qty-icon {
										font-size: 28rpx;
										color: #606266;
									}
								}
								
								.qty-value {
									width: 60rpx;
									text-align: center;
									font-size: 28rpx;
									font-weight: 600;
									color: #303133;
								}
							}
						}
					}
				}
			}
			
			.remark-section,
			.coupon-section {
				background: #FFFFFF;
				margin: 24rpx;
				border-radius: 16rpx;
				padding: 24rpx;
				
				.section-title {
					font-size: 30rpx;
					font-weight: 600;
					color: #303133;
					margin-bottom: 16rpx;
				}
				
				.remark-input {
					width: 100%;
					min-height: 100rpx;
					background: #F7F8FA;
					border-radius: 12rpx;
					padding: 16rpx;
					font-size: 28rpx;
					color: #606266;
				}
				
				.coupon-content {
					display: flex;
					align-items: center;
					justify-content: space-between;
					
					.coupon-text {
						font-size: 28rpx;
						color: #606266;
					}
					
					.arrow {
						font-size: 32rpx;
						color: #C0C4CC;
					}
				}
			}
		}
	}
	
	.footer-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		background: #FFFFFF;
		padding: 20rpx 24rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
		z-index: 100;
		
		.total-info {
			flex: 1;
			
			.total-row {
				display: flex;
				align-items: center;
				justify-content: space-between;
				
				.total-label {
					font-size: 24rpx;
					color: #909399;
				}
				
				.total-value {
					font-size: 26rpx;
					color: #606266;
				}
				
				&.discount {
					.total-value {
						color: #67C23A;
					}
				}
				
				&.final {
					margin-top: 8rpx;
					
					.total-label {
						font-size: 28rpx;
						font-weight: 600;
						color: #303133;
					}
					
					.total-value {
						font-size: 40rpx;
						font-weight: bold;
						color: #E64340;
					}
				}
			}
		}
		
		.checkout-btn {
			width: 220rpx;
			height: 88rpx;
			line-height: 88rpx;
			text-align: center;
			background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
			border-radius: 44rpx;
			font-size: 32rpx;
			color: #FFFFFF;
			font-weight: bold;
			margin-left: 32rpx;
		}
	}
	
	.coupon-popup {
		background: #FFFFFF;
		border-radius: 32rpx 32rpx 0 0;
		max-height: 70vh;
		
		.popup-header {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 32rpx;
			border-bottom: 1rpx solid #F7F8FA;
			
			.popup-title {
				font-size: 34rpx;
				font-weight: bold;
				color: #303133;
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
				}
			}
		}
		
		.coupon-list {
			max-height: 50vh;
			padding: 24rpx;
			
			.no-coupon {
				padding: 80rpx 0;
				text-align: center;
				
				.no-coupon-text {
					font-size: 28rpx;
					color: #909399;
				}
			}
			
			.coupon-item {
				display: flex;
				background: linear-gradient(135deg, #FFF7F0 0%, #FFFFFF 100%);
				border-radius: 16rpx;
				margin-bottom: 20rpx;
				border: 2rpx solid #F5E6D3;
				overflow: hidden;
				
				&.selected {
					border-color: #8B5A2B;
					background: linear-gradient(135deg, #FFE8D4 0%, #FFFFFF 100%);
				}
				
				.coupon-left {
					width: 180rpx;
					background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
					display: flex;
					align-items: center;
					justify-content: center;
					padding: 24rpx 0;
					
					.coupon-value {
						font-size: 48rpx;
						font-weight: bold;
						color: #FFFFFF;
					}
					
					.coupon-unit {
						font-size: 24rpx;
						color: #FFFFFF;
						margin-left: 4rpx;
					}
				}
				
				.coupon-right {
					flex: 1;
					padding: 20rpx;
					
					.coupon-name {
						display: block;
						font-size: 30rpx;
						font-weight: 600;
						color: #303133;
					}
					
					.coupon-desc {
						display: block;
						font-size: 24rpx;
						color: #606266;
						margin-top: 8rpx;
					}
					
					.coupon-time {
						display: block;
						font-size: 22rpx;
						color: #C0C4CC;
						margin-top: 12rpx;
					}
				}
			}
			
			.no-use {
				padding: 32rpx;
				text-align: center;
				font-size: 28rpx;
				color: #909399;
			}
		}
	}
</style>
