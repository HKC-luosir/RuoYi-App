<template>
  <view class="address-list">
    <!-- 收货地址列表 -->
    <view class="address-item" v-for="(address, index) in addresses" :key="index" @click="selectAddress(address)">
      <view class="address-content">
        <view class="address-header">
          <text class="name">{{ address.recipientName }}</text>
          <text class="phone">{{ address.phone }}</text>
        </view>
        <view class="address-body">
          <text>{{ address.addressDetail }}</text>
        </view>
        <view class="address-footer">
          <text v-if="address.isDefault">默认地址</text>
        </view>
      </view>
      <view class="address-actions">
        <text class="edit-btn" @click="editAddress(address)">编辑</text>
      </view>
    </view>
    <!-- 新增地址按钮 -->
    <button class="add-address-btn" @click="addAddress">
      + 新增收货地址
    </button>
  </view>
</template>

<script>
import {getAddresList,getUserProfile } from "@/api/system/user.js";
export default {
  data() {
    return {
      addresses: []
    };
  },
  methods: {
    // 新增收货地址的方法
    addAddress() {
      // 跳转到添加地址的页面
      uni.navigateTo({
        url: './address'
      });
    },
    // 编辑收货地址的方法
    editAddress(address) {
      // 跳转到编辑地址的页面，并传递地址ID
      uni.navigateTo({
        url: './address?id=' + address.id
      });
    },
	getAddresList(){
		getUserProfile().then(response => {
		  getAddresList(response.data.userId).then(response => { 
		    if (response.rows && response.rows.length > 0) {
		      this.addresses = response.rows;
		    } else {
		      console.error('No data received from the API');
		    }
		  }).catch((error) => {
		    console.error('Error fetching data:', error);
		  });
		});
	},
	selectAddress(address) {
	      // 选中地址并返回订单页面
		  console.log(address.id);
	      uni.navigateTo({
	              url: `./checkout?addressId=${address.id}`
	            });
	    }
  },
  created() {
    this.getAddresList();
  },
};
</script>

<style>
.address-list {
  padding: 10px;
}

.address-item {
  background-color: #fff;
  margin-bottom: 10px;
  padding: 15px;
  border-radius: 5px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.address-content {
  flex: 1;
}

.address-header {
  display: flex;
  align-items: center;
}

.name, .phone {
  margin-right: 10px;
}

.edit-btn {
  color: #1AAD19;
  cursor: pointer;
}

.address-body {
  margin-bottom: 5px;
}

.address-footer {
  font-size: 12px;
  color: #888;
}

.address-actions {
  display: flex;
  justify-content: flex-end;
  margin-left: 10px;
}

.add-address-btn {
  display: block;
  width: 100%;
  height: 40px;
  line-height: 40px;
  text-align: center;
  background-color: #f2f2f2;
  border: none;
  border-radius: 5px;
  margin-top: 20px;
  font-size: 16px;
  color: #333;
}
</style>