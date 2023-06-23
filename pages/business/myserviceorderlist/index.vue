<template>
	<view>
		<uni-card>
			<div class="title-text">工单状态</div>
			<u-divider style="margin: 5px ;" />
			<u-subsection 
			:list="list" 
			:current="curNow" 
			mode="subsection"
			@change="sectionChange" />
			<u-divider style="margin: 5px ;" />
			<u-search v-model="keyword" :animation="true" @custom="printKeyWord" />
		</uni-card>

		<uni-card>
			<div class="title-text">工单列表</div>
			<u-divider style="margin: 5px ;" />
			<u-list :show-scrollbar="true" scroll-into-view="true" style="height: 71vh;">
			    <u-swipe-action >
					<u-swipe-action-item 
					:options="options" 
					:threshold="10"
					@click="deleteItem"
					v-for="(order, index) in orderList"
					:key="index" >
						<u-list-item>
							<u-cell 
							:title="order.customerName"
							:value="`${order.status} \n 2023-01-${index + 1}`"
							:label="order.requirementDesc"
							>
							</u-cell>
						</u-list-item>
					</u-swipe-action-item>
			    </u-swipe-action>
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
  claimOrder, acceptOrder, transferOrder, listServiceOrder, assignOrder
} from "@/api/serviceorder/list";

	export default {
		data() {
			return {
				// 工单数 
				orderSize: null,
				// 工单列表
				orderList: [],
				// 查询参数
				queryParams: {},
				show1:true,
				keyword: '',
				list: ['ASSIGNED', '待评价', '待分配', '待审核', '已分配', '已完成'],
				curNow: 0,
				// 删除按钮的样式
				options: [{
					icon: 'trash-fill',
					style: {
						backgroundColor: '#f56c6c',
						width: '40px',
						height: '40px',
						borderRadius: '100px',
						margin: '0 6px'
					}
				}]
			}
		},
		created() {
			this.getList();
		},

		methods: {
			printKeyWord() {
				this.queryParams.keywords = this.keyword;
				this.getList()
			},

			sectionChange(index) {
				this.curNow = index;
				if (index == 0) {
					this.queryParams.status = this.list[0]
				}
				this.getList();
			},
			
			deleteItem(index) {
				console.log('click', index);
				uni.showModal({
					title: '温馨提示',
					content: '确定要删除吗？',
					success: res => {
						if (res.confirm) {
							this.show1 = false
						}
					}
				})
			},
			
			getList() {
				myListServiceOrder(this.queryParams).then(res => {
					this.orderList = res.rows;
					this.orderSize = res.total;
				})
			}
		}
	}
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
</style>