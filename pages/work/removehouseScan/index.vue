<template>
	<view class="container">
		<view class="input-section">
			<view class="input-item">
				<input 
					class="input-now" 
					:selection-start="start" 
					:selection-end="end" 
					@click="selectText" 
					v-model="deviceParams.deviceQr" 
					@blur="confirm" 
					:focus="qrFocus"
					placeholder="请输入或扫描二维码" />
				<uni-icons type="scan" size="20" @click="scanQRCode"></uni-icons>
			</view>
		</view>
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="device.location" @blur="confirmLocation" placeholder="请输入或扫描更换货位" />
				<uni-icons type="scan" size="20" @click="scanLocation"></uni-icons>
			</view>
		</view>
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="device.remark" @blur="confirmRemark" placeholder="请输入备注" />
			</view>
		</view>
		<view class="btn-section">
			<view class="action-btn">
				<button @click="changeLocation" class="login-btn cu-btn block bg-blue lg round">确定移库</button>
			</view>
		</view>
		<uni-section title="类别" type="line" titleFontSize="16px">
			<view class="device-count">
				<view v-for="(item, index) in deviceTypeList" :key="index">
					<view class="device-item">
						<span>{{item.deviceType}}</span>
						<span>{{item.count || 0}}</span>
					</view>
				</view>
			</view>
		</uni-section>
		<uni-section title="设备信息" type="line" titleFontSize="16px">
			<u-collapse>
				<view v-for="(item, index) in changeDeviceList" :key="index">
					<u-swipe-action>
						<u-swipe-action-item
						  :options="optionsDelete"
						  @click="handleDelDevice(index)"
						>
						  <view class="swipe-action u-border-top u-border-bottom">
							<view class="swipe-action__content">
								<view class="swipe-action__content__text">
									<u-collapse-item :title="`${item.deviceQr} / ${item.deviceModel}`">
										<uni-list>
											<uni-list-item title="SN" :rightText="item.deviceSn" />
											<uni-list-item title="资产编号" :rightText="item.deviceAn" />
											<uni-list-item title="设备型号"
												:rightText="item.deviceType+'/'+item.deviceBrand +'/'+ item.deviceModel" />
											<uni-list-item title="流向状态" :rightText="item.deviceFlowStatus" />
											<uni-list-item title="设备状态" :rightText="item.deviceStatus" />
											<uni-list-item title="货位" :rightText="item.location" />
											<uni-list-item title="备注" :rightText="item.remark" />
											<uni-list-item title="回收工单" :rightText="deviceInfo.workOrderId" />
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
	</view>
</template>
<script>
	import request from '@/utils/request';
	import {
		updateOrder,
		getOrder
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
	import {
		listLocation
	} from '@/api/system/location';
	import { updateDetailRkSnapBatch } from "@/api/system/detailRkSnap"
	import upload from '@/utils/upload.js';
	export default {
		data() {
			return {
				optionsDelete: [{
					text: '删除',
					style: {
						backgroundColor: '#f56c6c'
					}
				}],
				deviceParams: {
					deviceQr: ''
				},
				deviceTypeList: [], // 类别
				changeDeviceList: [], // 要更换的设备
				ifOnlyOne: true,
				qrFocus: true,
				snFocus: false,
				showEditDialog: false, // 控制编辑弹出框显示
				isListCollapsed: true, // 初始状态为折叠
				workOrderId: undefined,
				task: {},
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
					remark : ""
				},
				containerParams: {},
				start:-1,
				end:-1
			}
		},
		onLoad(options) {

		},
		methods: {
			selectText() {
				this.qrFocus=true
				this.start=0
				this.end=this.deviceParams.deviceQr.toString().length
			},
			// 删除移库设备
			handleDelDevice(index) {
				this.$modal.confirm('确定删除该设备吗').then(() => {
				   this.changeDeviceList.splice(index, 1);
				   this.handleChangeType()
				})
			},
			handleChangeType() {
				const typeCounts = {};
				this.changeDeviceList.forEach(item => {
				  const type = item.deviceType;
				  if (typeCounts[type]) {
				    typeCounts[type]++;
				  } else {
				    typeCounts[type] = 1;
				  }
				});
				// 构建新的数组来展示结果
				this.deviceTypeList = Object.keys(typeCounts).map(type => ({
				  deviceType: type,
				  count: typeCounts[type]
				}));
			},
			confirmRemark(e) {
				if (e.detail.value) {
					this.device.remark = e.detail.value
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
							console.info(los)
							if (!los || los.lenght < 0) {
								uni.showModal({
									title: '错误',
									content: '请输入正确的货位号',
									showCancel: false,
									success: function (res) {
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
				this.start= -1
				this.end= -1
				if (e.detail.value) {
					let deviceQr = e.detail.value.trim().toUpperCase(); // 去除空格并转换为大写
					this.deviceParams.deviceQr = deviceQr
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
				this.deviceParams.deviceQr = ''
				this.changeDeviceList = []
				this.device.location = ''
				this.device.remark = ''
				this.deviceTypeList = []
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
						success: function (res) {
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
						if (res.data){
						  if (!this.changeDeviceList.some(item => item.deviceQr === res.data.deviceQr)) {
						    this.changeDeviceList.push(res.data)
							const typeCounts = {};
							this.changeDeviceList.forEach(item => {
							  const type = item.deviceType;
							  if (typeCounts[type]) {
							    typeCounts[type]++;
							  } else {
							    typeCounts[type] = 1;
							  }
							});
							// 构建新的数组来展示结果
							this.deviceTypeList = Object.keys(typeCounts).map(type => ({
							  deviceType: type,
							  count: typeCounts[type]
							}));
						  }
						}
					} else {
						uni.showModal({
							title: '错误',
							content: '请检查二维码是否存在数据',
							showCancel: false,
							success: function (res) {
								if (res.confirm) {
									console.log('用户点击确定');
								}
							}
						});
					}
				})
			},
			//移库的方法
			changeLocation() {
				if (!this.deviceInfo.workOrderId || this.deviceInfo.workOrderId === "" ){
					this.$modal.msg("该二维码无数据");
					return;
				}else if( !this.device.location || this.device.location ==="") {
					this.$modal.msg("该货位号无数据");
					return;
				}
				this.$modal.confirm('确定移库吗').then(() => {
				    this.changeDeviceList.forEach((item) => {
				  	    item.location = this.device.location.trim().toUpperCase(),
						item.remark = this.device.remark
				    })
				    updateDetailRkSnapBatch(this.changeDeviceList).then((res) => {
				  	    this.$modal.msg(res.msg);
				  	    this.reset()
				    })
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
						this.deviceParams.deviceQr = deviceQr
						this.getDeviceDetail(deviceQr)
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
	.swipe-action {
		&__content {
	
			&__text {
				 font-size: 15px;
				 color: red;
				 padding-left: 30rpx;
			 }
		}
	}
	.swipe-action {
		&__content {
			 padding: 25rpx 0;
	
			&__text {
				 font-size: 15px;
				 color: red;
				 padding-left: 30rpx;
			 }
		}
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