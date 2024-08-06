<template>
	<view>
		<view class="header">
			<u-tabs :list="statusList" @change="onStatusChange"></u-tabs>
			<uni-search-bar placeholder="请输入" style="width: 100%;" @confirm="search" :focus="true" v-model="searchValue"
				@blur="blur" @input="input" @cancel="cancel" @change="change" @clear="clear">
			</uni-search-bar>
		</view>
		<view class="task-cards-container">
			<view class="task-card" v-for="(task, index) in searchTasks" :key="index">
				<view class="card-content">
					<view class="task-number">{{ task.workOrderId }}</view>
					<view class="separator"></view>
					<view class="task-title">{{ task.workOrderTitle }}</view>
					<view class="task-description">{{ task.workOrderContent }}</view>
					<view class="task-details">
						<text class="detail-item">{{ toFormatTime(task.preArriveCustomerTime )}}/{{ task.customerCompanyName }}</text>
						<text class="detail-item">{{ task.workOrderType }}</text>
						<text
							class="detail-item">{{ task.customerCompanyConnUsername}}/{{task.customerCompanyConnUserTel}}</text>
						<text class="detail-item">{{ task.province+task.city+task.district+task.recycleAddress}}</text>
						<text
							class="detail-item">{{ task.dispWorkOrderRemark === null?'':task.dispWorkOrderRemark }}</text>
					</view>
				</view>
				<view class="task-status">{{ task.workOrderStatus }}</view>
				<button v-if="task.workOrderStatusId === '1' || task.workOrderStatusId === '11'" class="accept-button"
					@click="handleAcceptTask(task)">接单</button>
				<button v-else-if="task.workOrderStatusId === '13'" class="accept-button"
					@click="handleAcceptTask(task)">到场</button>
				<button v-else @click="handleAcceptTask(task)" class="accept-button">详情</button>
			</view>
		</view>
	</view>
</template>

<script>
	import {
		updateOrder,
		listOrder
	} from '@/api/system/order'
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils'

	export default {
		data() {
			return {
				tasks: [],
				searchTasks: [],
				noStatus: ['1','11'],
				ingStatus: ['13', '14', '15', '16'],
				endStatus: ['17', '21', '23', '25'],
				searchStatus:['1'],
				searchValue: '',
				statusList: [{
					name: '未接单',
				}, {
					name: '进行中',
				}, {
					name: '已完成',
				}],
			}
		},
		created() {
			this.getListOrder()
		},
		methods: {
			// 完成未完成
			onStatusChange(item) {
				uni.showLoading({
					title: "正在加载中"
				})
				if (item.index === 0) {
					this.searchStatus = this.noStatus
				} else if(item.index===1){
					this.searchStatus = this.ingStatus
				}else if(item.index===2){
					this.searchStatus = this.endStatus
				}
				this.getListOrder();
				uni.hideLoading()
			},
			
			search(res) {
			
			},
			input(res) {
				this.searchTasks = this.tasks.filter(t =>
					t.workOrderId.toUpperCase().includes(res.toUpperCase())
				);
			},
			clear(res) {
				this.searchTasks = this.tasks;
			},
			blur(res) {
			
			},
			cancel(res) {
				this.searchTasks = this.tasks;
			},
			//处理按钮点击
			handleAcceptTask(task) {
				if (task.workOrderStatusId === '1' || task.workOrderStatusId === '11') {
					let t = {}
					t.method = "recycle_pick_order";
					t.workOrderId = task.workOrderId;
					//接单接口
					updateOrder(t).then(res => {
						this.$modal.msg(res.msg)
						if (res.code === 200) {
							this.getListOrder();
						}
					})
				} else if (task.workOrderStatusId === '13') {
					let t = {}
					t.method = "recycle_arrive";
					t.workOrderId = task.workOrderId;
					//接单接口
					updateOrder(t).then(res => {
						this.$modal.msg(res.msg)
						if (res.code === 200) {
							this.getListOrder();
						}
					})
				} else {
					//进入详情页面
					this.$tab.navigateTo(`/pages/work/orderRecycle/detail?workOrderId=${task.workOrderId}`)
				}
			},
			//格式化时间
			toFormatTime(date) {

				return formatTime(parseDate(date));
			},
			//获取通知列表
			getListOrder() {
				//获取为完成的单子
				let q = {}
				q.workOrderStatusIds = this.searchStatus
				listOrder(q).then(res => {
					if (res.code === 200) {
						this.tasks = res.rows
						this.searchTasks = res.rows;
					}
				})
			},
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		background-color: #f5f6f7;
	}

	.task-cards-container {
		/* 移除 flex-wrap 和 justify-content，让卡片上下排列 */
		margin-bottom: 20px;
		/* 可选，为容器底部添加间距 */
		/* 可以选择为第一个任务卡片添加额外的上边距 */
		margin-top: 10px;
		/* 第一个卡片与容器顶部之间的边距 */
		padding-left: 15px;
		/* 卡片左侧内边距 */
		padding-right: 15px;
		/* 卡片右侧内边距 */
	}

	.task-card {
		position: relative;
		width: 100%;
		background-color: #fff;
		border-radius: 10px;
		overflow: hidden;
		margin-bottom: 10px;
		/* 卡片之间的垂直间距 */
		box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
		/* 可选，为卡片添加阴影效果 */
		padding-top: 5px;
		/* 卡片顶部内边距 */
		padding-left: 15px;
		/* 卡片左侧内边距 */
		padding-right: 15px;
		/* 卡片右侧内边距 */
	}

	.card-content {
		padding: 15px;
	}

	.task-title {
		font-size: 18px;
		font-weight: bold;
		margin-bottom: 10px;
	}

	.task-description {
		font-size: 14px;
		color: #666;
		margin-bottom: 15px;
	}

	.task-number {
		font-size: 12px;
		color: #666;
		margin-bottom: 5px;
		/* 调整编号与分隔线之间的间距 */
		/* border-bottom: 1px solid #ddd; */
		padding-bottom: 5px;
		/* 可选，给分隔线下方一些空间 */
	}

	.separator {
		/* 如果需要进一步的自定义分隔线样式，可以在这里添加 */
		height: 1px;
		background-color: #ddd;
		/* 分隔线的颜色 */
		margin: 5px 0;
		/* 分隔线上下边距 */
	}

	.task-details {
		display: flex;
		flex-direction: column;
	}

	.detail-item {
		font-size: 14px;
		color: #999;
		margin-bottom: 5px;
	}

	.task-status {
		position: absolute;
		/* 绝对定位 */
		top: 10px;
		/* 距离卡片顶部的位置 */
		right: 15px;
		/* 距离卡片右侧的位置 */
		background-color: #f0f0f0;
		padding: 5px 10px;
		border-radius: 5px;
		font-size: 14px;
		color: #666;
	}

	.accept-button {
		position: absolute;
		/* 绝对定位按钮 */
		bottom: 10px;
		/* 距离卡片底部 */
		right: 15px;
		/* 距离卡片右侧 */
		background-color: #2196F3;
		/* 蓝色背景 */
		color: white;
		/* 白色文字 */
		padding: 0px 10px;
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
	.header {
		box-sizing: border-box;
		width: 100%;
		position: sticky;
		top: 0;
		z-index: 999;
		display: flex;
		overflow: hidden;
		justify-content: space-around;
		background:#fff;
		box-shadow:0px 3px 10px rgba(0, 124, 233, 0.16);
		margin-bottom: 10upx;
		/deep/ .u-search__content {
			background-color: #ffffff !important;
		}
		/deep/ .u-search__content__input {
			background-color: #ffffff !important;
		}
	}
</style>