<template>
	<view class="container">

		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="deviceInfo.deviceQr" @blur="confirm" :focus="qrFocus"
					placeholder="请输入或扫描二维码" />
				<uni-icons type="scan" size="20" @click="scanQRCode"></uni-icons>
			</view>
		</view>

		<uni-section title="设备信息" type="line">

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
		<uni-section title="工单信息" type="line">
			<uni-list>
				<uni-list-item title="回收工单" :rightText="task.workOrderId" />
				<uni-list-item title="客户" :rightText="task.customerCompanyName" />
				<uni-list-item title="检测要求" :rightText="getRequestRightText('testDeviceRequest')" />
				<uni-list-item title="检测数据" :rightText="getRequestRightText('testDataDestroyType')" />
				<uni-list-item title="备注" :rightText="task.dispWorkOrderRemark" />
			</uni-list>
		</uni-section>
		<uni-section title="操作信息" type="line">
			<uni-list>
				<uni-list-item v-if="allDeviceInfo.deviceDetailSoSnapVo" title="分拣"
					:rightText="allDeviceInfo.deviceDetailSoSnapVo.createBy+'/'+allDeviceInfo.deviceDetailSoSnapVo.createTime" />
				 <uni-list-item v-if="allDeviceInfo.deviceDetailExSnapVo" title="检测"
					:rightText="allDeviceInfo.deviceDetailExSnapVo.createBy+'/'+allDeviceInfo.deviceDetailExSnapVo.createTime" />
				<uni-list-item  v-if="allDeviceInfo.deviceDetailSnapVo" title="拆卸"
					:rightText="allDeviceInfo.deviceDetailSnapVo.createBy+'/'+allDeviceInfo.deviceDetailSnapVo.createTime" />
				<uni-list-item v-if="allDeviceInfo.deviceDetailWhSnapVo" title="入库"
					:rightText="allDeviceInfo.deviceDetailWhSnapVo.createBy+'/'+allDeviceInfo.deviceDetailWhSnapVo.createTime" />
				<uni-list-item v-if="allDeviceInfo.saleOrderVo"  title="销售"
					:rightText="allDeviceInfo.saleOrderVo.salesman+'/'+allDeviceInfo.saleOrderVo.createTime + '/'+allDeviceInfo.saleOrderVo.orderSaleId"/>
				<uni-list-item v-if="allDeviceInfo.orderSaleIoVo" title="出库"
					:rightText="allDeviceInfo.orderSaleIoVo.createBy+'/'+allDeviceInfo.orderSaleIoVo.createTime" />
				<uni-list-item v-if="allDeviceInfo.orderSaleTsVo" title="打包"
					:rightText="allDeviceInfo.orderSaleTsVo.createBy+'/'+allDeviceInfo.orderSaleTsVo.createTime" />
				<uni-list-item v-if="allDeviceInfo.orderSaleTsVo" title="退货"
					:rightText="allDeviceInfo.orderSaleTsVo.createBy+'/'+allDeviceInfo.orderSaleTsVo.createTime" />

			</uni-list>
		</uni-section>


		<!-- 	<uni-section title="设备拍照" type="line">
			<view class="example-body">
				<view class="dispatch-photos">
					<image v-for="(photo, index) in checkInPhotos" :src="photo" :key="index" class="dispatch-photo"
						@click="viewPhoto(photo)" />
				</view>
			</view>
			<view class="example-body">
				<uni-file-picker limit="9" title="最多选择9张图片" @select="handleFileSelect('checkInPhotos')" />
			</view>
		</uni-section>
		 -->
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
		listDetailSo,
		getDetailSo,
		addDetailSo,
		updateDetailSo,
		delDetailSo
	} from '@/api/system/detailSo';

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
				ifOnlyOne: true,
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
					deviceModelId: ""
				},
				allDeviceInfo: {
					deviceInfo: {
						deviceQr: "",
						deviceSn: "",
						deviceAn: "",
						deviceModelId: ""
					},
					deviceDetailSoSnapVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
					deviceDetailExSnapVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
					deviceDetailSnapVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
					deviceDetailWhSnapVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
					saleOrderVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
					orderSaleIoVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
					orderSaleTsVo: {
						createBy: "",
						createTime: "",
						updateTime: ""
					},
				},
				containerParams: {}
			}
		},
		onLoad(options) {

		},
		methods: {

			// 二维码确定
			confirm(e) {
				this.qrFocus = false
				if (e.detail.value) {
					let deviceQr = e.detail.value.trim().toUpperCase(); // 去除空格并转换为大写
					this.deviceInfo.deviceQr = deviceQr
					this.snFocus = true
					// 判断容器码
					if (deviceQr.startsWith('CINO-C')) {
						this.ifOnlyOne = false
						this.containerParams.containerQr = deviceQr
					}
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
				this.ifOnlyOne = true
				this.qrFocus = true
				this.snFocus = false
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
				allDetail(deviceQr).then(res => {
					this.deviceInfo = res.data.deviceDetailVo;
					this.task = res.data.workOrderVo
					this.allDeviceInfo = res.data

				})
			},
			// 扫描二维码操作
			scanQRCode() {
				uni.scanCode({
					success: (res) => {
						let deviceQr = res.result.trim(); // 去除空格
						this.getDeviceDetail(deviceQr)

					}
				})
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
</style>