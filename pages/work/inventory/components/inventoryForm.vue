<template>
  <view class=''>
    <u-overlay :show="show">
        
        <view class="master_view">
            <view class="header">添加物料</view>
            <view>
                <u--input placeholder="请输入筛选条件" border="surround" v-model="seachValue" @blur="getInventoryInit" @confirm="getInventoryInit"></u--input>
            </view>
            <scroll-view :scroll-top="scrollTop" scroll-y="true" class="scroll-Y" @scrolltoupper="upper" @scrolltolower="lower" @scroll="scroll">
                <uni-table border stripe emptyText="暂无更多数据" type="selection" @selection-change="selectionChange">
                    <!-- 表头行 -->
                    <uni-tr>
                        <uni-th width="80" align="center">物料名称</uni-th>
                        <uni-th width="80" align="center">物料编号</uni-th>
                        <uni-th width="80" align="center">物料类型</uni-th>
                        <uni-th width="80" align="center">物料规格</uni-th>
                    </uni-tr>
                    <!-- 表格数据行 -->
                    <uni-tr v-for="(item,index) in tableData" :key="index">
                        <uni-td>{{ item.itemName }}</uni-td>
                        <uni-td>{{item.itemNo}}</uni-td>
                        <uni-td>{{item.itemTypeName}}</uni-td>
                        <uni-td>{{item.itemType}}</uni-td>
                    </uni-tr>

                </uni-table>
            </scroll-view>
            <view class="buttons_box">
                <u-button class="buttons" text="取消"  @click="show = false"></u-button>
				<u-button  class="buttons" type="primary" text="确认" @click="confirm"></u-button>
            </view>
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
    DictType:[],
    formData:{
        inQuantity:'',//入库数量
        boxNo:'',//入库容器
        cellNo:'',//入库库位编号
    },
    scrollTop:0,
    tableData: [],
    // 每页数据量
    pageSize: 10,
    // 当前页
    pageCurrent: 0,
    // 数据总量
    total: 0,
    emitTableData:[],
    currentIndexList:[],
    seachValue:''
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
    this.$refs.uForm.resetFields()
  },
  onReady(){
    
  },
  mounted() {
    this.getInventoryInit()
  },
  methods: {
     //确定
    confirm(){
        this.tableData.map((e,index)=>{
            this.currentIndexList.map(s=>{
                if(s==index){
                    this.emitTableData.push(e)
                }
            })
        })
        this.$emit("emitTableData",this.emitTableData)
        
    },
    //触底
    lower(){
        this.pageCurrent++;
        workApi.getInventoryPage({seachValue:this.seachValue}, {page: this.pageCurrent, size: 10}).then(res=>{
            if(res.content.length>0){
                this.tableData=this.tableData.concat(res.content) ;
            }else{
                uni.$u.toast('没有更多数据了')
            }
        })
    },
    scroll(){},
    upper(){},
    selectionChange(e){
        console.log(e.detail.index)
        this.currentIndexList=e.detail.index
    },
    getInventoryInit(){
        this.pageCurrent=0
        this.emitTableData=[]
        this.tableData=[]
        workApi.getInventoryPage({seachValue:this.seachValue}, {page: 0, size: 10}).then(res=>{
            this.tableData=res.content;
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
.header{
    width: 100%;
    padding: 10rpx 0;
    box-sizing: border-box;
    text-align: center;
    font-size: 32rpx;
    margin-bottom: 20rpx;
}
.scroll-Y{
    height: 600rpx;
    margin-top: 20rpx;
}
.buttons_box{
    width: 100%;
    padding: 20rpx 0 0 0 ;
    box-sizing: border-box;
    display: flex;
    justify-content: space-between;
    .buttons{
        margin: 0 20rpx;
    }
}

.button_success{
    height: 50rpx;
    width: 120rpx;
    font-size: 12rpx;
}
</style>