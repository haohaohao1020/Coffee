<template>
	<view class="specs-selector">
		<view v-if="goods.specs && Object.keys(goods.specs).length > 0">
			<view v-if="goods.specs.cupSize" class="specs-group">
				<text class="specs-label">杯型</text>
				<view class="specs-options">
					<view 
						v-for="(item, index) in goods.specs.cupSize" 
						:key="index"
						class="specs-item"
						:class="{ active: selectedCupSize === item.name }"
						@click="selectCupSize(item)"
					>
						<text class="specs-name">{{ item.name }}</text>
						<text v-if="item.price > 0" class="specs-price">+¥{{ item.price }}</text>
					</view>
				</view>
			</view>
			
			<view v-if="goods.specs.temperature" class="specs-group">
				<text class="specs-label">温度</text>
				<view class="specs-options">
					<view 
						v-for="(item, index) in goods.specs.temperature" 
						:key="index"
						class="specs-item"
						:class="{ active: selectedTemperature === item.name }"
						@click="selectedTemperature = item.name"
					>
						<text class="specs-name">{{ item.name }}</text>
					</view>
				</view>
			</view>
			
			<view v-if="goods.specs.sweetness" class="specs-group">
				<text class="specs-label">甜度</text>
				<view class="specs-options">
					<view 
						v-for="(item, index) in goods.specs.sweetness" 
						:key="index"
						class="specs-item"
						:class="{ active: selectedSweetness === item.name }"
						@click="selectedSweetness = item.name"
					>
						<text class="specs-name">{{ item.name }}</text>
					</view>
				</view>
			</view>
			
			<view v-if="goods.specs.ice" class="specs-group">
				<text class="specs-label">冰量</text>
				<view class="specs-options">
					<view 
						v-for="(item, index) in goods.specs.ice" 
						:key="index"
						class="specs-item"
						:class="{ active: selectedIce === item.name }"
						@click="selectedIce = item.name"
					>
						<text class="specs-name">{{ item.name }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<view v-if="goods.toppings && goods.toppings.length > 0" class="specs-group">
			<text class="specs-label">加料</text>
			<view class="specs-options">
				<view 
					v-for="item in goods.toppings" 
					:key="item.id"
					class="specs-item"
					:class="{ active: selectedToppings.includes(item.id) }"
					@click="toggleTopping(item)"
				>
					<text class="specs-name">{{ item.name }}</text>
					<text class="specs-price">+¥{{ item.price }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'SpecsSelector',
		props: {
			goods: {
				type: Object,
				required: true
			}
		},
		data() {
			return {
				selectedCupSize: '',
				selectedTemperature: '',
				selectedSweetness: '',
				selectedIce: '',
				selectedToppings: []
			}
		},
		watch: {
			goods: {
				immediate: true,
				handler(val) {
					if (val && val.id) {
						this.initSelections()
						this.$emit('priceChange', this.calculatePrice())
					}
				}
			}
		},
		methods: {
			initSelections() {
				if (this.goods.specs) {
					if (this.goods.specs.cupSize && this.goods.specs.cupSize.length > 0) {
						this.selectedCupSize = this.goods.specs.cupSize[0].name
					}
					if (this.goods.specs.temperature && this.goods.specs.temperature.length > 0) {
						this.selectedTemperature = this.goods.specs.temperature[0].name
					}
					if (this.goods.specs.sweetness && this.goods.specs.sweetness.length > 0) {
						this.selectedSweetness = this.goods.specs.sweetness[0].name
					}
					if (this.goods.specs.ice && this.goods.specs.ice.length > 0) {
						this.selectedIce = this.goods.specs.ice[0].name
					}
				}
				this.selectedToppings = []
			},
			selectCupSize(item) {
				this.selectedCupSize = item.name
				this.$emit('priceChange', this.calculatePrice())
			},
			toggleTopping(item) {
				const index = this.selectedToppings.indexOf(item.id)
				if (index > -1) {
					this.selectedToppings.splice(index, 1)
				} else {
					this.selectedToppings.push(item.id)
				}
				this.$emit('priceChange', this.calculatePrice())
			},
			calculatePrice() {
				let price = this.goods.price
				
				if (this.goods.specs && this.goods.specs.cupSize) {
					const cupSize = this.goods.specs.cupSize.find(c => c.name === this.selectedCupSize)
					if (cupSize && cupSize.price) {
						price += cupSize.price
					}
				}
				
				if (this.goods.toppings) {
					this.goods.toppings.forEach(t => {
						if (this.selectedToppings.includes(t.id)) {
							price += t.price
						}
					})
				}
				
				return price
			},
			getSpecsText() {
				const specs = []
				if (this.selectedCupSize) specs.push(this.selectedCupSize)
				if (this.selectedTemperature) specs.push(this.selectedTemperature)
				if (this.selectedSweetness) specs.push(this.selectedSweetness)
				if (this.selectedIce) specs.push(this.selectedIce)
				return specs.join(' ')
			},
			getToppingsText() {
				if (!this.goods.toppings || this.selectedToppings.length === 0) return ''
				return this.goods.toppings
					.filter(t => this.selectedToppings.includes(t.id))
					.map(t => t.name)
					.join(' ')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.specs-selector {
		.specs-group {
			margin-bottom: 40rpx;
			
			.specs-label {
				display: block;
				font-size: 30rpx;
				font-weight: 600;
				color: #303133;
				margin-bottom: 20rpx;
			}
			
			.specs-options {
				display: flex;
				flex-wrap: wrap;
				gap: 16rpx;
				
				.specs-item {
					display: flex;
					align-items: center;
					padding: 16rpx 28rpx;
					background: #F7F8FA;
					border-radius: 24rpx;
					border: 2rpx solid transparent;
					
					&.active {
						background: #FFF7F0;
						border-color: #8B5A2B;
					}
					
					.specs-name {
						font-size: 28rpx;
						color: #606266;
					}
					
					&.active .specs-name {
						color: #8B5A2B;
						font-weight: 500;
					}
					
					.specs-price {
						font-size: 24rpx;
						color: #E64340;
						margin-left: 8rpx;
					}
				}
			}
		}
	}
</style>
