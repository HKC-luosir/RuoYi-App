<template>
	<view class="page">
		<view>
			<uni-search-bar @confirm="search" :focus="true" v-model="searchValue" @blur="blur" @input="input"
				@cancel="cancel" @change="change" @clear="clear">
			</uni-search-bar>
		</view>

		<!-- 设备条目列表 -->
		<view class="device-list">
			<view v-for="(device, index) in deviceList" :key="index" class="device-card" @click="handleConfirm(device)">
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

	export default {
		data() {
			return {
				deviceList: [], // 后端获取的设备列表
				searchValue: ''
			}
		},
		onShow() {},
		computed: {

		},
		methods: {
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
</style>