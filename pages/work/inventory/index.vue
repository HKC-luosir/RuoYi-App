<template>
  <view class='inventory'>
    <view class="inventory_qrcode">
      <u--form labelPosition="left"
				:model="formData"
				:rules="rules"
				ref="uForm">
					<u-form-item label="盘点单:"  labelWidth="60" class="stroage_button" >
            <u--input placeholder="请输入入库数量" class="stroage_input" disabled v-model="formData.inventoryCheckNo"></u--input>
					</u-form-item>
					<u-form-item label="容器:" labelWidth="60" prop="boxNo">
						<wms-scancode :placeholder="placeholder1" @scodeData="vesselData" ></wms-scancode>
					</u-form-item>
					<u-form-item label="库位:" labelWidth="60" prop="cellNo">
						<wms-scancode :placeholder="placeholder1" @scodeData="spaceCodeData" :inputValue="value1"></wms-scancode>
					</u-form-item>
					<u-form-item label="盈亏数:" labelWidth="60" prop="inventoryCheckTotal">
            <u--input type="number" disabled class="stroage_input"  v-model="formData.inventoryCheckTotal"></u--input>
					</u-form-item>
					<u-form-item label="备注:" labelWidth="60" prop="remark">
            <u--textarea v-model="formData.remark" placeholder="备注....100字符以内" ></u--textarea>
					</u-form-item>					
				</u--form>
        <u-button type="primary" text="新增物料" class="inventory_button" @click="addMaterial"></u-button>
        <scroll-view :scroll-top="scrollTop" scroll-y="true" class="scroll-Y" @scrolltoupper="upper" @scrolltolower="lower" @scroll="scroll">
          <uni-table border stripe emptyText="暂无更多数据" >
            <!-- 表头行 -->
            <uni-tr>
              <uni-th width="80" align="center">物料编号</uni-th>
              <uni-th width="80" align="center">物料名</uni-th>
              <uni-th  align="center">容器账面库存</uni-th>
              <uni-th  align="center">容器实际库存</uni-th>
              <uni-th  align="center">操作</uni-th>
            </uni-tr>
            <!-- 表格数据行 -->
            <uni-tr v-for="(item,index) in tableData" :key="index">
              <uni-td>{{ item.itemNo }}</uni-td>
              <uni-td>{{item.itemName}}</uni-td>
              <uni-td>{{item.delFlag}}</uni-td>
              <uni-td>
                <u--input placeholder="请输入数量" class="td_input" :min="0" v-model="item.checkQuantity"></u--input>
              </uni-td>
              <uni-td class="td_buttons">
                <u-button type="primary"  plain size="mini" text="说明"></u-button>
                <u-button type="warning " plain  size="mini" text="删除"></u-button>
              </uni-td>
            </uni-tr>
          </uni-table>
        </scroll-view>
        <view class="bottom_buttons">
          <u-button text="取消" class="buttons" @click="addMaterial"></u-button>
          <u-button type="success" text="暂存" class="buttons" @click="addMaterial"></u-button>
          <u-button type="primary" text="盘库结束" class="buttons" @click="addMaterial"></u-button>
        </view>
    </view>
    <inventoryForm v-model="show" :itemData="itemData" @emitTableData="confirmModel" />
    
  </view>
</template>

<script>
import inventoryForm from "./components/inventoryForm.vue"
import * as workApi from "@/api/work"
export default {
  components :{
    inventoryForm
  },
  data () {
   return {
    formData:{
      inventoryCheckNo:'',
      inventoryCheckTotal:'',
      boxNo:'',
      cellNo:'',
      remark:'',
    },
    placeholder1:"请扫描或输入容器编码",
    placeholder2:"请扫描或输入库位编码",
    rules:{
        boxNo:[
            {
                asyncValidator: (rule, value, callback) => {
                    console.log('校验',this.formData.boxNo)
                    if(this.formData.boxNo==''){
                        callback(new Error("容器编码不能为空"))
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
                        callback(new Error("库位不能为空"))
                    }else{
                        console.log("校验通过")
                        callback()
                    }
                },
            }
        ]
    },
    scrollTop:0,
    tableData: [],
    // 每页数据量
    pageSize: 10,
    // 当前页
    pageCurrent: 1,
    // 数据总量
    total: 0,
    show:false,
    itemData:{},
    value1:''
   }
  },
  onLoad(options) {
    // console.log(this.randomId())
    this.randomId()
  },
  onShow() {
    
  },
  methods: {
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
    lower(){},
    scroll(){},
    upper(){},
    //新增物料
    addMaterial(){
      this.$refs.uForm.validate().then(res=>{
        this.show=true
      }).catch(e=>{
        console.log("报错")
      })
    },
    randomId() {
      let currentDate = new Date();
      let currentTime = currentDate.toLocaleString();
      this.formData.inventoryCheckNo= 'IV-'+currentTime.replaceAll(" ","").replaceAll("/","-").replaceAll(":","")
    },
    confirmModel(data){
      this.tableData=data;
      this.show=false
    }
  },
}
</script> 

<style lang='less' scoped>
@import './index.less';
</style>