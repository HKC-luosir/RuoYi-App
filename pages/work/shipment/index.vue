<template>
	<view class="content">
		<view class="Search" style="height: 90px;">
			<view class="saoma_father" >
				<wms-scancode :placeholder="placeholder1" @scodeData="godownData"></wms-scancode>
			</view>
			<!-- <view class="saoma_father" >
				<wms-scancode :placeholder="placeholder2" @scodeData="productCodeData"></wms-scancode>
			</view>	 -->
		</view>
		{{ obj.result }}
		<scroll-view scroll-y="true" style="flex: 1;overflow: auto;" @scrolltolower='scroll' class="scroll-view">
			<view class="scroll-box">
				<u-form >
					<u-form-item label="出库单信息:" labelPosition="top" labelWidth="150">
						<view class="table_box">
							<view class="table" v-if="tableData.length>0">
								<view class="table_th">
									<view class="table_td">物料名</view>
									<view class="table_td">物料编号</view>
									<view class="table_td">物料类型</view>
									<view class="table_td">数目</view>
									<view class="table_td">状态</view>
								</view>
								<view class="table_tr" v-for="(item,index) in tableData" :key="index" @click="changeItem(item)">
									<view class="table_td">{{ item.itemName }}</view>
									<view class="table_td">{{ item.itemNo }}</view>
									<view class="table_td">{{ item.itemTypeName }}</view>
									<view class="table_td">{{ item.planQuantity }}</view>
									<view class="table_td">{{ queryTYPE(item.shipmentOrderStatus) }}</view>
								</view>
							</view>
							<u-empty  v-else mode="data" icon="http://cdn.uviewui.com/uview/empty/data.png"> </u-empty>
						</view>
					</u-form-item>
					<!-- <u-form-item label="产品入库:" labelPosition="left" labelWidth="150" class="stroage_button" >
						<u-button hairline text="入库完成"></u-button>
					</u-form-item>
					<u-form-item label="产品编号:" labelWidth="100">
						*******
					</u-form-item>
					<u-form-item label="产品名称:" labelWidth="100">
						*******
					</u-form-item>
					<u-form-item label="产品类别:" labelWidth="80">
						*******
					</u-form-item>
					<u-form-item label="产品数量:" labelWidth="100">
						*******
					</u-form-item>
					<u-form-item label="本次入库:" labelWidth="100">
						<u--input placeholder="请输入入库数量" class="stroage_input"></u--input>
					</u-form-item>
					<u-form-item label="容器编码:" labelWidth="100">
						<wms-scancode :placeholder="placeholder1" @scodeData="vesselData"></wms-scancode>
					</u-form-item>
					<u-form-item label="仓位编码:" labelWidth="100">
						<wms-scancode :placeholder="placeholder1" @scodeData="spaceCodeData"></wms-scancode>
					</u-form-item> -->
				</u-form>
			</view>
		</scroll-view>
		<shipMentOverlay v-model="show" :itemData="itemData" @success="confirmModel"></shipMentOverlay>
	</view>
</template>

<script>
import * as workApi from "@/api/work"
import shipMentOverlay from "./components/shipMentOverlay.vue"

	export default {
		components :{
			shipMentOverlay
    	},
		data() {
			return {
				placeholder1:"请扫描或输入出库单号",
				placeholder2:"请扫描或输入产品编码",
				obj:'',
				tableData:[],
				DictType:[], //入库状态
				show:false,
				itemData:{},
				orderId:''
			}
		},
		onLoad() {
			
		},
		onShow(){
			this.queryDictType()
		},
		methods: {
			scroll(){
				
			},
			//扫描出库单号
			godownData(data){
				this.orderId=data
				this.queryReceiptOrder(data)
			},
			//扫描产品编码
			productCodeData(data){
				console.log("扫描产品编码:",data)
				this.queryReceiptOrder(data)
			},
			//扫描容器
			vesselData(data){
				console.log("扫描容器:",data)
				this.obj=JSON.stringify(data)
				
			},
			//扫描仓位编码
			spaceCodeData(data){
				console.log("扫描仓位编码:",data)
			},
			//查找出库单详细信息
			queryReceiptOrder(orderId){
				workApi.getOutboundInfoByCode(orderId).then(res=>{
					console.log(res)
					this.tableData=res.data.details
				})
			},
			//获取出库状态码
			queryDictType(){
				let data='wms_shipment_status'
				// let data='wms_receipt_type'
				workApi.getdictType(data).then(res=>{
					console.log(res)
					this.DictType=res.data;
				})
			},

			//查询发货状态
			queryTYPE(TYPE){
				let label=''
				this.DictType.map(e=>{
					if(TYPE == e.dictValue){
						label=e.dictLabel
					}
				})
				return label
			},
			//
			changeItem(item){
				this.show=true
				this.itemData=item;
			},
			// //查找入库单详细信息
			// queryReceiptOrder(orderId){
			// 	workApi.getInfoByCode(orderId).then(res=>{
			// 		console.log(res)
			// 		this.tableData=res.data.details
			// 	})
			// }
			 //确认退出
			confirmModel(){
				this.show=false
				this.queryReceiptOrder(this.orderId)
			}

		},
	}
</script>

<style scoped lang="less">
@import "./index.less";
</style>
