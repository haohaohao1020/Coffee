<template>
	<view class="page">
		<view class="header">
			<view class="logo-section">
				<view class="logo-icon">☕</view>
				<text class="brand-name">咖啡时光</text>
				<text class="brand-slogan">品味生活，享受时光</text>
			</view>
		</view>

		<view class="content">
			<view class="form-card">
				<view class="form-title">
					<text class="title-text">手机号登录</text>
					<text class="title-desc">登录后可使用会员权益</text>
				</view>

				<view class="form-item">
					<view class="input-label">
						<text class="label-icon">📱</text>
						<text class="label-text">手机号码</text>
					</view>
					<view class="input-wrap">
						<input 
							class="input-box" 
							type="number" 
							maxlength="11" 
							placeholder="请输入手机号" 
							v-model="phone"
							placeholder-class="input-placeholder"
						/>
					</view>
				</view>

				<view class="form-item">
					<view class="input-label">
						<text class="label-icon">🔐</text>
						<text class="label-text">验证码</text>
					</view>
					<view class="input-wrap code-wrap">
						<input 
							class="input-box" 
							type="number" 
							maxlength="6" 
							placeholder="请输入验证码" 
							v-model="code"
							placeholder-class="input-placeholder"
						/>
						<view 
							class="code-btn" 
							:class="{ disabled: countdown > 0 }"
							@click="sendCode"
						>
							<text v-if="countdown > 0">{{ countdown }}s后重试</text>
							<text v-else>获取验证码</text>
						</view>
					</view>
				</view>

				<view class="login-btn" @click="handleLogin">
					<text class="login-btn-text">登录</text>
				</view>

				<view class="agreement">
					<view class="checkbox-wrap" @click="toggleAgree">
						<view class="checkbox" :class="{ checked: agreed }">
							<text v-if="agreed" class="check-icon">✓</text>
						</view>
						<text class="agreement-text">
							我已阅读并同意
							<text class="agreement-link">《用户协议》</text>
							和
							<text class="agreement-link">《隐私政策》</text>
						</text>
					</view>
				</view>
			</view>

			<view class="tips-section">
				<text class="tips-title">登录即享权益</text>
				<view class="tips-list">
					<view class="tips-item">
						<text class="tips-icon">🎁</text>
						<text class="tips-text">新人专享优惠券</text>
					</view>
					<view class="tips-item">
						<text class="tips-icon">⭐</text>
						<text class="tips-text">消费积分累计</text>
					</view>
					<view class="tips-item">
						<text class="tips-icon">💎</text>
						<text class="tips-text">会员专属折扣</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				phone: '',
				code: '',
				agreed: false,
				countdown: 0,
				timer: null
			}
		},
		onUnload() {
			if (this.timer) {
				clearInterval(this.timer)
			}
		},
		methods: {
			toggleAgree() {
				this.agreed = !this.agreed
			},
			async sendCode() {
				if (this.countdown > 0) return
				if (!this.phone || this.phone.length !== 11) {
					this.$utils.showToast('请输入正确的手机号')
					return
				}
				try {
					await this.$api.sendCode(this.phone)
					this.$utils.showToast('验证码已发送', 'success')
					this.startCountdown()
				} catch (e) {
					this.$utils.showToast('发送失败，请重试')
				}
			},
			startCountdown() {
				this.countdown = 60
				this.timer = setInterval(() => {
					this.countdown--
					if (this.countdown <= 0) {
						clearInterval(this.timer)
						this.timer = null
					}
				}, 1000)
			},
			async handleLogin() {
				if (!this.phone || this.phone.length !== 11) {
					this.$utils.showToast('请输入正确的手机号')
					return
				}
				if (!this.code || this.code.length < 4) {
					this.$utils.showToast('请输入验证码')
					return
				}
				if (!this.agreed) {
					this.$utils.showToast('请先同意用户协议')
					return
				}
				try {
					const res = await this.$api.login(this.phone, this.code)
					uni.setStorageSync('token', res.token)
					uni.setStorageSync('userInfo', res.userInfo)
					this.$utils.showToast('登录成功', 'success')
					setTimeout(() => {
						uni.navigateBack()
					}, 1000)
				} catch (e) {
					this.$utils.showToast('登录失败，请重试')
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: linear-gradient(180deg, #8B5A2B 0%, #A67C52 40%, #F7F8FA 40%);
	}

	.header {
		padding: 80rpx 32rpx 60rpx;

		.logo-section {
			display: flex;
			flex-direction: column;
			align-items: center;

			.logo-icon {
				font-size: 80rpx;
				margin-bottom: 20rpx;
			}

			.brand-name {
				font-size: 44rpx;
				font-weight: bold;
				color: #FFFFFF;
				letter-spacing: 4rpx;
			}

			.brand-slogan {
				font-size: 26rpx;
				color: rgba(255, 255, 255, 0.8);
				margin-top: 12rpx;
			}
		}
	}

	.content {
		padding: 0 32rpx;

		.form-card {
			background: #FFFFFF;
			border-radius: 20rpx;
			padding: 48rpx 32rpx;
			box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);

			.form-title {
				margin-bottom: 48rpx;

				.title-text {
					display: block;
					font-size: 36rpx;
					font-weight: bold;
					color: #303133;
				}

				.title-desc {
					display: block;
					font-size: 26rpx;
					color: #909399;
					margin-top: 12rpx;
				}
			}

			.form-item {
				margin-bottom: 32rpx;

				.input-label {
					display: flex;
					align-items: center;
					margin-bottom: 16rpx;

					.label-icon {
						font-size: 28rpx;
						margin-right: 8rpx;
					}

					.label-text {
						font-size: 28rpx;
						color: #606266;
					}
				}

				.input-wrap {
					background: #F7F8FA;
					border-radius: 12rpx;
					padding: 0 24rpx;

					.input-box {
						height: 96rpx;
						font-size: 30rpx;
						color: #303133;
					}

					.input-placeholder {
						color: #C0C4CC;
					}

					&.code-wrap {
						display: flex;
						align-items: center;

						.input-box {
							flex: 1;
						}

						.code-btn {
							padding: 0 24rpx;
							height: 64rpx;
							line-height: 64rpx;
							background: #FFF7F0;
							border-radius: 8rpx;
							font-size: 26rpx;
							color: #8B5A2B;
							white-space: nowrap;

							&.disabled {
								background: #F7F8FA;
								color: #C0C4CC;
							}
						}
					}
				}
			}

			.login-btn {
				margin-top: 40rpx;
				height: 96rpx;
				line-height: 96rpx;
				background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
				border-radius: 48rpx;
				text-align: center;

				.login-btn-text {
					font-size: 32rpx;
					font-weight: bold;
					color: #FFFFFF;
					letter-spacing: 4rpx;
				}
			}

			.agreement {
				margin-top: 32rpx;

				.checkbox-wrap {
					display: flex;
					align-items: flex-start;

					.checkbox {
						width: 36rpx;
						height: 36rpx;
						border: 2rpx solid #DCDFE6;
						border-radius: 6rpx;
						display: flex;
						align-items: center;
						justify-content: center;
						margin-right: 12rpx;
						flex-shrink: 0;
						margin-top: 4rpx;

						&.checked {
							background: #8B5A2B;
							border-color: #8B5A2B;

							.check-icon {
								font-size: 24rpx;
								color: #FFFFFF;
							}
						}
					}

					.agreement-text {
						font-size: 24rpx;
						color: #909399;
						line-height: 1.6;

						.agreement-link {
							color: #8B5A2B;
						}
					}
				}
			}
		}

		.tips-section {
			margin-top: 48rpx;

			.tips-title {
				display: block;
				text-align: center;
				font-size: 26rpx;
				color: #909399;
				margin-bottom: 24rpx;
			}

			.tips-list {
				display: flex;
				justify-content: center;

				.tips-item {
					display: flex;
					flex-direction: column;
					align-items: center;
					margin: 0 32rpx;

					.tips-icon {
						font-size: 44rpx;
						margin-bottom: 12rpx;
					}

					.tips-text {
						font-size: 24rpx;
						color: #606266;
					}
				}
			}
		}
	}
</style>
