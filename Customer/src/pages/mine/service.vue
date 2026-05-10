<template>
	<view class="page">
		<view class="contact-section">
			<view class="contact-card">
				<view class="contact-icon">
					<text class="icon-text">☕</text>
				</view>
				<view class="contact-info">
					<text class="contact-title">咖啡时光客服</text>
					<text class="contact-desc">为您提供优质的服务体验</text>
					<text class="contact-time">服务时间：08:00 - 22:00</text>
				</view>
			</view>
		</view>

		<view class="quick-actions">
			<view class="action-card" @click="callPhone">
				<view class="action-icon-wrap phone">
					<text class="action-icon">📞</text>
				</view>
				<text class="action-text">电话客服</text>
				<text class="action-desc">400-888-8888</text>
			</view>
			<view class="action-card" @click="goFeedback">
				<view class="action-icon-wrap feedback">
					<text class="action-icon">💬</text>
				</view>
				<text class="action-text">意见反馈</text>
				<text class="action-desc">提交您的建议</text>
			</view>
			<view class="action-card" @click="goStore">
				<view class="action-icon-wrap store">
					<text class="action-icon">📍</text>
				</view>
				<text class="action-text">门店查询</text>
				<text class="action-desc">查看附近门店</text>
			</view>
			<view class="action-card" @click="goHelp">
				<view class="action-icon-wrap help">
					<text class="action-icon">❓</text>
				</view>
				<text class="action-text">帮助中心</text>
				<text class="action-desc">常见问题解答</text>
			</view>
		</view>

		<view class="faq-section">
			<view class="section-header">
				<text class="section-title">常见问题</text>
			</view>

			<view class="faq-list">
				<view 
					class="faq-item" 
					v-for="(item, index) in faqList" 
					:key="index"
					@click="toggleFaq(index)"
				>
					<view class="faq-header">
						<text class="faq-question">{{ item.question }}</text>
						<text class="faq-arrow" :class="{ expanded: item.expanded }">›</text>
					</view>
					<view class="faq-answer" v-show="item.expanded">
						<text class="answer-text">{{ item.answer }}</text>
					</view>
				</view>
			</view>
		</view>

		<view class="bottom-info">
			<text class="info-text">如需其他帮助，请致电客服热线</text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				faqList: [
					{
						question: '如何申请退款？',
						answer: '您可以在订单详情页点击"申请退款"按钮，填写退款原因后提交。客服会在24小时内审核处理。已完成订单需在30天内申请退款。',
						expanded: false
					},
					{
						question: '优惠券如何使用？',
						answer: '在结算页面，系统会自动显示可用的优惠券，您可以选择其中一张使用。每张优惠券仅限使用一次，且不可与其他优惠叠加。',
						expanded: false
					},
					{
						question: '积分如何获得和使用？',
						answer: '消费1元可获得1积分，积分可在后续订单中抵扣现金（100积分=1元）。积分有效期为一年，过期自动清零。',
						expanded: false
					},
					{
						question: '可以修改订单信息吗？',
						answer: '订单支付后，如需修改规格、备注等信息，请尽快联系门店电话或在制作状态前联系客服。已开始制作的订单暂不支持修改。',
						expanded: false
					},
					{
						question: '如何获取取餐号？',
						answer: '支付成功后，系统会自动生成取餐号，您可以在订单详情页查看。门店制作完成后，也会通过消息通知您取餐。',
						expanded: false
					}
				]
			}
		},
		methods: {
			toggleFaq(index) {
				this.faqList[index].expanded = !this.faqList[index].expanded
			},
			callPhone() {
				uni.makePhoneCall({
					phoneNumber: '4008888888',
					fail: () => {
						this.$utils.showToast('拨打电话失败')
					}
				})
			},
			goFeedback() {
				this.$utils.showToast('功能开发中，敬请期待')
			},
			goStore() {
				uni.switchTab({ url: '/pages/index/index' })
			},
			goHelp() {
				this.$utils.showToast('功能开发中，敬请期待')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		min-height: 100vh;
		background: #F7F8FA;
		padding-bottom: 40rpx;
	}

	.contact-section {
		padding: 32rpx;

		.contact-card {
			background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
			border-radius: 20rpx;
			padding: 32rpx;
			display: flex;
			align-items: center;

			.contact-icon {
				width: 100rpx;
				height: 100rpx;
				background: rgba(255, 255, 255, 0.2);
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;

				.icon-text {
					font-size: 50rpx;
				}
			}

			.contact-info {
				flex: 1;
				margin-left: 24rpx;

				.contact-title {
					display: block;
					font-size: 32rpx;
					font-weight: bold;
					color: #FFFFFF;
				}

				.contact-desc {
					display: block;
					font-size: 24rpx;
					color: rgba(255, 255, 255, 0.9);
					margin-top: 8rpx;
				}

				.contact-time {
					display: block;
					font-size: 22rpx;
					color: rgba(255, 255, 255, 0.7);
					margin-top: 12rpx;
				}
			}
		}
	}

	.quick-actions {
		padding: 0 32rpx;
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;

		.action-card {
			width: 48%;
			background: #FFFFFF;
			border-radius: 16rpx;
			padding: 32rpx 24rpx;
			margin-bottom: 24rpx;
			display: flex;
			flex-direction: column;
			align-items: center;

			.action-icon-wrap {
				width: 80rpx;
				height: 80rpx;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 16rpx;

				&.phone {
					background: #E8F5E9;
				}

				&.feedback {
					background: #FFF3E0;
				}

				&.store {
					background: #E3F2FD;
				}

				&.help {
					background: #F3E5F5;
				}

				.action-icon {
					font-size: 40rpx;
				}
			}

			.action-text {
				font-size: 28rpx;
				font-weight: bold;
				color: #303133;
			}

			.action-desc {
				font-size: 22rpx;
				color: #909399;
				margin-top: 6rpx;
			}
		}
	}

	.faq-section {
		padding: 32rpx;

		.section-header {
			margin-bottom: 24rpx;

			.section-title {
				font-size: 32rpx;
				font-weight: bold;
				color: #303133;
			}
		}

		.faq-list {
			background: #FFFFFF;
			border-radius: 16rpx;
			overflow: hidden;

			.faq-item {
				padding: 28rpx 24rpx;

				&:not(:last-child) {
					border-bottom: 1rpx solid #F7F8FA;
				}

				.faq-header {
					display: flex;
					justify-content: space-between;
					align-items: center;

					.faq-question {
						flex: 1;
						font-size: 28rpx;
						color: #303133;
					}

					.faq-arrow {
						font-size: 32rpx;
						color: #C0C4CC;
						transition: transform 0.3s;

						&.expanded {
							transform: rotate(90deg);
						}
					}
				}

				.faq-answer {
					margin-top: 16rpx;
					padding-top: 16rpx;
					border-top: 1rpx solid #F7F8FA;

					.answer-text {
						font-size: 26rpx;
						color: #606266;
						line-height: 1.8;
					}
				}
			}
		}
	}

	.bottom-info {
		padding: 40rpx 32rpx;
		text-align: center;

		.info-text {
			font-size: 24rpx;
			color: #C0C4CC;
		}
	}
</style>
