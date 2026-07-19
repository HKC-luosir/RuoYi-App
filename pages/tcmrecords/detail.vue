<template>
	<view class="container">
		<!-- uni-forms表单 -->
		<uni-forms ref="form" :model="tcmCase" :rules="rules" label-width="120" label-position="top" :disabled="true">
			<view class="form-container ly-flex ly-flex-col ly-overflow-y-hidden">
				<!-- 就诊人 -->
				<view class="header-patient" >
					<view class="patient-info">
						<text class="patient-name">{{ tcmCase.patientName }}</text>
						<text class="patient-detail">{{ tcmCase.sex == 0 ? '男' : '女' }} | {{ age }}</text>
					</view>
					<view class="primary-info">
						<view>
							<text class="primary-info-label">主诉：</text>
							<text class="primary-info-content">{{ tcmCase.chiefComplaint || '无' }}</text>
						</view>
						<view>
							<text class="primary-info-label">现病史：</text>
							<text class="primary-info-content">{{ tcmCase.currentHistory ||'无'}}</text>
						</view>
						<view>
							<text class="primary-info-label">既往史：</text>
							<text class="primary-info-content">{{ tcmCase.pastHistory ||'无'}}</text>
						</view>
					
					</view>
					<view class="ly-flex ly-justify-between ly-items-center time-select">
						<!-- 切换外添加一个容器，用于点击事件 -->
						<view @click="next(false)" class="next-icon">
							<uni-icons type="left" size="16"></uni-icons>
						</view>
						<view>{{treatmentLabel}} {{ currentTreatment.createTime }}</view>
						<view @click="next(true)" class="next-icon">
							<uni-icons type="right" size="16"></uni-icons>
						</view>
					</view>
				</view>
				
				<scroll-view class="form-container-content ly-flex-1 ly-overflow-y-hidden" scroll-y>
				
					<!-- 望闻问切 -->
					<uni-forms-item label="望闻问切" name="fourChecks">
						<view class="form-text" v-if=" currentTreatment.fourChecks">{{ currentTreatment.fourChecks }}</view>
						<view class="form-text" v-else-if=" !currentTreatment.attachment || currentTreatment.attachment.length == 0">无</view>
						<view class="attachment-list ly-flex ly-flex-wrap"
							v-if="currentTreatment.attachment && currentTreatment.attachment.length > 0">
							<image v-for="(item, index) in currentTreatment.attachment" :key="index"
								@click="preview(item, currentTreatment.attachment)" mode="aspectFit" :src='getPicUrl(item)'>
							</image>
						</view>
					</uni-forms-item>
					
					<!-- 诊断 -->
					<uni-forms-item label="诊断" name="what" required>
						<view class="form-text">{{ currentTreatment.what || '无' }}</view>
					</uni-forms-item>

					<!-- 辨证 -->
					<uni-forms-item label="辨证" name="why">
						<view class="form-text">{{ currentTreatment.why || '无' }}</view>
					</uni-forms-item>

					<!-- 论治 -->
					<uni-forms-item label="论治" name="how">
						<view class="form-text">{{ currentTreatment.how || '无' }}</view>
					</uni-forms-item>

					<!-- 处方 -->
					<uni-forms-item label="处方" name="materials" required>
						<template #label>
							<view class="label ly-flex ly-items-center">
								<view class=" ly-flex ly-items-center ly-justify-between ly-flex-1">
									<view><text class="is-required">*</text>处方</view>
									<view class="ly-flex ly-items-center">
									</view>
								</view>
							</view>
						</template>
						<view class="prescription-area" @longpress="copyToClipboard">
							<view class="prescription-text" v-if="currentTreatment.dataType != 'IMAGE'">
								{{ currentTreatment.materials || '请选择处方' }}
							</view>
							<image @click="preview(currentTreatment.materials)" mode="aspectFit"
								v-if="currentTreatment.materials && currentTreatment.dataType == 'IMAGE'"
								:src='getPicUrl(currentTreatment.materials)'>
							</image>
							<view v-if="currentTreatment.materials && currentTreatment.dataType === 'WRITE'" class="extra">
								<text>共{{ currentTreatment.medicines }}剂</text>
								<text>一剂{{ currentTreatment.takeTimes }}天</text>
								<text>{{ currentTreatment.whenTake }}服用</text>
							</view>
							<view v-if="currentTreatment.extra && currentTreatment.dataType === 'WRITE'" class="extra">附注：{{ tcmCase.extra
                                }}</view>
						</view>

					</uni-forms-item>
					<!-- 诊疗医按 -->
					<uni-forms-item label="按语" name="insight">
						<view class="form-text">{{ currentTreatment.insight || '无' }}</view>
					</uni-forms-item>
				<!-- 提交按钮 -->
				<view class="action-area">
					<button class="add-btn" @click="handleCopy">添加复诊</button>
					<button class="update-btn" @click="handleEdit">编辑修改</button>
				</view>
				</scroll-view>
				
			</view>
		</uni-forms>
		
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
		addTreatment,
		updateTreatment,
		getRecordDetail,
		getNextTreatment
	} from '@/api/tcm/record.js';
	import {
		deleteFile
	} from '@/api/tcm/common.js';
	
	import SelectPatient from '@/pages/patients/select.vue';
	import Prescript from '@/pages/tcmrecords/prescript.vue';
	import {
		mediaPreviewUrl
	} from '@/utils/common'
	const {
		proxy
	} = getCurrentInstance();
	// 创建ref对象，初始值为null
	const popupRef = ref(null);
	const readType = ref(0)
	
	const currentTreatment=ref({
		treatmentId:null,
		sortNo:null,
		dataType: "WRITE",
		what: "",
		why: "",
		how: "",
		materials: "",
		attachment: [],
		medicines: "",
		takeTimes: "",
		whenTake: "",
		extra: "",
		insight: "",
		createTime:""
	});



	const tcmCase = ref({
		patientId: '',
		patientName: "",
		sex: "",
		birth: '',
		age: Number,
		phonenumber: "",
		address: "",
		pastHistory:"",
		currentHistory:"",
		chiefComplaint: "",
		fourChecks: "",
		firstTreatmentId:"",
		lastTreatmentId:"",
		currentTreatmentId:"",
		currentSortNo:"",
		lastTreatmentTime:"",
		dataType: "WRITE",
		what: "",
		why: "",
		how: "",
		materials: "",
		attachment: [],
		medicines: "",
		takeTimes: "",
		whenTake: "",
		extra: "",
		remark: "",
		insight: ""
	});

	// 年龄计算
	const age = computed(() => {
		if (!tcmCase.value.birth) return ''
		return calculateAge(tcmCase.value.birth) + '岁'
	})
	//诊治顺序计算
	const treatmentLabel = computed(() => {
		if (!currentTreatment.value.sortNo) {
			return ''
		}
		if(currentTreatment.value.sortNo==1){
			return "初诊";
		}
		return  currentTreatment.value.sortNo + '诊'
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

	

	function getPicUrl(url) {
		return url.indexOf('http') == -1 ? mediaPreviewUrl + url : url;
	}

	

	function openSelectPatient() {
		// popupRef.value.open()
		//传递了type表示是重新选择
		uni.navigateTo({
			url: '/pages/patients/select?type=1'
		})

	}

function handleCopy() {
	//0:新增  1：编辑 2：复制
	uni.navigateTo({
		url: "/pages/tcmrecords/saveTreatment?type=2" + "&recordId=" + tcmCase.value.recordId,
	})
}

function handleEdit(){
	uni.navigateTo({
		url: "/pages/tcmrecords/saveTreatment?type=1" + "&recordId=" + tcmCase.value.recordId+"&treatmentId="+currentTreatment.value.treatmentId,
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

	//复制处方栏的内容到剪贴板
	function copyToClipboard() {
		let copiedText=tcmCase.value.materials;
	
	      uni.setClipboardData({
			// 要复制的文本
	        data: copiedText, 
	        success: () => {
	          // 复制成功后的回调
	          uni.showToast({
	            title: '复制成功',
	            icon: 'success',
	            duration: 2000
	          });
	        },
	        fail: (err) => {
	          // 复制失败的回调
	          console.error('复制失败:', err);
	          uni.showToast({
	            title: '复制失败',
	            icon: 'none',
	            duration: 2000
	          });
	        }
	      });
	}
	// 上一个下一个切换
	function next(isNext) {
		const defaultSort = isNext? "ascending": "descending" ;
		getNextTreatment({
			treatmentId: currentTreatment.value.treatmentId,
			recordId:  tcmCase.value.recordId,
			isNext
		}).then(res => {
			if (res.data) {
				currentTreatment.value=res.data;
			} else {
				uni.showToast({
					title: `没有${isNext ? '更新' : '更早'}的诊治记录`,
					icon: 'none'
				})
				return
			}
		})
	}
	// 预览图片
	function preview(url, list) {
		let previewList = list ? list : [url]
		previewList = previewList.map(item => {
			return getPicUrl(item)
		})
		uni.previewImage({
			current: getPicUrl(url),
			urls: previewList
		})
	}
	
	//设置获取到的数据
	function setProperties(data){
		Object.keys(data).forEach(key => {
			if (key in data) {
				tcmCase.value[key] = data[key];
			}
		});
		tcmCase.value.recordId = data.recordId
		tcmCase.value.createTime = data.createTime
		//保存当前诊治索引位置
		currentTreatment.value.treatmentId=data.currentTreatmentId;
		currentTreatment.value.sortNo=data.currentSortNo;
		currentTreatment.value.createTime=data.lastTreatmentTime;
		currentTreatment.value.dataType=data.dataType;
		currentTreatment.value.what=data.what;
		currentTreatment.value.why=data.why;
		currentTreatment.value.how=data.how;
		currentTreatment.value.recordId=data.recordId;
		
		currentTreatment.value.fourChecks=data.fourChecks;
		currentTreatment.value.attachment=data.attachment;
		currentTreatment.value.materials=data.materials;
		currentTreatment.value.medicines=data.medicines;
		currentTreatment.value.takeTimes=data.takeTimes;
		currentTreatment.value.whenTake=data.whenTake;
		currentTreatment.value.extra=data.extra;
		currentTreatment.value.insight=data.insight;
	}
	
	onReady(() => {
		
		// proxy.$refs.form.setRules(rules.value);

		uni.$off('refreshTreatment');
		//监听刷新诊治记录的事件
		uni.$on('refreshTreatment', (params)=>{
			if(tcmCase.value.recordId){
				proxy.$modal.loading("加载中...")
				getRecordDetail({
					recordId: tcmCase.value.recordId
				}).then((res)=>{
					console.log(res)
					setProperties(res.data);
				}).finally(()=>{
					proxy.$modal.closeLoading();
				});
				
			}
		});
	});
	onLoad(async (options) => {
		readType.value = options.type
		if (options.recordId) {
			let {
				data
			} = await getRecordDetail({
				recordId: options.recordId
			})
			//设置属性
			setProperties(data);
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
		height: 100vh;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
	}

	.header-patient {
		border-radius: 12rpx;
		background-color: #f8fafc;
		z-index: 99;
		padding-top: 20rpx;
	}

	.time-select {
		padding: 14rpx 32rpx;
		border-bottom: 1rpx solid #E7EAF2;
		border-top: 1rpx solid #E7EAF2;
		background: #EEF3FF;
	}

	.next-icon {
		padding: 6rpx 12rpx;
	}

	.primary-info {
		font-size: 26rpx;
		color: #666;
		line-height: 1.4;
		padding: 0  20rpx;
		margin-bottom: 10rpx;
	}

	.patient-info {
		display: flex;
		align-items: center;
		margin-bottom: 10rpx;
		padding: 0  20rpx;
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

	.copy-case {
		width: 36rpx;
		height: 36rpx;
		position: absolute;
		right: 36rpx;
		top: 16rpx;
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

	.action-area {
		padding: 20rpx 30rpx;
		background-color: #fff;
		width: 100%;
		border-top: 1rpx solid #E7EAF2;
		box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
		backdrop-filter: blur(10rpx);
	}

	.add-btn {
		margin-bottom: 24rpx;
		background-color: #3C6DF8;
		color: #fff;
		border-radius: 8rpx;
		height: 80rpx;
		line-height: 80rpx;
		font-size: 30rpx;
		border: none;
	}
	
	.update-btn {
		margin-bottom: 24rpx;
		background-color: #F8F8F8;
		color: #323232;
		border-radius: 8rpx;
		height: 80rpx;
		line-height: 80rpx;
		font-size: 30rpx;
		border: none;
	}

	/* uni-forms组件样式调整 */
	:deep(.uni-forms-item) {
		padding: 24rpx 32rpx 16rpx;
		border-bottom: 12rpx solid #F8F9FA;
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

	.form-text {
		font-size: 30rpx;
		margin-bottom: 28rpx;
		color: #1A1A1A;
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
	}
</style>