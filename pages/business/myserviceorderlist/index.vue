<template>
	<view>
		<!-- 搜索区域 -->
		<uni-card>
			<div class="title-text">工单状态</div>
			<u-divider style="margin: 5px ;" />
			<!-- 状态分段筛选器 -->
			<u-subsection :list="list" :current="curNow" mode="subsection" @change="sectionChange" />
			<u-divider style="margin: 5px ;" />
			<!-- 模糊查询筛选框 -->
			<u-search v-model="keyword" :animation="true" @clear="clearKeyWord" @search="printKeyWord" />
		</uni-card>

		<uni-card>
			<div style="display: flex; justify-content:space-between">
				<div class="title-text">工单列表</div>
				<div>
					<u-button 
					size="mini"
					:plain="false"
					shape="circle"
					:hairline="false"
					class="buttonStyle" 
					icon="plus-circle" 
					/>
				</div>
			</div>
			<u-divider style="margin: 5px ;" />
			<u-list style="max-height: 70vh;">
				<u-list-item v-for="(order, index) in orderList">
					<view @click="handleDetail(order.serviceOrderId)">
						<u-swipe-action-item 
							v-show="!loading"  
							:options="options"
							:threshold="10" 
							@click="deleteItem(order.serviceOrderId)" 
							:key="index" 
						>
							<u-cell :title="order.customerName" :value="`${getStatusName(order.status)}
							${order.createTime}`" :label="order.requirementDesc" />
						</u-swipe-action-item>
					</view>
				</u-list-item>
				<div class="loading-container" v-show="loading">
					<i class="loading-icon uni-icons uni-icons-loading"></i>
					<span class="loading-text">加载中...</span>
				</div>
			</u-list>
		</uni-card>
	</view>
</template>

<script>
	import {
		myListServiceOrder,
		getServiceOrder,
		delServiceOrder,
		addServiceOrder,
		claimOrder,
		acceptOrder,
		transferOrder,
		listServiceOrder,
		assignOrder,
	} from "@/api/serviceorder/list";

	export default {
		data() {
			return {
				// 删除列表 用于复合后端删除接口的传入类型
				delList: [],
				page: 0,
				status: "loadmore",
				// 工单数
				orderSize: null,
				// 工单列表
				orderList: [],
				// 查询参数
				queryParams: {},
				keyword: null,
				list: [{
						id: "ASSIGNED",
						name: "已分配"
					},
					{
						id: "WAIT_ASSIGNED",
						name: "待分配"
					},
					{
						id: "WAIT_APPROVED",
						name: "待审核"
					},
					{
						id: "WAIT_EVALUATE",
						name: "待评价"
					},
					{
						id: "PROCESSING",
						name: "处理中"
					},
					{
						id: "COMPLETED",
						name: "已完成"
					},
				],
				curNow: 0,
				// 删除按钮的样式
				options: [{
					icon: "trash-fill",
					style: {
						backgroundColor: "#f56c6c",
						width: "40px",
						height: "40px",
						borderRadius: "100px",
						margin: "0 6px",
					},
				}, ],
				loading: false, // 加载状态
			};
		},
		created() {
			this.sectionChange(0);
		},
		methods: {
			// 评价添加 
			addOrderRate() {
			  this.rateDateToRateForm();
			  this.rateForm.serviceOrderId = this.presentServiceOrderId;
			  addServiceEvaluation(this.rateForm);
			  this.$tab.refreshPage();
			},
			// 清空查询参数
			clearKeyWord() {
				this.queryParams.keywords = null;
				this.getList();
			},
			// 模糊查询
			printKeyWord() {
				this.queryParams.keywords = this.keyword;
				this.getList();
			},
			// 利用status查找工单
			sectionChange(index) {
				this.curNow = index;
				this.queryParams.status = this.list[index].id;
				this.getList();
			},
			// 删除工单
			deleteItem(orderId) {
				console.log("click", orderId);
				uni.showModal({
					title: "温馨提示",
					content: "确定要删除吗？",
					success: (res) => {
						this.delList.push(orderId);
						if (res.confirm) {
							delServiceOrder(this.delList).then((item) => {
								console.log(orderId);
								this.getList();
							});
						}
					},
				});
			},
			// 获取列表
			getList() {
				this.loading = true; // 开始加载
				myListServiceOrder(this.queryParams)
					.then((res) => {
						this.orderList = res.rows;
						this.orderSize = res.total;
					})
					.finally(() => {
						this.loading = false; // 加载完成
					});
			},
			// 根据status 的id 查 name
			getStatusName(id) {
				const status = this.list.find((item) => item.id === id);
				return status ? status.name : "";
			},
			
			handleDetail(orderId) {
				this.$tab
				.navigateTo(`/pages/business/myserviceorderlist/orderdetail/index?orderId=${orderId}`)
			}
		},
		// 
		onLoad(option) {
		    option.orderId;
			
		},
		
		// 下拉加载数据 TODO
		onReachBottom() {
			if (this.page < this.orderSize) {
				this.page += 10;
				this.getList();
			} else {
				this.status = "no-more";
			}
		},
	};
</script>

<style>
	.title-text {
		font-weight: bold;
		font-size: 18px;
	}

	.u-cell-left {
		background-color: aqua;
	}

	.u-cell-right {
		background-color: beige;
	}

	.loading-container {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 10px;
	}

	.loading-icon {
		margin-right: 5px;
	}

	.loading-text {
		font-size: 14px;
		color: #999;
	}
	.buttonStyle {
		border: none;
	}
</style>