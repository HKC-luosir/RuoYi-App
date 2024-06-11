<template>
  <view class='inventory'>
    <view class="inventory_qrcode">
        <wms-scancode :placeholder="placeholder1" @scodeData="godownData"></wms-scancode>
    </view>
    <scroll-view  scroll-x="true">
        <uni-table border stripe emptyText="暂无更多数据" >
            <!-- 表头行 -->
            <uni-tr>
                <uni-th align="center">无聊编码</uni-th>
                <uni-th align="center">名称</uni-th>
                <uni-th align="left">数量</uni-th>
                <uni-th align="left">本次盘库数</uni-th>
            </uni-tr>
            <!-- 表格数据行 -->
            <uni-tr>
                <uni-td>R-2024-05-25-205102</uni-td>
                <uni-td>Jeson</uni-td>
                <uni-td>100</uni-td>
                <uni-td> 
                    <u--input class="scan_code_input" placeholder="请输入" style="width: 100rpx;" v-model="coding"></u--input>
                </uni-td>
            </uni-tr>
        </uni-table>
    </scroll-view>
    <u-button type="primary" text="提交盘点" class="inventory_button"></u-button>
  </view>
</template>

<script>
export default {
  data () {
   return {
    placeholder1:"请扫描或输入容器编码",
   }
  },
  onLoad(options) {},
  onShow() {},
  methods: {
    //扫描入库单号
    godownData(data){
        console.log("容器编:",data)
        this.obj=JSON.stringify(data)
        
    },
  },
}
</script> 

<style lang='less' scoped>
@import './index.less';
</style>