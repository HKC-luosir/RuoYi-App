<template>
  <view class="container">
    <!-- uni-forms表单 -->
    <uni-forms ref="form" :model="tcmCase" :rules="rules" label-width="120" label-position="top">
      <scroll-view class="form-container" scroll-y>
        <!-- 就诊人 -->
        <uni-forms-item label="就诊人" name="patientId" required>
          <view class="patient-select" v-if="tcmCase.patientId" @click="openSelectPatient">
            <view class="patient-info">
              <text class="patient-name">{{tcmCase.patientName}}</text>
              <text class="patient-detail">{{tcmCase.sex}} {{age}}</text>
            </view>
            <view class="patient-history">
              <text>{{tcmCase.pastHistory}}</text>
            </view>
          </view>
          <view class="patient-placeholder" v-else @click="openSelectPatient">
            <text>请选择就诊人</text>
          </view>
        </uni-forms-item>

        <!-- 主诉 -->
        <uni-forms-item label="主诉" name="chiefComplaint">
          <uni-easyinput 
            type="textarea" 
            v-model="tcmCase.chiefComplaint" 
            placeholder="促使患者就诊的主要症状、体征及持续时间，是疾病主要矛盾的体现" 
            autoHeight
            :maxlength="200"
            :show-word-limit="true"
          />
        </uni-forms-item>

        <!-- 望闻切诊 -->
        <uni-forms-item label="望闻切诊" name="threeChecks">
          <uni-easyinput 
            type="textarea" 
            v-model="tcmCase.threeChecks" 
            :clear-icon="false" 
            placeholder="简明扼要记录望、闻、切诊情况"
            :maxlength="200"
            :show-word-limit="true"
          />
        </uni-forms-item>

        <!-- 诊断 -->
        <uni-forms-item label="诊断" name="what" required>
          <uni-easyinput 
            v-model="tcmCase.what" 
            placeholder="请输入诊断结果" 
            maxlength="64"
            :clearable="true"
          />
        </uni-forms-item>

        <!-- 辨证 -->
        <uni-forms-item label="辨证" name="why">
          <uni-easyinput 
            v-model="tcmCase.why" 
            placeholder="证型是什么" 
            maxlength="64"
            :clearable="true"
          />
        </uni-forms-item>

        <!-- 论治 -->
        <uni-forms-item label="论治" name="how">
          <uni-easyinput 
            v-model="tcmCase.how" 
            placeholder="怎么治疗" 
            maxlength="64"
            :clearable="true"
          />
        </uni-forms-item>

        <!-- 处方 -->
        <uni-forms-item label="处方" name="materials" required>
          <view class="prescription-area" @click="openPrescript">
            <text class="prescription-text">{{tcmCase.materials || '请选择处方'}}</text>
          </view>
        </uni-forms-item>

        <!-- 备注 -->
        <uni-forms-item label="备注" name="remark">
          <uni-easyinput 
            type="textarea" 
            v-model="tcmCase.remark" 
            autoHeight
            :maxlength="200"
            :show-word-limit="true"
          />
        </uni-forms-item>
      </scroll-view>
    </uni-forms>

    <!-- 提交按钮 -->
    <view class="submit-area">
      <button class="submit-btn" @click="submit">提交</button>
    </view>

    <!-- 弹窗组件 -->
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
.container {
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.form-container {
  background-color: #fff;
  flex: 1;
  padding-bottom: 160rpx;
  margin-top: 20rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.patient-select {
  background: #f8fafc;
  padding: 20rpx;
  border-radius: 12rpx;
  border: 1rpx solid #e2e8f0;
  cursor: pointer;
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
  display: flex;
  align-items: center;
}

.prescription-text {
  font-size: 28rpx;
  color: #1A1A1A;
  flex: 1;
}

.submit-area {
  padding: 40rpx 30rpx;
  background-color: #fff;
  position: fixed;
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

:deep(.uni-forms-item__label) {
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
  margin-top: 20rpx;
}

:deep(.uni-easyinput__content), :deep(.uni-easyinput__content-textarea) {
  border: none;
  padding: 0;
  border-radius: 8rpx;
  font-size: 28rpx;
}

// 占位符样式
:deep(.uni-input-placeholder), :deep(.uni-textarea-placeholder) {
  font-size: 30rpx !important;
  color: #AAAAB4;
}

:deep(.uni-easyinput__content-input), :deep(.uni-easyinput__content-textarea) {
  padding: 0 !important;
}

:deep(.uni-easyinput__content-input), :deep(.uni-textarea-textarea) {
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