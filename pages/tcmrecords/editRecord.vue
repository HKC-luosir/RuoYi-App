<template>
	<view class="container">
		<!-- uni-forms表单 -->
		<uni-forms ref="form" :model="tcmCase" :rules="rules" label-width="120" label-position="top">
			<scroll-view class="form-container" scroll-y>
				<!-- 就诊人 -->
				<uni-forms-item label="就诊人" name="patientId" required>
					<view class="patient-select" v-if="tcmCase.patientId">
						<view class="patient-info">
							<text class="patient-name">{{ tcmCase.patientName }}</text>
							<text class="patient-detail">{{ tcmCase.sex == 0 ? '男' : '女' }} | {{ age }}</text>
						</view>
						<view class="patient-history">
							<text>既往史：{{ tcmCase.pastHistory ||'无' }}</text>
						</view>
					</view>
					<view class="patient-placeholder" v-else>
						<text>请选择就诊人</text>
					</view>
				</uni-forms-item>

				<!-- 主诉 -->
				<uni-forms-item label="主诉" name="chiefComplaint" required>
					<uni-easyinput v-model="tcmCase.chiefComplaint"
						placeholder="促使患者就诊的主要症状、体征及持续时间，是疾病主要矛盾的体现" autoHeight :maxlength="128"
						:show-word-limit="true" />
				</uni-forms-item>

				<!-- 现病史 -->
				<uni-forms-item label="现病史" name="currentHistory">
					<uni-easyinput type="textarea" v-model="tcmCase.currentHistory"
						placeholder="包括疾病的发生、演变、诊治的全过程，以及当前的自觉症状。" autoHeight :maxlength="500"
						:show-word-limit="true" />
				</uni-forms-item>

				<!-- 按语 -->
				<!-- <uni-forms-item label="按语" name="remark">
					<uni-easyinput type="textarea" v-model="tcmCase.remark" placeholder="论述对本病的思辨特点，是对病案的重点和精华的提炼总结" autoHeight :maxlength="500"
						:show-word-limit="true" />
				</uni-forms-item> -->
			</scroll-view>
		</uni-forms>

		<!-- 提交按钮 -->
		<view class="submit-area">
			<button class="submit-btn" @click="submit">提交</button>
		</view>

		<!-- 弹窗组件 -->
		<view>
			<uni-popup ref="popupRef" type="right" background-color="#F2F3F5">
				<SelectPatient @selected="onSelectedPatient" />
			</uni-popup>

		</view>
	</view>
</template>
<script setup>
	import {
		ossUpload
	} from '@/js_sdk/jason-alioss-upload/oss.js'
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
		parseTime,
		calculateAge
	} from '@/utils/common.js';
	import {
		addRecord,
		updateRecord,
		getRecordDetail
	} from '@/api/tcm/record.js';
	import SelectPatient from '@/pages/patients/select.vue';
	import Prescript from '@/pages/tcmcases/prescript.vue';
	import {
		mediaPreviewUrl
	} from '@/utils/common'
	import {
		deleteFile
	} from '@/api/tcm/common.js';
	const {
		proxy
	} = getCurrentInstance();
	// 创建ref对象，初始值为null
	const popupRef = ref(null);
	const readType = ref(0)

	const tcmCase = ref({
		dataType: "WRITE",
		recordId:null,
		patientId: '',
		patientName: "",
		sex: "",
		birth: '',
		age: Number,
		phonenumber: "",
		address: "",
		pastHistory: "",
		chiefComplaint: "",
		currentHistory:"",
		remark: "",
	});

	// 年龄计算
	const age = computed(() => {
		if (!tcmCase.value.birth) return ''
		return calculateAge(tcmCase.value.birth) + '岁'
	})

	const sexs = [{
		text: '男',
		value: "0"
	}, {
		text: '女',
		value: "1"
	}]
	const rules = ref({
		chiefComplaint: {
			rules: [{
				required: true,
				errorMessage: '主诉不能为空'
			}]
		},
		patientName: {
			rules: [{
				required: true,
				errorMessage: '就诊人不能为空'
			}]
		},
		
	})

	function getDetails(id) {

	}

	function getPicUrl(url) {
		return url.indexOf('http') == -1 ? mediaPreviewUrl + url : url
	}

	function gotoPrescript() {
		uni.navigateBack();
	}


	function submit(ref) {
		proxy.$refs.form.validate().then(res => {
			updateRecord({
				...tcmCase.value,
				age: age.value.slice(0, -1)
			}).then(res => {
				proxy.$modal.msgSuccess("更新成功");
				uni.$emit('refreshCaseList');
				proxy.$tab.switchTab('/pages/index')
			})
		})
	}

	

	function openSelectPatient() {
		// popupRef.value.open()
		//传递了type表示是重新选择
		uni.navigateTo({
			url: '/pages/patients/select?type=1'
		})

	}

	function onSelectedPatient(p) {
		// tcmCase.value=p;
		//防止被复制到remark字段
		p.remark = '';
		Object.keys(p).forEach(key => {
			if (key in p) {
				tcmCase.value[key] = p[key];
			}
		});

		if (popupRef.value) {
			popupRef.value.close()
		}
	}

	onReady(() => {
		// openSelectPatient()
		proxy.$refs.form.setRules(rules.value);
		
		uni.$on('choosePatient', (resp) => {
			onSelectedPatient(resp)
		})
	});
	onLoad(async (options) => {
		readType.value = options.type
		// console.log(options)
		
		if (options.recordId) {
			let {
				data
			} = await getRecordDetail({
				recordId: options.recordId
			})
		
			Object.keys(data).forEach(key => {
				if (key in data) {
					tcmCase.value[key] = data[key];
				}
			});
			
			
		}
		if (options.person) {
			let person = JSON.parse(options.person)
			onSelectedPatient(person)
		}
	})
