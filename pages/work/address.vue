<template>
  <view class="address">
    <view class="form-item">
      <text>收货人姓名：</text>
      <input type="text" v-model="address.name" placeholder="请输入收货人姓名" />
    </view>
    <view class="form-item">
      <text>联系电话：</text>
      <input type="number" v-model="address.phone" placeholder="请输入联系电话" />
    </view>
    <view class="form-item">
      <text>详细地址：</text>
      <input type="text" v-model="address.address" placeholder="请输入详细地址" />
    </view>
    <button @click="saveAddress">保存</button>
  </view>
</template>

<script>
export default {
  data() {
    return {
      address: {
        id: null,
        name: '',
        phone: '',
        address: '',
        isDefault: false
      },
      addressId: null
    };
  },
  onLoad(options) {
    // 页面加载时获取传递的ID参数
    this.addressId = options.id;
    if (this.addressId) {
      this.fetchAddressDetails();
    }
  },
  methods: {
    fetchAddressDetails() {
      // 根据ID查询收货地址详情的接口调用
      // 假设这是API调用
      const response = this.getAddressById(this.addressId);
      if (response && response.success) {
        this.address = response.data;
      } else {
        uni.showToast({
          title: '地址详情获取失败',
          icon: 'none'
        });
      }
    },
    saveAddress() {
      if (this.addressId) {
        // 更新地址信息
        this.updateAddress(this.address);
      } else {
        // 创建新地址
        this.createAddress(this.address);
      }
    },
    getAddressById(id) {
      // 模拟根据ID查询收货地址详情
      // 实际项目中应替换为API请求
      return { success: true, data: { id: 1, name: '张三', phone: '13800000000', address: '浙江省杭州市西湖区文三路 138 号' } };
    },
    updateAddress(address) {
      // 更新地址信息的API请求
      // 模拟API请求成功
      uni.showToast({
        title: '地址更新成功',
        icon: 'success'
      });
      // 实际项目中应替换为API请求
    },
    createAddress(address) {
      // 创建新地址的API请求
      // 模拟API请求成功
      uni.showToast({
        title: '地址创建成功',
        icon: 'success'
      });
      // 实际项目中应替换为API请求
    }
  }
};
</script>

<style>
.address {
  padding: 15px;
}

.form-item {
  margin-bottom: 15px;
}

.form-item text {
  display: block;
  margin-bottom: 5px;
}

button {
  background-color: #1AAD19;
  color: white;
  border: none;
  padding: 10px;
  border-radius: 5px;
}
</style>