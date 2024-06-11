<template>
	<view class="content">
		<view class="Search" style="height: 90px;">
			<view class="saoma_father" >
				<wms-scancode :placeholder="placeholder1" @scodeData="godownData"></wms-scancode>
			</view>
			<view class="saoma_father" >
				<wms-scancode :placeholder="placeholder2" @scodeData="productCodeData"></wms-scancode>
			</view>	
		</view>
		<scroll-view scroll-y="true" style="flex: 1;overflow: auto;" @scrolltolower='scroll' class="scroll-view">
			<view class="scroll-box">
				<u-form >
					<u-form-item label="入库单信息:" labelPosition="top" labelWidth="150">
						<u--textarea v-model="obj" placeholder="请输入内容"></u--textarea>
					</u-form-item>
					<u-form-item label="产品入库:" labelPosition="left" labelWidth="150" class="stroage_button" >
						<u-button hairline text="入库完成"></u-button>
					</u-form-item>
					<u-form-item label="产品编号:" labelWidth="100">
						*******
					</u-form-item>
					<u-form-item label="产品名称:" labelWidth="100">
						*******
					</u-form-item>
					<u-form-item label="产品类别:" labelWidth="100">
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
					</u-form-item>
				</u-form>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				data: [],
				isFocus1: '',
				isFocus2: '',
				Focus3: '',
				Focus4: '',
				Focus5: '',
				query01: '',
				query02: '',
				conditionObj: {},
				userName: '',
				windowHeight:'',
				placeholder1:"请扫描或输入入库单号",
				placeholder2:"请扫描或输入产品编码",
				obj:''
			}
		},
		components:{
			
		},
		onLoad() {

		},
		methods: {
			scanQRCode(keyName) {
			      uni.scanCode({
			        success: (res) => {
			          console.log('扫描结果：' + res.result);
			          // 扫描结果处理逻辑
			        },
			        fail: (err) => {
			          console.error('扫描失败：' + err);
			        }
			      });
			    },
			scroll(){
				
			},
			getDetails() { // 获取收货列表
				let params = {
					username: this.userName,
					searchstr: this.query01,
					Searchstr2: this.query02
				}
				console.log(params,'-------------');
				this.$http.get('/xhwms/rest/pdaapi/wvNoticeController/list', {
					params
				}).then(res => {
					this.data = res.data.obj
					if(!this.data.length) {
						this.query01 = ''
						this.query02 = ''
					}
				})
			},

			preserve(item, index) {
				let data = {
					createBy: this.userName,
					imNoticeItem: item.id,
					proData: item.preprodate,
					tinId: this.conditionObj[`query03${index}`],
					// binId: this.conditionObj[`query04${index}`],
					recDeg: this.conditionObj[`query04${index}`],
					qmOkQuat: this.conditionObj[`query05${index}`]
				}
				if(!data.proData) {
					return uni.showToast({title:'请选择生产日期'})
				}	
				if(!data.tinId) {
					return uni.showToast({title:'请输入托盘'})
				}
				if(!data.qmOkQuat) {
					return uni.showToast({title:'请输入收货数量'})
				}
				let url = `/xhwms/rest/pdaapi/wmInQmIController/save?wmInQmIstr=${JSON.stringify(data)}`
				let that = this
				that.goOn(data, url)
			},

			goOn(data, url) {
				let that = this
				for (var key in data) {
					data[key] = String(data[key]).trim()
				}
				this.$http.post(url).then(res => {
					if (res.data.ok) {
						uni.showToast({
							title: '操作成功',
							icon: 'none'
						})
						that.conditionObj = {}
						that.getDetails()
					} else {
						uni.showToast({
							title: res.data.errorMsg,
							icon: 'none'
						})
					}
				})
			},
			//扫描入库单号
			godownData(data){
				console.log("扫描入库单号:",data)
				this.obj=JSON.stringify(data)
				
			},
			//扫描产品编码
			productCodeData(data){
				console.log("扫描产品编码:",data)
			},
			//扫描容器
			vesselData(data){
				console.log("扫描容器:",data)
				this.obj=JSON.stringify(data)
				
			},
			//扫描仓位编码
			spaceCodeData(data){
				console.log("扫描仓位编码:",data)
			}

		},
	}
</script>

<style scoped lang="less">
@import "./index.less";
</style>
