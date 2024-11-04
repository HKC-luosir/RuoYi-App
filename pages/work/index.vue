<template>
	<view class="content">
		<view class="text-area">
			<!-- 搜索框 -->
			<uni-search-bar @confirm="search" :focus="true" v-model="inputs" @input="input" @clear="clear">
			</uni-search-bar>
			<button>管理</button>
		</view>

		<!-- 购物车 -->
		<view class="dataInfo">
			<view class="dataList" v-for="(item,index) in list" :key="index">
				<checkbox-group @change="checkClick(item)">
					<checkbox :checked="item.checked" />
				</checkbox-group>
				<view class="details">
					<view class="img">
						<image :src="item.product.imageUrl"></image>
					</view>
					<view class="text">
						<text>{{item.product.name}}</text>
						<text>{{item.product.trip}}</text>
						<text>￥{{item.product.price}}/张</text>
					</view>
				</view>
				<view class="action">
					<text @click="reduce(item)">-</text>
					<text>{{item.shoppingCart.quantity}}</text>
					<text @click="add(item)">+</text>
				</view>
			</view>
		</view>
		<view class="buy">
			<view class="checked">
				<checkbox-group @tap="checkAll">
					<checkbox :checked="allChecked" />
				</checkbox-group>
				<text>全选</text>
			</view>
			<view class="total">
				<view class="price">
					<text>总计：</text>
					<text>￥{{totalPrice}}</text>
				</view>
				<view class="bill" @click="toPay">
					<text>结算</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getUserProfile,getShoppingCartList  } from '@/api/system/user.js';
		
	export default {
		data() {
			return {
				allChecked: false,
				inputs: "",
				searchValue: '',
				list: [],
				
			}
		},
		computed: {
			totalPrice() {
				let total = 0; 
			        this.list.forEach(item => {
			          if (item.shoppingCart.checked) {
			            total += item.product.price * item.shoppingCart.quantity;
			          }
			        });
			        return total;
			  },

			searchData: function() {
				//模糊查询
				if (!this.inputs) {
					return this.list;
				}
				return this.list.filter((item) => {
					return item.name.includes(this.inputs);
				});
			},
		},
		methods: {
			 // 从接口获取商品数据
			    fetchGoods() {
			      getUserProfile().then(response => { 
			        getShoppingCartList(response.data.userId).then(response => { 
			          if (response.rows && response.rows.length > 0) {
			            this.list = response.rows;
			          } else {
			            console.error('No data received from the API');
			          }
			        }).catch((error) => {
			          console.error('Error fetching data:', error);
			        });
			      });
			    },
			// 搜索框 输入
			input() {
				console.log("ni", this.searchValue);
			},
			add(item) { //加加
				let num = item.shoppingCart.quantity
				item.shoppingCart.quantity = num + 1
			},
			reduce(item) { //减减
				let num = item.shoppingCart.quantity
				if (num > 1) {
					num -= 1
				} else {
					uni.showToast({
						title: "该宝贝不能减少了哟~"
					});
				}
				item.shoppingCart.quantity = num;
			},
			checkClick(item) {
							item.shoppingCart.checked = !item.shoppingCart.checked
							if (!item.shoppingCart.checked) {
								this.allChecked = false
							} else {
								// 判断每一个商品是否是被选择的状态
								const goods = this.list.every(item => {
									return item.shoppingCart.checked === true
								})
								if (goods) {
									this.allChecked = true
								} else {
									this.allChecked = false
								}
							}
						},
						//全选、全不选
						checkAll() {
							this.allChecked = !this.allChecked
							if (this.allChecked) {
								this.list.map(item => {
									item.shoppingCart.checked = true
								})
							} else {
								this.list.map(item => {
									item.shoppingCart.checked = false
								})
							}
						},
			toPay() {
				let total= this.totalPrice;
				if( total == 0){
					uni.showToast({
						title: "请选择商品进行结算"
					});
					return ;
				}
			    // 构建要传递的数据对象
			    const payload = {
			      total: this.totalPrice,
			      // 可以在这里添加其他需要传递的数据，例如选中的商品列表
			      items: this.list.filter(item => item.checked).map(item => ({
			        id: item.id,
			        name: item.product.name,
			        price: item.product.price,
			        quantity: item.shoppingCart.quantity
			      }))
			    };
			    // 将对象转换为查询字符串
			    const queryString = Object.keys(payload)
			      .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(JSON.stringify(payload[key]))}`)
			      .join('&');
			    // 跳转到结算页面，并带上查询字符串
			    uni.navigateTo({
			      url: `./checkout?${queryString}`
			    });
			  }
		},
			 // 在组件创建时获取数据
			  created() {
			    this.fetchGoods();
			  }
	}
</script>

<style>
	/deep/uni-checkbox .uni-checkbox-input {
		border-radius: 50%;
	}

	/deep/uni-checkbox .uni-checkbox-input.uni-checkbox-input-checked {
		border-color: #ddd;
		color: #000000 !important;
		background-color: #2DCF8C !important;
	}

	/deep/uni-checkbox .uni-checkbox-input {
		border-color: #ddd;
	}

	/deep/uni-checkbox .uni-checkbox-input:hover {
		border-color: #ddd;
	}



	.logo {
		height: 200rpx;
		width: 200rpx;
		margin-top: 200rpx;
		margin-left: auto;
		margin-right: auto;
		margin-bottom: 50rpx;
	}

	.text-area {
		display: flex;
		justify-content: center;
	}

	.title {
		font-size: 36rpx;
		color: #8f8f94;
	}

	.item-goods {
		height: 150px;
		align-items: center;
		text-align: center;
	}

	.search {
		padding-top: 20rpx;
	}

	.search .searchIput {
		background-color: #e6e6e6;
		width: 95%;
		margin: 0 auto;
		height: 72rpx;
		line-height: 72rpx;
		border-radius: 50rpx;
		padding: 0 32rpx;
		box-sizing: border-box;
		display: flex;
		align-items: center;
	}

	.search .searchIput input {
		font-size: 26rpx;
		width: 100%;
		color: grey;
	}

	.search .searchIput image {
		width: 34rpx;
		height: 34rpx;
	}

	.dataInfo {
		width: 95%;
		margin: 0 auto;
	}

	.dataInfo .dataList {
		display: flex;
		align-items: center;
		justify-content: space-between;
		border-bottom: 2px solid #F1F1F1;
		padding: 25rpx 0;
	}

	.dataInfo .dataList .details {
		display: flex;
		align-items: center;
		flex: 1;
		font-size: 0;
	}

	.dataInfo .dataList .details .img image {
		width: 200rpx;
		height: 140rpx;
		padding: 0 20rpx;
	}

	.dataInfo .dataList .details .text text {
		color: #000;
		font-size: 23rpx;
		display: block;
		padding: 10rpx 0;
	}

	.dataInfo .dataList .details .text text:last-child {
		color: red;
		font-size: 25rpx;
	}

	.dataInfo .dataList .action text {
		font-size: 25rpx;
		color: #000;
		border: 1px solid #C8C7CC;
		display: inline-block;
		line-height: 50rpx;
		width: 60rpx;
		text-align: center;
		box-sizing: border-box;
	}

	.dataInfo .dataList .action text:nth-child(2) {
		border-left: none;
		border-right: none;
	}

	.buy {
		border: solid;
		position: fixed;
		/* 固定位置 */
		bottom: 50px;
		/* 距离底部为 0 */
		left: 0;
		/* 距离左边为 0 */
		right: 0;
		/* 距离右边为 0 */
		z-index: 1000;
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.total {
		display: flex;
		align-items: center;
	}

	.bill {
		font-size: 25rpx;
		color: #fff;
		display: inline-block;
		background-color: red;
		line-height: 90rpx;
		width: 80px;
		text-align: center;
		margin-left: 10px;
	}
</style>
