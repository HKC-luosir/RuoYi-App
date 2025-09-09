<template>
  <view class="container">
    <!-- uni-forms表单 -->
    <uni-forms ref="formRef" :model="patient" :rules="rules" label-width="120" label-position="top">
      <scroll-view class="form-container" scroll-y>
        <!-- 姓名 -->
        <uni-forms-item label="姓名" name="patientName" required>
          <uni-easyinput 
            v-model="patient.patientName" 
            placeholder="请输入姓名"
            :clearable="true"
            maxlength="30"
          />
        </uni-forms-item>

        <!-- 性别 -->
        <uni-forms-item label="性别" name="sex" required>
          <uni-data-checkbox 
            v-model="patient.sex" 
            :localdata="sexOptions"
          />
        </uni-forms-item>

        <!-- 出生日期 -->
        <uni-forms-item label="出生日期" name="birth" required>
          <view class="birth-row">
            <uni-datetime-picker 
              v-model="patient.birth"
              type="date"
              :start="startDate"
              :end="endDate"
              placeholder="请选择出生日期"
            />
            <text class="age-display">{{ age }}</text>
          </view>
        </uni-forms-item>

        <!-- 手机号 -->
        <uni-forms-item label="手机号" name="phonenumber">
          <uni-easyinput 
            v-model="patient.phonenumber" 
            placeholder="请输入手机号码"
            type="number"
            :clearable="true"
            maxlength="11"
          />
        </uni-forms-item>

        <!-- 地址 -->
        <uni-forms-item label="地址" name="address">
          <uni-easyinput 
            v-model="patient.address" 
            placeholder="请输入地址"
            :clearable="true"
            maxlength="200"
          />
        </uni-forms-item>

        <!-- 既往史 -->
        <uni-forms-item label="既往史" name="pastHistory">
          <uni-easyinput 
            v-model="patient.pastHistory"
            type="textarea"
            placeholder="请输入既往史"
            :maxlength="200"
            :show-word-limit="true"
          />
        </uni-forms-item>

        <!-- 更新时间 -->
        <uni-forms-item label="更新时间" name="updateTime">
          <view class="update-time">
            <text class="time-text">{{ patient.updateTime }}</text>
          </view>
        </uni-forms-item>
      </scroll-view>
    </uni-forms>

    <!-- 更新、删除按钮 -->
    <view class="submit-area">
	  <button class="delete-btn" @click="deletePatient">删除</button>
      <button class="submit-btn" @click="submitForm">保存</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, getCurrentInstance } from 'vue';
import { onReady, onLoad } from '@dcloudio/uni-app';
import { parseTime } from '@/utils/common.js';
import { getPatientDetails, editPatient, deletePatients } from '@/api/tcm/patient.js';

const { proxy } = getCurrentInstance();
const formRef = ref(null);

// 获取当前日期
let currentDate = new Date();
const startDate = '1900-01-01';
const endDate = parseTime(currentDate, '{y}-{m}-{d}');

// 患者数据
const patient = ref({
  patientId: '',
  patientName: "",
  sex: "",
  birth: '',
  phonenumber: "",
  address: "",
  pastHistory: "",
  updateTime: ""
})

// 性别选项
const sexOptions = ref([
  { value: '0', text: '男' },
  { value: '1', text: '女' }
])

// uni-forms验证规则
const rules = ref({
  patientName: {
    rules: [
      {
        required: true,
        errorMessage: '姓名不能为空'
      },
      {
        pattern: /^[\u4e00-\u9fa5]{2,10}$/,
        errorMessage: '请输入2-10个汉字'
      }
    ]
  },
  sex: {
    rules: [
      {
        required: true,
        errorMessage: '请选择性别'
      }
    ]
  },
  birth: {
    rules: [
      {
        required: true,
        errorMessage: '请选择出生日期'
      }
    ]
  },
  phonenumber: {
    rules: [
      {
        pattern: /^1[3-9]\d{9}$/,
        errorMessage: '手机号格式不正确'
      }
    ]
  }
})

// 年龄计算
const age = computed(() => {
  if (!patient.value.birth) return ''
  const birthYear = new Date(patient.value.birth).getFullYear()
  const currentYear = new Date().getFullYear()
  return `${currentYear - birthYear}岁`
})

