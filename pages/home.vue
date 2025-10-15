<template>
  <view class="container">
	  
    <!-- 轮播区域 -->
    <view class="carousel-container">
      <swiper 
        class="carousel" 
        :current="currentIndex" 
        @change="handleSwipe"
        @touchstart="handleTouchStart"
        @touchend="handleTouchEnd"
        circular
        autoplay
        :interval="5000"
      >
        <!-- 第一页：应用名称和口号 -->
        <swiper-item class="carousel-slide bg-gradient-to-b from-blue-50 to-white">
          <view class="slide-content">
            <view class="icon-container">
              <image  :src="globalConfig.appInfo.logo" mode="widthFix">
              </image>
            </view>
            <text class="feature-title">怀慈医录</text>
            <text class="feature-description">随时随地记录病案，让记录中医病案更简单</text>
          </view>
        </swiper-item>
        
        <!-- 第二页：病案功能 -->
        <swiper-item class="carousel-slide bg-gradient-to-b from-blue-50 to-white">
          <view class="slide-content">
            <!-- <view class="icon-container">
              <image  :src="globalConfig.appInfo.logo" mode="widthFix">
              </image>
            </view> -->
            <text class="feature-title">病案管理</text>
            <text class="feature-description">快速记录望闻问切等诊治信息，数据永久保存，随时可查</text>
          </view>
        </swiper-item>
     
        
      </swiper>
      
      <!-- 轮播指示器 -->
      <view class="carousel-indicators">
        <view 
          v-for="(item, index) in slides" 
          :key="index"
          class="carousel-indicator"
          :class="{ 'carousel-indicator-active': currentIndex === index }"
          @click="handleIndicatorClick(index)"
        ></view>
      </view>
    </view>
    <!-- 底部按钮 -->
    <view class="footer">
      <button 
        class="start-button"
        @click="handleStartButtonClick"
      >
        开始使用
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted,getCurrentInstance } from 'vue';
import { useConfigStore, useUserStore } from '@/store'
const { proxy } = getCurrentInstance()
const globalConfig = useConfigStore().config

// 轮播数据
const slides = ref([1, 2, 3, 4]);
const currentIndex = ref(0);
let autoplayInterval = null;

// 触摸事件变量
let touchStartX = 0;
let touchEndX = 0;

// 处理轮播变化
const handleSwipe = (e) => {
  currentIndex.value = e.detail.current;
};

// 触摸开始事件
const handleTouchStart = (e) => {
  touchStartX = e.changedTouches[0].screenX;
};

// 触摸结束事件
const handleTouchEnd = (e) => {
  touchEndX = e.changedTouches[0].screenX;
  const swipeThreshold = 50; // 滑动阈值
  
  if (touchEndX - touchStartX > swipeThreshold) {
    // 向右滑动，上一张
    currentIndex.value = (currentIndex.value - 1 + slides.value.length) % slides.value.length;
  } else if (touchStartX - touchEndX > swipeThreshold) {
    // 向左滑动，下一张
    currentIndex.value = (currentIndex.value + 1) % slides.value.length;
  }
};

// 点击指示器切换轮播
const handleIndicatorClick = (index) => {
  currentIndex.value = index;
  
  // 重置自动轮播计时器
  if (autoplayInterval) {
    clearInterval(autoplayInterval);
    autoplayInterval = setInterval(() => {
      currentIndex.value = (currentIndex.value + 1) % slides.value.length;
    }, 5000);
  }
};

// 开始使用按钮点击事件
const handleStartButtonClick = () => {

  // 实际应用中，这里可以跳转到登录页或主页
  proxy.$tab.redirectTo(`/pages/login`)
};

// 初始化自动轮播
onMounted(() => {
  autoplayInterval = setInterval(() => {
    currentIndex.value = (currentIndex.value + 1) % slides.value.length;
  }, 5000);
});

// 清除自动轮播
onUnmounted(() => {
  if (autoplayInterval) {
    clearInterval(autoplayInterval);
  }
});
</script>

<style scoped>
page {
	background-color: #ffffff;
}
.container {
  display: flex;
  flex-direction: column;
  height: 70vh;
  font-family: 'Inter', system-ui, sans-serif;
}

.carousel-container {
  position: relative;
  flex: 1;
  overflow: hidden;
}

.carousel {
  height: 100%;
}

.carousel-slide {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.slide-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.icon-container {
  width: 96rpx;
  height: 96rpx;
  background-color: rgba(59, 130, 246, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32rpx;
}



.feature-title {
  font-size: 24px;
  font-weight: 700;
  color: #323233;
  margin-bottom: 16px;
  text-align: center;
}

.feature-description {
  font-size: 18px;
  color: #666666;
  text-align: center;
  max-width: 90%;
  line-height: 1.6;
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.carousel-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: white;
  transition: all 0.3s ease;
}

.carousel-indicator-active {
  width: 24px;
  background-color: #3B82F6;
  border-radius: 4px;
}

.footer {
  height: 80px;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 0 20px;
  background-color: white;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}

.start-button {
  background-color: #0081ff;
  color: #fff;
  font-weight: 600;
  border-radius: 32px;
  padding: 12px 32px;
  width: 100%;
  max-width: 300px;
  text-align: center;
  box-shadow: 0 4px 6px rgba(59, 130, 246, 0.2);
  transition: all 0.3s ease;
}

.start-button:hover {
  background-color: #BFDBFE;
  transform: translateY(-2px);
  box-shadow: 0 6px 8px rgba(59, 130, 246, 0.3);
}

.start-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(59, 130, 246, 0.2);
}
</style>

<!-- 全局样式和引入 -->
<style>

/* 自定义颜色变量 */
:root {
  --primary-color: #3B82F6;
  --secondary-color: #93C5FD;
  --light-color: #EFF6FF;
  --dark-color: #1E40AF;
  --text-color: #4B5563;
}

/* 全局样式类 */
.text-primary {
  color: var(--primary-color);
}

.text-secondary {
  color: var(--secondary-color);
}

.text-dark {
  color: var(--dark-color);
}

.text-light {
  color: var(--light-color);
}

.bg-primary {
  background-color: var(--primary-color);
}

.bg-secondary {
  background-color: var(--secondary-color);
}

.bg-dark {
  background-color: var(--dark-color);
}

.bg-light {
  background-color: var(--light-color);
}
</style>
