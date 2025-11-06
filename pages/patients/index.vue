<template>
  <view class="ly-w-full ly-h-full ly-flex ly-flex-col ly-overflow-hidden">
    <view class="search-container">
      <uni-icons type="search" size="18" color="#999" />
      <input class="search-input" placeholder="请输入姓名" placeholder-class="placeholder-style" v-model="searchText"
        @confirm="searchPatient" />
    </view>
    <!-- <scroll-view class="patient-list" scroll-y @scrolltolower="loadMore"> -->
    <mescroll-uni @init="mescrollInit" class="info-list" @down="downCallback" @up="upCallback" :up="upOption" :down="downOption" :fixed="false">
      <view v-for="patient in patients" :key="patient.id" class="patient-card" @click="handleEdit(patient.patientId)" @longpress="handleLongpress(patient)">
        <view class="avatar">
          <text>{{ patient.patientName.charAt(0) }}</text>
        </view>

        <view class="info">
          <view class="basic-info">
            <text class="name">{{ patient.patientName }}</text>
            <image class="sex" v-if="patient.sex === '0'" src="@/static/images/boy.png" mode="widthFix" ></image>
            <image class="sex" v-else src="@/static/images/girl.png" mode="widthFix" ></image>
            <text class=""> | </text>
            <text class="age">{{ calculateAge(patient.birth) }}岁</text>
        
           
          </view>

          <view class="history">
            <text>既往史：{{ patient.pastHistory||'无' }}</text>
          </view>
        </view>
      </view>
    </mescroll-uni>
    <!-- </scroll-view> -->
    <view class="add-button" @click="handleAdd">
      <text class="plus">+</text>
    </view>
	<uni-popup ref="popupRef" type="bottom" background-color="#f7f7f7">
		<view class="custom-action-sheet-content">
			<view class="action-sheet-item" @click="handleAction(0)">编辑</view>
			<view class="action-sheet-item delete-item" @click="handleAction(1)">删除</view>
			<view class="action-sheet-cancel" @click="closeActionSheet">取消</view>
		</view>
	</uni-popup>
  </view>
</template>

<script setup>
import { reactive, ref, getCurrentInstance,defineExpose,onMounted } from 'vue';
import { getPatientList,deletePatients } from '@/api/tcm/patient.js';
import { displaySex, calculateAge } from '@/utils/common.js';
import useMescroll from "@/uni_modules/mescroll-uni/hooks/useMescroll.js";
const { proxy } = getCurrentInstance();
const popupRef = ref(null)
const searchText = ref('');
let currentRecord = null;
const { mescrollInit, downCallback, getMescroll } = useMescroll() 
const upOption = {
  page: {
    size: 10 // 每页数据的数量
  },
  noMoreSize: 3, //如果列表已无数据,可设置列表的总数量要大于半页才显示无更多数据;避免列表数据过少(比如只有一条数据),显示无更多数据会不好看; 默认5
  empty: {
    tip: '~ 点击+号添加就诊人 ~', // 提示
  }
}
const downOption = {
  auto: false // 是否自动触发下拉刷新
}

const defaultSort = ref({ prop: "patientId", order: "descending" });
const queryParam = reactive({
  pageNum: 1,
  pageSize: 20,
  patientName: '',
  orderByColumn: defaultSort.value.prop,
  isAsc: defaultSort.value.order
});
// 患者数据
const patients = ref([]);

const upCallback = (mescroll) => {
  console.log('0000')
  getPatientList({
    pageNum: mescroll.num,
    pageSize: mescroll.size,
    patientName: searchText.value,
    orderByColumn: defaultSort.value.prop,
    isAsc: defaultSort.value.order
  }).then(res => {
    const curPageData = res.data.rows || [] // 当前页数据
    if (mescroll.num == 1) {
		patients.value = []; // 第一页需手动制空列表
	}
    patients.value = patients.value.concat(curPageData); //追加新数据
	mescroll.endBySize(curPageData.length, res.data.total); //必传参数(当前页的数据个数, 总个数)
  })
}
function searchPatient() {
  queryParam.patientName = searchText.value;
  // queryParam.pageNum = 1;
  // selectList();
  getMescroll().resetUpScroll();
  getMescroll().scrollTo(0)
}
function refresh() {
  getMescroll().resetUpScroll();
  getMescroll().scrollTo(0)
}
/**
 * 新增
 */
function handleAdd() {
  proxy.$tab.navigateTo('/pages/patients/add');
}

/**
 * 更新
 */
function handleEdit(id) {
  proxy.$tab.navigateTo('/pages/patients/edit?id=' + id);
}

/**
 * 查询列表
 */
function selectList() {
  getPatientList(queryParam).then(res => {
    patients.value = res.data.rows;
  });
}


function loadMore() {
  queryParam.pageNum++;
  getPatientList(queryParam).then(res => {
    patients.value = res.data.rows;
  });
}

// 长按出现选择：编辑/删除
function handleLongpress(record) {
  currentRecord = record
  popupRef.value.open()
}

function handleAction(index) {
  closeActionSheet()
  if (index === 0) {
    handleEdit(currentRecord.patientId)
  } else if (index === 1) {
    // 删除操作添加确认对话框
    handleDelete(currentRecord)
  }
}

function closeActionSheet() {
  popupRef.value.close()
}

