<template>
	<view>
		<!-- 新增设备类型弹窗 -->
		<u-modal :show="showAddDialog" title="新增设备类型" @confirm="handleLibAdd" @cancel="canceLibAdd" show-cancel-button
			mask-close-able>
			<view>
				<u-form :model="addItem" ref="uForm">
					<u-form-item label="设备类型">
						<song-data-picker style="width: 100%;" v-model='addItem.deviceTypeId' :localdata="deviceTypes"
							popup-title="请选择设备类型" @change="libOnchange" :openSearch="true"></song-data-picker>

					</u-form-item>
					<u-form-item label="设备品牌">
						<u-input v-model="addItem.deviceBrand" placeholder="请输入设备品牌" />
					</u-form-item>
					<u-form-item label="设备型号">
						<u-input v-model="addItem.deviceModel" placeholder="请输入设备型号" />
					</u-form-item>
					<u-form-item label="临时照片">
						
						<view>
							<u-upload :fileList="fileTemp" @afterRead="handleFileSelect" @delete="deletePic" name="1"
								:maxCount="1">
							</u-upload>
						</view>
						
					</u-form-item>
				</u-form>
				<view>
					<u-image v-if='tempImageUrl'  :src="tempImageUrl" @click.native="viewPhoto(tempImageUrl)" ></u-image>
				</view>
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
						<text>{{ device.deviceType }}/</text>
						<text>{{ device.deviceBrand }}/</text>
						<text>{{ device.deviceModel }}</text>
						<text>{{ device.deviceFlowDirection }}</text>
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
	import {
		listType
	} from '@/api/system/deviceType';
	import upload from '@/utils/upload.js';
	export default {
		data() {
			return {
				tempImageUrl:'',
				fileTemp: [],
				deviceTypes: [],
				deviceBrands: [],
				addItem: {},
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
		methods: {
			//查看大图
			viewPhoto(photoUrl) {
				uni.previewImage({
					current: photoUrl,
					urls: this.allPhotos
				});
			},
			//上传临时照片\	// 删除图片
			deletePic(event) {
				this[`fileList${event.name}`].splice(event.index, 1)
			},
			
			// 处理文件选择事件
			handleFileSelect(event) {
				console.log('Event:', event)
				const file = event.file
				// console.log('Files:', files)
				// 对每个文件执行上传操作
					this.uploadFile(file)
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
			//查询所有的设备类型
			listTypes() {
				let q = {}
				q.disabled = '0'
				listType(q).then(res => {
					if (res.code === 200) {
						res.data.forEach(d => {
							let a = {}
							a.value = d.id;
							a.text = d.code
							this.deviceTypes.push(a)
						})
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
				q.pageSize = 10;
				this.fetchDevices(q)
			}
		}
	}
</script>

<style lang="scss">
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
		padding: 2px 10px 0px 10px;
		/* 内边距，调整以改变按钮大小 */
		border: none;
		/* 无边框 */
		border-radius: 5px;
		/* 圆角 */
		cursor: pointer;
		/* 鼠标悬停时变为手形图标 */
		font-size: 12px;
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