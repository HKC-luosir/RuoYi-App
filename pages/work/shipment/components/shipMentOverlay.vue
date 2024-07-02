<template>
  <view class=''>
    <u-overlay :show="show">
			<view class="master_view">
				<u--form labelPosition="left"
				:model="formData"
				:rules="rules"
				ref="uForm">
					<u-form-item label="产品出库:" labelPosition="left" labelWidth="150" class="stroage_button" >
                        <u-button  class="button_success" type="primary" @click="EndWork" :disabled="itemData.shipmentOrderStatus==14||itemData.shipmentOrderStatus==13" text="出库完成"></u-button>
					</u-form-item>
					<u-form-item label="物料名:" labelWidth="100">
						{{ itemData.itemName || ''}}
					</u-form-item>
					<u-form-item label="物料编号:" labelWidth="100">
						{{ itemData.itemNo || ''}}
					</u-form-item>
					<u-form-item label="物料类型:" labelWidth="100">
						{{ itemData.itemTypeName || ''}}
					</u-form-item>
					<u-form-item label="计划数量:" labelWidth="100">
						{{ itemData.planQuantity || ''}}
					</u-form-item>
					<u-form-item label="已出库数量:" labelWidth="100">
						{{ itemData.realQuantity || ''}}
					</u-form-item>
					<u-form-item label="出库状态:" labelWidth="100">
						{{ queryTYPE(itemData.shipmentOrderStatus) }}
					</u-form-item>
					<u-form-item label="本次出库:" labelWidth="100" prop="inQuantity">
						<u--input placeholder="请输入出库数量" class="stroage_input" v-model="formData.inQuantity"></u--input>
					</u-form-item>
					<u-form-item label="容器编码:" labelWidth="100" prop="boxNo">
						<wms-scancode :placeholder="placeholder1" @scodeData="vesselData"></wms-scancode>
					</u-form-item>
					<u-form-item label="仓位编码:" labelWidth="100" prop="cellNo">
						<wms-scancode :placeholder="placeholder1" @scodeData="spaceCodeData" :inputValue="value1"></wms-scancode>
					</u-form-item>
					<u-form-item  labelWidth="0">
						<u-button class="buttons" text="取消"  @click="show = false"></u-button>
						<u-button  class="buttons" type="primary" text="出库" :disabled="itemData.shipmentOrderStatus==14||itemData.shipmentOrderStatus==13" @click="confirm"></u-button>
					</u-form-item>
					
				</u--form>
			</view>
		</u-overlay>
  </view>
</template>

<script>
import * as workApi from "@/api/work"
export default {
    props:{
        itemData:{
            type:Object,
            default(){
                return {}
            }
        },
         /**
         * 通过双向绑定控制显示隐藏
         */
        value: {
            type: Boolean,
            default: false
        },
    },
    
  data () {
   return {
    show:false,
    placeholder1:"请扫描或输入出库容器编号",
	placeholder2:"请扫描或输出库位编号",
    DictType:[],
    formData:{
        inQuantity:'',//入库数量
        boxNo:'',//入库容器
        cellNo:'',//入库库位编号
    },
    
    rules:{
        inQuantity:[
            {required:true,message:'出库数量不能为空'}
        ],
        boxNo:[
            {
                asyncValidator: (rule, value, callback) => {
                    console.log('校验',this.formData.boxNo)
                    if(this.formData.boxNo==''){
                        callback(new Error("出库容器编码不能为空"))
                    }else{
                        console.log("校验通过")
                        callback()
                    }
                },
            }
        ],
        cellNo:[
            {
                asyncValidator: (rule, value, callback) => {
                    if(this.formData.cellNo==''){
                        callback(new Error("出库库位不能为空"))
                    }else{
                        console.log("校验通过")
                        callback()
                    }
                },
            }
        ]
    },
    value1:'12'
   }
  },
  watch:{
    value(val){
        this.show=val
    },
    show(val){
      if(!val){
        this.$emit('input',false)
      }
    }
  },
  onLoad(options) {
      
  },
  created(){
    this.queryDictType()
  },
  onShow() {
    this.$refs.uForm.resetFields()
  },
  methods: {
    //获取状态码
    queryDictType(){
        let data='wms_shipment_status'
        // let data='wms_receipt_type'
        workApi.getdictType(data).then(res=>{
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
        console.log(label)
        return label
    },
    //扫描容器
    vesselData(data){ 
        workApi.getInfoByCodeApp(data).then(res=>{
            this.formData.boxNo=data
            this.formData.cellNo=res.data.rackCell.cellNo
            this.value1=this.formData.cellNo
        })
    },
    //扫描仓位编码
    spaceCodeData(data){
        this.formData.cellNo=data
    },
     //确定
    confirm(){
        this.$refs.uForm.validate().then(res => {
            let params={
                boxNo:this.formData.boxNo,
                cellNo:this.formData.cellNo,
                id:this.itemData.id,
                outQuantity:this.formData.inQuantity,
                shipmentOrderId:this.itemData.shipmentOrderId,
                itemId:this.itemData.itemId
            }
            console.log(params)
            workApi.getOutboundUpBoxWork(params).then(res=>{
                uni.$u.toast('出库成功')
                this.$emit("success",false)
            })
        }).catch(errors => {
            uni.$u.toast('校验失败')
        })
        
    },
    EndWork(){
        let params={
            id:this.itemData.id,
            shipmentOrderId:this.itemData.shipmentOrderId 
        }
        workApi.getOutboundDetailEndWork(params).then(res=>{
            uni.$u.toast('出库完成操作成功')
            this.$emit("success",false)
        })
    }
  },
}
</script> 

<style lang='less' scoped>
.master_view{
    background-color: #fff;
    width: 640rpx;
    position: fixed;
    left: 55rpx;
    top: 100rpx;
    border-radius: 40rpx;
    padding: 40rpx 40rpx;
    box-sizing: border-box;
}
.buttons{
    margin: 0 20rpx;
}
.button_success{
    height: 50rpx;
    width: 120rpx;
    font-size: 12rpx;
}
</style>