<template>
	<view class="empty-state">
		<image class="empty-image" :src="image" mode="aspectFit"></image>
		<text class="empty-text">{{ text }}</text>
		<up-button 
			v-if="showButton" 
			:type="buttonType" 
			:text="buttonText"
			@click="handleClick"
			customStyle="margin-top: 40rpx; width: 240rpx;"
		></up-button>
	</view>
</template>

<script>
	export default {
		name: 'EmptyState',
		props: {
			image: {
				type: String,
				default: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20empty%20cart%20illustration%20minimalist%20warm%20brown%20tones&image_size=square'
			},
			text: {
				type: String,
				default: '暂无数据'
			},
			showButton: {
				type: Boolean,
				default: false
			},
			buttonText: {
				type: String,
				default: '去逛逛'
			},
			buttonType: {
				type: String,
				default: 'primary'
			}
		},
		methods: {
			handleClick() {
				this.$emit('click')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 100rpx 40rpx;
		
		.empty-image {
			width: 280rpx;
			height: 280rpx;
		}
		
		.empty-text {
			font-size: 28rpx;
			color: #909399;
			margin-top: 30rpx;
		}
	}
</style>
