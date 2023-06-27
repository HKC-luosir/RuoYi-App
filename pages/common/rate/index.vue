<template>
	<view class="htz-rate-main">
		<template>
			<uni-card>
				<uni-section titleFontSize="18px" title="评分" type="line" style="margin: 0;">
					<div v-for="(item, index) in ratingData" :key="index" class="rate-row" >
						<span>{{ item.rateName }}</span>
						<u-rate 
							v-model="item.rateValue"
							:minCount="0" 
							:active-color="activeColor" 
							:allow-half="allowHalf" />
						<span v-show="item.rateValue !== 0">{{ item.rateValue * 2 }}</span>
					</div>
				</uni-section>
			</uni-card>
		</template>
	</view>
</template>

<script>
	export default {
		name: 'htz-rate',
		props: {
			// 评分添加
			addOrderRate: {
			  type: Function
			},
			// 是否允许半心
			allowHalf: {
				type: Boolean,
				default: true
			},
			// 星星颜色
			activeColor: {
				type: String,
				default: '#ff6a9a'
			},
			// 传入的json数据
			ratingData: {
			  type: Array,
			  default: () => []
			}
			
		},
		data() {
			return {
				
			}
		},
		watch: {
			value(val, oldVal) {
				this.checkedVal = this.value;
			},
		},
		methods: {
			checkItem(index) {
				if (!this.readonly) {
					this.checkedVal = index;
					this.$emit("input", index);
					this.$emit("change", index);
				}
			},
		}
	}
</script>

<style>
	.rate-row {
	  display: flex;
	  align-items: center;
	}
</style>