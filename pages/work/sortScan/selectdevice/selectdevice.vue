<template>
	<view>
		<!-- 新增设备类型弹窗 -->
		<u-modal :show="showAddDialog" title="新增设备类型" @confirm="handleLibAdd" @cancel="canceLibAdd" show-cancel-button
			mask-close-able>
			<view>
				<u-form :model="addItem" ref="uForm">
					<u-form-item label="设备类型">
						<view style="padding: 8px 6px;border: 1px solid #dadbde; border-radius: 4px; font-size: 15px; width: 100%;">
							<view class="test-scan">
								<view v-if="!addItem.deviceTypeId" @click="showOpen = true">请选择设备类型</view>
								<view v-else @click="showOpen = true">{{deviceType}}</view>
								<pickerSearch v-model="showOpen" :dataSource='deviceTypes' :pickerValues="[5]" @recload='deviceTypeChange'></pickerSearch>
							</view>
						</view>
						<!-- <song-data-picker style="width: 100%;" v-model='addItem.deviceTypeId' :localdata="deviceTypes"
							popup-title="请选择设备类型" @change="libOnchange" :openSearch="true"></song-data-picker> -->

					</u-form-item>
					<u-form-item label="设备品牌">
						<u-input v-model="addItem.deviceBrand" placeholder="请输入设备品牌" />
					</u-form-item>
					<u-form-item label="设备型号">
						<u-input v-model="addItem.deviceModel" placeholder="请输入设备型号" />
					</u-form-item>
					<u-form-item label="临时照片">
						<view>
							<u-upload 
								:fileList="fileList1" 
								@afterRead="afterRead" 
								@delete="deletePic" 
								name="1" 
								:maxCount="1">
							</u-upload>
						</view>
							<!-- <uni-file-picker limit="1"
								@select="handleFileSelect"></uni-file-picker> -->
					</u-form-item>
				</u-form>
			</view>
		</u-modal>

		<view class="header">
			<button class="accept-button" @click="addLib">新增型号</button>
			<uni-search-bar style="width: 100%;" @confirm="search" :focus="true" v-model="searchValue" @blur="blur"
				@input="input" @cancel="cancel" @change="change" @clear="clear">
			</uni-search-bar>
		</view>
		<view class="page">
			<!-- 设备条目列表 -->
			<view class="device-list">
				<view v-for="(device, index) in deviceList" :key="index" class="device-card"
					@click="handleConfirm(device)">
					<view class="device-card-header">
						{{ device.deviceModel }}
					</view>
					<view class="device-card-content">
						<text>{{ device.deviceType }}</text>
						<text>/{{ device.deviceBrand }}</text>
						<text>/{{ device.deviceModel }}</text>
						<text v-if="device.deviceFlowDirection">/{{ device.deviceFlowDirection }}</text>
						<text>/{{ device.ifReuse?'可再利用':device.ifReuse===false?'不可再利用':'未知' }}</text>
						<!-- 可根据实际情况展示更多设备信息 -->
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import request from '@/utils/request';
	import {
		listModelLibrary,
		listBeforeModelLibrary,
		getModelLibrary,
		addModelLibrary,
		updateModelLibrary,
		delModelLibrary
	} from '@/api/system/modelLibrary';
	import config from '@/config'
	import {
		listType
	} from '@/api/system/deviceType';
	import upload from '@/utils/upload.js';
	import pickerSearch from '@/components/pickerSearch'
	export default {
		components: {pickerSearch},
		data() {
			return {
				showOpen: false, //类型选择弹窗
				deviceType: null, // 展示的类型
				BaseUrl: "",
				tempImageUrl:'',
				fileTemp: [],
				deviceTypes: [],
				deviceBrands: [],
				addItem: {},
				fileList1: [], //临时图片
				deviceList: [], // 后端获取的设备列表
				searchValue: '',
				showAddDialog: false
			}

		},
		onShow() {},
		computed: {
			
		},
		created() {
			this.listTypes()
		},
		onLoad(options) {
			this.BaseUrl = config.baseUrl + "/"
		},
		methods: {
			//查看大图
			viewPhoto(photoUrl) {
				uni.previewImage({
					current: photoUrl,
					urls: this.allPhotos
				});
			},
			//上传临时照片\	// 删除图片
			// deletePic(event) {
			// 	this[`fileList${event.name}`].splice(event.index, 1)
			// },
			
			handleFileSelect(event) {
				console.log('Event:', event)
				const files = event.tempFiles
				console.log('Files:', files)
				// 对每个文件执行上传操作
					this.uploadFile(files[0])
			},
			deviceTypeChange(item) {
				// console.log("1", e)
				this.addItem.deviceTypeId = item.id
				this.deviceType = item.name
				// this.setSelect(e.value[0].id)
				this.cancel()
			},
			// 取消选择设备
			cancel() {
				this.showOpen = false
			},
			// 上传单个文件
			uploadFile(file) {
			
				// 调用上传函数
				upload({
					url: '/system/oss/upload', // 上传的接口地址
					filePath: file.path, // 要上传的文件路径
					formData: {} // 附加的表单数据
				}).then(response => {
					// 上传成功的处理逻辑
					console.log('上传成功', response)
					this.addItem.tempImageUrl=response.data.url
					this.tempImageUrl = response.data.url
				}).catch(error => {
					// 上传失败的处理逻辑
					console.error('上传失败', error)
				})
			
			},
			libOnchange(e) {
				this.addItem.deviceTypeId = e.detail.value[0].value;
			},
			handleLibAdd() {
				this.addItem.temp = true
				addModelLibrary(this.addItem).then(res => {
					if (res.code === 200) {
						this.$modal.msg(res.msg)
						this.canceLibAdd()
					}

				})
			},
			// 新增图片
			async afterRead(event) {
				// 当设置 mutiple 为 true 时, file 为数组格式，否则为对象格式
				let lists = [].concat(event.file)
				let fileListLen = this[`fileList${event.name}`].length
				lists.forEach((item) => {
					this[`fileList${event.name}`].push({
						...item,
						status: 'uploading',
						message: '上传中'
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
						// console.log(res);
						if (name == 1) {
							this.addItem.tempImageUrl=res.data.data.url.replace("blob:", "")	
							this.tempImageUrl = res.data.data.url.replace("blob:", "")	
							// this.deviceForm.tempImageUrl = res.data.data.url.replace("blob:", "")	
						}
						resolve(res.data.data.url)
						// 返回的res.data 已经进行JSON.parse
					}).catch(err => {
			
					})
				})
			},
			// 删除图片
			deletePic(event) {
				this[`fileList${event.name}`].splice(event.index, 1)
			},
			//查询所有的设备类型
			listTypes() {
				let q = {}
				q.disabled = '0'
				listType(q).then(res => {
					if (res.code === 200) {
						// res.data.forEach(d => {
						// 	let a = {}
						// 	a.value = d.id;
						// 	a.text = d.code
						// 	this.deviceTypes.push(a)
						// })
						this.deviceTypes = res.data.map(item => {
						    return {
						      name: item.code,
						      id: item.id
						    };
						});
					}
				})
			},
			//取消新增
			canceLibAdd() {
				this.showAddDialog = false
			},
			addLib() {
				this.addItem = {}
				this.tempImageUrl = ''
				this.showAddDialog = true
			},
			search(res) {

			},
			input(res) {
				this.searchDevices(res)

			},
			clear(res) {},
			blur(res) {

			},
			cancel(res) {

			},

			// 确定数据
			handleConfirm(item) {
				let pages = getCurrentPages() // 获取当前页面栈的实例，以数组形式按栈的顺序给出，第一个元素为首页，最后一个元素为当前页面。
				let prevPage = pages[pages.length - 2] //上一页页面实例
				uni.navigateBack({
					delta: 1,
					success: () => {
						prevPage.$vm.otherFun(item) // 给上一页绑定方法otherFun,传参地址id
					}
				})
			},
			// 从后端获取设备列表的方法
			fetchDevices(q) {
				listModelLibrary(q).then((res) => {
					if (res.code == 200) {
						this.deviceList = res.rows.filter(d => d.ffModelId == null);

					}

				});

			},
			// 执行搜索操作
			searchDevices(searchQuery) {
				// 这里可以根据需要执行搜索逻辑，例如再次调用后端接口获取符合条件的设备列表
				console.log('执行搜索：', searchQuery);
				if (searchQuery == undefined || searchQuery == null || searchQuery.trim() == '') {
					console.log('请输入正确的查询值');
					return;
				}
				let q = {};
				q.deviceModel = searchQuery
				q.pageNum = 0;
				q.pageSize = 30;
				this.fetchDevices(q)
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		background-color: #f8f8f8;
		padding: 20px;
	}

	.search-box {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20px;
	}

	.search-input {
		flex: 1;
		height: 40px;
		padding: 0 15px;
		border: 1px solid #ccc;
		border-radius: 4px;
	}

	.search-icon {
		padding: 10px 20px;
		background-color: #007bff;
		color: #fff;
		border-radius: 4px;
		cursor: pointer;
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
		font-size: 16px;
		font-weight: bold;
		margin-bottom: 10px;
	}

	.device-card-content {
		font-size: 12px;
		color: #555;
	}

	.no-results {
		text-align: center;
		margin-top: 20px;
		color: #555;
	}

	.search {
		background-color: #f8f8f8;
	}

	.header {
		box-sizing: border-box;
		width: 100%;
		position: sticky;
		top: 0;
		z-index: 999;
		display: flex;
		overflow: hidden;
		justify-content: space-around;
		background: #fff;
		box-shadow: 0px 3px 10px rgba(0, 124, 233, 0.16);
		margin-bottom: 10upx;

		/deep/ .u-search__content {
			background-color: #ffffff !important;
		}

		/deep/ .u-search__content__input {
			background-color: #ffffff !important;
		}
	}

	.accept-button {
		width: 20%;
		margin: 10px 0px 10px 5px;
		background-color: #2196F3;
		/* 蓝色背景 */
		color: white;
		/* 白色文字 */
		padding: 4px 10px 0px 10px;
		/* 内边距，调整以改变按钮大小 */
		border: none;
		/* 无边框 */
		border-radius: 5px;
		/* 圆角 */
		cursor: pointer;
		/* 鼠标悬停时变为手形图标 */
		font-size: 10px;
		/* 字体大小，调整以改变按钮大小 */
		text-align: center;
		/* 文字居中 */
		box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
		/* 添加阴影增强立体感 */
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

</style>