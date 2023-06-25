<template>
	<view>
		<uni-card v-if="showDetail">
			<uni-section titleFontSize="18px" title="工单详情" type="line">
				<uni-list>
					<uni-list-item title="工单编号" :rightText="this.order.serviceOrderId" />
					<uni-list-item title="提单人" :rightText="this.order.submitterName" />
					<uni-list-item title="提单时间" :rightText="this.order.submitterTime" />
					<uni-list-item title="派单人" :rightText="this.order.dispatcherName" />
					<uni-list-item title="客户" :rightText="this.order.customerName" />
					<uni-list-item title="工程师" :rightText="this.order.servicerName" />
					<uni-list-item title="团队" :rightText="this.order.teamName" />
					<uni-list-item title="状态" :rightText="getStatusName(this.order.status)" />
					<uni-list-item title="更新时间" :rightText="this.order.submitDate" />
					<u-collapse>
						<u-collapse-item  title="问题描述" :isLink="true" >
							<!-- <text slot="value" >自定义内容</text> -->
							{{this.order.requirementDesc}}
						</u-collapse-item>
					</u-collapse>
				</uni-list>
			</uni-section>
		</uni-card>
		
		
		<uni-card>
			<uni-section titleFontSize="18px" title="问题附件" type="line">
			</uni-section>
		</uni-card>
		
		<uni-card>
		</uni-card>
		
		<w-rate :rating-data="rateDict"></w-rate>
	</view>
</template>

<script>
import {
	getServiceOrder
} from "@/api/serviceorder/list";
import wRate from '@/pages/common/rate/index.vue'
import {addServiceEvaluation, getServiceEvaluation} from "@/api/serviceorder/evaluation";
export default {
	components: {
		wRate
	},
	data() {
		return {
			orderId: null,
			order: null,
			showDetail: false,
		    rateDict: [
			    { rateName: "总体评价", rateKey:"overallLevel", rateValue: null },
			    { rateName: "服务水平", rateKey:"serviceLevel", rateValue: null },
			    { rateName: "技术水平", rateKey:"technicalLevel", rateValue: null },
			    { rateName: "工作效率", rateKey:"workingEfficiency", rateValue: null },
		    ],
			rateForm: {
				// 总体水平
				overallLevel: null,
				// 服务水平
				serviceLevel: null,
				// 技术水平
				technicalLevel: null,
				// 工作效率
				workingEfficiency: null,
				// 评价时间
				evaluationTime: null,
				// 评价内容
				evaluationContent: null,
				// 对应工单ID
				serviceOrderId:null
			  },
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
		}
	},
	created() {
		this.getOrderId();
		this.getOrderDetail();
		this.getServiceRate();
	},
	methods: {
		// 获取工单详情
		getOrderDetail() {
			getServiceOrder(this.orderId).then(res => {
				this.order = res.data;
				this.showDetail = true;
			})
		},
		// 获取对应工单ID 的评价数据 TODO
		getServiceRate() {
			getServiceEvaluation(this.orderId).then(res => {
				this.rateForm = res.data;
				this.rateFormToRateDate(res.data);
			});
		},
		// 将rateFrom数据 转为 rateDict数据
		rateFormToRateDate(rateForm) {
		  this.rateDict.forEach(dict => {
			dict.rateValue = rateForm[dict.rateKey];
			console.log(dict);
		  })
		},
		// 根据status 的id 查 name
		getStatusName(id) {
			const status = this.list.find((item) => item.id === id);
			return status ? status.name : "";
		},
		// 获取路由参数 -- 工单id
		getOrderId() {
			let routes = getCurrentPages();
			this.orderId = routes[routes.length - 1].options.orderId;
		}
	},
}
</script>

<style>

</style>
