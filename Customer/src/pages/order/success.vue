<template>
	<view class="page">
		<view class="success-content">
			<view class="success-icon">✅</view>
			<text class="success-title">支付成功</text>
			<text class="success-subtitle">您的订单已提交成功</text>
			
			<view class="pickup-card">
				<view class="pickup-header">
					<text class="pickup-label">取餐号</text>
					<text class="pickup-type">{{ orderType === 'eat' ? '堂食' : '外带' }}</text>
				</view>
				<view class="pickup-number">{{ pickUpNo }}</view>
				<text class="pickup-tip">请到前台凭取餐号取餐</text>
			</view>
			
			<view class="action-btns">
				<view class="action-btn secondary" @click="goOrderList">查看订单</view>
				<view class="action-btn primary" @click="goHome">继续点单</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				pickUpNo: '',
				orderType: 'eat'
			}
		},
		onLoad(options) {
			if (options.pickUpNo) {
				this.pickUpNo = options.pickUpNo
			}
			if (options.orderType) {
				this.orderType = options.orderType
			}
			
			uni.removeStorageSync('cartList')
		},
		methods: {
			goOrderList() {
				uni.switchTab({ url: '/pages/order/list' })
			},
			goHome() {
				uni.switchTab({ url: '/pages/index/index' })
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: linear-gradient(180deg, #F7F8FA 0%, #FFFFFF 100%);
		display: flex;
		align-items: center;
		justify-content: center;
	}
	
	.success-content {
		width: 100%;
		padding: 0 48rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		
		.success-icon {
			font-size: 160rpx;
		}
		
		.success-title {
			font-size: 40rpx;
			font-weight: bold;
			color: #303133;
			margin-top: 32rpx;
		}
		
		.success-subtitle {
			font-size: 28rpx;
			color: #909399;
			margin-top: 16rpx;
		}
		
		.pickup-card {
			width: 100%;
			background: linear-gradient(135deg, #FFF7F0 0%, #FFFFFF 100%);
			border-radius: 24rpx;
			margin-top: 64rpx;
			padding: 48rpx;
			border: 2rpx solid #F5E6D3;
			text-align: center;
			
			.pickup-header {
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 32rpx;
				
				.pickup-label {
					font-size: 30rpx;
					color: #8B5A2B;
					margin-right: 16rpx;
				}
				
				.pickup-type {
					font-size: 24rpx;
					color: #A67C52;
					background: #FFF0E0;
					padding: 6rpx 20rpx;
					border-radius: 20rpx;
				}
			}
			
			.pickup-number {
				font-size: 120rpx;
				font-weight: bold;
				color: #8B5A2B;
				line-height: 1;
				margin: 24rpx 0;
			}
			
			.pickup-tip {
				font-size: 26rpx;
				color: #909399;
			}
		}
		
		.action-btns {
			display: flex;
			margin-top: 80rpx;
			gap: 32rpx;
			
			.action-btn {
				width: 240rpx;
				height: 88rpx;
				line-height: 88rpx;
				text-align: center;
				border-radius: 44rpx;
				font-size: 30rpx;
				font-weight: bold;
				
				&.secondary {
					background: #FFFFFF;
					color: #8B5A2B;
					border: 2rpx solid #8B5A2B;
				}
				
				&.primary {
					background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
					color: #FFFFFF;
				}
			}
		}
	}
</style>
