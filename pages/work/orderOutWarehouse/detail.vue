<template>
	<view class="container">
		<view class="input-section">
			<view class="input-item">
				<input class="input-now" v-model="deviceInfo.deviceQr" @blur="confirm" :focus="qrFocus"
					placeholder="请输入或扫描二维码" />
				<uni-icons type="scan" size="20" @click="scanQRCode"></uni-icons>
			</view>
		</view>
		<uni-section title="工单信息" type="line">
			<uni-list>
				<uni-list-item title="出库单号" :rightText="task.orderSaleIoId" />
			</uni-list>
		</uni-section>
		<!-- 点击展开折叠的按钮 -->
		<uni-section type="line" :title="isListCollapsed ? '展开基础信息' : '折叠基础信息'" @click.native="toggleListCollapse" />
		<uni-list v-if="!isListCollapsed">
			<uni-list-item title="出库单号" :rightText="task.orderSaleIoId" />
			<uni-list-item title="关联销售单号" :rightText="task.orderSaleId" />
			<uni-list-item title="客户公司" :rightText="task.customerName" />
			<uni-list-item title="单据日期" :rightText="task.createTime" />
			<uni-list-item title="销售员" :rightText="task.salesman" />
			<uni-list-item title="设备总数" :rightText="task.totalCount" />
			<uni-list-item title="物流单号" :rightText="task.logOrder" />
			<uni-list-item title="合同编号" :rightText="task.contractId" />
			<uni-list-item title="发货方式" :rightText="task.shippingMethod" />
			<uni-list-item title="物流支付方式" :rightText="task.paymentMethodsForLogistics" />
			<uni-list-item title="收款方式" :rightText="task.payoutMethods" />
			<uni-list-item title="物流地址" :rightText="task.logisticsAddress" />
			<uni-list-item title="第三方订单号" :rightText="task.thirdOrderId" />
			<uni-list-item title="第三方平台" :rightText="task.thirdPlatform" />
			<uni-list-item title="审核者" :rightText="task.auditUser" />
			<!-- <uni-list-item title="" :rightText="task." /> -->
			<uni-list-item title="备注" :rightText="task.remark" />
		</uni-list>
		<uni-section title="设备信息" type="line">
			<uni-collapse>
				<view v-for="(item, index) in saleIoDeviceList" :key="index">
					<u-swipe-action>
						<u-swipe-action-item>
							<view class="swipe-action u-border-top u-border-bottom">
								<view class="swipe-action__content">
									<view class="swipe-action__content__text">
										<uni-collapse-item>
											<template v-slot:title>
												<uni-list :class="{ 'status-out': item.status === '已出库' }">
													<uni-list-item
														:title="`${index + 1}.${item.deviceQr} / ${item.deviceModel}`">
													</uni-list-item>
												</uni-list>
											</template>
											<uni-list>
												<uni-list-item title="设备二维码" :rightText="item.deviceQr" />
												<uni-list-item title="资产编号" :rightText="item.deviceAn" />
												<uni-list-item title="设备型号"
													:rightText="item.deviceType+'/'+item.deviceBrand +'/'+ item.deviceModel" />
												<uni-list-item title="设备成色" :rightText="item.deviceCondition" />
												<uni-list-item title="设备状态" :rightText="item.deviceStatus" />
												<uni-list-item title="货位" :rightText="item.location" />
												<uni-list-item title="单位" :rightText="item.unit" />
												<uni-list-item title="数量" :rightText="item.count+''" />
												<uni-list-item title="备注" :rightText="item.remark" />
											</uni-list>
										</uni-collapse-item>
									</view>
								</view>
							</view>
						</u-swipe-action-item>
					</u-swipe-action>
				</view>
			</uni-collapse>
		</uni-section>
		<!-- <view class="btn-section">
			<view class="action-btn">
				<button @click="saveChanges" class="login-btn cu-btn block bg-blue lg round">提交</button>
			</view>
		</view> -->
	</view>
