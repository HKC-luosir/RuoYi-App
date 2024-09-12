<template>
	<view class="work-container">

		<!-- 宫格组件 -->
		<uni-section title="工单管理" type="line"></uni-section>
		<view class="grid-body">
			<uni-grid :column="4" :showBorder="false">
				<!-- text来控制角标的数量 -->
				<uni-badge :text="0" absolute="rightTop" :offset="[38, 28]" size="small">
					<uni-grid-item>
						<view @click="handleToNewPage('/pages/work/orderTemp/index')" class="grid-item-box">
							<uni-icons type="calendar" size="30"></uni-icons>
							<text class="text">临时</text>
						</view>
					</uni-grid-item>
				</uni-badge>
				<uni-badge :text="0" absolute="rightTop" :offset="[38, 28]" size="small">
					<uni-grid-item>
						<view @click="handleToNewPage('/pages/work/orderRecycle/index')" class="grid-item-box">
							<uni-icons type="loop" size="30"></uni-icons>
							<text class="text">回收</text>
						</view>
					</uni-grid-item>
				</uni-badge>
				<uni-badge :text="0" absolute="rightTop" :offset="[38, 28]" size="small">
					<uni-grid-item>
						<view @click="handleToNewPage('/pages/work/sortScan/index')" class="grid-item-box">
							<uni-icons type="eye" size="30"></uni-icons>
							<text class="text">分拣</text>
						</view>
					</uni-grid-item>
				</uni-badge>
				<uni-badge :text="0" absolute="rightTop" :offset="[38, 28]" size="small">
					<uni-grid-item>
						<view class="grid-item-box">
							<uni-icons type="checkbox" size="30"></uni-icons>
							<text class="text">复检</text>
						</view>
					</uni-grid-item>
				</uni-badge>
				<uni-badge :text="0" absolute="rightTop" :offset="[38, 28]" size="small">
					<uni-grid-item>
						<view @click="handleToNewPage('/pages/work/orderOutWarehouse/index')" class="grid-item-box">
							<uni-icons type="upload" size="30"></uni-icons>
							<text class="text">出库</text>
						</view>
					</uni-grid-item>
				</uni-badge>
			</uni-grid>
		</view>
		<!-- 宫格组件 -->
		<uni-section title="扫码管理" type="line"></uni-section>
		<view class="grid-body">
			<uni-grid :column="4" :showBorder="false">
				<uni-grid-item>
					<view @click="handleToNewPage('/pages/work/deviceDetailScan/detail')" class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">详情</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view @click="handleToNewPage('/pages/work/firstTestBeforeScan/index')" class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">待检</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view @click="handleToNewPage('/pages/work/firstTestScan/index')" class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">初检</text>
					</view>
				</uni-grid-item>

				<uni-grid-item>
					<view @click="handleToNewPage('/pages/work/chaixieBeforeScan/index')" class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">待拆</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">拆卸</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">销毁</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view @click="handleToNewPage('/pages/work/inWarehouseScan/index')" class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">入库</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">销售</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="scan" size="30"></uni-icons>
						<text class="text">退货</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons @click="handleToNewPage('/pages/work/removehouseScan/index')" type="scan"
							size="30"></uni-icons>
						<text class="text">移库</text>
					</view>
				</uni-grid-item>
			</uni-grid>
		</view>
		<!-- 宫格组件 -->
		<uni-section title="参数管理" type="line"></uni-section>
		<view class="grid-body">
			<uni-grid :column="4" :showBorder="false">
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="shop" size="30"></uni-icons>
						<text class="text">供应商管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="settings" size="30"></uni-icons>
						<text class="text">回收参数</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="list" size="30"></uni-icons>
						<text class="text">型号库</text>
					</view>
				</uni-grid-item>
			</uni-grid>
		</view>

		<!-- 宫格组件 -->
		<uni-section title="系统管理" type="line"></uni-section>
		<view class="grid-body">
			<uni-grid :column="4" :showBorder="false" @change="changeGrid">
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="person-filled" size="30"></uni-icons>
						<text class="text">用户管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="staff-filled" size="30"></uni-icons>
						<text class="text">角色管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="color" size="30"></uni-icons>
						<text class="text">菜单管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="settings-filled" size="30"></uni-icons>
						<text class="text">部门管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="heart-filled" size="30"></uni-icons>
						<text class="text">岗位管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="bars" size="30"></uni-icons>
						<text class="text">字典管理</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="gear-filled" size="30"></uni-icons>
						<text class="text">参数设置</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="chat-filled" size="30"></uni-icons>
						<text class="text">通知公告</text>
					</view>
				</uni-grid-item>
				<uni-grid-item>
					<view class="grid-item-box">
						<uni-icons type="wallet-filled" size="30"></uni-icons>
						<text class="text">日志管理</text>
					</view>
				</uni-grid-item>
			</uni-grid>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				current: 0,
				swiperDotIndex: 0,
				data: [{
						image: '/static/images/banner/banner02.jpg'
					},
					{
						image: '/static/images/banner/banner03.jpg'
					}
				]
			}
		},
		created() {
			this.getImages()
		},
		methods: {
			getImages() {

			},
			// 前往新的页面
			handleToNewPage(newPage) {
				this.$tab.navigateTo(newPage)
			},
			clickBannerItem(item) {
				console.info(item)
			},
			changeSwiper(e) {
				this.current = e.detail.current
			},
			changeGrid(e) {
				this.$modal.showToast('模块建设中~')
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
		font-size: 14px;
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
</style>