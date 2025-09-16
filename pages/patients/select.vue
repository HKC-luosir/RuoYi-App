<template>
  <view class="container">

    <!-- 添加按钮 -->
    <view class="add-btn-container">
      <button class="add-btn" @click="handleAdd">添加</button>
    </view>

    <!-- 搜索区域 -->
    <view class="search-container">
      <view class="search-box">
        <uni-icons type="search" size="18" color="#999" />
        <input 
          class="search-input" 
          placeholder="请输入姓名" 
          placeholder-class="placeholder-style"
		      v-model="searchText"
        />
      </view>
      <button class="search-btn" @click="searchPatient">搜索</button>
    </view>



    <!-- 就诊人列表 -->
    <scroll-view class="patient-list" scroll-y  @scrolltolower="loadMore">
      <view 
        v-for="patient in patients" 
        :key="patient.id" 
        class="patient-card"
		@click="handleSelected(patient)"
      >
        <!-- 头像区域 -->
        <view class="avatar">
          <text>{{ patient.patientName.charAt(0) }}</text>
        </view>
        
        <!-- 患者信息 -->
        <view class="info">
          <view class="basic-info">
            <text class="name">{{ patient.patientName }}</text>
            <text class="age">{{ calculateAge(patient.birth) }}岁</text>
            <text class="sex"> | {{ displaySex(patient.sex) }}</text>
          </view>
          
          <view class="history">
            <text>既往史：{{ patient.pastHistory }}</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { reactive, ref,getCurrentInstance } from 'vue';
import {getPatientList} from '@/api/tcm/patient.js';
import {displaySex,calculateAge} from '@/utils/common.js';

const { proxy } = getCurrentInstance();
const searchText = ref('');

const defaultSort = ref({ prop: "patientId", order: "descending"});
const queryParam=reactive({
    pageNum: 1,
    pageSize: 20,
    patientName: '',
    orderByColumn : defaultSort.value.prop,
    isAsc:defaultSort.value.order
	});
// 患者数据
const patients = ref([]);
//提供选择就诊人事件
const emit = defineEmits(['selected'])



function searchPatient(){
	queryParam.patientName=searchText.value;
	queryParam.pageNum=1;
	selectList();
}

/**
 * 新增
 */
function handleAdd(){
	 proxy.$tab.navigateTo('/pages/patients/add');
}

/**
 * 选择就诊人
 */
function handleSelected(p){
	 emit('selected',p);
}

/**
 * 查询列表
 */
function selectList(){
	getPatientList(queryParam).then(res=>{
		patients.value=res.data.rows;
	});
}


function loadMore(){
	queryParam.pageNum++;
	getPatientList(queryParam).then(res=>{
		patients.value=res.data.rows;
	});
}

selectList();

</script>

<style lang="scss" scoped>
/* 全局样式 */
page {
  background-color: #f8f8f8;
  height: 100%;
}

.container {
  display: flex;
  flex-direction: column;
  padding: 15rpx;
  height: 100%;
}


.nav-icons {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.avatar-placeholder {
  width: 50rpx;
  height: 50rpx;
  border-radius: 50%;
  background-color: #e0e0e0;
}

/* 添加按钮 */
.add-btn-container {
  display: flex;
  justify-content: flex-end;
  padding-bottom: 36rpx;
}

.add-btn {
  background-color: #007AFF;
  color: white;
  font-size: 28rpx;
  width: 150rpx;
  height: 60rpx;
  line-height: 60rpx;
  border-radius: 10rpx;
  margin: 0;
}

/* 搜索区域 */
.search-container {
  display: flex;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  background-color: white;
  padding: 20rpx 25rpx;
  border-radius: 10rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  margin-left: 15rpx;
}

.placeholder-style {
  color: #999;
}

.search-btn {
  background-color: #007AFF;
  color: white;
  font-size: 28rpx;
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 10rpx;
}

/* 就诊人卡片 */
.patient-list {
  flex: 1;
  overflow: visible;
}

.patient-card {
  display: flex;
  background-color: white;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.03);
}

.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background-color: #007AFF;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 25rpx;
}

.avatar text {
  color: white;
  font-size: 36rpx;
  font-weight: bold;
}

.info {
  flex: 1;
}

.basic-info {
  margin-bottom: 15rpx;
}

.name {
  font-size: 32rpx;
  font-weight: 500;
  margin-right: 36rpx;
}

.age, .gender {
  font-size: 28rpx;
  color: #666;
}

.history {
  font-size: 26rpx;
  color: #888;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3; /* 限制显示3行 */
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>