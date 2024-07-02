<template>
    <view class="scan_code">
            <u--input class="scan_code_input" :placeholder="placeholder"  v-model="coding" @blur="getDetails" @confirm="getDetails"></u--input>
            <u-icon name="scan" color="#2979ff" :size="size" @click="ScanCode()"></u-icon>
    </view>
</template>
<script>
    export default{
        props:{
            placeholder:{
                type:String,
                default:'请扫描入库单号'
            },
            size:{
                type:Number,
                default:38
            },
            inputValue:{
                type:String,
                default:''
            }
        },
        data(){
            return{
                EAN:undefined,
                coding:undefined,
            }
        },
        onLoad(options) {
        },
        watch:{
            inputValue(val){
               this.coding=val
               console.log(val)
            },
        },
        onShow() {},
        methods: {
            // 扫码，扫描之后自动调用查询事件
            ScanCode() {
                let that=this;
                // #ifdef APP-PLUS || MP-WEIXIN
                uni.scanCode({
                    onlyFromCamera: true,
                    scanType: ['barCode', 'qrCode'], //条形码+二维码
                    success: function (res) {
                        console.log('条码类型：' + res.scanType);
                        console.log('条码内容：' + res.result);
                        let code=JSON.stringify(data).result
                        that.coding=code;
                        if(res.scanType=='BAR_Code'||res.scanType=='QR_Code'||res.scanType=='PDF_417'){
                            that.$emit("scodeData",code)//处理成功结果
                            that.vibrateShort() //短震动
                        }else{
                            that.vibrateLong() //长震动
                            uni.showToast({
                                icon: "none",
                                title: "请扫描条形码",
                                duration: 1500
                            })
                        }
                    }
                });
                // #endif
                // #ifdef H5
                // console.log("....")
                // #endif
            },
            getDetails(){   //手动输入搜索码
                this.$emit("scodeData",this.coding)
            }
        },
    }
</script>
<style scoped lang="scss">
.scan_code{
    width: 100%;
    display: flex;
    align-items: center;
    justify-content:space-between;
    .scan_code_input{
        box-sizing: border-box;
        height: 100%;
        background-color: #fff;
    }
}
</style>