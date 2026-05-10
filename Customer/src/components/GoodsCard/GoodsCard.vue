<template>
	<view class="goods-card" @click="handleClick">
		<view class="goods-image-wrap">
			<image class="goods-image" :src="goods.image" mode="aspectFill"></image>
			<view v-if="goods.isHot" class="tag hot-tag">热销</view>
			<view v-if="goods.isNew" class="tag new-tag">新品</view>
			<view v-if="goods.status === 0" class="sold-out-mask">
				<text class="sold-out-text">售罄</text>
			</view>
		</view>
		<view class="goods-info">
			<text class="goods-name">{{ goods.name }}</text>
			<text class="goods-desc">{{ goods.description }}</text>
			<view class="goods-meta">
				<text class="sales">已售{{ goods.sales }}</text>
			</view>
			<view class="goods-bottom">
				<view class="price-wrap">
					<text class="price">¥{{ goods.price }}</text>
					<text v-if="goods.originalPrice" class="original-price">¥{{ goods.originalPrice }}</text>
				</view>
				<view v-if="goods.status === 1" class="add-btn" @click.stop="handleAdd">
					<text class="add-icon">+</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'GoodsCard',
		props: {
			goods: {
				type: Object,
				required: true
			}
		},
		methods: {
			handleClick() {
				if (this.goods.status === 0) return
				uni.navigateTo({
					url: `/pages/goods/detail?id=${this.goods.id}`
				})
			},
			handleAdd() {
				if (this.goods.status === 0) return
				this.$emit('add', this.goods)
			}
		}
	}
</script>

<style lang="scss" scoped>
	.goods-card {
		background: #FFFFFF;
		border-radius: 16rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 20rpx rgba(139, 90, 43, 0.08);
		
		.goods-image-wrap {
			position: relative;
			width: 100%;
			height: 280rpx;
			
			.goods-image {
				width: 100%;
				height: 100%;
			}
			
			.tag {
				position: absolute;
				top: 16rpx;
				left: 16rpx;
				padding: 4rpx 12rpx;
				border-radius: 6rpx;
				font-size: 22rpx;
				color: #FFFFFF;
				
				&.hot-tag {
					background: linear-gradient(135deg, #FF6B6B 0%, #E64340 100%);
				}
				
				&.new-tag {
					background: linear-gradient(135deg, #4ECDC4 0%, #44A08D 100%);
					left: auto;
					right: 16rpx;
				}
			}
			
			.sold-out-mask {
				position: absolute;
				top: 0;
				left: 0;
				right: 0;
				bottom: 0;
				background: rgba(0, 0, 0, 0.4);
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
			padding: 20rpx;
			
			.goods-name {
				display: block;
				font-size: 30rpx;
				font-weight: 600;
				color: #303133;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
			}
			
			.goods-desc {
				display: block;
				font-size: 24rpx;
				color: #909399;
				margin-top: 8rpx;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
			}
			
			.goods-meta {
				margin-top: 12rpx;
				
				.sales {
					font-size: 22rpx;
					color: #C0C4CC;
				}
			}
			
			.goods-bottom {
				display: flex;
				align-items: center;
				justify-content: space-between;
				margin-top: 16rpx;
				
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
						margin-left: 8rpx;
					}
				}
				
				.add-btn {
					width: 48rpx;
					height: 48rpx;
					background: linear-gradient(135deg, #8B5A2B 0%, #A67C52 100%);
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					
					.add-icon {
						font-size: 32rpx;
						color: #FFFFFF;
						font-weight: bold;
						line-height: 1;
					}
				}
			}
		}
	}
</style>
