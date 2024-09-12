<template>
	<view class="container">
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="deviceForm.location" @tap="handleSelectLocation" border="false"
					:show-action="false" placeholder="选择检测员" />
			</view>
		</view>
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="deviceInfo.deviceQr" @blur="confirm" :focus="qrFocus"
					placeholder="请输入或扫描二维码" />
				<uni-icons type="scan" size="20" @click="scanQRCode"></uni-icons>
			</view>
		</view>

		<view class="btn-section">
			<view class="action-btn">
				<button @click="addToWaitTest" class="login-btn cu-btn block bg-blue lg round">加入待检测</button>
			</view>
		</view>

		<uni-section title="设备信息" type="line" titleFontSize="16px">
			<uni-list>
				<uni-list-item title="SN" :rightText="deviceInfo.deviceSn" />
				<uni-list-item title="资产编号" :rightText="deviceInfo.deviceAn" />
				<uni-list-item title="设备型号"
					:rightText="deviceInfo.deviceType+'/'+deviceInfo.deviceBrand+'/'+deviceInfo.deviceModel" />
				<uni-list-item title="流向状态" :rightText="deviceInfo.deviceFlowStatus" />
				<uni-list-item title="设备状态" :rightText="deviceInfo.deviceStatus" />
				<uni-list-item title="货位" :rightText="deviceInfo.location" />
				<uni-list-item title="备注" :rightText="deviceInfo.remark" />
			</uni-list>
		</uni-section>
		<uni-section title="工单信息" type="line" titleFontSize="16px">
			<uni-list>
				<uni-list-item title="回收工单" :rightText="deviceInfo.workOrderId" />
			</uni-list>
		</uni-section>
		<uni-section title="设备数" type="line">
			<view class="device-count">
					<view class="device-item">
						<span>{{deviceCount}}</span>
					
					</view>
			</view>
		</uni-section>
	</view>
