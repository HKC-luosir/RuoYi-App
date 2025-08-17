<template>
	<view class="container">
		<view class="example">
			<uni-forms ref="form" :model="patient" labelWidth="80px">
				<uni-forms-item label="就诊人" name="patientId" required>
					<view class="text-info" @click="openSelectPatient">请选择就诊人</view>
				</uni-forms-item>
				<uni-forms-item label="性别" name="sex" required>
					<uni-data-checkbox v-model="patient.sex" :localdata="sexs" />
				</uni-forms-item>
				<uni-forms-item label="出生日期" name="birth" required>
					<uni-datetime-picker type="date" v-model="patient.birth" :clear-icon="false" />
				</uni-forms-item>
				<uni-forms-item label="手机号码" name="phonenumber">
					<uni-easyinput type="digit" v-model="patient.phonenumber" placeholder="请输入手机号码" maxlength="11"
						:clearable="false" />
				</uni-forms-item>
				<uni-forms-item label="地址" name="address">
					<uni-easyinput v-model="patient.address" placeholder="请输入居住地址" :maxlength="200" :clearable="false" />
				</uni-forms-item>
				<uni-forms-item label="既往史" name="pastHistory">
					<uni-easyinput type="textarea" v-model="patient.pastHistory" placeholder="请输入既往病史" autoHeight
						:maxlength="200" />
				</uni-forms-item>
			</uni-forms>
			<button type="primary" @click="submit">提交</button>
		</view>
		<view>
			<uni-popup ref="popupRef" type="top" border-radius="10px 10px 0 0">
				<SelectPatient @selected="onSelectedPatient"/>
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

	const {
		proxy
	} = getCurrentInstance();
	// 创建ref对象，初始值为null
	const  popupRef= ref(null);
	
	const patient = ref({
		patientId: '',
		patientName: "",
		sex: "",
		birth: '',
		phonenumber: "",
		address: "",
		pastHistory: ""
	});
	
	const tcmCase=ref({
		patientId: '',
		patientName: "",
		sex: "",
		birth: '',
		age: Number,
		phonenumber: "",
		address: "",
		pastHistory: "" ,
		complaint:"",
		threeChecks: "",
		what:"",
		why:"",
		how:"",
		attachment:[],
		remark:""
	});
	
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
		getPatientDetails(id).then(response => {
			patient.value = response.data
		})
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
	
	function openSelectPatient(){
		if(popupRef.value){
			popupRef.value.open('top')
		}
	}
	
	function onSelectedPatient(p){
		console.log(p)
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