<template>
  <view class="work-container">
    <!-- 轮播图 -->
    <uni-swiper-dot class="uni-swiper-dot-box" :info="data" :current="current" field="content">
      <swiper class="swiper-box" :current="swiperDotIndex" @change="changeSwiper">
        <swiper-item v-for="(item, index) in data" :key="index">
          <view class="swiper-item" @click="clickBannerItem(item)">
            <image :src="item.image" mode="aspectFill" :draggable="false" />
          </view>
        </swiper-item>
      </swiper>
    </uni-swiper-dot>
    
    <!-- 宫格组件 -->
    <uni-section title="常用功能" type="line"></uni-section>
    <view class="grid-body">
      <uni-grid :column="4" :showBorder="false" @change="changeGrid">
        <uni-grid-item v-for="(item,index) in worklist" :key="index" :index="index">
          <view class="grid-item-box">
            <svg-icon :iconClass="item.icon" size="30"/>
            <text class="text">{{item.title}}</text>
          </view>
        </uni-grid-item>
        <uni-grid-item :index="-1">
          <view class="grid-item-box">
            <uni-icons type="more-filled" size="30"></uni-icons>
            <text class="text"></text>
          </view>
        </uni-grid-item>
      </uni-grid>
    </view>
  </view>
</template>

<script>
  export default {
    data() {
      return {
        current: 0,
        swiperDotIndex: 0,
        data: [{
            image: '/static/images/banner/banner01.jpg'
          },
          {
            image: '/static/images/banner/banner02.jpg'
          },
          {
            image: '/static/images/banner/banner03.jpg'
          }
        ],
        worklist: []
      }
    },
    onLoad() {
      this.worklist = this.$store.state.workbench.workbench;
    },
    methods: {
      clickBannerItem(item) {
        console.info(item)
      },
      changeSwiper(e) {
        this.current = e.detail.current
      },
      changeGrid(e) {
        const work = this.worklist[e.detail.index]??{path:'/pages/work/more'};
        // 链接
        if (work.link) {
          // #ifdef MP
          uni.setClipboardData({
            data:work.link,
            success() {
              uni.showModal({
                title:'由于小程序限制，已为您复制链接，请到浏览器中打开',
                showCancel:false,
                confirmText:'好的'
              })
            }
          })
          // #endif
          // #ifndef MP
          window.open(work.link)
          // #endif
          return;
        }
        // 页面
        if (work.path) {
          uni.navigateTo({
            url: work.path,
            fail:e=>{
              console.log(e.errMsg)
              this.$modal.showToast('模块建设中~')
            }
          })
        }
      }
    }
  }
</script>

<style lang="scss" scoped>
  /* #ifndef APP-NVUE */
  page {
    display: flex;
    flex-direction: column;
    box-sizing: border-box;
    background-color: #fff;
    min-height: 100%;
    height: auto;
  }

  view {
    font-size: 14px;
    line-height: inherit;
  }
  /* #endif */

  .text {
    text-align: center;
    font-size: 26rpx;
    margin-top: 10rpx;
  }

  .grid-item-box {
    flex: 1;
    /* #ifndef APP-NVUE */
    display: flex;
    /* #endif */
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 15px 0;
  }

  .uni-margin-wrap {
    width: 690rpx;
    width: 100%;
    ;
  }

  .swiper {
    height: 300rpx;
  }

  .swiper-box {
    height: 150px;
  }

  .swiper-item {
    /* #ifndef APP-NVUE */
    display: flex;
    /* #endif */
    flex-direction: column;
    justify-content: center;
    align-items: center;
    color: #fff;
    height: 300rpx;
    line-height: 300rpx;
  }

  @media screen and (min-width: 500px) {
    .uni-swiper-dot-box {
      width: 400px;
      /* #ifndef APP-NVUE */
      margin: 0 auto;
      /* #endif */
      margin-top: 8px;
    }

    .image {
      width: 100%;
    }
  }
</style>
