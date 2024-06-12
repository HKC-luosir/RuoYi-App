<template>
  <view class=''>
    <u-overlay :show="show">
			<view class="master_view">
				<u-form >
					<u-form-item label="产品入库:" labelPosition="left" labelWidth="150" class="stroage_button" >
						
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
					<u-form-item label="已入库数量:" labelWidth="100">
						{{ itemData.realQuantity || ''}}
					</u-form-item>
					<u-form-item label="入库状态:" labelWidth="100">
						{{ queryTYPE(itemData.receiptOrderStatus) }}
					</u-form-item>
					<u-form-item label="本次入库:" labelWidth="100">
						<u--input placeholder="请输入入库数量" class="stroage_input"></u--input>
					</u-form-item>
					<u-form-item label="容器编码:" labelWidth="100">
						<wms-scancode :placeholder="placeholder1" @scodeData="vesselData"></wms-scancode>
					</u-form-item>
					<u-form-item label="仓位编码:" labelWidth="100">
						<wms-scancode :placeholder="placeholder1" @scodeData="spaceCodeData"></wms-scancode>
					</u-form-item>
					<u-form-item  labelWidth="0">
						<u-button class="buttons" text="取消"  @click="show = false"></u-button>
						<u-button  class="buttons" type="primary" text="入库" @click="confirm"></u-button>
					</u-form-item>
					
				</u-form>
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
    placeholder1:"请扫描或输入入库单号",
	placeholder2:"请扫描或输入产品编码",
    DictType:[]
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
    this.queryDictType()
  },
  mounted(){
  },
  onShow() {
    
  },
  methods: {
    //获取状态码
    queryDictType(){
        let data='wms_receipt_status'
        // let data='wms_receipt_type'
        workApi.getdictType(data).then(res=>{
            this.DictType=res.data;
        })
    },

    //查询发货状态
    queryTYPE(TYPE){
        let label=this.DictType.map(e=>{
            if(TYPE==e.dictSort){
                return e.dictLabel
            }
        })
        return label[0]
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
     //确定
    confirm(){
        this.$emit("success",false)
    },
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
</style>