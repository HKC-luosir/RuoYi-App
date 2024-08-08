<template>
	<view class="container">
		<uni-list>
			<!-- 点击展开折叠的按钮 -->
			<uni-section type="line" :title="isListCollapsed ? '展开基础信息' : '折叠基础信息'"
				@click.native="toggleListCollapse" />

			<uni-list v-if="!isListCollapsed">
				<uni-list-item title="回收工单" :rightText="task.workOrderId" />
				<uni-list-item title="客户" :rightText="task.customerCompanyName" />
				<uni-list-item title="时间" :rightText="toFormatTime(task.preArriveCustomerTime)" />
				<uni-list-item title="联系人"
					:rightText="(task.customerCompanyConnUsername)+'/'+(task.customerCompanyConnUserTel)" />
				<uni-list-item title="地址"
					:rightText="(task.province)+(task.city)+(task.district)+(task.recycleAddress)" />
				<uni-list-item title="备注" :rightText="task.dispWorkOrderRemark" />
				<uni-list-item title="现场要求" :rightText="getRequestRightText('recycleLiveRequest')" />
				<uni-list-item title="现场数据" :rightText="getRequestRightText('recycleDataDestroyType')" />
				<uni-list-item title="检测要求" :rightText="getRequestRightText('testDeviceRequest')" />
				<uni-list-item title="检测数据" :rightText="getRequestRightText('testDataDestroyType')" />
				<uni-list-item title="携带设备" :rightText="getRequestRightText('recycleTakeDevice')" />
			</uni-list>
		</uni-list>
		<uni-section title="派单照片" type="line">
			<view class="example-body">
				<view class="dispatch-photos">
					<image v-for="(photo, index) in dispatchPhotos" :src="photo" :key="index" class="dispatch-photo"
						@click="viewPhoto(photo)" />
				</view>
			</view>
		</uni-section>
		<uni-section title="打卡照片" type="line">
			<view class="example-body">
				<view class="dispatch-photos">
					<image v-for="(photo, index) in checkInPhotos" :src="photo" :key="index" class="dispatch-photo"
						@click="viewPhoto(photo)" />
				</view>
			</view>
			<view class="example-body">
				<uni-file-picker limit="9" title="最多选择9张图片"
					@select="handleFileSelect('checkInPhotos')"></uni-file-picker>
			</view>
		</uni-section>
		<view class="device-list-container">
			<!-- 设备列表表头 -->
			<view class="device-list-header">
				<text class="header-item left-align">类型</text>
				<text class="header-item right-align">实收</text>
			</view>
			<!-- 设备列表 -->
			<view class="example-body">
				<view class="device-list">
					<view v-for="(item, index) in deviceList" :key="index"
						@click="showEditModal(item)">
						<uni-swipe-action>
							<uni-swipe-action-item :right-options="optionsDelete" @click="handleDelDevice(item)">
								<view class="device-item">
									<view class="device-type">{{ item.deviceTypeName }}</view>
									<view class="device-count">{{ item.count+" "+item.unit }}</view>
									<view class="device-quantity">{{ (item.trueCount !== null ? item.trueCount : 0 )+" "+(item.trueUnit !== null ? item.trueUnit : '' ) }}</view>
								</view>
							</uni-swipe-action-item>
						</uni-swipe-action>
						<!-- <u-swipe-action>
						    <u-swipe-action-item
						          :options="optionsDelete"
								  @click="handleDelDevice(item)"
						        >
								<view class="device-item">
									<view class="device-type">{{ item.deviceTypeName }}</view>
									<view class="device-count">{{ item.count+" "+item.unit }}</view>
									<view class="device-quantity">{{ (item.trueCount !== null ? item.trueCount : 0 )+" "+(item.trueUnit !== null ? item.trueUnit : '' ) }}</view>
								</view>
						    </u-swipe-action-item>
						</u-swipe-action> -->
					</view>
				</view>
			</view>
			<view class="add-icon">
				<u-icon @click="handleAddDevice" class="icon-item" name="plus-circle" color="#2979ff" size="28"></u-icon>
			</view>
			<pickerSearch v-model="showAddDevice" :dataSource='deviceColumns' :pickerValues="[0]" @recload='addDeviceConfirm'></pickerSearch>
			<!-- 编辑弹出框 -->
			<view v-if="showEditDialog" class="edit-dialog">
				<view class="modal"></view> <!-- 遮罩层 -->
				<view class="edit-box">
					<uni-forms ref="form" :value="editedItem" labelWidth="80px">
						<uni-forms-item name="deviceTypeName" label="类别">
							<uni-easyinput type="text" v-model="editedItem.deviceTypeName" placeholder="请输入类别"
								disabled />
						</uni-forms-item>
						<uni-forms-item name="trueCount" label="数量">
							<uni-easyinput type="number" v-model="editedItem.trueCount" placeholder="请输入数量" />
						</uni-forms-item>
						<uni-forms-item name="trueUnit" label="单位">
							<uni-data-select v-model="editedItem.trueUnit" :localdata="allUnits"></uni-data-select>
						</uni-forms-item>
					</uni-forms>
					<view class="button-box">
						<button type="primary" @click="saveTypeChanges">保存</button>
						<button type="primary" @click="cancelEdit">取消</button>
					</view>
				</view>
			</view>
		</view>
		<view class="input-section">
			<view class="input-item">
				<input v-model="task.feedbackRemark" placeholder="请输入现场反馈" />
			</view>
		</view>
		<view class="btn-section">
			<view class="action-btn">
				<button @click="saveChanges" class="login-btn cu-btn block bg-blue lg round">提交</button>
			</view>
		</view>
	</view>
