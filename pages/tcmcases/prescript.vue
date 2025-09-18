<template>
	<view class="container">
		<view class="example">
			<uni-easyinput suffixIcon="search" v-model="keyword" placeholder="输入中药或者方剂的拼音首字母" @input="searchMaterials"></uni-easyinput>
			<view class="search-result-section">
				<view v-for="(ele,index) in searchList" :key="index" :class="computeClass(ele.type)">
					<uni-tag :text="ele.originName"  @click="chooseMaterial(ele)"></uni-tag>
				</view>
			</view>
			<view class="search-result-section">
				<view v-for="(item,index) in grammages" :key="index">
					<uni-tag :text="item.label"  @click="chooseWeight(item)"></uni-tag>
				</view>
			</view>
			<view class="search-result-section">
				<view v-for="(item,index) in dealWays" :key="index">
					<uni-tag :text="item.label"  @click="chooseWay(item)"></uni-tag>
				</view>
			</view>
			<view class="prescript-content">
				<uni-easyinput type="textarea" placeholder="请输入中药处方" v-model="prescriptContent.prescript" :clear-icon="false"/>
			</view>
			<!-- 服用方法 -->
			<view class="take-way">
				<view>
					总共<uni-number-box v-model="prescriptContent.medicines" :min="1" :max="99"></uni-number-box>剂
				</view>
				<view>
					一剂<uni-number-box v-model="prescriptContent.takeTimes" :min="0.5" :max="99" :step="0.5"></uni-number-box>天
				</view>
				<view>
					何时服 <uni-data-checkbox mode="tag"  v-model="prescriptContent.whenTake" :localdata="useWhens"></uni-data-checkbox>
				</view>
			</view>
			<button type="primary" @click="submit">提交</button>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		reactive,
		getCurrentInstance
	} from 'vue';
	import {
		onReady,
		onLoad
	} from '@dcloudio/uni-app';
	import {
		parseTime
	} from '@/utils/common.js';
	import {
		getPatientDetails,
		editPatient
	} from '@/api/tcm/patient.js';
	import {
		getMedicineList,
		getComposeDetail
	} from '@/api/tcm/case.js'

	const {
		proxy
	} = getCurrentInstance()
	
	const keyword=ref();
	const prescriptContent=reactive({
		prescript:'',
		medicines:'',
		takeTimes:'',
		whenTake:'',
		extra:''
	});
	
	//id,keywords,type,originName,originId
	let searchList=ref([{"id":1,"type":"ZHONGYAO","originName":"黄芪"},
	{"id":2,"type":"ZHONGYAO","originName":"党参"},
	{"id":3,"type":"FANGJI","originName":"四君子汤"},
	{"id":4,"type":"ZHONGYAO","originName":"阿胶"}
	]);
	
	//克数
	const grammages=ref([{"label":"3g","value":3},{"label":"6g","value":6},
	{"label":"9g","value":9},{"label":"12g","value":12},{"label":"15g","value":15},
	{"label":"20g","value":20},{"label":"30g","value":30},{"label":"50g","value":50}]);

	//煎煮方式
	const dealWays=ref([{"label":"先","value":"先煎"},{"label":"后","value":"后下"},
	{"label":"包","value":"包煎"},{"label":"另","value":"另煎"},{"label":"冲","value":"冲服"},
	{"label":"捣","value":"捣碎"},{"label":"烊","value":"烊化"}]);
	
	//何时服用
	const useWhens=ref([{text:"饭后",value:"饭后"},{text:"饭前",value:"饭前"},{text:"睡前",value:"睡前"},{text:"空腹",value:"空腹"}]);
	
	const rules = ref({
		patientName: {
			rules: [{
				required: true,
				errorMessage: '姓名不能为空'
			}]
		},
		birth: {
			rules: [{
				required: true,
				errorMessage: '出生日期不能为空'
			}]
		},
		phonenumber: {
			rules: [{
				required: true,
				errorMessage: '手机号码不能为空'
			}, {
				pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
				errorMessage: '请输入正确的手机号码'
			}]
		},
		email: {
			rules: [{
				required: true,
				errorMessage: '地址不能为空'
			}]
		}
	})

	function getDetails(id) {
		getPatientDetails(id).then(response => {
			patient.value = response.data
		})
	}

	function searchMaterials(val){
		if(!val){
			searchList.value=[]
			return
		}
		getMedicineList({
			keyword:val
		}).then(res=>{
			searchList.value=res.data
		})
	}
	// 选择中药或方剂
	function chooseMaterial(item){
		if(item.type==='ZHONGYAO'){
			prescriptContent.prescript=!prescriptContent.prescript?item.originName:prescriptContent.prescript+'，'+item.originName
		}else{
			getComposeDetail({
				id:item.originId
			}).then((res)=>{
				let obj=res.data.team?JSON.parse(res.data.team):[]
				let str=''
				obj.map(item=>{
					if(str.length){
						str+='，'
					}
					str+=item.name+item.weight+item.unit
				})
				prescriptContent.prescript=!prescriptContent.prescript?str:prescriptContent.prescript+'，'+str
			})
		}
	}
	// 选择克数
	function chooseWeight(item){
		prescriptContent.prescript+=item.value+'g'
	}
	// 选择方式
	function chooseWay(item){
		prescriptContent.prescript+='['+item.value+']'
	}
	function submit(ref) {
		proxy.$refs.form.validate().then(res => {
			editPatient(patient.value).then(response => {
				proxy.$modal.msgSuccess("更新成功");
				//back to last
				uni.navigateBack();
			})
		})
	}

	function triggerGrammage(g){
		
	}
	
	function triggerDealWay(w){
		
	}

	function computeClass(type){
		if(type=='FANGJI'){
			return "primary";
		}
		else{
			return "default";
		}
	}
	
	onReady(() => {
		proxy.$refs.form.setRules(rules.value);
	});

	onLoad((options) => {
		getDetails(options.id);
	});
</script>

<style lang="scss" scoped>
	.search-result-section{
		display: flex;
		flex-wrap: wrap;
		margin: 24rpx 0;
		border-bottom: 1px solid #E7EAF2;
		::v-deep .uni-tag{
			background: #F5F5F5;
			color:#1A1A1A;
			border:none;
			margin-right:12rpx;
			margin-bottom: 24rpx;
			display: inline-block;
			font-weight: 400;
			font-size: 24rpx;
		}
		.primary{
			::v-deep .uni-tag{
				background: #E4EBFF;
				color: #3C6DF8;
			}
		}
	}
	page {
		background-color: #ffffff;
	}

	.example {
		padding: 12px;
		background-color: #fff;

		.text-info {
			color: #999;
			vertical-align: middle;
		}
	}

	.button-group {
		margin-top: 15px;
		display: flex;
		justify-content: space-around;
	}

	.form-item {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.button {
		display: flex;
		align-items: center;
		height: 35px;
		line-height: 35px;
		margin-left: 10px;
	}
</style>