// 获取患者详情
function getDetails(id) {
  getPatientDetails(id).then(response => {
    patient.value = response.data
  })
}

// 提交表单
const submitForm = async () => {
  try {
    // 使用uni-forms的验证方法
    await formRef.value.validate()
    
    // 验证通过，更新数据
    await editPatient(patient.value)
    uni.$emit('refreshPatientList');
    
    uni.showToast({
      title: '更新成功',
      icon: 'success'
    });
    
    // 返回上一页
    uni.navigateBack();
  } catch (error) {
    console.log('表单验证失败:', error)
  }
}

// 删除患者
const deletePatient = () => {
  uni.showModal({
    title: '提示',
    content: '确定要删除该患者吗？',
    success: async (res) => {
      if (res.confirm) {
        await deletePatients(patient.value.patientId);
        uni.$emit('refreshPatientList');
        uni.showToast({
          title: '删除成功',
          icon: 'success'
        });
        uni.navigateBack();
      }
    }
  })
}

onReady(() => {
  formRef.value.setRules(rules.value);
});

onLoad((options) => {
  getDetails(options.id);
});
</script>

<style lang="scss" scoped>
.container {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.form-container {
  background-color: #fff;
  flex: 1;
  padding-bottom: 160rpx;
  margin-top: 20rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.birth-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f8fafc;
  padding: 20rpx;
  border-radius: 12rpx;
  border: 1rpx solid #e2e8f0;
}

.age-display {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: #fff;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  font-weight: 500;
  margin-left: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(59, 130, 246, 0.3);
}

.update-time {
  background: #f8fafc;
  padding: 20rpx;
  border-radius: 12rpx;
  border: 1rpx solid #e2e8f0;
}

.time-text {
  color: #64748b;
  font-size: 28rpx;
  font-weight: 500;
}

.submit-area {
  padding: 32rpx 32rpx 40rpx;
  background: #fff;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  width: 100%;
  border-top: 1rpx solid #e2e8f0;
  box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10rpx);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20rpx;
}
.delete-btn {
  background: #fff;
  color: #f56c6c;
  border-radius: 8rpx;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 32rpx;
  font-weight: 600;
  border: 1px solid #f56c6c;
//   box-shadow: 0 8rpx 24rpx rgba(245, 108, 108, 0.4);
  transition: all 0.3s ease;
  flex: 1;
}
.submit-btn {
  background:#3C6DF8;
  color: #fff;
  border-radius: 8rpx;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
//   box-shadow: 0 8rpx 24rpx rgba(59, 130, 246, 0.4);
  transition: all 0.3s ease;
  flex: 1;
  
  &:active {
    transform: translateY(2rpx);
    box-shadow: 0 4rpx 16rpx rgba(59, 130, 246, 0.4);
  }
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
  // margin-top: 20rpx;
}

:deep(.uni-easyinput__content),:deep(.uni-easyinput__content-textarea),:deep(.uni-date-x--border) {
  border: none;
  padding:0;
  border-radius: 8rpx;
  // padding: 20rpx;
  font-size: 28rpx;
}
//占位符样式
:deep(.uni-input-placeholder),:deep(.uni-date__x-input),:deep(.uni-textarea-placeholder) {
  font-size: 30rpx !important;
  color: #AAAAB4;
}
:deep(.uni-easyinput__content-input),:deep(.uni-easyinput__content-textarea) {
  padding: 0 !important;
}

:deep(.uni-easyinput__content-input),:deep(.uni-textarea-textarea),:deep(.uni-date__x-input) {
  font-size: 30rpx;
  color: #1A1A1A;
}

:deep(.uni-data-checkbox) {
  margin-top: 10rpx;
}

:deep(.uni-datetime-picker) {
  flex: 1;
}

:deep(.uni-datetime-picker__container) {
  border: 1rpx solid #e4e7ed;
  border-radius: 8rpx;
  padding: 20rpx;
  font-size: 28rpx;
}

/* 错误提示样式 */
:deep(.uni-forms-item__error) {
  color: #f56c6c;
  font-size: 24rpx;
  margin-top: 10rpx;
}
</style>