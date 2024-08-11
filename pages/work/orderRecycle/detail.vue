<template>
	<view class="container">
		<uni-list>
			<!-- 点击展开折叠的按钮 -->
			<uni-section type="line" titleFontSize="16px" :title="isListCollapsed ? '展开基础信息' : '折叠基础信息'"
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
		<uni-section title="签字" type="line" v-if="orderStatus > 14" titleFontSize="16px">
			<view class="write">
				<view class="im">
					<text v-if="!enginnerWriteImagesFileUrl" @click="goSign">工程师点击签字</text>
					<image style="transform: rotate(-90deg);" v-else :src="enginnerWriteImagesFileUrl"></image>
				</view>
				<view class="im">
					<text v-if="!userWriteImagesFileUrl" @click="goSign(0)">客户点击签字</text>
					<image style="transform: rotate(-90deg);" v-else :src="userWriteImagesFileUrl" @click="orderStatus==15 && goSign(0)">
					</image>
				</view>
			</view>
		</uni-section>
		<uni-section title="派单照片" type="line" titleFontSize="16px">
			<view class="example-body">
				<view class="dispatch-photos">
					<view v-for="item in task.workOrderMediaVos" :key="item.mediaId">
						<image
							v-if="item.mediaType === '2'"
							:src="item.fileUrl"
							alt=""
							mode="widthFix"
							class="dispatch-photo"
							@click="viewPhoto(photo)"
						  ></image>
					</view>
				</view>
			</view>
		</uni-section>
		<uni-section title="打卡照片" type="line" titleFontSize="16px">
			<view class="upload-photo">
				<u-upload
					multiple 
					:fileList="fileList1" 
					@afterRead="afterRead" 
					@delete="deletePic" 
					name="1" 
					:deletable="orderStatus==14"
					:disabled="orderStatus !== 14"
					height="90"
					width="90"
					:maxCount="10">
				</u-upload>
			</view>
		</uni-section>
		<uni-section title="打包照片" type="line" v-if="orderStatus>14" titleFontSize="16px">
			<view class="upload-photo">
				<u-upload
					multiple 
					:fileList="fileList3"
					@afterRead="afterRead" 
					@delete="deletePic" 
					name="3" 
					:deletable="orderStatus==14"
					:disabled="orderStatus !== 15" 
					height="90"
					width="90"
					:maxCount="10">
				</u-upload>
			</view>
		</uni-section>
		<uni-section title="装车照片" type="line" v-if="orderStatus>14" titleFontSize="16px">
			<view class="upload-photo">
				<u-upload
					multiple 
					:fileList="fileList4"
					@afterRead="afterRead" 
					@delete="deletePic" 
					name="4" 
					:deletable="orderStatus==14"
					:disabled="orderStatus !== 15" 
					height="90"
					width="90"
					:maxCount="10">
				</u-upload>
			</view>
		</uni-section>
		<uni-section title="回收前现场照片" v-if="orderStatus>15" type="line" titleFontSize="16px">
			<view class="upload-photo">
				<u-upload
					multiple 
					:fileList="fileList5"
					@afterRead="afterRead" 
					@delete="deletePic" 
					name="5" 
					:disabled="orderStatus !== 16"
					:deletable="orderStatus==14"
					height="90"
					width="90"
					:maxCount="10">
				</u-upload>
			</view>
		</uni-section>
		<uni-section title="回收后现场照片" v-if="orderStatus>15" type="line" titleFontSize="16px">
			<view class="upload-photo">
				<u-upload
					multiple 
					:fileList="fileList2"
					@afterRead="afterRead" 
					@delete="deletePic" 
					name="2" 
					:disabled="orderStatus !== 16"
					:deletable="orderStatus==14"
					height="90"
					width="90"
					:maxCount="10">
				</u-upload>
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
					</view>
				</view>
			</view>
			<view class="add-icon">
				<u-icon v-if="orderStatus==14" @click="handleAddDevice" class="icon-item" name="plus-circle" color="#2979ff" size="28"></u-icon>
			</view>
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
		<uni-section title="现场反馈" type="line" titleFontSize="16px">
			<view class="input-feedback">
				<u-input v-model="subForm.recycleRemark" placeholder="请输入现场反馈" />
			</view>
		</uni-section>
		<view class="btn-section">
			<view class="action-btn">
				<button @click="saveChanges" v-if="orderStatus < 17" class="login-btn cu-btn block bg-blue lg round">提交</button>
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
	import {getToken} from "@/utils/auth";
	import config from '@/config'
	import { addOrderMedia } from "@/api/system/orderMedia"