</template>
<script>
	import request from '@/utils/request';
	import {
		updateOrder,
		getOrder,
		listOrder
	} from '@/api/system/order';
	import {
		listDetail,
		getDetail,
		addDetail,
		updateDetail,
		delDetail,
		getStatistics,
		allDetail
	} from '@/api/system/detail';
	import {
		listDetailEx,
		addBeforeTest
	} from '@/api/system/detailExSnap';
	import {
		listOrderDeviceTypeCount,
		updateOrderDeviceTypeCount
	} from '@/api/system/orderDeviceTypeCount';
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils';
	export default {
		data() {
			return {
				optionsDelete: [{
					text: '删除',
					style: {
						backgroundColor: '#f56c6c'
					}
				}],
				qrFocus: true,
				snFocus: false,
				deviceCount: 0,
				deviceTypeList: [], //设备类型列表
				showEditDialog: false, // 控制编辑弹出框显示
				isListCollapsed: true, // 初始状态为折叠
				workOrderId: undefined,
				task: {},
				nowImages: { //现场打卡照片
					workOrderId: '',
					mediaType: "10",
					mediaName: '现场照片',
					fileUrls: []
				},
				dispatchPhotos: [],
				nowPhotos: [],
				allPhotos: [],
				deviceForm: {}, //选择检测员传递的数据
				deviceInfo: {
					deviceQr: "",
					deviceSn: "",
					deviceAn: "",
					deviceModelId: "",

				},
				device: {
					location: "",
					workOrderId: ""
				},
				containerParams: {},
				containerList: [], //容器码设备
			}
		},
		onLoad(options) {

		},
		methods: {
			// 跳转选取检测员
			handleSelectLocation() {
				this.$tab.navigateTo(`/pages/work/sortScan/selectdevice/selectdevice`);
			},

			getDeviceList() {
				let q = {}
				q.method='get_devices_from_location'
				q.deviceFlowStatus = '待检测'
				listDetailEx(q).then(res => {
					this.deviceCount = res.total
				})
			},
			// 二维码确定
			confirm(e) {
				if (e.detail.value) {
					let deviceQr = e.detail.value.trim().toUpperCase(); // 去除空格并转换为大写
					this.deviceInfo.deviceQr = deviceQr

					this.getDeviceDetail(deviceQr)
				}

			},
			reset() {
				this.deviceInfo = {
					deviceQr: "",
					deviceSn: "",
					deviceAn: ""
				}
				this.containerParams = {
					containerQr: null,
					orderId: null,
					deviceModelId: null
				}
				this.containerList = []
			},


			// 展开和折叠
			toggleListCollapse() {
				this.isListCollapsed = !this.isListCollapsed;
			},
			// 查看大图
			viewPhoto(photoUrl) {
				uni.previewImage({
					current: photoUrl,
					urls: this.allPhotos
				});
			},


			// 格式化时间
			toFormatTime(date) {
				if (date === null || date === undefined) {
					date = "2024-03-14 00:00:00";
				}
				return formatTime(parseDate(date));
			},
			// 获取详情
			getOrderDetail(workOrderId) {
				getOrder(workOrderId).then(res => {
					if (res.code === 200) {
						this.task = res.data;
						let dphotos = res.data.workOrderMediaVos;
						dphotos.forEach((d) => {
							this.allPhotos = d.fileUrl;
							if (d.mediaType === '2') {
								this.dispatchPhotos.push(d.fileUrl);
							}
						});
					}
				});
			},
			getDeviceDetail(deviceQr) {
				if (!deviceQr.trim().toUpperCase().startsWith("CINO-R-")) {
					uni.showModal({
						title: '错误',
						content: '请检查二维码是否合法',
						showCancel: false,
						success: function(res) {
							if (res.confirm) {
								console.log('用户点击确定');
							}
						}
					});
					return;
				}
				getDetail(deviceQr).then(res => {
					if (res.code === 200 && res.data) {
						this.deviceInfo = res.data;
						this.getDeviceList(res.data.workOrderId)
					} else {
						uni.showModal({
							title: '错误',
							content: '请检查二维码是否存在数据',
							showCancel: false,
							success: function(res) {
								if (res.confirm) {
									console.log('用户点击确定');
								}
							}
						});
					}

				})
			},
			//加入代检测
			addToWaitTest() {
				if (!this.deviceInfo.deviceQr) {
					this.$modal.msg("该二维码无数据");
					return
				}
				if(this.deviceInfo.dviceSn === undefined || this.deviceInfo.deviceSn === '' ){
					this.deviceInfo.deviceSn = 'NA'
				}
				addBeforeTest(this.deviceInfo).then(res => {
					if (res.code === 200 ) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.getDeviceDetail(this.deviceInfo.deviceQr)
					}
				})

			},
			// 扫描二维码操作
			scanQRCode() {
				uni.scanCode({
					success: (res) => {
						let deviceQr = res.result.trim(); // 去除空格
						this.deviceInfo.deviceQr = deviceQr
						this.$forceUpdate(); // 强制更新组件
						// 判断是一物一码还是容器码
						if (deviceQr.startsWith('CINO-C')) {
							this.ifOnlyOne = false
							this.containerParams.containerQr = deviceQr
							this.getContainerList()
						} else {
							this.getDeviceDetail(deviceQr)
						}
					}
				})
			},

		}
	}
</script>
<style lang="scss" scoped>
	.page {
		background-color: #f8f8f8;
	}

	.input-section {
		padding: 5px 20px;
		background-color: #ffffff;
	}

	.input-item {
		display: flex;
		align-items: center;
	}

	.input-now {
		width: 100%;
	}

	.example-body {
		padding: 10px;
		padding-top: 0;
	}

	.dispatch-photos {
		display: flex;
		flex-wrap: wrap;
	}

	.dispatch-photo {
		width: 100px; // Adjust as needed
		height: 100px; // Adjust as needed
		margin: 5rpx; // Adjust as needed
		object-fit: cover;
		cursor: pointer;
	}

	.header-item {
		flex: 1;
		font-size: 16px;
		color: #333;
	}

	.left-align {
		text-align: left;
	}

	.right-align {
		text-align: right;
	}

	// 设备列表样式
	.device-list {
		margin-top: 10px;
	}

	// 调整按钮样式
	.button-box {
		display: flex;
		justify-content: space-around;
		margin-top: 20px;
	}

	.login-btn {
		margin: 10rpx 0rpx;
		height: 45px;
	}

	.btn-section {
		margin: 5px 0;
		padding: 10px;
		background-color: #ffffff;
		box-shadow: 0px -2px 4px rgba(0, 0, 0, 0.1);
	}

	.device-count {
		display: flex;
		margin: 10px 0;
		flex-flow: row wrap;
		align-content: flex-start;
		justify-content: flex-start;

		>view {
			box-sizing: border-box;
			flex: 0 0 33%;
			text-align: center;
		}
	}

	.device-item {
		font-size: 12px;
		display: flex;
		align-items: center;
		flex-direction: column;
	}
</style>