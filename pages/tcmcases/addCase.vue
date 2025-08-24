<template>
	<view class="container">
		<view class="example">
			<uni-forms ref="form" :model="tcmCase" labelWidth="80px" label-position="top">
				<uni-forms-item label="就诊人" name="patientId" required>
					<view class="text-info" v-if="tcmCase.patientId">
						<view>
							<text>{{tcmCase.patientName}}</text>
							<text>{{tcmCase.sex}}</text>
							<text>{{age}}</text>
						</view>
						<view>
							<text>{{tcmCase.pastHistory}}</text>
						</view>
						
					</view>
					<view class="text-info" v-else @click="openSelectPatient">请选择就诊人</view>
				</uni-forms-item>
				<uni-forms-item label="主诉" name="chiefComplaint">
					<uni-easyinput type="textarea" v-model="tcmCase.chiefComplaint" placeholder="促使患者就诊的主要症状、体征及持续时间，是疾病主要矛盾的体现" autoHeight
						:maxlength="200" />
				</uni-forms-item>
				<uni-forms-item label="望闻切诊" name="threeChecks">
					<uni-easyinput type="textarea" v-model="tcmCase.threeChecks" :clear-icon="false" placeholder="简明扼要记录望、闻、切诊情况"/>
				</uni-forms-item>
				<uni-forms-item label="诊断" name="what" required>
					<uni-easyinput v-model="tcmCase.what" placeholder="请输入诊断结果" maxlength="64" />
				</uni-forms-item>
				<uni-forms-item label="辨证" name="why">
					<uni-easyinput v-model="tcmCase.why" placeholder="证型是什么" maxlength="64" />
				</uni-forms-item>
				<uni-forms-item label="论治" name="how">
					<uni-easyinput v-model="tcmCase.how" placeholder="怎么治疗" maxlength="64" />
				</uni-forms-item>
				<uni-forms-item label="处方" name="materials" required>
					<view class="chufang" @click="openPrescript">
						<text >
							{{tcmCase.materials}}
						</text>	
					</view>
					
				</uni-forms-item>
				<uni-forms-item label="备注" name="remark">
					<uni-easyinput type="textarea" v-model="tcmCase.remark" autoHeight
						:maxlength="200" />
				</uni-forms-item>
			</uni-forms>
			<button type="primary" @click="submit">提交</button>
		</view>
		<view>
			<uni-popup ref="popupRef" type="top" background-color="#F2F3F5">
				<SelectPatient @selected="onSelectedPatient"/>
			</uni-popup>
			
			<uni-popup ref="popupRef2" type="top" background-color="#F2F3F5">
				<Prescript/>
			</uni-popup>
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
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
		getPatientDetails
	} from '@/api/tcm/patient.js';
	import SelectPatient from '@/pages/patients/select.vue';
	import Prescript from '@/pages/tcmcases/prescript.vue';
	
	const {
		proxy
	} = getCurrentInstance();
	// 创建ref对象，初始值为null
	const  popupRef= ref(null);
	
	const tcmCase=ref({
		patientId: '',
		patientName: "",
		sex: "",
		birth: '',
		age: Number,
		phonenumber: "",
		address: "",
		pastHistory: "" ,
		chiefComplaint:"",
		threeChecks: "",
		what:"",
		why:"",
		how:"",
		materials:"",
		attachment:[],
		remark:""
	});
	
	// 年龄计算
	const age = computed(() => {
	  if (!tcmCase.value.birth) return ''
	  const birthYear = new Date(tcmCase.value.birth).getFullYear()
	  const currentYear = new Date().getFullYear()
	  return `${currentYear - birthYear}岁`
	})
	
	const sexs = [{
		text: '男',
		value: "0"
	}, {
		text: '女',
		value: "1"
	}]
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
		
	}


	function gotoPrescript(){
		uni.navigateBack();
	}
	

	function submit(ref) {
		proxy.$refs.form.validate().then(res => {
			editPatient(tcmCase.value).then(response => {
				proxy.$modal.msgSuccess("更新成功");
				//back to last
				uni.navigateBack();
			})
		})
	}
	
	function openPrescript(){
		proxy.$refs.popupRef2.open('top');
	}
	
	function openSelectPatient(){
		if(popupRef.value){
			popupRef.value.open('top')
		}
	}
	
	function onSelectedPatient(p){
		tcmCase.value=p;
		//防止被复制到remark字段
		p.remark='';
		Object.keys(p).forEach(key => {
		  if (key in p) {
		    tcmCase.value[key] = p[key];
		  }
		});
		
		if(popupRef.value){
			popupRef.value.close()
		}
	}


	onReady(() => {
		proxy.$refs.form.setRules(rules.value);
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
		.chufang{
			color: #323333;
			min-height: 2rem;
			border: 1rpx solid red;
			border-radius: 4rpx;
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