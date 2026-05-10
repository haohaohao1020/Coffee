<template>
	<view class="nav-bar" :style="{ paddingTop: statusBarHeight + 'px' }">
		<view class="nav-content" :style="{ height: navBarHeight + 'px' }">
			<view v-if="showBack" class="nav-left" @click="handleBack">
				<text class="back-icon">‹</text>
			</view>
			<view v-else class="nav-left-placeholder"></view>
			
			<view class="nav-title">
				<text class="title-text">{{ title }}</text>
			</view>
			
			<view class="nav-right">
				<slot name="right"></slot>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'NavBar',
		props: {
			title: {
				type: String,
				default: ''
			},
			showBack: {
				type: Boolean,
				default: true
			}
		},
		data() {
			return {
				statusBarHeight: 20,
				navBarHeight: 44
			}
		},
		created() {
			const systemInfo = uni.getSystemInfoSync()
			this.statusBarHeight = systemInfo.statusBarHeight || 20
			this.navBarHeight = systemInfo.platform === 'ios' ? 44 : 48
		},
		methods: {
			handleBack() {
				uni.navigateBack()
			}
		}
	}
</script>

<style lang="scss" scoped>
	.nav-bar {
		background: #FFFFFF;
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		z-index: 999;
		
		.nav-content {
			display: flex;
			align-items: center;
			padding: 0 24rpx;
			
			.nav-left,
			.nav-left-placeholder {
				width: 80rpx;
				height: 100%;
				display: flex;
				align-items: center;
			}
			
			.nav-left {
				.back-icon {
					font-size: 48rpx;
					color: #303133;
					font-weight: bold;
				}
			}
			
			.nav-title {
				flex: 1;
				display: flex;
				align-items: center;
				justify-content: center;
				
				.title-text {
					font-size: 34rpx;
					font-weight: 600;
					color: #303133;
				}
			}
			
			.nav-right {
				width: 80rpx;
				height: 100%;
				display: flex;
				align-items: center;
				justify-content: flex-end;
			}
		}
	}
</style>
