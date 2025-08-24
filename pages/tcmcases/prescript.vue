<template>
	<view class="container">
		<view class="example">
			<uni-easyinput suffixIcon="keywords" v-model="value" placeholder="输入中药或者方剂的拼音首字母" @iconClick="searchMaterials"></uni-easyinput>
			<view class="search-result-section">
				<view v-for="ele in searchList">
					<uni-tag :text="ele.originName" :type="computeStyle(ele.type)"></uni-tag>
				</view>
			</view>
			<!-- 克数 -->
			<!-- <view class="how-many">
				<view v-for="ele in grammages">
					<uni-tag :text="ele.label" @click="triggerGrammage(ele.value)" type="success"></uni-tag>
				</view>
			</view> -->
			<!-- 处理方式 -->
			<!-- <view class="deal-it">
				<view v-for="ele in dealWays">
					<uni-tag :text="ele.label" @click="triggerDealWay(ele.value)" type="success"></uni-tag>
				</view>
			</view> -->
			<!-- 处方内容 -->
			<view class="prescript-content">
				<uni-easyinput type="textarea" v-model="prescriptContent.prescript" :clear-icon="false"/>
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


	const {
		proxy
	} = getCurrentInstance()
	
	const keywords=ref();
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

	function searchMaterials(){
		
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

	function computeStyle(type){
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