//删除，弹出二次确认框
function handleDelete(record) {
	uni.showModal({
		title: '提示',
		content: '确定删除该就诊人吗？',
		success: (res) => {
			if(res.confirm){
				deletePatients(record.patientId).then(res => {
					if (res.code === 200) {
						uni.showToast({
							title: '删除成功',
							icon: 'success'
						})
					}
					refresh()
				})
			}
		},
		fail: (err) => {
			console.log(err, '0000')
		},
		complete: (res) => {
			console.log(res, '0000')
		}
	})
}

onMounted(() => {
  uni.$off('refreshPatientList');
  uni.$on('refreshPatientList', refresh);
})
// selectList();
defineExpose({
  refresh
})
</script>

<style lang="scss" scoped>
.container {
  height:calc(100vh - 100rpx);
}
/* 全局样式 - 医患风格 */
page {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  height: 100%;
}

.ly-w-full {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  // min-height: 100vh;
}


.placeholder-style {
  color: #94a3b8;
  font-size: 30rpx;
}

/* 患者卡片 - 医患风格 */
.patient-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin: 0 32rpx 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  border: 1rpx solid #f1f5f9;
  transition: all 0.3s ease;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: 0;
    bottom: 0;
    width: 6rpx;
    background: linear-gradient(135deg, #3b82f6, #1d4ed8);
    border-radius: 20rpx 0 0 20rpx;
  }
  
  &:active {
    transform: translateY(2rpx);
    box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.12);
  }
}

/* 头像 - 医患风格 */
.avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 32rpx;
  box-shadow: 0 8rpx 24rpx rgba(59, 130, 246, 0.3);
  position: relative;
  
  &::after {
    content: '';
    position: absolute;
    inset: -2rpx;
    border-radius: 50%;
    background: linear-gradient(135deg, #3b82f6, #1d4ed8);
    z-index: -1;
    opacity: 0.2;
  }
  
  text {
    color: #fff;
    font-size: 28rpx;
    font-weight: 600;
    text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
  }
}

/* 患者信息 - 医患风格 */
.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.basic-info {
  margin-bottom: 16rpx;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16rpx;
  .sex{
    width:40rpx;
    height:40rpx;
  }
}

.name {
  font-size: 28rpx;
  font-weight: 500;
  color: #1e293b;
  margin-right: 0;
}

.age {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: #fff;
  padding: 6rpx 12rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  font-weight: 500;
  box-shadow: 0 2rpx 8rpx rgba(59, 130, 246, 0.3);
}


.history {
  font-size: 28rpx;
  color: #64748b;
  line-height: 1.5;
  background: #f8fafc;
  padding: 16rpx 20rpx 4rpx;
  border-radius: 12rpx;
  // border: 1rpx solid #e2e8f0;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  text-overflow: ellipsis;
  position: relative;
}


.custom-action-sheet {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 9999;
}

.action-sheet-mask {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.4);
}

.action-sheet-content {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: #f7f7f7;
	border-top-left-radius: 20rpx;
	border-top-right-radius: 20rpx;
	padding: 20rpx 0;
}

.action-sheet-item {
	height: 100rpx;
	line-height: 100rpx;
	text-align: center;
	background-color: #ffffff;
	margin: 0 20rpx 20rpx;
	border-radius: 10rpx;
	font-size: 32rpx;
	color: #333333;
}

.delete-item {
	color: #ff0000;
	font-weight: bold;
}

.action-sheet-cancel {
	height: 100rpx;
	line-height: 100rpx;
	text-align: center;
	background-color: #ffffff;
	margin: 0 20rpx;
	border-radius: 10rpx;
	font-size: 32rpx;
	color: #333333;
}

/* 添加按钮 - 医患风格 */
.add-button {
  position: fixed;
  bottom: 280rpx;
  right: 40rpx;
  width: 120rpx;
  height: 120rpx;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 12rpx 40rpx rgba(59, 130, 246, 0.4);
  z-index: 100;
  transition: all 0.3s ease;
  
  &::before {
    content: '';
    position: absolute;
    inset: -4rpx;
    border-radius: 50%;
    background: linear-gradient(135deg, #3b82f6, #1d4ed8);
    z-index: -1;
    opacity: 0.2;
  }
  
  &:active {
    transform: scale(0.95);
    box-shadow: 0 8rpx 24rpx rgba(59, 130, 246, 0.4);
  }
  
  .plus {
    color: #fff;
    font-size: 48rpx;
    font-weight: 300;
    text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
  }
}

/* mescroll-uni 样式调整 */
:deep(.mescroll-uni) {
  background: transparent;
}

:deep(.mescroll-uni-content) {
  padding: 0;
  
}

/* 空状态样式 */
:deep(.mescroll-empty) {
  background: #fff;
}

/* 加载更多样式 */
:deep(.mescroll-upwarp) {
  background: #fff;
}

/* 下拉刷新样式 */
:deep(.mescroll-downwarp) {
  background: #fff;
}

/* 响应式调整 */
@media screen and (max-width: 750rpx) {
  .search-container {
    margin: 16rpx 24rpx;
    padding: 20rpx 24rpx;
    border-radius: 12rpx;
  }
  
  .patient-card {
    margin: 0 24rpx 20rpx;
    padding: 28rpx;
    border-radius: 16rpx;
  }
  
  
}
</style>