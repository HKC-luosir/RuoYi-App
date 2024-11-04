<template>
  <view class="order-confirm">

    <!-- 收货地址 -->
    <view class="address-section" @click="goToAddressList">
		<text>收货人: {{ address.recipientName }}</text>
		<text>联系电话: {{ address.phone }}</text>
        <text>收货地址: {{ address.addressDetail }}</text>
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
      <button class="submit-button" @click="submitOrder">确认订单</button>
    </view>
  </view>
</template>

<script>
import {getUserProfile,getAddresList,getAddressListById} from '@/api/system/user.js';
export default {
  data() {
    return {
		address: {}, // 收货地址对象
    //   cartItems: [], // 购物车商品数组
    //   orderTotal: {}, // 订单总价对象
    //   buyerMessage: '', // 用户留言
	   //  address: {}, // 收货地址对象
	   //     cartItems: [], // 购物车商品数组
	   //     orderTotal: {}, // 订单总价对象
	   //     buyerMessage: '', // 用户留言
	   //     orderInfo: {
	   //       addressId: 1,
	   //       items: [], // 初始化为空数组
	   //       buyerMessage: ''
	   //     },
	   // // 假设这是从购物车页面传递过来的订单信息
	   //      orderInfo: {
	   //        addressId: 1,
	   //        items: [
	   //          // 购物车商品列表
	   //        ],
	   //        buyerMessage: ''
	   //      }
	      };
  },
  computed: {
     // totalAmount() {
     //    let total = 0;
     //    this.cartItems.forEach(item => {
     //      if (item.price && item.quantity) {
     //        total += item.price * item.quantity;
     //      }
     //    });
     //    return total;
     //  }
  },
  methods: {
  submitOrder() {
       uni.showModal({
         title: '确认订单',
         content: '您确认要提交这个订单吗？',
         success: function (res) {
           if (res.confirm) {
             console.log('用户点击确定');
             // 这里可以编写用户点击确定后的逻辑，比如提交订单
           } else if (res.cancel) {
             console.log('用户点击取消');
             // 用户点击取消后的逻辑
           }
         }
       });
     },
    navigateBack() {
      uni.navigateTo();
    },
    goToAddressList() {
      uni.navigateTo({
        url: './address_list'
      });
    },
	getAddresList(){
		getUserProfile().then(response => {
		  getAddresList(response.data.userId).then(response => { 
		    if (response.rows && response.rows.length > 0) {
		      this.address = response.rows[0];
		    } else {
		      console.error('No data received from the API');
		    }
		  }).catch((error) => {
		    console.error('Error fetching data:', error);
		  });
		});
	},
  // 调用支付接口
  requestPayment(orderId) {
    // 弹出支付密码输入框
    uni.showModal({
      title: '支付确认',
      content: '请输入支付密码',
      success: (modalRes) => {
        if (modalRes.confirm) {
          // 用户点击确定后，模拟支付成功
          uni.showToast({
            title: '支付成功'
          });
          // 可以在这里跳转到订单详情页或个人中心
        } else if (modalRes.cancel) {
          // 用户点击取消
          uni.showToast({
            title: '支付取消',
            icon: 'none'
          });
        }
      }
    });
  },
      request(options) {
        // 这是一个请求的封装，实际项目中可以使用uni.request或其他请求库
        uni.request(options);
      },
	},
	created() {
	   this.getAddresList(); 
	   },
	onLoad(options) {
	    // 获取URL参数
	     const addressId = options.addressId;
	    if (addressId) {
	      // 根据地址ID获取地址信息
	      getAddressListById(addressId).then(address => {
			  this.$set(this.address,address.data);
	      });
	    }
	  },
};
</script>

<style>
/* 样式代码 */
.order-confirm {
  padding: 20px;
  }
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