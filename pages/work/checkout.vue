<template>
  <view class="order-confirm">

    <!-- 收货地址 -->
    <view class="address-section" @click="goToAddressList">
      <text>收货人: 张三</text>
      <text>联系电话: 18150393825</text>
      <text>收货地址: 福建省福州市闽侯县上街镇闽江学院</text>
    </view>

    <!-- 商品列表 -->
    <view class="items-section">
      <view v-for="item in cartItems" :key="item.id" class="item">
        <image :src="item.imageUrl" class="item-image"></image>
        <view class="item-info">
          <text class="item-name">小米14pro</text>
          <text class="item-specs">福建</text>
          <text class="item-price">￥3699</text>
          <text class="item-quantity">x1</text>
        </view>
      </view>
    </view>

    <!-- 订单金额 -->
    <view class="total-section">
      <text>商品总价: ￥3966</text>
      <text>运费: ￥0</text>
      <text>应付总额: ￥3966</text>
    </view>

    <!-- 订单备注 -->
    <input type="text" v-model="buyerMessage" placeholder="请输入备注信息"/>

    <!-- 底部操作栏 -->
    <view class="footer">
      <button class="submit-button" @click="submitOrder">提交订单</button>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      address: {}, // 收货地址对象
      cartItems: [], // 购物车商品数组
      orderTotal: {}, // 订单总价对象
      buyerMessage: '', // 用户留言
    };
  },
  computed: {
    totalAmount() {
      return this.cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
    }
  },
  methods: {
    navigateBack() {
      uni.navigateTo();
    },
    goToAddressList() {
      uni.navigateTo({
        url: '/pages/address-list/address-list'
      });
    },
    submitOrder() {
      // 提交订单逻辑
      if (this.address.id==null) {
        uni.showToast({
          title: '请选择收货地址',
          icon: 'none'
        });
        return;
      }
      // 调用后端API提交订单
      uni.request({
        url: '/api/submit-order',
        method: 'POST',
        data: {
          addressId: this.address.id,
          items: this.cartItems,
          buyerMessage: this.buyerMessage
        },
        success: (res) => {
          if (res.data.success) {
            uni.showToast({
              title: '订单提交成功'
            });
            // 跳转到订单详情页
            uni.navigateTo({
              url: `/pages/order-detail/order-detail?id=${res.data.orderId}`
            });
          } else {
            uni.showToast({
              title: '订单提交失败',
              icon: 'none'
            });
          }
        }
      });
    }
  }
};
</script>

<style>
/* 样式代码 */
.order-confirm {
  padding: 15px;
}
.address-section {
  background-color: #f8f8f8;
  padding: 10px;
  margin-bottom: 15px;
  cursor: pointer;
}
.item-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
}
.item-info {
  flex: 1;
  padding: 0 10px;
}
.item-name {
  font-size: 16px;
  color: #333;
}
.item-specs {
  font-size: 14px;
  color: #666;
}
.item-price {
  color: #ff4949;
}
.footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 10px 0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
}
.submit-button {
  background-color: #ff4949;
  color: #fff;
  text-align: center;
  line-height: 44px;
  border-radius: 4px;
}
</style>