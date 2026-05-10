<template>
	<view class="page">
		<view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
			<view class="header-content" :style="{ paddingTop: navBarHeight + 'px' }">
				<view v-if="isLoggedIn" class="user-info">
					<image class="user-avatar" :src="userInfo.avatar" mode="aspectFill"></image>
					<view class="user-detail">
						<view class="user-name-row">
							<text class="user-name">{{ userInfo.nickname }}</text>
							<view class="member-badge">
								<text class="member-icon">{{ userInfo.memberLevelIcon }}</text>
								<text class="member-name">{{ userInfo.memberLevel }}</text>
							</view>
						</view>
						<text class="user-phone">{{ userInfo.phone }}</text>
					</view>
				</view>
				
				<view v-else class="login-prompt" @click="goLogin">
					<view class="avatar-placeholder">
						<text class="avatar-icon">👤</text>
					</view>
					<view class="login-text">
						<text class="login-title">点击登录</text>
						<text class="login-desc">登录后查看更多会员权益</text>
					</view>
				</view>
			</view>
		</view>
		
		<view class="content">
			<view v-if="isLoggedIn" class="stats-card">
				<view class="stats-row">
					<view class="stats-item">
						<text class="stats-value">{{ userInfo.points }}</text>
						<text class="stats-label">积分</text>
					</view>
					<view class="stats-divider"></view>
					<view class="stats-item">
						<text class="stats-value">3</text>
						<text class="stats-label">优惠券</text>
					</view>
					<view class="stats-divider"></view>
					<view class="stats-item">
						<text class="stats-value">{{ userInfo.totalSpent }}</text>
						<text class="stats-label">消费金额</text>
					</view>
				</view>
			</view>
			
			<view class="menu-section">
				<view class="menu-header">
					<text class="menu-title">我的订单</text>
					<view class="menu-more" @click="goOrderList">
						<text class="more-text">全部订单</text>
						<text class="more-arrow">›</text>
					</view>
				</view>
				<view class="order-shortcut">
					<view class="shortcut-item" @click="goOrders('pending')">
						<view class="shortcut-icon-wrap">
							<text class="shortcut-icon">💳</text>
						</view>
						<text class="shortcut-text">待支付</text>
					</view>
					<view class="shortcut-item" @click="goOrders('making')">
						<view class="shortcut-icon-wrap">
							<text class="shortcut-icon">☕</text>
						</view>
						<text class="shortcut-text">制作中</text>
					</view>
					<view class="shortcut-item" @click="goOrders('completed')">
						<view class="shortcut-icon-wrap">
							<text class="shortcut-icon">✅</text>
						</view>
						<text class="shortcut-text">已完成</text>
					</view>
					<view class="shortcut-item" @click="goRecords">
						<view class="shortcut-icon-wrap">
							<text class="shortcut-icon">📋</text>
						</view>
						<text class="shortcut-text">消费记录</text>
					</view>
				</view>
			</view>
			
			<view class="menu-section">
				<view class="menu-list">
					<view class="menu-item" @click="goCoupon">
						<text class="menu-icon">🎫</text>
						<text class="menu-text">我的优惠券</text>
						<text class="menu-arrow">›</text>
					</view>
					<view class="menu-item" @click="goService">
						<text class="menu-icon">💬</text>
						<text class="menu-text">在线客服</text>
						<text class="menu-arrow">›</text>
					</view>
					<view class="menu-item" @click="goService">
						<text class="menu-icon">📍</text>
						<text class="menu-text">取餐/收货记录</text>
						<text class="menu-arrow">›</text>
					</view>
				</view>
			</view>
			
			<view v-if="isLoggedIn" class="logout-section">
				<view class="logout-btn" @click="handleLogout">退出登录</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				statusBarHeight: 20,
				navBarHeight: 44,
				userInfo: {
					avatar: '',
					nickname: '',
					phone: '',
					memberLevel: '',
					memberLevelIcon: '',
					points: 0,
					totalSpent: 0
				}
			}
		},
		computed: {
			isLoggedIn() {
				return !!uni.getStorageSync('token')
			}
		},
		onShow() {
			this.initNavBar()
			this.loadUserInfo()
		},
		methods: {
			initNavBar() {
				const systemInfo = uni.getSystemInfoSync()
				this.statusBarHeight = systemInfo.statusBarHeight || 20
				this.navBarHeight = systemInfo.platform === 'ios' ? 44 : 48
			},
			loadUserInfo() {
				const userInfo = uni.getStorageSync('userInfo')
				if (userInfo) {
					this.userInfo = userInfo
				}
			},
			goLogin() {
				uni.navigateTo({ url: '/pages/mine/login' })
			},
			goOrderList() {
				uni.switchTab({ url: '/pages/order/list' })
			},
			goOrders(status) {
				uni.switchTab({ url: '/pages/order/list' })
			},
			goCoupon() {
				uni.navigateTo({ url: '/pages/mine/coupon' })
			},
			goService() {
				uni.navigateTo({ url: '/pages/mine/service' })
			},
			goRecords() {
				uni.navigateTo({ url: '/pages/mine/records' })
			},
			async handleLogout() {
				const confirmed = await this.$utils.showModal('确定要退出登录吗？')
				if (confirmed) {
					uni.removeStorageSync('token')
					uni.removeStorageSync('userInfo')
					this.userInfo = {
						avatar: '',
						nickname: '',
						phone: '',
						memberLevel: '',
						memberLevelIcon: '',
						points: 0,
						totalSpent: 0
					}
					uni.showToast({ title: '已退出登录', icon: 'success' })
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
	
	.header {
		background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
		padding-bottom: 60rpx;
		
		.header-content {
			padding: 32rpx;
			
			.user-info {
				display: flex;
				align-items: center;
				
				.user-avatar {
					width: 120rpx;
					height: 120rpx;
					border-radius: 50%;
					border: 4rpx solid rgba(255, 255, 255, 0.5);
				}
				
				.user-detail {
					flex: 1;
					margin-left: 24rpx;
					
					.user-name-row {
						display: flex;
						align-items: center;
						
						.user-name {
							font-size: 36rpx;
							font-weight: bold;
							color: #FFFFFF;
						}
						
						.member-badge {
							display: flex;
							align-items: center;
							background: rgba(255, 255, 255, 0.2);
							border-radius: 20rpx;
							padding: 6rpx 16rpx;
							margin-left: 16rpx;
							
							.member-icon {
								font-size: 24rpx;
							}
							
							.member-name {
								font-size: 22rpx;
								color: #FFFFFF;
								margin-left: 6rpx;
							}
						}
					}
					
					.user-phone {
						font-size: 26rpx;
						color: rgba(255, 255, 255, 0.8);
						margin-top: 8rpx;
					}
				}
			}
			
			.login-prompt {
				display: flex;
				align-items: center;
				
				.avatar-placeholder {
					width: 120rpx;
					height: 120rpx;
					border-radius: 50%;
					background: rgba(255, 255, 255, 0.2);
					display: flex;
					align-items: center;
					justify-content: center;
					
					.avatar-icon {
						font-size: 60rpx;
					}
				}
				
				.login-text {
					margin-left: 24rpx;
					
					.login-title {
						display: block;
						font-size: 32rpx;
						font-weight: bold;
						color: #FFFFFF;
					}
					
					.login-desc {
						display: block;
						font-size: 24rpx;
						color: rgba(255, 255, 255, 0.7);
						margin-top: 8rpx;
					}
				}
			}
		}
	}
	
	.content {
		margin-top: -40rpx;
		padding: 0 24rpx 40rpx;
		
		.stats-card {
			background: #FFFFFF;
			border-radius: 16rpx;
			padding: 32rpx;
			margin-bottom: 24rpx;
			
			.stats-row {
				display: flex;
				align-items: center;
				
				.stats-item {
					flex: 1;
					display: flex;
					flex-direction: column;
					align-items: center;
					
					.stats-value {
						font-size: 40rpx;
						font-weight: bold;
						color: #8B5A2B;
					}
					
					.stats-label {
						font-size: 24rpx;
						color: #909399;
						margin-top: 8rpx;
					}
				}
				
				.stats-divider {
					width: 1rpx;
					height: 60rpx;
					background: #F7F8FA;
				}
			}
		}
		
		.menu-section {
			background: #FFFFFF;
			border-radius: 16rpx;
			margin-bottom: 24rpx;
			overflow: hidden;
			
			.menu-header {
				display: flex;
				align-items: center;
				justify-content: space-between;
				padding: 24rpx;
				border-bottom: 1rpx solid #F7F8FA;
				
				.menu-title {
					font-size: 30rpx;
					font-weight: bold;
					color: #303133;
				}
				
				.menu-more {
					display: flex;
					align-items: center;
					
					.more-text {
						font-size: 26rpx;
						color: #909399;
					}
					
					.more-arrow {
						font-size: 28rpx;
						color: #C0C4CC;
						margin-left: 4rpx;
					}
				}
			}
			
			.order-shortcut {
				display: flex;
				padding: 32rpx 0;
				
				.shortcut-item {
					flex: 1;
					display: flex;
					flex-direction: column;
					align-items: center;
					
					.shortcut-icon-wrap {
						width: 80rpx;
						height: 80rpx;
						background: #FFF7F0;
						border-radius: 50%;
						display: flex;
						align-items: center;
						justify-content: center;
						
						.shortcut-icon {
							font-size: 40rpx;
						}
					}
					
					.shortcut-text {
						font-size: 24rpx;
						color: #606266;
						margin-top: 12rpx;
					}
				}
			}
			
			.menu-list {
				.menu-item {
					display: flex;
					align-items: center;
					padding: 28rpx 24rpx;
					
					&:not(:last-child) {
						border-bottom: 1rpx solid #F7F8FA;
					}
					
					.menu-icon {
						font-size: 36rpx;
						margin-right: 20rpx;
					}
					
					.menu-text {
						flex: 1;
						font-size: 30rpx;
						color: #303133;
					}
					
					.menu-arrow {
						font-size: 32rpx;
						color: #C0C4CC;
					}
				}
			}
		}
		
		.logout-section {
			.logout-btn {
				text-align: center;
				padding: 28rpx;
				background: #FFFFFF;
				border-radius: 16rpx;
				font-size: 30rpx;
				color: #E64340;
			}
		}
	}
</style>
