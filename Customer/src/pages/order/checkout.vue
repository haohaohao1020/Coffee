<template>
	<view class="page">
		<NavBar title="确认订单"></NavBar>
		
		<scroll-view scroll-y class="content" :style="{ paddingTop: navBarHeight + 'px' }">
			<view class="order-type-section">
				<view class="section-title">取餐方式</view>
				<view class="order-type-list">
					<view 
						class="order-type-item"
						:class="{ active: orderType === 'eat' }"
						@click="orderType = 'eat'"
					>
						<text class="type-icon">🏪</text>
						<view class="type-info">
							<text class="type-name">堂食</text>
							<text class="type-desc">店内用餐</text>
						</view>
						<view class="radio" :class="{ checked: orderType === 'eat' }"></view>
					</view>
					<view 
						class="order-type-item"
						:class="{ active: orderType === 'takeaway' }"
						@click="orderType = 'takeaway'"
					>
						<text class="type-icon">📦</text>
						<view class="type-info">
							<text class="type-name">外带</text>
							<text class="type-desc">打包带走</text>
						</view>
						<view class="radio" :class="{ checked: orderType === 'takeaway' }"></view>
					</view>
				</view>
			</view>
			
			<view class="phone-section">
				<view class="section-title">联系电话</view>
				<view class="phone-input-wrap">
					<input 
						class="phone-input"
						v-model="phone"
						type="number"
						placeholder="请输入手机号"
						maxlength="11"
					/>
				</view>
			</view>
			
			<view class="goods-section">
				<view class="section-header">
					<text class="section-title">商品清单</text>
					<text class="goods-count">共{{ cartList.length }}件</text>
				</view>
				<view class="goods-list">
					<view 
						v-for="item in cartList" 
						:key="item.cartId"
						class="goods-item"
					>
						<image class="goods-image" :src="item.image" mode="aspectFill"></image>
						<view class="goods-info">
							<text class="goods-name">{{ item.name }}</text>
							<text class="goods-specs" v-if="item.specs">{{ item.specs }}</text>
							<text class="goods-toppings" v-if="item.toppings">加料：{{ item.toppings }}</text>
							<view class="goods-footer">
								<text class="goods-price">¥{{ item.price }}</text>
								<text class="goods-qty">×{{ item.quantity }}</text>
							</view>
						</view>
					</view>
				</view>
			</view>
			
			<view v-if="remark" class="remark-section">
				<view class="section-title">订单备注</view>
				<text class="remark-text">{{ remark }}</text>
			</view>
			
			<view class="price-section">
				<view class="price-row">
					<text class="price-label">商品金额</text>
					<text class="price-value">¥{{ totalAmount.toFixed(2) }}</text>
				</view>
				<view class="price-row" v-if="selectedCoupon">
					<text class="price-label">优惠券优惠</text>
					<text class="price-value discount">-¥{{ discountAmount.toFixed(2) }}</text>
				</view>
				<view class="price-row total">
					<text class="price-label">实付金额</text>
					<text class="price-value">¥{{ payAmount.toFixed(2) }}</text>
				</view>
			</view>
			
			<view class="bottom-space"></view>
		</scroll-view>
		
		<view class="footer-bar safe-area-bottom">
			<view class="pay-methods">
				<view 
					class="pay-method-item"
					:class="{ active: payMethod === 'wechat' }"
					@click="payMethod = 'wechat'"
				>
					<text class="pay-icon">💚</text>
					<text class="pay-name">微信支付</text>
					<view class="radio" :class="{ checked: payMethod === 'wechat' }"></view>
				</view>
				<view 
					class="pay-method-item"
					:class="{ active: payMethod === 'alipay' }"
					@click="payMethod = 'alipay'"
				>
					<text class="pay-icon">💙</text>
					<text class="pay-name">支付宝</text>
					<view class="radio" :class="{ checked: payMethod === 'alipay' }"></view>
				</view>
			</view>
			<view class="pay-btn-wrap">
				<view class="pay-info">
					<text class="pay-label">实付</text>
					<text class="pay-amount">¥{{ payAmount.toFixed(2) }}</text>
				</view>
				<view class="pay-btn" @click="handlePay">立即支付</view>
			</view>
		</view>
	</view>
</template>