</template>
<script>
	import request from '@/utils/request';
	import {
		updateSaleIo,
		listSaleIo,
		getSaleIo
	} from '@/api/system/saleIo'
	import {
		listSaleIoDevice,
		updateSaleIoDeviceBatch
	} from '@/api/system/saleIoDevice'
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils';
	const beep = uni.requireNativePlugin('Ba-Beep')
	export default {
		data() {
			return {
				total: null, //总共多少条数据
				formData: {
					pageSize: 15, //每页10条数据
					pageNum: 1, //第几页
				},
				deviceQrList: [],
				saleIoDeviceList: [], //出库设备
				orderSaleIoId: "", //出库单号
				qrFocus: true,
				deviceForm: {}, //选择设备传递的数据
				showEditDialog: false, // 控制编辑弹出框显示
				isListCollapsed: true, // 初始状态为折叠
				task: {},
				deviceInfo: {
					deviceQr: "",
				},
			}
		},
		// onShow() { //没次回到页面都会调用下拉刷新
		// 	uni.startPullDownRefresh()
		// },
		onLoad(options) {
			this.orderSaleIoId = options.orderSaleIoId
			this.getOrderDetail(options.orderSaleIoId)
			this.handleSaleIoDeviceList()
			this.getDeviceQrList()
			// uni.startPullDownRefresh()
		},
		onReachBottom() {
			let allTotal = this.formData.pageNum * this.formData.pageSize
			if (allTotal < this.total) {
				//当前条数小于总条数 则增加请求页数
				this.formData.pageNum++;
				this.handleSaleIoDeviceList() //调用加载数据方法
			} else {}
		},
		onPullDownRefresh() {
			this.saleIoDeviceList = []
			//调用获取数据方法
			this.handleSaleIoDeviceList()
			setTimeout(() => {
				//结束下拉刷新
				uni.stopPullDownRefresh();
			}, 1000);
		},
		methods: {
			play(name = this.name) { //播放声音
				beep.play({
						beepName: name, //音频资源名称，参照“音频资源配置”
						//volume:0.1//设置音量，默认0.1
					},
					(res) => {
						console.log(res)
						uni.showToast({
							title: res.msg,
							icon: "none",
							duration: 3000
						})
					});
			},
			playList() {
				beep.playList({
						beepList: ["_daozhang", "_1", "_bai", "_2", "_shi", "_dian", "_5", "_yuan"],
						//restart: true, //是否从新开始，默认false
						//volume:0.1//设置音量，默认0.1
					},
					(res) => {
						console.log(res)
						uni.showToast({
							title: res.msg,
							icon: "none",
							duration: 3000
						})
					});
			},
			playVibrate() { //震动
				//let params = {};//默认 500
				let params = {
					repeat: 0, //重复 -1：表示不重复 0：循环的震动 >1：表示从哪里开始重复
					pattern: [500, 200, 500,
						100] //震动规则，传递一个整型数组作为关闭和开启震动的持续时间，以毫秒为单位。第一个值表示等待震动开启的毫秒数，下一个值表示保持震动的毫秒数，这个序列值交替表示震动关闭和开启的毫秒数
				}; //自定义规则

				beep.playVibrate(params,
					(res) => {
						console.log(res)
						uni.showToast({
							title: res.msg,
							icon: "none",
							duration: 3000
						})
					});
			},
			cancelVibrate() { //取消震动
				beep.cancelVibrate(
					(res) => {
						console.log(res)
						uni.showToast({
							title: res.msg,
							icon: "none",
							duration: 3000
						})
					});
			},
			// 获取出库设备
			handleSaleIoDeviceList() {
				this.formData.orderId = this.orderSaleIoId
				listSaleIoDevice(this.formData).then((res) => {
					// this.saleIoDeviceList = response.rows;
					this.total = res.total
					//新数据push到列表中
					const newlist = res.rows
					this.saleIoDeviceList.push(...newlist)
				});
			},
			handleNewSaleIoDeviceList() {
				this.formData.pageNum = 1
				this.formData.orderId = this.orderSaleIoId
				listSaleIoDevice(this.formData).then((res) => {
					this.total = res.total
					this.saleIoDeviceList = res.rows
				});
			},
			getDeviceQrList() {
				let d = {}
				d.orderId = this.orderSaleIoId
				listSaleIoDevice(d).then((res) => {
					this.deviceQrList = res.rows
				});
			},
			//获取详情
			getOrderDetail(orderSaleIoId) {
				getSaleIo(orderSaleIoId).then(res => {
					if (res.code === 200) {
						this.task = res.data;
					}
				})
			},
			// 二维码确定
			confirm(e) {
				if (e.detail.value) {
					let deviceQr = e.detail.value.trim().toUpperCase(); // 去除空格并转换为大写
					this.handleScan()
				}
			},
			// 扫描设备
			handleScan() {
				const matchedDevices = this.deviceQrList.filter(
					(device) => device.deviceQr === this.deviceInfo.deviceQr
				);
				if (matchedDevices.length === 0) {
					// this.handleSpeak("该设备不存在");
					this.$modal.msg("该设备不存在");
					return; // 停止执行后续逻辑
				}
				if (matchedDevices[0].status === "已出库") {
					// this.handleSpeak("重复扫描");
					this.$modal.msg("重复扫描");
					return;
				}
				// 将所有匹配的设备状态改为已出库
				matchedDevices.forEach((device) => {
					device.status = "已出库";
				});
				updateSaleIoDeviceBatch(matchedDevices).then((res) => {
					if (res.code === 200) {
						// this.handleSpeak("该设备已出库");
						this.$modal.msg("该设备已出库");
						this.handleNewSaleIoDeviceList();
						this.getDeviceQrList()
						this.deviceInfo.deviceQr = '';
					}
				});
			},
			reset() {
				this.deviceInfo = {
					deviceQr: ""
				}
				this.qrFocus = true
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
			// 前往新的页面
			handleToNewPage(newPage) {
				this.$tab.navigateTo(newPage);
			},
			// 提交
			handleSubmit() {
				let d = {};
				d.workOrderId = this.workOrderId;
				d.method = '';
				d.urls = this.nowImages.fileUrls;
			},
			// 格式化时间
			toFormatTime(date) {
				if (date === null || date === undefined) {
					date = "2024-03-14 00:00:00";
				}
				return formatTime(parseDate(date));
			},
			// 扫描二维码操作
			scanQRCode() {
				uni.scanCode({
					success: (res) => {
						let deviceQr = res.result.trim(); // 去除空格
						this.deviceInfo.deviceQr = deviceQr
						this.qrFocus = false;
						this.handleScan()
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

	.status-out {
		color: red;
		text-decoration: line-through;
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