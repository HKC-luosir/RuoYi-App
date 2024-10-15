<template>
	<view class="container">
		<uni-list>
			<!-- 点击展开折叠的按钮 -->
			<uni-section type="line" :title="isListCollapsed ? '展开基础信息' : '折叠基础信息'"
				@click.native="toggleListCollapse" />

			<uni-list v-if="!isListCollapsed">
				<uni-list-item title="回收工单" :rightText="task.workOrderId" />
				<uni-list-item title="客户" :rightText="task.customerCompanyName" />
				<uni-list-item title="备注" :rightText="task.dispWorkOrderRemark" />
				<uni-list-item title="检测要求" :rightText="getRequestRightText('testDeviceRequest')" />
				<uni-list-item title="检测数据" :rightText="getRequestRightText('testDataDestroyType')" />
			</uni-list>
		</uni-list>

		<uni-section title="类别" type="line">
			<view class="device-count">
				<view v-for="(item, index) in deviceTypeList" :key="index">
					<view class="device-item">
						<span>{{item.deviceType}}</span>
						<span>{{item.countType || 0}}</span>
					</view>
				</view>
			</view>
		</uni-section>


		<uni-section title="操作" type="line">
			<view class="input-section">
				<!-- 快速扫描开关 -->
				<view class="input-item">
					<input class="input-now" disabled="disabled" placeholder="快扫扫描" />
					<switch v-model="quickScanEnabled" @change="handleQuickScanChange" />
				</view>
			</view>
			<view class="input-section">
				<view class="input-item">
					<input class="input-now" v-model="deviceForm.deviceModel" @tap="handleSelectDevice" border="false"
						:show-action="false" placeholder="选择设备" />
				</view>
			</view>

			<view class="input-section">
				<view class="input-item">
					<input class="input-now" v-model="deviceInfo.location" placeholder="请输入或扫描货位码" />
					<uni-icons type="scan" size="20" @click="scanLocationCode"></uni-icons>
				</view>
			</view>
			<view class="input-section">
				<view class="input-item">
					<input class="input-now" v-model="deviceInfo.deviceQr" @blur="confirm" :focus="qrFocus"
						placeholder="请输入或扫描二维码" />
					<uni-icons type="scan" size="20" @click="scanQRCode"></uni-icons>
				</view>
			</view>
			<view class="input-section" v-if="ifOnlyOne">
				<view class="input-item">
					<input class="input-now" v-model="deviceInfo.deviceSn" :focus="snFocus" placeholder="请输入或扫描序列号" />
					<uni-icons type="scan" size="20" @click="scanSnCode"></uni-icons>
				</view>
			</view>
			<view class="input-section" v-if="ifOnlyOne">
				<view class="input-item">
					<input class="input-now" v-model="deviceInfo.deviceAn" placeholder="请输入或扫描资产编号" />
					<uni-icons type="scan" size="20" @click="scanAnCode"></uni-icons>
				</view>
			</view>

			<view class="input-section" v-if="ifOnlyOne" style="padding: 0 16px;">
				<view class="input-item">
					<uni-data-select
					class="input-now section-quality"
					placeholder="请选择成色"
					      v-model="deviceInfo.deviceCondition"
					      :localdata="allCondition"
					    ></uni-data-select>
				</view>
			</view>

			<view class="input-section" v-if="!ifOnlyOne">
				<view class="input-item">
					<input class="input-now" v-model="containerParams.count" placeholder="请输入数量" />
				</view>
			</view>
			<view class="input-section">
				<view class="input-item">
					<input class="input-now" v-model="deviceInfo.remark" placeholder="请输入备注" />
				</view>
			</view>
		</uni-section>
		<view class="btn-section">
			<view class="action-btn" v-if="ifOnlyOne">
				<button @click="saveChanges" class="login-btn cu-btn block bg-blue lg round">提交</button>
			</view>
			<view class="action-btn" v-if="!ifOnlyOne">
				<button @click="saveContainerChanges" class="login-btn cu-btn block bg-blue lg round">提交</button>
			</view>
		</view>
	</view>