<script>
	import NavBar from '@/components/NavBar/NavBar.vue'
	
	export default {
		components: {
			NavBar
		},
		data() {
			return {
				navBarHeight: 88,
				orderType: 'eat',
				phone: '',
				remark: '',
				cartList: [],
				selectedCoupon: null,
				payMethod: 'wechat'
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
				}
				return this.totalAmount * (1 - this.selectedCoupon.value)
			},
			payAmount() {
				return Math.max(0, this.totalAmount - this.discountAmount)
			}
		},
		onLoad(options) {
			const systemInfo = uni.getSystemInfoSync()
			const statusBarHeight = systemInfo.statusBarHeight || 20
			const navHeight = systemInfo.platform === 'ios' ? 44 : 48
			this.navBarHeight = statusBarHeight + navHeight
			
			if (options.remark) {
				this.remark = decodeURIComponent(options.remark)
			}
			if (options.couponId) {
				this.loadCoupon(Number(options.couponId))
			}
			this.loadCart()
		},
		methods: {
			loadCart() {
				this.cartList = uni.getStorageSync('cartList') || []
			},
			async loadCoupon(couponId) {
				try {
					const res = await this.$api.getCoupons()
					if (res) {
						this.selectedCoupon = res.find(c => c.id === couponId)
					}
				} catch (e) {
					console.error(e)
				}
			},
			async handlePay() {
				if (!/^1\d{10}$/.test(this.phone)) {
					uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
					return
				}
				
				uni.showLoading({ title: '支付中...', mask: true })
				
				try {
					const orderData = {
						orderType: this.orderType,
						phone: this.phone,
						remark: this.remark,
						items: this.cartList,
						couponId: this.selectedCoupon ? this.selectedCoupon.id : null
					}
					
					const createRes = await this.$api.createOrder(orderData)
					if (createRes && createRes.id) {
						const payRes = await this.$api.payOrder(createRes.id, this.payMethod)
						if (payRes) {
							uni.hideLoading()
							uni.setStorageSync('cartList', [])
							uni.redirectTo({
								url: `/pages/order/success?pickUpNo=${payRes.pickUpNo}&orderType=${this.orderType}`
							})
						}
					}
				} catch (e) {
					uni.hideLoading()
					console.error(e)
					uni.showToast({ title: '支付失败，请重试', icon: 'none' })
				}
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
		height: calc(100vh - 280rpx);
		
		.order-type-section,
		.phone-section,
		.goods-section,
		.remark-section,
		.price-section {
			background: #FFFFFF;
			margin: 20rpx;
			border-radius: 16rpx;
			padding: 24rpx;
		}
		
		.section-title {
			font-size: 30rpx;
			font-weight: 600;
			color: #303133;
			margin-bottom: 20rpx;
		}
		
		.order-type-list {
			.order-type-item {
				display: flex;
				align-items: center;
				padding: 24rpx;
				border: 2rpx solid #F7F8FA;
				border-radius: 12rpx;
				margin-bottom: 16rpx;
				
				&.active {
					border-color: #8B5A2B;
					background: #FFF7F0;
				}
				
				&:last-child {
					margin-bottom: 0;
				}
				
				.type-icon {
					font-size: 48rpx;
				}
				
				.type-info {
					flex: 1;
					margin-left: 20rpx;
					
					.type-name {
						display: block;
						font-size: 30rpx;
						font-weight: 600;
						color: #303133;
					}
					
					.type-desc {
						display: block;
						font-size: 24rpx;
						color: #909399;
						margin-top: 4rpx;
					}
				}
				
				.radio {
					width: 36rpx;
					height: 36rpx;
					border: 2rpx solid #DCDFE6;
					border-radius: 50%;
					
					&.checked {
						border-color: #8B5A2B;
						background: #8B5A2B;
						position: relative;
						
						&::after {
							content: '';
							position: absolute;
							top: 50%;
							left: 50%;
							transform: translate(-50%, -50%);
							width: 16rpx;
							height: 16rpx;
							background: #FFFFFF;
							border-radius: 50%;
						}
					}
				}
			}
		}
		
		.phone-input-wrap {
			background: #F7F8FA;
			border-radius: 12rpx;
			padding: 20rpx 24rpx;
			
			.phone-input {
				font-size: 30rpx;
				color: #303133;
			}
		}
		
		.goods-section {
			.section-header {
				display: flex;
				align-items: center;
				justify-content: space-between;
				margin-bottom: 20rpx;
				
				.section-title {
					margin-bottom: 0;
				}
				
				.goods-count {
					font-size: 26rpx;
					color: #909399;
				}
			}
			
			.goods-list {
				.goods-item {
					display: flex;
					padding: 20rpx 0;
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
						
						.goods-specs,
						.goods-toppings {
							display: block;
							font-size: 24rpx;
							color: #909399;
							margin-top: 6rpx;
						}
						
						.goods-footer {
							display: flex;
							align-items: center;
							justify-content: space-between;
							margin-top: 12rpx;
							
							.goods-price {
								font-size: 30rpx;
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
		}
		
		.remark-section {
			.remark-text {
				font-size: 28rpx;
				color: #606266;
				line-height: 1.6;
			}
		}
		
		.price-section {
			.price-row {
				display: flex;
				align-items: center;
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
					margin-top: 8rpx;
					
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
		
		.bottom-space {
			height: 40rpx;
		}
	}
	
	.footer-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		background: #FFFFFF;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.08);
		z-index: 100;
		
		.pay-methods {
			padding: 20rpx 24rpx;
			border-bottom: 1rpx solid #F7F8FA;
			
			.pay-method-item {
				display: flex;
				align-items: center;
				padding: 20rpx 0;
				
				.pay-icon {
					font-size: 40rpx;
				}
				
				.pay-name {
					flex: 1;
					margin-left: 16rpx;
					font-size: 28rpx;
					color: #303133;
				}
				
				.radio {
					width: 36rpx;
					height: 36rpx;
					border: 2rpx solid #DCDFE6;
					border-radius: 50%;
					
					&.checked {
						border-color: #8B5A2B;
						background: #8B5A2B;
						position: relative;
						
						&::after {
							content: '';
							position: absolute;
							top: 50%;
							left: 50%;
							transform: translate(-50%, -50%);
							width: 16rpx;
							height: 16rpx;
							background: #FFFFFF;
							border-radius: 50%;
						}
					}
				}
			}
		}
		
		.pay-btn-wrap {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 20rpx 24rpx;
			
			.pay-info {
				display: flex;
				align-items: baseline;
				
				.pay-label {
					font-size: 26rpx;
					color: #606266;
				}
				
				.pay-amount {
					font-size: 44rpx;
					font-weight: bold;
					color: #E64340;
					margin-left: 8rpx;
				}
			}
			
			.pay-btn {
				width: 240rpx;
				height: 88rpx;
				line-height: 88rpx;
				text-align: center;
				background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
				border-radius: 44rpx;
				font-size: 32rpx;
				color: #FFFFFF;
				font-weight: bold;
			}
		}
	}
</style>
