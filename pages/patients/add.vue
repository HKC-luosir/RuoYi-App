<template>
  <view class="container">

    <!-- 表单区域 -->
    <scroll-view class="form-container" scroll-y>
      <!-- 姓名 -->
      <view class="form-item">
        <view class="label">
          <text class="required">*</text>
          <text>姓名</text>
        </view>
        <input 
          v-model="form.patientName" 
          placeholder="请输入姓名"
          placeholder-class="placeholder"
        />
        <text v-if="errors.name" class="error-text">{{ errors.name }}</text>
      </view>

      <!-- 性别 -->
      <view class="form-item">
        <view class="label">
          <text class="required">*</text>
          <text>性别</text>
        </view>
        <view class="gender-selector">
          <text 
            :class="['gender-option', form.sex === '0' && 'selected']"
            @click="form.sex = '0'"
          >男</text>
          <text 
            :class="['gender-option', form.sex === '1' && 'selected']"
            @click="form.sex = '1'"
          >女</text>
        </view>
        <text v-if="errors.gender" class="error-text">{{ errors.gender }}</text>
      </view>

      <!-- 出生日期 -->
      <view class="form-item">
        <view class="label">
          <text class="required">*</text>
          <text>出生日期</text>
        </view>
        <view class="birth-row">
		  <picker mode="date" :value="defaultBirth" :start="startDate" :end="endDate" @change="birtDateChange">
			  
			  <view class="uni-input" v-if="form.birth">{{form.birth}}</view>
			  <view class="placeholder" v-else>请选择出生日期</view>
		  </picker>
          <text class="age-display">{{ age }}</text>
        </view>
        <text v-if="errors.birthDate" class="error-text">{{ errors.birthDate }}</text>
      </view>

      <!-- 手机号 -->
      <view class="form-item">
        <view class="label">
          <text>手机号</text>
        </view>
        <input 
          v-model="form.phonenumber" 
          placeholder="请输入手机号码"
          placeholder-class="placeholder"
          type="number"
          maxlength="11"
        />
        <text v-if="errors.phone" class="error-text">{{ errors.phone }}</text>
      </view>

      <!-- 地址 -->
      <view class="form-item">
        <view class="label">
          <text>地址</text>
        </view>
        <input 
          v-model="form.address" 
          placeholder="请输入地址"
          placeholder-class="placeholder"
		  maxlength="200"
        />
      </view>

      <!-- 既往史 -->
      <view class="form-item">
        <view class="label">
          <text>既往史</text>
        </view>
        <textarea
          v-model="form.pastHistory"
          placeholder="请输入既往史"
          placeholder-class="placeholder"
          maxlength="200"
          auto-height
        />
        <view class="counter">
          {{ form.pastHistory.length }} / 200
        </view>
      </view>
    </scroll-view>

    <!-- 提交按钮 -->
    <view class="submit-area">
      <button class="submit-btn" @click="submitForm">提交</button>
    </view>
  </view>
</template>
<script setup>
import { ref, computed,getCurrentInstance } from 'vue';
import { onReady } from '@dcloudio/uni-app';
import {parseTime} from '@/utils/common.js';
import {createPatient} from '@/api/tcm/patient.js';


const { proxy } = getCurrentInstance();
// 获取当前日期
let currentDate = new Date();
const startDate= '1900-01-01';
const endDate= parseTime(currentDate,'{y}-{m}-{d}');


// 倒退30年
let defaultBirth=parseTime(currentDate.setFullYear(currentDate.getFullYear() - 30),'{y}-{m}-{d}');
  
// 表单数据模型
const form = ref({
  patientName: '',
  sex: '0',
  birth: '',
  phonenumber: '',
  address: '',
  pastHistory: ''
})

// 错误提示信息
const errors = ref({
  name: '',
  gender: '',
  birthDate: '',
  phone: ''
})

// 年龄计算
const age = computed(() => {
  if (!form.value.birth) return ''
  const birthYear = new Date(form.value.birth).getFullYear()
  const currentYear = new Date().getFullYear()
  return `${currentYear - birthYear}岁`
})

// 表单验证规则
const validate = () => {
  let isValid = true
  
  // 重置错误信息
  errors.value = { name: '', gender: '', birthDate: '', phone: '' }
  
  // 姓名验证 (2-10个汉字)
  if (!form.value.patientName) {
    errors.value.name = '姓名不能为空'
    isValid = false
  } else if (!/^[\u4e00-\u9fa5]{2,10}$/.test(form.value.patientName)) {
    errors.value.name = '请输入2-10个汉字'
    isValid = false
  }
  
  // 性别验证
  if (!form.value.sex) {
    errors.value.gender = '请选择性别'
    isValid = false
  }
  
  // 出生日期验证
  if (!form.value.sex) {
    errors.value.birthDate = '请选择出生日期'
    isValid = false
  }
  
  // 手机号验证 (可选但需符合格式)
  if (form.value.phonenumber && !/^1[3-9]\d{9}$/.test(form.value.phonenumber)) {
    errors.value.phone = '手机号格式不正确'
    isValid = false
  }
  
  return isValid
}

// 提交表单
const submitForm = () => {
	
  if (validate()) {
	createPatient(form.value).then(res=>{
		uni.showToast({
		  title: '提交成功',
		  icon: 'success'
		});
		//back to last
		uni.navigateBack();
	}) 

  }
}

function birtDateChange(e){
	form.value.birth = e.detail.value
}

</script>



<style lang="scss" scoped>
.container {
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.form-container {
  background-color: #fff;
  flex: 1;
  padding: 0 30rpx;
}

.form-item {
  padding: 30rpx 0;
  border-bottom: 1rpx solid #eee;
  position: relative;
}

.label {
  font-size: 30rpx;
  color: #333;
  margin-bottom: 20rpx;
}

.required {
  color: #f56c6c;
  margin-right: 8rpx;
}

input, textarea {
  font-size: 28rpx;
  color: #333;
  width: 100%;
}

input {
  height: 40rpx;
}

.placeholder {
  color: #999;
  font-size: 28rpx;
}

.gender-selector {
  display: flex;
  margin-top: 10rpx;
}

.gender-option {
  padding: 8rpx 24rpx;
  border: 1rpx solid #c0c4cc;
  border-radius: 6rpx;
  margin-right: 20rpx;
  font-size: 28rpx;
}

.selected {
  background-color: #007aff;
  color: #fff;
  border-color: #007aff;
}

.birth-row {
  display: flex;
  align-items: center;
}

.age-display {
  color: #999;
  margin-left: 30rpx;
  font-size: 26rpx;
}

.error-text {
  position: absolute;
  bottom: 8rpx;
  left: 0;
  color: #f56c6c;
  font-size: 24rpx;
}

.counter {
  text-align: right;
  color: #999;
  font-size: 24rpx;
  margin-top: 10rpx;
}

.submit-area {
  padding: 40rpx 30rpx;
  background-color: #f5f5f5;
}

.submit-btn {
  background-color: #007aff;
  color: #fff;
  border-radius: 40rpx;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 30rpx;
}
</style>