</script>

<style lang="scss" scoped>
	.container {
		background-color: #f5f5f5;
		display: flex;
		flex-direction: column;
		height: 100vh;
	}

	.form-container {
		background-color: #fff;
		flex: 1;
		// padding-bottom: 160rpx;
		margin-top: 20rpx;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
	}

	.patient-select {
		background: #f8fafc;
		padding: 20rpx;
		border-radius: 12rpx;
		border: 1rpx solid #e2e8f0;
		// cursor: pointer;
	}

	.patient-info {
		display: flex;
		align-items: center;
		margin-bottom: 10rpx;
	}

	.patient-name {
		font-size: 30rpx;
		color: #1A1A1A;
		font-weight: 500;
		margin-right: 20rpx;
	}

	.patient-detail {
		font-size: 26rpx;
		color: #666;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		color: #fff;
		padding: 4rpx 12rpx;
		border-radius: 6rpx;
		font-size: 24rpx;
	}

	.patient-history {
		font-size: 26rpx;
		color: #666;
		line-height: 1.4;
	}

	.patient-placeholder {
		background: #f8fafc;
		padding: 20rpx;
		border-radius: 12rpx;
		border: 1rpx dashed #cbd5e1;
		text-align: center;
		color: #94a3b8;
		font-size: 28rpx;
		cursor: pointer;
	}

	.prescription-area {
		background: #f8fafc;
		padding: 20rpx;
		border-radius: 12rpx;
		border: 1rpx solid #e2e8f0;
		cursor: pointer;
		min-height: 80rpx;
		margin-top: 20rpx;

		// display: flex;
		// align-items: center;
		.extra {
			font-size: 24rpx;
			color: #AAAAB4;
			margin-top: 12rpx;

			text {
				margin-right: 12rpx;
			}
		}
	}

	.prescription-text {
		font-size: 28rpx;
		color: #1A1A1A;
		flex: 1;
		line-height: 60rpx;
	}

	.attachment-list {
		gap: 12rpx;

		image {
			width: 200rpx;
			height: 200rpx;
		}

		.attachment-item {
			position: relative;
		}

		.delete-icon {
			position: absolute;
			right: -2px;
			top: -2px;
			z-index: 99;
		}

	}

	.btn {
		margin-left: 24rpx;
		color: #fff;
		font-size: 24rpx;
		padding: 4rpx 12rpx;
		border-radius: 4rpx;

		&:first-child {
			background: #19be6b;
		}

		&:last-child {
			background: #3C6DF8;
		}
	}

	.submit-area {
		padding: 40rpx 30rpx;
		background-color: #fff;
		position: relative;
		bottom: 0;
		left: 0;
		right: 0;
		width: 100%;
		border-top: 1rpx solid #E7EAF2;
		box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
		backdrop-filter: blur(10rpx);
	}

	.submit-btn {
		background-color: #3C6DF8;
		color: #fff;
		border-radius: 8rpx;
		height: 80rpx;
		line-height: 80rpx;
		font-size: 30rpx;
		border: none;
	}

	/* uni-forms组件样式调整 */
	:deep(.uni-forms-item) {
		padding: 24rpx 32rpx 16rpx;
		border-bottom: 24rpx solid #F8F9FA;
		margin-bottom: 0;
	}

	:deep(.uni-forms-item__label),
	.label {
		font-size: 30rpx;
		color: #333;
		font-weight: normal;
		padding-bottom: 0 !important;

		&::before {
			content: '';
			width: 4rpx;
			height: 24rpx;
			background: linear-gradient(135deg, #3b82f6, #1d4ed8);
			border-radius: 2rpx;
			margin-right: 12rpx;
		}
	}

	:deep(.is-required) {
		color: #f56c6c;
		margin-right: 3rpx;
	}

	:deep(.uni-forms-item__content) {
		// margin-top: 20rpx;
	}

	:deep(.uni-easyinput__content),
	:deep(.uni-easyinput__content-textarea) {
		border: none;
		padding: 0;
		border-radius: 8rpx;
		font-size: 28rpx;
	}

	// 占位符样式
	:deep(.uni-input-placeholder),
	:deep(.uni-textarea-placeholder) {
		font-size: 30rpx !important;
		color: #AAAAB4;
	}

	:deep(.uni-easyinput__content-input),
	:deep(.uni-easyinput__content-textarea) {
		padding: 0 !important;
	}

	:deep(.uni-easyinput__content-input),
	:deep(.uni-textarea-textarea) {
		font-size: 30rpx;
		color: #1A1A1A;
	}

	/* 错误提示样式 */
	:deep(.uni-forms-item__error) {
		color: #f56c6c;
		font-size: 24rpx;
		margin-top: 10rpx;
		position: relative;
	}
</style>