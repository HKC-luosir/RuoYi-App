<template>
	<view class="work-container">
		<uni-section type="line" :title="!isListCollapsed ? '展开待检测' : '折叠待检测'" @click.native="toggleListCollapse">
			<template v-slot:right>
				{{deviceList.length||0}}
			</template>
		</uni-section>
		<view v-if="isListCollapsed" class="page">
			<!-- 设备条目列表 -->
			<view class="device-list">
				<view v-for="(device, index) in deviceList" :key="index" class="device-card">
					<view class="device-card-header">
						{{ device.deviceQr }}
					</view>
					<view class="device-card-content">
						<text>{{ device.deviceType }}/</text>
						<text>{{ device.deviceBrand }}/</text>
						<text>{{ device.deviceModel }}</text>
						<text>{{ device.deviceFlowStatus }}</text>
						<!-- 可根据实际情况展示更多设备信息 -->
					</view>
				</view>
			</view>
		</view>
		<uni-section type="line" :title="!isListCollapsedForChaixie ? '展开待拆卸' : '折叠待拆卸'"
			@click.native="toggleListCollapseForChaixie" >
			<template v-slot:right>
				{{deviceWaitChaixieList.length||0}}
			</template>
			</uni-section>
		<view v-if="isListCollapsedForChaixie" class="page">
			<!-- 设备条目列表 -->
			<view class="device-list">
				<view v-for="(device, index) in deviceWaitChaixieList" :key="index" class="device-card">
					<view class="device-card-header">
						{{ device.deviceQr }}
					</view>
					<view class="device-card-content">
						<text>{{ device.deviceType }}/</text>
						<text>{{ device.deviceBrand }}/</text>
						<text>{{ device.deviceModel }}</text>
						<text>{{ device.deviceFlowStatus }}</text>
						<!-- 可根据实际情况展示更多设备信息 -->
					</view>
				</view>
			</view>
		</view>
	</view>
</template>


<script>
	import checkUpdate from '@/uni_modules/uni-upgrade-center-app/utils/check-update-nvue'
	import {
		listDetailEx
	} from '@/api/system/detailExSnap';
	import {
		listDeviceDetailSnap
	} from '@/api/system/detailSnap';
	export default {
		data() {
			return {
				methodSelect: "get_devices_from_location",
				deviceList: [],
				deviceWaitChaixieList: [],
				isListCollapsed: false,
				isListCollapsedForChaixie: false
			}
		},
		onPullDownRefresh() {
			//刷新后的效果
			this.selectDevices()
			this.selectDevicesForChaixie()
			uni.stopPullDownRefresh() //刷新数据之后停止刷新效果
		},

		created() {
			checkUpdate()
			this.selectDevices()
			this.selectDevicesForChaixie()
		},
		watch: {
			isListCollapsed: { //普通的watch监听
				handler(newVal, oldVal) {
					if (newVal) {
						this.selectDevices()
					}
				},
			},
			isListCollapsedForChaixie: { //普通的watch监听
				handler(newVal, oldVal) {
					if (newVal) {
						this.selectDevicesForChaixie()
					}
				},
			},
		},
		methods: {

			toggleListCollapseForChaixie() {
				this.isListCollapsedForChaixie = !this.isListCollapsedForChaixie
			},
			toggleListCollapse() {
				this.isListCollapsed = !this.isListCollapsed
			},
			//获取待拆卸的设备
			selectDevicesForChaixie() {
				let q = {}
				q.method = this.methodSelect
				listDeviceDetailSnap(q).then(res => {
					// console.info(res)
					if (res.code === 200) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.deviceWaitChaixieList = res.rows
					}
				})
			},
			//获取待检测的设备
			selectDevices() {
				let q = {}
				q.method = this.methodSelect
				listDetailEx(q).then(res => {
					// console.info(res)
					if (res.code === 200) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.deviceList = res.rows
					}
				})
			}
		}
	}
</script>

<style lang="scss">
	page {
		background-color: #f5f6f7;
	}

	.text {
		text-align: center;
		font-size: 26rpx;
		margin-top: 10rpx;
	}

	.mine-container {
		width: 100%;
		height: 100%;


		.header-section {
			padding: 15px 15px 45px 15px;
			background-color: #3c96f3;
			color: white;

			.login-tip {
				font-size: 18px;
				margin-left: 10px;
			}

			.cu-avatar {
				border: 2px solid #eaeaea;

				.icon {
					font-size: 40px;
				}
			}

			.user-info {
				margin-left: 15px;

				.u_title {
					font-size: 18px;
					line-height: 30px;
				}
			}
		}

		.content-section {
			position: relative;
			top: -50px;

			.mine-actions {
				margin: 15px 15px;
				padding: 20px 0px;
				border-radius: 8px;
				background-color: white;

				.action-item {
					.icon {
						font-size: 28px;
					}

					.text {
						display: block;
						font-size: 13px;
						margin: 8px 0px;
					}
				}
			}
		}
	}

	.content {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.logo {
		height: 200rpx;
		width: 900rpx;
		margin-top: 200rpx;
		margin-left: auto;
		margin-right: auto;
		margin-bottom: 50rpx;
	}

	.page {
		background-color: #f8f8f8;
		padding: 20px;
	}

	.device-list {
		display: flex;
		flex-wrap: wrap;
		gap: 20px;
	}

	.device-card {
		background-color: #fff;
		width: calc(50% - 10px);
		/* 每行显示两列，调整宽度可适应不同屏幕 */
		padding: 20px;
		border: 1px solid #ccc;
		border-radius: 8px;
		box-shadow: 0px 2px 4px rgba(0, 0, 0, 0.1);
	}

	.device-card-header {
		font-size: 8px;
		font-weight: bold;
		margin-bottom: 10px;
		border-bottom: 1px solid #ccc;
	}

	.device-card-content {
		font-size: 12px;
		color: #555;
	}
</style>