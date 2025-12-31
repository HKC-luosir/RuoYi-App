<template>
  <view class="container ly-flex ly-flex-col ly-overflow-hidden">
    <view class="top-nav">
      <view v-for="(item, index) in tabs" :key="index" :class="['tab-item', { 'active': currentTab === index }]"
        @click="currentTab = index">
        {{ item }}
      </view>
    </view>
    <view class="ly-flex-1 ly-overflow-hidden">
      <CaseList v-show="currentTab == 0" />
      <PatientList v-show="currentTab == 1" />
    </view>
    <!-- 自定义tabbar -->
    <view class="custom-tabbar">
      <view class="tabbar-item" v-for="(item, index) in tabbarList" :key="index" @click="switchTab(index)">
        <image :src="tabbarCurrentIndex === index ? item.selectedIconPath : item.iconPath" class="tabbar-icon" />
        <text :style="{ color: tabbarCurrentIndex === index ? selectedColor : color }" class="tabbar-text">
          {{ item.text }}
        </text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  onReady,
  onLoad,
  onShow
} from '@dcloudio/uni-app';
import CaseList from '@/pages/tcmrecords/index.vue'
import PatientList from '@/pages/patients/index.vue'
import tabIcon1 from '@/static/images/tabbar/home.png'
import tabIcon1Select from '@/static/images/tabbar/home_.png'
import tabIcon2 from '@/static/images/tabbar/mine.png'
import tabIcon2Select from '@/static/images/tabbar/mine_.png'

// 导航标签
const tabs = ['病案记录', '就诊人']
const currentTab = ref(0)
const safeTop = ref(0)
// 搜索词
const searchText = ref('')

// 就诊记录数据
const records = ref([

])
// 自定义tabbar相关数据
const color = ref('#000000')
const selectedColor = ref('#2563eb')
const tabbarCurrentIndex = ref(0)

const tabbarList = ref([
  {
    pagePath: "pages/index",
    iconPath: tabIcon1,
    selectedIconPath: tabIcon1Select,
    text: "首页"
  },
  {
    pagePath: "pages/mine/index",
    iconPath: tabIcon2,
    selectedIconPath: tabIcon2Select,
    text: "我的"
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
// 切换tabbar页面
function switchTab(index) {
  tabbarCurrentIndex.value = index
  const url = '/' + tabbarList.value[index].pagePath
  if (index === 0) {
    // 当前页面，不需要跳转
    return
  }
  uni.switchTab({
    url: url
  })
}

onMounted(() => {
  let systemInfo = uni.getSystemInfoSync()
  safeTop.value = systemInfo.safeAreaInsets.top

})
onShow(() => {
  // 获取当前页面路径，设置对应的tabbar选中状态
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const route = currentPage.route

  // 根据当前页面设置tabbar选中项
  tabbarList.value.forEach((item, index) => {
    if (item.pagePath === route) {
      tabbarCurrentIndex.value = index
    }
  })
})
</script>

<style lang="scss">
.container {
  background: #fff; // 浅灰色背景
  height: calc(100vh - 100rpx);
  // height: 100vh;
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

/* 自定义tabbar样式 */
.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background-color: #ffffff;
  display: flex;
  border-top: 1rpx solid #e5e5e5;
  z-index: 9;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  box-sizing: content-box;
}

.tabbar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding-top: 10rpx;
}

.tabbar-icon {
  width: 40rpx;
  height: 40rpx;
  margin-bottom: 4rpx;
}

.tabbar-text {
  font-size: 20rpx;
  line-height: 1;
}
</style>