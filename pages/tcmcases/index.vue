<template>
  <view class="ly-w-full ly-h-full ly-flex ly-flex-col ly-overflow-hidden">

    <!-- 搜索区域 -->
    <view class="search-container">
      <uni-icons type="search" size="18" color="#999" />
      <input class="search-input" placeholder="请输入姓名/诊断" placeholder-class="placeholder-style" v-model="searchText"
        @confirm="handleSearch" />
      <!-- <button class="search-btn">搜索</button> -->
    </view>

    <!-- 就诊记录列表 -->
    <!-- <scroll-view class="record-list ly-flex-1 ly-overflow-hidden" scroll-y :lower-threshold="100"
      :refresher-enabled="true" :enable-flex="true" :refresher-triggered="isOpenRefresh" @refresherrefresh="onRefresh"
      @scrolltolower="onScrollToLower"> -->
    <mescroll-uni @init="mescrollInit" @down="downCallback" @up="upCallback" :up="upOption" :down="downOption"
      :fixed="false">
      <view v-for="(record, index) in filteredRecords" :key="index" class="record-item">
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
      <!-- <uni-load-more iconType="circle" :status="loadingStatus" /> -->
    </mescroll-uni>
    <!-- </scroll-view> -->

    <!-- 悬浮添加按钮 -->
    <view class="add-button" @click="handleAdd">
      <text class="plus">+</text>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, getCurrentInstance, nextTick, onMounted } from 'vue'
import useMescroll from "@/uni_modules/mescroll-uni/hooks/useMescroll.js";
const { proxy } = getCurrentInstance()
import { getCaseList } from '@/api/tcm/case'
// 导航标签
const tabs = ['医案记录', '就诊人']
const currentTab = ref(0)
const { mescrollInit, downCallback, getMescroll } = useMescroll()
const upOption = {
  page: {
    size: 10 // 每页数据的数量
  },
  noMoreSize: 4, //如果列表已无数据,可设置列表的总数量要大于半页才显示无更多数据;避免列表数据过少(比如只有一条数据),显示无更多数据会不好看; 默认5
  empty: {
    tip: '~ 搜索无数据 ~', // 提示
    btnText: '去看看'
  }
}

const downOption = {
  auto: false // 是否自动触发下拉刷新
}

// 搜索词
const searchText = ref('')
const isOpenRefresh = ref(false)
const loadingStatus = ref('more')
// 就诊记录数据
const records = ref()
const page = reactive({
  pageNum: 1,
  pageSize: 10
})
const upCallback = (mescroll) => {
  console.log(mescroll, '0000')
  getCaseList({
    pageNo: mescroll.num,
    pageSize: mescroll.size,
    '姓名或诊断': searchText.value,
    keyword: searchText.value
  }).then(res => {
    const curPageData = res.data.rows || [] // 当前页数据
    if (mescroll.num == 1) records.value = []; // 第一页需手动制空列表
    records.value = records.value.concat(curPageData); //追加新数据
    //联网成功的回调,隐藏下拉刷新和上拉加载的状态;
    //mescroll会根据传的参数,自动判断列表如果无任何数据,则提示空;列表无下一页数据,则提示无更多数据;

    //方法一(推荐): 后台接口有返回列表的总页数 totalPage
    //mescroll.endByPage(curPageData.length, totalPage); //必传参数(当前页的数据个数, 总页数)

    //方法二(推荐): 后台接口有返回列表的总数据量 totalSize
    //mescroll.endBySize(curPageData.length, totalSize); //必传参数(当前页的数据个数, 总数据量)

    //方法三(推荐): 您有其他方式知道是否有下一页 hasNext
    //mescroll.endSuccess(curPageData.length, hasNext); //必传参数(当前页的数据个数, 是否有下一页true/false)

    //方法四 (不推荐),会存在一个小问题:比如列表共有20条数据,每页加载10条,共2页.如果只根据当前页的数据个数判断,则需翻到第三页才会知道无更多数据.
    mescroll.endSuccess(curPageData.length); // 请求成功, 结束加载
  }).catch(() => {
    mescroll.endErr(); // 请求失败, 结束加载
  })
}
// 过滤就诊记录
const filteredRecords = computed(() => {
  if (!searchText.value) return records.value

  const query = searchText.value.toLowerCase()
  return records.value.filter(record =>
    record.name.toLowerCase().includes(query) ||
    record.diagnosis.some(d => d.toLowerCase().includes(query))
  )
})
onMounted(() => {
  // console.log(getMescroll(),'0000')
  // getMescroll().resetUpScroll()
})
/**
 * 新增
 */
function handleAdd() {
  proxy.$tab.navigateTo('/pages/tcmcases/addCase');
}
/**
 * 搜索功能
 */
function handleSearch() {
  // 重置分页
  page.pageNum = 1
  // 重新获取数据
  const mescroll = getMescroll()
  if (mescroll) {
    mescroll.resetUpScroll()
  }
}

/**
 * 刷新
 */
function onRefresh() {
  isOpenRefresh.value = true
  nextTick(() => {
    page.pageNum = 0
    getDataList()
  })
}

// 获取列表数据
function getDataList() {
  loadingStatus.value = 'loading'
  page.pageNum++
  let list = [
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
  if (page.pageNum == 1) {
    records.value = list
  } else {
    records.value = [...records.value, ...list]
  }
  isOpenRefresh.value = false
  if (page.pageNum * page.pageSize >= records.value.length) {
    loadingStatus.value = 'no-more'
    return
  } else {
    loadingStatus.value = 'more'
  }
}
/**
 * 滚动到底部
 */
function onScrollToLower() {
  // if(loadingStatus.value == 'loading'||loadingStatus.value == 'no-more'){
  //   return
  // }
  getDataList()
}
</script>

<style lang="scss" scoped>
.container {
  background-color: #fff; // 浅灰色背景
  min-height: 100vh;
}




.record-list {
  height: 100%;
  // margin-bottom: 60rpx;
}

.record-item {
  display: flex;
  background: white;
  border-radius: 10rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #eee;
  // box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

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
</style>