<template>
	<view>
		<view class="header">
			<uni-search-bar style="width: 100%;" @confirm="search" :focus="true" v-model="searchValue" @blur="blur"
				@input="input" @cancel="cancel" @change="change" @clear="clear">
			</uni-search-bar>
		</view>
		<view class="page">
			<!-- 用户条目列表 -->
			<view class="device-list">
				<view v-for="(u, index) in userList" :key="index" class="device-card"
					@click="handleConfirm(u)">
					<view class="device-card-header">
						{{ u.userId }}
					</view>
					<view class="device-card-content">
						<image style="height: 100rpx;width: 100rpx;" :src="u.avatar"></image>
						<text>{{ u.userName }}</text>
						<!-- 可根据实际情况展示更多设备信息 -->
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import request from '@/utils/request';
	import config from '@/config'
	import upload from '@/utils/upload.js';
	import {listUser} from '@/api/system/user';
	import pickerSearch from '@/components/pickerSearch'
	export default {
		components: {pickerSearch},
		data() {
			return {
				deviceType: null, // 展示的类型
				BaseUrl: "",
				userList: [], // 后端获取的用户列表
				searchValue: '',
				showAddDialog: false
			}

		},
		onShow() {},
		computed: {
			
		},
		created() {
		},
		onLoad(options) {
			this.BaseUrl = config.baseUrl + "/"
		},
		methods: {
	
			// 取消选择设备
			cancel() {
			},
			search(res) {
				
			},
			input(res) {
				this.searchUsers(res)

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
			// 执行搜索操作
			searchUsers(searchQuery) {
				// 这里可以根据需要执行搜索逻辑，例如再次调用后端接口获取符合条件的设备列表
				console.log('执行搜索：', searchQuery);
				if (searchQuery == undefined || searchQuery == null || searchQuery.trim() == '') {
					console.log('请输入正确的查询值');
					return;
				}
				let q = {};
				q.userName = searchQuery
				q.pageNum = 0;
				q.pageSize = 30;
				q.status ='0'
				this.queryListUser(q)
			},
			queryListUser(query){
				listUser(query).then(res =>{
					if(res.code === 200){
						this.userList = res.rows;
					}
				})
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
		font-size: 8px;
		font-weight: bold;
		margin-bottom: 10px;
		border-bottom: 1px solid #ccc;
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