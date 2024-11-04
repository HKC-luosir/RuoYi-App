<template>
	<view class="work-container">
		<!-- 搜索框 -->
		<uni-search-bar @confirm="search" :focus="true" v-model="searchValue" @blur="blur" @focus="focus"
			@input="debouncedInput" @cancel="cancel" @clear="clear">
		</uni-search-bar>
		<!-- 轮播图 -->
		<uni-swiper-dot class="uni-swiper-dot-box" :info="data" :current="current" field="content">
			<swiper class="swiper-box" :current="swiperDotIndex" @change="changeSwiper">
				<swiper-item v-for="(item, index) in data" :key="index">
					<view class="swiper-item" @click="clickBannerItem(item)">
						<image :src="item.image" mode="aspectFill" :draggable="false" />
					</view>
				</swiper-item>
			</swiper>
		</uni-swiper-dot>
		<scroll-view>
			<uni-grid :column=2>
				<uni-grid-item v-for="(item ,index) in goodsList" :key="index">
					<view class="item-goods" @click="goToProduct(item.productId)">
						{{item.name}}
						<view>
							价格: {{item.price}}
							<view>
								<image class="img" :src="item.imageUrl"></image>
							</view>
						</view>

					</view>
				</uni-grid-item>

			</uni-grid>
		</scroll-view>

	</view>
</template>
import { getGood } from '@/api/system/user'
<script>
	import {
		getGood,
		getGoodByName
	} from '../api/system/user'
	export default {
		data() {
			return {
				debouncedInput: null, // 用于存储防抖后的输入函数
				current: 0,
				swiperDotIndex: 0,
				searchValue: '',
				goodsList: [],
				data: [{
						image: '/static/images/banner/banner01.jpg'
					},
					{
						image: '/static/images/banner/banner02.jpg'
					},
					{
						image: '/static/images/banner/banner03.jpg'
					}
				],
			};
		},
		mounted() {
			// 初始化防抖后的函数
			this.debouncedInput = this.debounce(this.input, 1000); // 300ms 的延迟
			this.debouncedInput();
			this.startAutoScroll();
		},
		created() {
			this.goodLoad()
		},
		methods: {
			// 密码登录
			async goodLoad() {
				getGood().then(res => {
					console.log(res)
					this.goodsList = res.rows
				})
			},
			clear() {
				this.goodsList = []; // 清空商品列表
			},
			changeSwiper() {

			},
			search() {

			},
			blur() {

			},
			focus() {

			},
			startAutoScroll() {
				this.autoScrollInterval = setInterval(() => {
					this.swiperDotIndex = (this.swiperDotIndex + 1) % this.data.length;
				}, 3000); // 每3秒滚动一次
			},
			stopAutoScroll() {
				clearInterval(this.autoScrollInterval);
			},
			changeSwiper(event) {
				this.swiperDotIndex = event.detail.current;
				this.stopAutoScroll();
				this.startAutoScroll(); // 用户交互后重新开始自动滚动
			}

			,
			debounce(fn, delay) {
				// console.log(delay)
				let timeout;
				return function(...args) {
					const context = this;
					clearTimeout(timeout);
					timeout = setTimeout(() => {
						console.log("Executing debounced function"); // 调试日志
						fn.apply(context, args);
					}, delay);
				};
			},
			input() {
				// console.log("输入", this.searchValue);
				let queryData = {
					name: this.searchValue
				}
				getGoodByName(queryData).then((res) => {
					console.log("请求", res);
					this.goodsList = res.rows;
				})
			},

			// 点击商品进行跳转  根据商品Id
			goToProduct(productId) {
				console.log("商品ID", productId);
				uni.navigateTo({
					url: '/pages/product/index?productId=' + productId,

				});
			}
		}
	}
</script>

<style lang="scss">
	/* #ifndef APP-NVUE */
	page {
		display: flex;
		flex-direction: column;
		box-sizing: border-box;
		background-color: #fff;
		min-height: 100%;
		height: auto;
	}

	view {
		font-size: 15px;
		line-height: inherit;
	}

	/* #endif */

	.text {
		text-align: center;
		font-size: 26rpx;
		margin-top: 10rpx;
	}

	.grid-item-box {
		flex: 1;
		/* #ifndef APP-NVUE */
		display: flex;
		/* #endif */
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 15px 0;
	}

	.uni-margin-wrap {
		width: 690rpx;
		width: 100%;
		;
	}

	.img {
		width: 150px;
		height: 130px;
	}

	.swiper {
		height: 300rpx;
	}

	.swiper-box {
		height: 150px;
	}

	.swiper-item {
		/* #ifndef APP-NVUE */
		display: flex;
		/* #endif */
		flex-direction: column;
		justify-content: center;
		align-items: center;
		color: #fff;
		height: 300rpx;
		line-height: 300rpx;
	}

	@media screen and (min-width: 500px) {
		.uni-swiper-dot-box {
			width: 400px;
			/* #ifndef APP-NVUE */
			margin: 0 auto;
			/* #endif */
			margin-top: 8px;
		}

		.image {
			width: 100%;
		}
	}


	.item-goods {
		margin-top: 20px;
		align-items: center;
		text-align: center;
	}
</style>