</template>

<script>
	import request from '@/utils/request';
	import {
		updateOrder,
		getOrder
	} from '@/api/system/order'
	import {
		listOrderDeviceTypeCount,
		updateOrderDeviceTypeCount,
		addOrderDeviceTypeCount,
		delOrderDeviceTypeCount
	} from '@/api/system/orderDeviceTypeCount'
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils'
	import upload from '@/utils/upload.js'
	import { getDicts } from "@/api/system/dict/data";
	import pickerSearch from "@/components/pickerSearch.vue"
	export default {
		components: {pickerSearch},
		data() {
			return {
				judgeIdArray: [], //判断是否可删除id
				deviceColumns: [], //设备查询列表
				showAddDevice: false,
				optionsDelete: [{
					text: '删除',
					style: {
						backgroundColor: '#f56c6c'
					}
				}],
				deviceForm : {
					count: 0,
					deviceTypeId: null,
					deviceTypeName: null,
					remark: null,
					trueCount: 0,
					trueUnit: "PCS",
					unit: "PCS",
					id: JSON.stringify(Math.floor(Math.random()*1000000000000001)),
					workOrderId: null
				},
				showEditDialog: false, // 控制编辑弹出框显示
				editedItem: null, // 当前编辑的设备项
				isListCollapsed: true, // 初始状态为折叠
				workOrderId: undefined,
				task: {

				},
				deviceList: [],
				nowImages: { //现场打卡照片
					workOrderId: '',
					mediaType: "10",
					mediaName: '现场照片',
					fileUrls: []
				},
				dispatchPhotos: [],
				nowPhotos: [],
				checkInPhotos: [],
				allPhotos: [],
				allUnits: [
					{
						value: 'PCS',
						text: 'PCS',
					},
					{
						value: 'KG',
						text: 'KG',
					},{
						value: '箱',
						text: '箱',
					}
				]
			}
		},
		onLoad(options) {
			// 解析参数  
			this.getOrderDetail(options.workOrderId)
			this.workOrderId = options.workOrderId
			// 现在可以在页面中使用这些参数了  
			this.getListOrderDeviceTypeCount(options.workOrderId)
		},
		created() {},
		methods: {
			getDeviceTypeList() {
				getDicts("recycle_device_type").then(response => {
					this.deviceColumns = response.data.map((item, index) => ({
						name: item.dictValue,
						id: item.dictCode
					}));
					this.deviceForm= {
						...this.deviceForm,
						id: JSON.stringify(Math.floor(Math.random()*1000000000000001)),
						workOrderId: this.task.workOrderId
					}
				});	
			},
			// 添加设备
			handleAddDevice() {
				this.showAddDevice = true
				this.getDeviceTypeList()
			},
			addDeviceConfirm(e) {
				this.deviceForm = {
					...this.deviceForm,
					deviceTypeId: e.id,
					deviceTypeName: e.name,
					trueCount: 0,
					id : JSON.stringify(Math.floor(Math.random()*1000000000000001)),
					workOrderId: this.workOrderId
				}
				this.deviceList.push(this.deviceForm);
				addOrderDeviceTypeCount(this.deviceForm).then((res) =>{
					this.$modal.msgSuccess("添加设备成功")
					this.showAddDevice = false;
				})
			},
			// 删除设备
			handleDelDevice(item) {
				if (this.judgeIdArray.includes(item.id)) {
					this.$modal.msg("该设备不能删除，您只能删除自己添加的设备");
				} else {
					this.$modal.confirm('确定删除该类型吗').then(() => {
					   delOrderDeviceTypeCount(item.id).then((res) => {
						   this.$modal.msgSuccess("删除设备成功");
						   this.getListOrderDeviceTypeCount(this.workOrderId)
					   })
					})
				}
			},
			// 保存修改单位数量
			saveTypeChanges(item) {
				console.log(this.editedItem)
				updateOrderDeviceTypeCount(this.editedItem).then((res) => {
					this.showEditDialog = false; // 隐藏编辑弹出框
				})
			},
			showEditModal(item) {
				this.editedItem = item; // 将当前点击的设备项保存到数据中
				this.showEditDialog = true; // 显示编辑弹出框
			},
			saveChanges() {
				// 这里可以进行保存操作，比如向后端发送请求更新数据
				
			},
			cancelEdit() {
				this.showEditDialog = false; // 取消编辑，隐藏弹出框
			},
			//获取该工单内的所有设备
			getListOrderDeviceTypeCount(workOrderId) {
				let q = {}
				q.workOrderId = workOrderId
				listOrderDeviceTypeCount(q).then((res) => {
					if (res.code === 200) {
						this.deviceList = res.rows;
						for (var i = 0; i < this.deviceList.length; i++) {
							this.judgeIdArray.push(this.deviceList[i].id)
							let u = this.deviceList[i].trueUnit
							let c = this.deviceList[i].trueCount
							if (!c) {
								this.deviceList[i].trueCount = this.deviceList[i].trueCount
							}
							if (!u || u == '0') {
								this.deviceList[i].trueUnit = "PCS"
							}
						}
					}
				})
			},
			//展开和折叠
			toggleListCollapse() {
				this.isListCollapsed = !this.isListCollapsed;
			},
			getRequestRightText(requestType) {

				let remark = ' ';
				if (requestType === 'recycleLiveRequest') {
					if (this.task.recycleLiveRequest != undefined) {
						this.task.recycleLiveRequest.forEach((r) => {
							remark += (r.remark + " ");
						})
					}
					remark += (this.task.recycleLiveRequestOther === null ? '' : this.task.recycleLiveRequestOther)
				} else if (requestType === 'recycleDataDestroyType') {
					if (this.task.recycleDataDestroyType != null) {
						this.task.recycleDataDestroyType.forEach((r) => {
							remark += (r.remark + " ");
						})
					}
					remark += (this.task.recycleDataDestroyTypeOther === null ? '' : this.task.recycleDataDestroyTypeOther)
				} else if (requestType === 'testDeviceRequest') {
					if (this.task.testDeviceRequest != undefined) {
						this.task.testDeviceRequest.forEach((r) => {
							remark += (r.remark + " ");
						})
					}
					remark += (this.task.testDeviceRequestOther === null ? '' : this.task.testDeviceRequestOther)
				} else if (requestType === 'testDataDestroyType') {
					if (this.task.testDataDestroyType != undefined) {
						this.task.testDataDestroyType.forEach((r) => {
							remark += (r.remark + " ");
						})
					}
					remark += (this.task.testDataDestroyTypeOther === null ? '' : this.task.testDataDestroyTypeOther)
				} else if (requestType === 'recycleTakeDevice') {
					if (this.task.recycleTakeDevice != undefined) {
						this.task.recycleTakeDevice.forEach((r) => {
							remark += (r.remark + " ");
						})
					}
					remark += (this.task.recycleTakeDeviceOther === null ? '' : this.task.recycleTakeDeviceOther)
				}
				return ((remark.trim() === undefined) || (remark.trim() === null)) ? '' : remark.trim();
			},
			//查看大图
			viewPhoto(photoUrl) {
				uni.previewImage({
					current: photoUrl,
					urls: this.allPhotos
				});
			},
			// 前往新的页面
			handleToNewPage(newPage) {
				this.$tab.navigateTo(newPage)
			},
			//提交
			handleSubmit() {
				let d = {}
				d.workOrderId = this.workOrderId
				d.method = 'all_end'
				d.urls = this.nowImages.fileUrls
				updateOrderTemp(d).then(res => {
					this.$modal.msg(res.msg)
					if (res.code === 200) {
						setTimeout(() => {
							this.$tab.reLaunch('/pages/work/orderRecycle/index')
						}, 2000);
					}
				})
			},
			// 处理文件选择事件
			handleFileSelect(event, type) {
				console.log('Event:', event)
				const files = event.tempFiles
				console.log('Files:', files)
				// 对每个文件执行上传操作
				files.forEach(file => {
					this.uploadFile(file, type)
				})
			},
			// 上传单个文件
			uploadFile(file, type) {
				// const formData = new FormData()
				// formData.append('file', file)

				// 调用上传函数
				upload({
					url: '/system/oss/upload', // 上传的接口地址
					filePath: file.path, // 要上传的文件路径
					formData: {} // 附加的表单数据
				}).then(response => {
					// 上传成功的处理逻辑
					console.log('上传成功', response)
					if (type === 'checkInPhotos') {
						this.checkInPhotos.fileUrls.push(response.data.url)
					}
				}).catch(error => {
					// 上传失败的处理逻辑
					console.error('上传失败', error)
				})

			},

			//格式化时间
			toFormatTime(date) {
				if (date === null || date === undefined) {
					date = "2024-03-14 00:00:00"
				}
				return formatTime(parseDate(date));
			},
			//获取详情
			getOrderDetail(workOrderId) {
				getOrder(workOrderId).then(res => {
					if (res.code === 200) {
						this.task = res.data;
						let dphotos = res.data.workOrderMediaVos;
						dphotos.forEach((d) => {
							this.allPhotos = d.fileUrl;
							if (d.mediaType === '2') {
								//派单照片
								this.dispatchPhotos.push(d.fileUrl)
							} else if (d.mediaType === '10') {
								//现场打卡照片
								this.checkInPhotos.push(d.fileUrl)
							}
						})
					}
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		background-color: #f8f8f8;
	}

	.item-box {
		background-color: #FFFFFF;
		margin: 30rpx;
		display: flex;
		flex-direction: row;
		justify-content: center;
		align-items: center;
		padding: 10rpx;
		border-radius: 8rpx;
		color: #303133;
		font-size: 32rpx;
	}

	.input-section {
		padding: 20px;
		background-color: #ffffff;
		box-shadow: 0px -2px 4px rgba(0, 0, 0, 0.1);
	}

	.input-item {
		display: flex;
		align-items: center;
	}
	.example-body {
		padding: 10px;
		padding-top: 0;
	}
	.add-icon {
		display: flex;
		justify-content: center; /* 水平居中对齐 */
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

	// 设备列表容器样式
	.device-list-container {
		background-color: #ffffff;
		margin: 5px 0;
		padding: 10px;
		border-radius: 8px;
	}

	// 设备列表表头样式
	.device-list-header {
		display: flex;
		justify-content: flex-start;
		align-items: center;
		padding-left: 10px;
		font-weight: bold;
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
		.device-item {
			position: relative;
			display: flex;
			justify-content: space-between;
			align-items: center;
			// padding: 15px 10px;
			margin-bottom: 10px;
			padding: 5px;
		}
	}
	.device-type {
		flex: 1;
		font-size: 12px;
		color: #333;
	}

	.device-count {
		position: absolute;
		bottom: -10px;
		left: 5px;
		font-size: 10px;
		width: 80px;
		height: 20px;
		display: flex;
		justify-content: flex-start;
		align-items: center;
	}

	.device-quantity {
		flex: 1;
		font-size: 12px;
		color: #666;
		text-align: right;
	}

	// 编辑弹出框样式
	.edit-dialog {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		z-index: 1000;
	}

	.modal {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background-color: rgba(0, 0, 0, 0.5);
	}

	.edit-box {
		width: 300px;
		position: fixed;
		top: 50%;
		left: 50%;
		transform: translate(-50%, -50%);
		background-color: #fff;
		padding: 20px;
		border-radius: 5px;
		box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
		z-index: 1001;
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
</style>