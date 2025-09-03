<template>
  <view class="ly-w-full ly-h-full ly-flex ly-flex-col ly-overflow-hidden">
	  
    <!-- 搜索区域 -->
    <view class="search-container">
	  <uni-icons type="search" size="18" color="#999" />
      <input 
        class="search-input" 
        placeholder="请输入姓名/诊断" 
        placeholder-class="placeholder-style"
        v-model="searchText"
      />
      <button class="search-btn">搜索</button>
    </view>

    <!-- 就诊记录列表 -->
    <scroll-view class="record-list ly-flex-1 ly-overflow-hidden" scroll-y :lower-threshold="100" :refresher-enabled="true" :enable-flex="true" :refresher-triggered="isOpenRefresh" @refresherrefresh="onRefresh" @scrolltolower="onScrollToLower">
      <view 
        v-for="(record, index) in filteredRecords" 
        :key="index" 
        class="record-item"
      >
        <view class="avatar">{{ record.name.charAt(0) }}</view>
        <view class="info">
          <view class="name-line">
            <text class="name">{{ record.name }}</text>
            <text class="meta">{{ record.age }}岁 | {{ record.gender }}</text>
          </view>
          <text class="time">{{ record.time }}</text>
          <text class="diagnosis">诊断: {{ record.diagnosis.join('，') }}</text>
        </view>
      </view>
      <uni-load-more iconType="circle" :status="loadingStatus" />
    </scroll-view>

    <!-- 悬浮添加按钮 --> 
    <view class="add-button" @click="handleAdd">
      <text class="plus">+</text>
    </view>
  </view>
</template>

<script setup>
import { ref,reactive, computed ,getCurrentInstance,nextTick } from 'vue'

const {proxy} = getCurrentInstance()
// 导航标签
const tabs = ['医案记录', '就诊人']
const currentTab = ref(0)

// 搜索词
const searchText = ref('')
const isOpenRefresh = ref(false)
const loadingStatus = ref('more')
// 就诊记录数据
const records = ref([
  {
    name: '欧阳雪花',
    age: 24,
    gender: '女',
    time: '今天 13:50',
    diagnosis: ['营卫不和', '胸痹']
  },
  {
    name: '李花花',
    age: 24,
    gender: '女',
    time: '昨天 16:00',
    diagnosis: ['营卫不和', '心肾不交']
  },
  {
    name: '张小宝',
    age: 4,
    gender: '男',
    time: '2024-06-15',
    diagnosis: ['营卫不和', '脾虚内湿']
  },
  {
    name: '张小宝',
    age: 4,
    gender: '男',
    time: '2024-06-15',
    diagnosis: ['营卫不和', '脾虚内湿']
  },
  {
    name: '张小宝',
    age: 4,
    gender: '男',
    time: '2024-06-15',
    diagnosis: ['营卫不和', '脾虚内湿']
  },
  {
    name: '张小宝',
    age: 4,
    gender: '男',
    time: '2024-06-15',
    diagnosis: ['营卫不和', '脾虚内湿']
  }
  
])
const page = reactive({
  pageNum: 1,
  pageSize: 10
})
// 过滤就诊记录
const filteredRecords = computed(() => {
  if (!searchText.value) return records.value
  
  const query = searchText.value.toLowerCase()
  return records.value.filter(record => 
    record.name.toLowerCase().includes(query) ||
    record.diagnosis.some(d => d.toLowerCase().includes(query))
  )
})

/**
 * 新增
 */
function handleAdd(){
	 proxy.$tab.navigateTo('/pages/tcmcases/addCase');
}
/**
 * 刷新
 */
function onRefresh(){
	isOpenRefresh.value = true
	nextTick(() => {
    page.pageNum=0
    getDataList()
  })
}

// 获取列表数据
function getDataList(){
  loadingStatus.value = 'loading'
  page.pageNum++
  let list=[
    {
      name: '欧阳雪花',
      age: 24,
      gender: '女',
      time: '今天 13:50',
      diagnosis: ['营卫不和', '胸痹']
    },
    {
      name: '李花花',
      age: 24,
      gender: '女',
      time: '昨天 16:00',
      diagnosis: ['营卫不和', '心肾不交']
    },
    {
      name: '张小宝',
      age: 4,
      gender: '男',
      time: '2024-06-15',
      diagnosis: ['营卫不和', '脾虚内湿']
    },
    {
      name: '张小宝',
      age: 4,
      gender: '男',
      time: '2024-06-15',
      diagnosis: ['营卫不和', '脾虚内湿']
    },
    {
      name: '张小宝',
      age: 4,
      gender: '男',
      time: '2024-06-15',
      diagnosis: ['营卫不和', '脾虚内湿']
    },
    {
      name: '张小宝',
      age: 4,
      gender: '男',
      time: '2024-06-15',
      diagnosis: ['营卫不和', '脾虚内湿']
    }
    
  ]
  if(page.pageNum==1){
    records.value = list
  }else{
    records.value = [...records.value, ...list]
  }
  isOpenRefresh.value = false
  if(page.pageNum*page.pageSize>=records.value.length){
    loadingStatus.value = 'no-more'
    return
  }else{
    loadingStatus.value = 'more'
  }
}
/**
 * 滚动到底部
 */
function onScrollToLower(){
  // if(loadingStatus.value == 'loading'||loadingStatus.value == 'no-more'){
  //   return
  // }
  getDataList()
}
</script>

<style lang="scss" scoped>
.container {
  background-color: #f5f5f7; // 浅灰色背景
  min-height: 100vh;
}


.search-container {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 16rpx;
  padding: 10rpx 25rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  margin-bottom: 24rpx;
  .search-input {
    flex: 1;
    font-size: 28rpx;
    height: 60rpx;
    padding: 0 15rpx;
  }

  .placeholder-style {
    color: #bbb;
  }

  .search-btn {
    background: #007AFF;
    color: white;
    border-radius: 16rpx;
    font-size: 28rpx;
    padding: 8rpx 30rpx;
    line-height: 1.5;
	height: 60rpx;
  }
}

.record-list {
  height: 100%;
  // margin-bottom: 60rpx;
}

.record-item {
  display: flex;
  background: white;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

  .avatar {
    width: 80rpx;
    height: 80rpx;
    background-color: #007AFF; // 淡蓝色头像背景
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 36rpx;
    color: white;
    margin-right: 30rpx;
  }

  .info {
    flex: 1;

    .name-line {
      display: flex;
      justify-content: space-between;
      margin-bottom: 15rpx;

      .name {
        font-size: 32rpx;
        font-weight: bold;
      }

      .meta {
        font-size: 26rpx;
        color: #999;
      }
    }

    .time {
      display: block;
      font-weight: 400;
      font-size: 24rpx;
      color: #7A7A7A;
      line-height: 24rpx;
      margin-bottom: 10rpx;
    }

    .diagnosis {
      font-size: 28rpx;
      color: #333;
    }
  }
}

.add-button {
  position: fixed;
  right: 50rpx;
  bottom: 20%;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #4dabff, #007AFF);
  box-shadow: 0 8rpx 20rpx rgba(0, 122, 255, 0.4);
  display: flex;
  justify-content: center;
  align-items: center;

  .plus {
    color: white;
    font-size: 60rpx;
    line-height: 1;
  }
}
</style>