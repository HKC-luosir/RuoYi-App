<template>
  <view class="container ly-flex ly-flex-col ly-overflow-hidden" >
    <view class="top-nav">
      <view 
        v-for="(item, index) in tabs" 
        :key="index"
        :class="['tab-item', { 'active': currentTab === index }]"
        @click="currentTab = index"
      >
        {{ item }}
      </view>
    </view>
    <view class="ly-flex-1 ly-overflow-hidden">
      <CaseList v-show="currentTab==0"/>
      <PatientList v-show="currentTab==1"/>
    </view>
  </view>
</template>

<script setup>
import { ref, computed,onMounted } from 'vue'
import CaseList from '@/pages/tcmcases/index.vue'
import PatientList from '@/pages/patients/index.vue'


// 导航标签
const tabs = ['病案记录', '就诊人']
const currentTab = ref(0)
const safeTop=ref(0)
// 搜索词
const searchText = ref('')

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
  }
])

// 过滤就诊记录
const filteredRecords = computed(() => {
  if (!searchText.value) return records.value
  
  const query = searchText.value.toLowerCase()
  return records.value.filter(record => 
    record.name.toLowerCase().includes(query) ||
    record.diagnosis.some(d => d.toLowerCase().includes(query))
  )
})

onMounted(()=>{
	let systemInfo=uni.getSystemInfoSync()
	safeTop.value=systemInfo.safeAreaInsets.top
})
</script>

<style lang="scss">
.container {
  background: #fff;// 浅灰色背景
  // height: calc(100vh  - 100rpx);
  height:100vh;
  padding: 20rpx 0;
  position: relative;
  box-sizing: border-box;
}

.top-nav {
  display: flex;
  justify-content: space-around;
  // border-bottom: 1rpx solid #eee;
  padding-bottom: 10rpx;
  margin-bottom: 24rpx;

  .tab-item {
    font-size: 32rpx;
    padding: 10rpx 0;
    color: #666;
    position: relative;

    &.active {
      color: #007AFF; // 主色调蓝色
      font-weight: 500;

      &::after {
        content: '';
        position: absolute;
        bottom: -5rpx;
        left: 50%;
        transform: translateX(-50%);
        width: 80rpx;
        height: 4rpx;
        background-color: #007AFF;
        border-radius: 4rpx;
      }
    }
  }
}

</style>