import { login } from '../../../api/login';
	export default {
		components: {pickerSearch},
		data() {
			return {
				enginnerWriteImages: { //工程师签字
					workOrderId: '',
					mediaType: "12",
					mediaName: '工程师签字',
					fileUrls: []
				},
				enginnerWriteImagesFileUrl: '',
				enginnerWriteCount: null, //签字长度
				userWriteImages: { //客户签字
					workOrderId: '',
					mediaType: "13",
					mediaName: '客户签字',
					fileUrls: []
				},
				userWriteImagesFileUrl: '',
				userWriteCount: null,
				enginnerWriteImagesFileUrl: '', //工程师签字
				BaseUrl: "",
				orderStatus: "", //工单状态
				judgeIdArray: [], //判断是否可删除id
				deviceColumns: [], //设备查询列表
				showAddDevice: false,
				optionsDelete: [{
					text: '删除',
					style: {
						backgroundColor: '#f56c6c'
					}
				}],
				deviceForm : {},
				showEditDialog: false, // 控制编辑弹出框显示
				editedItem: null, // 当前编辑的设备项
				isListCollapsed: true, // 初始状态为折叠
				workOrderId: undefined,
				task: {
				},
				subForm: {}, //提交工单
				deviceList: [],
				arriveImages: { //到场图片
					workOrderId: '',
					mediaType: "10",
					mediaName: '到场照片',
					fileUrls: []
				},
				nowImages: {
					workOrderId: '',
					mediaType: "11",
					mediaName: '回收后现场照片',
					fileUrls: []
				},
				frontImages: {
					workOrderId: '',
					mediaType: "16",
					mediaName: '回收前现场照片',
					fileUrls: []
				},
				baleImages: {
					workOrderId: '',
					mediaType: "14",
					mediaName: '打包照片',
					fileUrls: []
				},
				entruckingImages: {
					workOrderId: '',
					mediaType: "15",
					mediaName: '装车照片',
					fileUrls: []
				},
				fileList1: [], //到场照片
				fileList2: [], //回收后现场照片
				fileList3: [], //打包照片
				fileList4: [], //装车照片
				fileList5: [], //回收前现场照片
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
			this.BaseUrl = config.baseUrl + "/"
			// 监听生成签字的图片地址
			uni.$on('q-sign', img => {
				//其他操作 比如上传签字图片
				uni.uploadFile({
					url: `${this.BaseUrl}system/oss/upload`, 
					filePath: img,
					name: 'file',
					header: {
						Authorization: uni.getStorageSync("token")
					},
					success: (oss) => {
						const data = JSON.parse(oss.data);
						if (this.writeFlag) {
							this.enginnerWriteImages.fileUrls[0] = data.data.url;
							this.enginnerWriteImagesFileUrl = data.data.url;
						} else {
							this.userWriteImages.fileUrls[0] = data.data.url;
							this.userWriteImagesFileUrl = data.data.url;
						}
						this.$nextTick();
					}
				});
			})
			this.getOrderDetail(options.workOrderId)
			this.workOrderId = options.workOrderId
			// 现在可以在页面中使用这些参数了  
			this.getListOrderDeviceTypeCount(options.workOrderId)
		},
		onUnload() {
			uni.$off('q-sign') //移除监听事件
		},
		created() {},
		methods: {
			goSign(num) {
				this.writeFlag = num;
				uni.navigateTo({
					url: '/uni_modules/q-sign/pages/q-sign'
				})
			},
			// 选择设备
			otherFun(item) {
				this.deviceForm = {
					...item,
					workOrderId:this.workOrderId
				}
				this.deviceList.push(this.deviceForm)
				addOrderDeviceTypeCount(this.deviceForm).then((res) =>{
					this.$modal.msgSuccess("添加设备成功")
				})
			},
			// 获取设备
			getDeviceTypeList() {
				getDicts("recycle_device_type").then(response => {
					this.deviceColumns = response.data.map((item, index) => ({
						text: item.dictValue,
						value: item.dictCode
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
				this.$tab.navigateTo(`/pages/work/orderRecycle/selectRecycleDevice`);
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
				if (this.orderStatus === 14) {
					this.editedItem = item; // 将当前点击的设备项保存到数据中
					this.showEditDialog = true; // 显示编辑弹出框
				}
			},
			saveChanges() {
				// 这里可以进行保存操作，比如向后端发送请求更新数据
				if (this.fileList1.length === 0 && this.orderStatus === 14) {
					  this.$modal.msg("请上传到场照片");
					  return
				}
				if (this.fileList2.length === 0 && this.orderStatus >15) {
					  this.$modal.msg("请上传回收后现场照片");
					  return
				}
				if (this.fileList3.length === 0 && this.orderStatus === 15) {
					  this.$modal.msg("请上传打包照片");
					  return
				}
				if (this.fileList4.length === 0 && this.orderStatus === 15) {
					  this.$modal.msg("请上传装车照片");
					  return
				}
				if (this.fileList5.length === 0 && this.orderStatus >15) {
					  this.$modal.msg("请上传回收前现场照片");
					  return
				}
				this.subForm.workOrderId = this.task.workOrderId;
				switch (this.task.workOrderStatusId) {
					case "14":
						this.arriveImages.workOrderId = this.task.workOrderId;
						this.subForm.method = "recycle_ing";
						addOrderMedia(this.arriveImages)
						break;
					case "15":
						this.subForm.method = "recycle_sign";
						this.enginnerWriteImages.workOrderId = this.task.workOrderId;
						this.userWriteImages.workOrderId = this.task.workOrderId;
						this.baleImages.workOrderId = this.task.workOrderId;
						this.entruckingImages.workOrderId = this.task.workOrderId;
						if (this.enginnerWriteCount === null) {
							addOrderMedia(this.enginnerWriteImages)
						}
						if (this.userWriteCount === null) {
							addOrderMedia(this.userWriteImages)
						}
						addOrderMedia(this.baleImages)
						addOrderMedia(this.entruckingImages)
						break;
					case "16":
						this.subForm.method = "recycle_end";
						this.nowImages.workOrderId = this.task.workOrderId;
						this.frontImages.workOrderId = this.task.workOrderId;
						addOrderMedia(this.nowImages)
						addOrderMedia(this.frontImages)
						break;
				}
				this.$modal.confirm('确定提交吗').then(() => {
					updateOrder(this.subForm).then((res) => {
						this.$modal.msg("提交成功");
						uni.reLaunch({
							url: '/pages/work/orderRecycle/index'
						})
					})
				})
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
			// 删除图片
			deletePic(event) {
				this[`fileList${event.name}`].splice(event.index, 1)
			},
			// 新增图片
			async afterRead(event) {
				// 当设置 mutiple 为 true 时, file 为数组格式，否则为对象格式
				let lists = [].concat(event.file)
				let fileListLen = this[`fileList${event.name}`].length
				lists.forEach((item) => {
					this[`fileList${event.name}`].push({
						...item,
						// status: 'uploading',
						// message: '上传中'
					})
				})
				for (let i = 0; i < lists.length; i++) {
					const result = await this.uploadFilePromise(lists[i].url, event.name)
					let item = this[`fileList${event.name}`][fileListLen]
					this[`fileList${event.name}`].splice(fileListLen, 1, Object.assign(item, {
						status: 'success',
						message: '',
						url: result
					}))
					fileListLen++
				}
			},
			uploadFilePromise(url, name) {
				return new Promise((resolve, reject) => {
					uni.$u.http.upload(`${this.BaseUrl}system/oss/upload`, {
						params: {},
						/* 会加在url上 */
						// #ifdef APP-PLUS || H5
						files: [], // 需要上传的文件列表。使用 files 时，filePath 和 name 不生效。App、H5（ 2.6.15+）
						// #endif
						filePath: url, // 要上传文件资源的路径。
						// 注：如果局部custom与全局custom有同名属性，则后面的属性会覆盖前面的属性，相当于Object.assign(全局，局部)
						custom: {
							auth: true
						}, // 可以加一些自定义参数，在拦截器等地方使用。比如这里我加了一个auth，可在拦截器里拿到，如果true就传token
						name: 'file', // 文件对应的 key , 开发者在服务器端通过这个 key 可以获取到文件二进制内容
						// #ifdef H5 || APP-PLUS
						timeout: 60000, // H5(HBuilderX 2.9.9+)、APP(HBuilderX 2.9.9+)
						// #endif
						header: {
							Authorization: uni.getStorageSync("token")
						},
						/* 会与全局header合并，如有同名属性，局部覆盖全局 */
						formData: {}, // HTTP 请求中其他额外的 form data
						// 返回当前请求的task, options。请勿在此处修改options。非必填
						getTask: (task, options) => {},
					}).then((res) => {
						console.log("upload", res);
						if (name == 1) {
							this.arriveImages.fileUrls.push(
								res.data.data.url.replace("blob:", ""),
							)
						} else if (name == 2) {
							this.nowImages.fileUrls.push(
								res.data.data.url.replace("blob:", ""),
							)
						} else if (name == 3) {
							this.baleImages.fileUrls.push(
								res.data.data.url.replace("blob:", ""),
							)
						} else if (name == 4) {
							this.entruckingImages.fileUrls.push(
								res.data.data.url.replace("blob:", ""),
							)
						} else if (name == 5) {
							this.frontImages.fileUrls.push(
								res.data.data.url.replace("blob:", ""),
							)
						} 
						resolve(res.data.data.url)
						// 返回的res.data 已经进行JSON.parse
					}).catch(err => {
			
					})
				})
			},
			// 处理文件选择事件
			handleFileSelect(event, type) {
				console.log('Event:', event)
				const files = event.tempFiles
				// const files = [].concat(event.file)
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
						this.subForm.workOrderId = res.data.workOrderId
						this.subForm.recycleRemark = res.data.recycleRemark
						this.orderStatus = res.data.workOrderStatusId - 0;
						this.savePhotos(res.data.workOrderMediaVos)
					}
				})
			},
			savePhotos(photos) {
				for (let dataElement of photos) {
					this.allPhotos = dataElement.fileUrl;
					switch (dataElement.mediaType) {
						// 打卡照片
						case "10":
							if (dataElement.fileUrl !== null) {
								this.fileList1.push({
									type: "image",
									url: dataElement.fileUrl,
									status: "success",
									name: "",
									message: "",
									thumb: "",
									size: 60489
								});
							}
							break;
						case "11":
							if (dataElement.fileUrl !== null) {
								this.fileList2.push({
									type: "image",
									url: dataElement.fileUrl,
									status: "success",
									name: "",
									message: "",
									thumb: "",
									size: 60489
								});
							}
							break;
						case "12":
							this.enginnerWriteImages.fileUrls[0] = dataElement.fileUrl || null;
							this.enginnerWriteImagesFileUrl = dataElement.fileUrl || null;
							break;
						case "13":
							this.userWriteImages.fileUrls[0] = dataElement.fileUrl || null;
							this.userWriteImagesFileUrl = dataElement.fileUrl || null;
							break;
						case "14":
							if (dataElement.fileUrl !== null) {
								this.fileList3.push({
									type: "image",
									url: dataElement.fileUrl,
									status: "success",
									name: "",
									message: "",
									thumb: "",
									size: 60489
								});
							}
							break;
						case "15":
							if (dataElement.fileUrl !== null) {
								this.fileList4.push({
									type: "image",
									url: dataElement.fileUrl,
									status: "success",
									name: "",
									message: "",
									thumb: "",
									size: 60489
								});
							}
							break;
						case "16":
							if (dataElement.fileUrl !== null) {
								this.fileList5.push({
									type: "image",
									url: dataElement.fileUrl,
									status: "success",
									name: "",
									message: "",
									thumb: "",
									size: 60489
								});
							}
							break;
						default:
							continue;
					}
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		background-color: #f8f8f8;
	}
	.upload-photo {
		background-color: #ffffff;
		margin: 10upx;
		border-radius: 2%;
		padding: 20upx;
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
	.input-feedback {
		padding: 10px;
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
	.write {
		display: flex;
		justify-content: space-around;
	
		.im {
			width: 300rpx;
	
			image {
				width: 200rpx;
				height: 300rpx;
				position: relative;
				left: 30rpx;
			}
		}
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