</template>
<script>
	import request from '@/utils/request';
	import {
		updateOrder,
		getOrder
	} from '@/api/system/order';
	import {
		getDicts
	} from '@/api/system/dict/data';
	import {
		listDetail,
		getDetail,
		addDetail,
		updateDetail,
		delDetail,
		getStatistics
	} from '@/api/system/detail';
	import {
		addContainerOperate
	} from '@/api/system/containerOperate';
	import {
		listOrderDeviceTypeCount,
		updateOrderDeviceTypeCount
	} from '@/api/system/orderDeviceTypeCount';
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils';
	import upload from '@/utils/upload.js';
	export default {
		data() {
			return {
				allCondition: [],
				quickScanEnabled: false, // 控制快扫扫描的开关状态  
				ifOnlyOne: true,
				qrFocus: true,
				snFocus: false,
				deviceForm: {}, //选择设备传递的数据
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
					location: "",
					deviceCondition: ""
				},
				containerParams: {}
			}
		},
		onLoad(options) {
			// 解析参数  
			this.getOrderDetail(options.workOrderId);
			this.workOrderId = options.workOrderId;
			this.getAllCondition('device_condition')

		},
		created() {
			this.getDeviceList(this.workOrderId)
		},
		methods: {
			getAllCondition(dictType) {
				getDicts(dictType).then(res => {
					if (res.code === 200) {
						res.data.forEach(r => {
							let condition = {}
							condition.text = r.dictLabel
							condition.value = r.dictValue
							console.info(r)
							this.allCondition.push(condition)
						})
					}
				})
			},
			// 处理快扫扫描开关变化  
			handleQuickScanChange(value) {
				console.log('快扫扫描开关状态:', value);
				this.quickScanEnabled = !this.quickScanEnabled
				// 在这里实现快扫扫描的逻辑，比如改变扫描方式等  
			},
			// 新增容器码设备
			saveContainerChanges() {
				this.containerParams.deviceModelId = this.deviceForm.deviceModelId
				this.containerParams.unit = this.deviceForm.unit
				this.containerParams.orderId = this.workOrderId,
					this.containerParams.operate = "增加"
				this.containerParams.operatePhase = this.task.workOrderStatus
				this.containerParams.operatePhaseId = this.task.workOrderStatusId
				addContainerOperate(this.containerParams).then(res => {
					if (res.code === 200) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.getDeviceList()
						this.reset()
					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				})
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
					} else {

						if (this.quickScanEnabled) {
							this.saveChanges()
						}
						this.snFocus = true
					}
				}

			},

			reset() {
				let locationt = this.deviceInfo.location
				let deviceConditiont = this.deviceInfo.deviceCondition
				this.deviceInfo = {
					deviceQr: "",
					deviceSn: "",
					deviceAn: "",
					location: locationt,
					deviceCondition: deviceConditiont
				}
				this.containerParams = {
					containerQr: null,
					orderId: null,
					deviceModelId: null
				}
				this.ifOnlyOne = true
				this.qrFocus = true
			},
			// 获取选择设备返回的参数
			otherFun(item) {
				if (item) {
					this.deviceForm = item
				}
			},
			getDeviceList(workOrderId) {
				if (workOrderId === undefined || workOrderId == null) {
					workOrderId = this.workOrderId
				}
				let q = {}
				q.workOrderId = workOrderId
				q.deviceFlowStatus = "已分拣"
				q.operatePhase = "分拣中-分拣"
				getStatistics(q).then(res => {
					this.deviceTypeList = res.rows
				})
			},
			saveChanges() {
				// 新增设备
				this.deviceInfo.deviceModelId = this.deviceForm.deviceModelId
				if (!this.deviceInfo.deviceQr) {
					uni.showToast({
						title: "请填写二维码",
						icon: 'none'
					})
					return
				}
				if (!this.deviceInfo.deviceModelId) {
					uni.showToast({
						title: "请选择设备类型",
						icon: 'none'
					});
					return;
				}
				if (!this.deviceInfo.location) {
					uni.showToast({
						title: "请扫描或输入货位号",
						icon: 'none'
					});
					return;
				}
				this.deviceInfo.workOrderId = this.workOrderId,
					this.deviceInfo.deviceFlowStatus = "已分拣",

					getDetail(this.deviceInfo.deviceQr).then((res) => {
						if (res.data) {
							const self = this; // 保存当前对象的引用
							uni.showModal({
								title: '该设备已经存在，是否要更改',
								success: function(res) {
									if (res.confirm) {
										// 新增设备
										addDetail(self.deviceInfo)
											.then(res => {
												if (res.code === 200) {
													uni.showToast({
														title: res.msg,
														icon: 'none'
													})
													self.getDeviceList()
													self.reset()
												} else if (res.msg.trim().toLowerCase() ===
													"数据库中已存在该记录，请联系管理员确认") {
													uni.showToast({
														title: "此设备已经添加过，不允许重复添加",
														icon: 'none'
													})
													self.reset()
												} else {
													uni.showToast({
														title: "请扫描正确的二维码",
														icon: 'none'
													})
													self.reset()
												}
											})

									}
								}
							})
						} else {
							const self = this;
							// 新增设备
							addDetail(self.deviceInfo).then(res => {
								if (res.code === 200) {
									uni.showToast({
										title: res.msg,
										icon: 'none'
									})
									self.getDeviceList()
									self.reset()
								} else if (res.msg.trim().toLowerCase() === "数据库中已存在该记录，请联系管理员确认") {
									uni.showToast({
										title: "此设备已经添加过，不允许重复添加",
										icon: 'none'
									})
									self.reset()
								} else {
									uni.showToast({
										title: "请扫描正确的二维码",
										icon: 'none'
									})
									self.reset()
								}
							})

						}
					})
			},

			// 展开和折叠
			toggleListCollapse() {
				this.isListCollapsed = !this.isListCollapsed;
			},
			getRequestRightText(requestType) {
				let remark = ' ';
				if (requestType === 'testDeviceRequest') {
					if (this.task.testDeviceRequest != undefined) {
						this.task.testDeviceRequest.forEach((r) => {
							remark += (r.remark + " ");
						});
					}
					remark += (this.task.testDeviceRequestOther === null ? '' : this.task.testDeviceRequestOther);
				} else if (requestType === 'testDataDestroyType') {
					if (this.task.testDataDestroyType != undefined) {
						this.task.testDataDestroyType.forEach((r) => {
							remark += (r.remark + " ");
						});
					}
					remark += (this.task.testDataDestroyTypeOther === null ? '' : this.task
						.testDataDestroyTypeOther);
				}
				return ((remark.trim() === undefined) || (remark.trim() === null)) ? '' : remark.trim();
			},
			// 查看大图
			viewPhoto(photoUrl) {
				uni.previewImage({
					current: photoUrl,
					urls: this.allPhotos
				});
			},
			// 前往新的页面
			handleToNewPage(newPage) {
				this.$tab.navigateTo(newPage);
			},
			// 提交
			handleSubmit() {
				let d = {};
				d.workOrderId = this.workOrderId;
				d.method = 'all_end';
				d.urls = this.nowImages.fileUrls;
				updateOrderTemp(d).then(res => {
					this.$modal.msg(res.msg);
					if (res.code === 200) {
						setTimeout(() => {
							this.$tab.reLaunch('/pages/work/orderRecycle/index');
						}, 2000);
					}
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
			scanLocationCode() {
				uni.scanCode({
					success: (res) => {
						let locationCode = res.result.trim(); // 去除空格
						this.deviceInfo.location = locationCode
						this.qrFocus = true;

					}
				})
			},
			// 扫描二维码操作
			scanQRCode() {
				uni.scanCode({
					success: (res) => {
						let deviceQr = res.result.trim(); // 去除空格
						this.deviceInfo.deviceQr = deviceQr
						this.qrFocus = false;
						if (deviceQr.startsWith("CINO-R-")) {
							this.saveChanges()
						}
					}
				})
			},
			// 扫描SN操作
			scanSnCode() {
				uni.scanCode({
					success: (res) => {
						let deviceSn = res.result.trim(); // 去除空格
						this.deviceInfo.deviceSn = deviceSn
						this.qrFocus = true;
					}
				})
			},

			// 扫描SN操作
			scanAnCode() {
				uni.scanCode({
					success: (res) => {
						let deviceAn = res.result.trim(); // 去除空格
						this.deviceInfo.deviceAn = deviceAn
					}
				})
			},
			// 跳转选取设备
			handleSelectDevice() {
				this.$tab.navigateTo(`/pages/work/sortScan/selectdevice/selectdevice`);
			},
		}
	}
</script>
<style lang="scss">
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

	.label {
		/* 为标签添加样式，如果需要的话 */
		margin-right: 10px;
		/* 例如，给文本和开关之间添加一些间距 */
	}
	
	.section-quality::v-deep .uni-select{
		border: none;
		padding:0 2px 0 4px;
		height: 32px;
		.uni-select__input-placeholder{
			font-size: 16px;
			color: gray;
		}
		.uni-icons{
			    display: block;
			    width: 24px;
		}
	}
</style>