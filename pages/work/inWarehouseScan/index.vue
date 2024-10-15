<template>
	<view class="container">
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="deviceInfo.deviceQr" @blur="confirm" :focus="qrFocus"
					placeholder="请输入或扫描二维码" />
				<uni-icons type="scan" size="20" @click="scanQRCode"></uni-icons>
			</view>
		</view>
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="device.location" @blur="confirmLocation" placeholder="请输入或扫描货位" />
				<uni-icons type="scan" size="20" @click="scanLocation"></uni-icons>
			</view>
		</view>
		<view class="input-section" v-if="!ifOnlyOne">
			<view class="input-item">
				<input class="input-now" v-model="device.workOrderId" @click="handleSelectOrder" placeholder="请选择工单号" />
			</view>
		</view>
		<!-- 
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="device.newContainQr" @blur="confirmContainQr" placeholder="请输入或扫描货位" />
				<uni-icons type="scan" size="20" @click="scanLocation"></uni-icons>
			</view>
		</view> -->
		<view class="btn-section" v-if="ifOnlyOne">
			<view class="action-btn">
				<button @click="inWarehouse" class="login-btn cu-btn block bg-blue lg round">入库</button>
			</view>
		</view>
		<view class="btn-section" v-if="!ifOnlyOne">
			<view class="action-btn">
				<button @click="handleContainerHouse" class="login-btn cu-btn block bg-blue lg round">入库</button>
			</view>
		</view>

		<uni-section title="设备信息" type="line" v-if="ifOnlyOne">
			<uni-list>
				<uni-list-item title="SN" :rightText="deviceInfo.deviceSn" />
				<uni-list-item title="资产编号" :rightText="deviceInfo.deviceAn" />
				<uni-list-item title="可再利用" :rightText="deviceModelLib.ifReuse?'是':deviceModelLib.ifReuse===false?'否':'未知'"/>
				
				<uni-list-item title="流向状态" :rightText="deviceInfo.deviceFlowStatus" />
				<uni-list-item title="设备型号"
					:rightText="deviceInfo.deviceType+'/'+deviceInfo.deviceBrand+'/'+deviceInfo.deviceModel" />
				<uni-list-item title="设备状态" :rightText="deviceInfo.deviceStatus" />
				<uni-list-item title="货位" :rightText="deviceInfo.location" />
				<uni-list-item title="备注" :rightText="deviceInfo.remark" />
			</uni-list>
		</uni-section>
		<uni-section title="工单信息" type="line" v-if="ifOnlyOne">
			<uni-list>
				<uni-list-item title="回收工单" :rightText="deviceInfo.workOrderId" />
			</uni-list>
		</uni-section>
		<uni-section title="设备信息" type="line" v-if="!ifOnlyOne">
			<u-collapse>
				<view v-for="(item, index) in containerList" :key="index">
					<u-swipe-action>
						<u-swipe-action-item :options="optionsDelete" @click="handleDelDevice(index)">
							<view class="swipe-action u-border-top u-border-bottom">
								<view class="swipe-action__content">
									<view class="swipe-action__content__text">
										<u-collapse-item :title="`${item.containerQr} / ${item.deviceModel}`">
											<uni-list>
												<uni-list-item title="设备型号"
													:rightText="item.deviceType+'/'+item.deviceBrand +'/'+ item.deviceModel" />
												<uni-list-item title="单位" :rightText="item.unit" />
												<uni-list-item title="实际数量" :rightText="item.originalCount" />
												<u-input placeholder="请填写实际入库数量" v-model="item.count" type="number"
													@change="validateCount(item)">
													<u-text text="实际入库数量:" slot="prefix" margin="0 3px 0 0"
														type="tips"></u-text>
												</u-input>
												<!-- <uni-list-item title="备注" :rightText="item.remark" /> -->
											</uni-list>
										</u-collapse-item>
									</view>
								</view>
							</view>
						</u-swipe-action-item>
					</u-swipe-action>
				</view>
			</u-collapse>
		</uni-section>
		<uni-section title="类别" type="line">
			<view class="device-count">
				<view v-for="(item, index) in deviceTypeList" :key="index">
					<view class="device-item">
						<span>{{item.deviceType}}</span>
						<span>{{item.countType || 0}}/{{item.sumCountType || 0}}</span>
					</view>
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
		listDetailSo,
		getDetailSo,
		addDetailSo,
		updateDetailSo,
		delDetailSo
	} from '@/api/system/detailSo';

	import {
		addContainerOperate,
		addContainerOperateBatch
	} from '@/api/system/containerOperate';
	import {
		listOrderDeviceTypeCount,
		updateOrderDeviceTypeCount
	} from '@/api/system/orderDeviceTypeCount';
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils';
	import {
		listLocation
	} from '@/api/system/location';
	import {
		getModelLibrary
	} from '@/api/system/modelLibrary';

	import upload from '@/utils/upload.js';
	import {
		listContainer
	} from '@/api/system/container';
	export default {
		data() {
			return {
				deviceModelLib: {},
				optionsDelete: [{
					text: '删除',
					style: {
						backgroundColor: '#f56c6c'
					}
				}],
				ifOnlyOne: true, //是否是一物一码
				qrFocus: true,
				snFocus: false,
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
			// 获取选择设备返回的参数
			otherFun(item) {
				if (item) {
					console.info(item)
					this.device.workOrderId = item.value
				}
			},
			handleSelectOrder() {
				this.$tab.navigateTo(`/pages/work/inWarehouseScan/selectWorkOrder?deviceQr=`+this.deviceInfo.deviceQr);
			},
			// 删除入库设备
			handleDelDevice(index) {
				this.$modal.confirm('确定删除该设备吗').then(() => {
					this.containerList.splice(index, 1);
					// this.handleChangeType()
				})
			},
			// 容器码设备入库
			handleContainerHouse() {
				if (!this.device.location) {
					this.$modal.msg("输入或扫描货位");
					return
				}
				if (!this.containerParams.containerQr) {
					this.$modal.msg("输入或扫描二维码");
					return
				}
				if (!this.device.workOrderId) {
					this.$modal.msg("请输入工单号");
					return
				}
				let workOrderId = this.device.workOrderId
				let containerList1 = []
				containerList1 = this.containerList.map((item) => ({
					...item,
					containerQrOld: item.containerQr,
					containerQr: this.device.location,
					operatePhase: "入库",
					operate: "增加",
					orderId: this.device.workOrderId,
					method: "io_success"
				}));
				addContainerOperateBatch(containerList1).then((res) => {
					if (res.code === 200) {
						this.$modal.msg("入库成功");
						this.reset()
						this.deviceTypeList = []
						this.device.workOrderId = ''
						this.device.location = ''
						this.ifOnlyOne = true
						// this.getDeviceList(workOrderId)
					} else {
						this.$modal.msg(res.msg);
					}
				})
			},
			getDeviceList(workOrderId) {
				let q = {}
				q.workOrderId = workOrderId
				q.deviceFlowStatus = "已入库"
				q.operatePhase = "入库"
				getStatistics(q).then(res => {
					this.deviceTypeList = res.rows
				})
			},
			// 监听数量的变化
			validateCount(item) {
				if (item.count > item.originalCount) {
					this.$modal.msg("输入的数量不能大于实际数量");
				}
			},
			//货位是焦方法
			confirmLocation(e) {
				if (e.detail.value) {
					let location = e.detail.value.trim().toUpperCase(); // 去除空格并转换为大写
					this.device.location = location
					listLocation().then(res => {
						if (res.code === 200) {
							let los = res.data.filter(item => item.code === location)
							// console.info(los)
							if (!los || los.lenght < 0) {
								uni.showModal({
									title: '错误',
									content: '请输入正确的货位号',
									showCancel: false,
									success: function(res) {
										if (res.confirm) {
											console.log('用户点击确定');
										}
									}
								});
								this.device.location = ""
							}
						}
					})
				}
			},
			// 二维码确定
			confirm(e) {
				this.qrFocus = false
				if (e.detail.value) {
					let deviceQr = e.detail.value.trim().toUpperCase(); // 去除空格并转换为大写
					this.deviceInfo.deviceQr = deviceQr
					// 判断容器码
					if (deviceQr.startsWith('CINO-C')) {
						this.ifOnlyOne = false
						this.containerParams.containerQr = deviceQr
						this.getContainerList()
					} else {
						this.getDeviceDetail(deviceQr)
					}
				}
			},
			// 输入工单号
			confirmWorkOrderId(e) {
				if (e.detail.value) {
					this.device.workOrderId = e.detail.value
					this.getDeviceList(this.device.workOrderId)
				}
			},
			// 查询容器码数据
			getContainerList() {
				let d = {}
				d.containerQr = this.containerParams.containerQr
				d.pageSize = 1000
				d.pageNum = 0
				d.ifSale = false
				listContainer(d).then((res) => {
					this.containerList = res.rows
					this.containerList.forEach(item => {
						item.originalCount = item.count
					})
				})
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
						this.getModel(res.data.deviceModelId)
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
			//查询型号库
			getModel(modelId) {

				getModelLibrary(modelId).then(res => {
					if (res.code === 200) {
						this.deviceModelLib = res.data
					}

				})
			},
			//入库的方法
			inWarehouse() {
				if (!this.deviceInfo.deviceQr) {
					this.$modal.msg("该二维码无数据");
					return
				}
				if (!this.device.location) {
					this.$modal.msg("该货位号无数据");
					return
				}
				let da = {}
				da.method = "io_success"
				da.deviceQr = this.deviceInfo.deviceQr.trim().toUpperCase();
				da.workOrderId = this.deviceInfo.workOrderId
				da.location = this.device.location.trim().toUpperCase();
				da.count = 1
				updateDetail(da).then(res => {
					if (res.code === 200) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.reset()
						this.getDeviceList(da.workOrderId)
					}
				})

			},
			//扫描货位码
			scanLocation() {
				uni.scanCode({
					success: (res) => {
						let scanlocation = res.result.trim(); // 去除空格
						this.device.location = scanlocation
						this.confirmLocation()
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