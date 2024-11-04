<template>
  <view>
    <!-- 垂直滑动 -->
    <scroll-view class="scroll-view_H" scroll-y="true">
      <!-- 水平滑动 -->
      <scroll-view class="scroll-view_V" >
        <view v-for="item in collection" :key="item.id" class="scroll-item">
			<view class="imagebox">
				<image class="image" mode="scaleToFill" :src="item.imageUrl"></image>
			</view>
			<view class="textbox">
				<view class="productName">{{item.productName}}</view>
				<view class="productPrice">￥{{item.price}}</view>
			</view>
			<view class="delete" @click="qxsc(item.id)">删除</view>
		</view>
      </scroll-view>
    </scroll-view>
  </view>
</template>
<script>
	import { selectCollectionList, getGoodByName, getUserProfile,delectshoucang } from '@/api/system/user.js'
	export default {
		data() {
			return {
				collection: [],
				user: {},
				product: {},
				ids:[] //删除数组
			}
		},
		onLoad() {
			// 使用 this 调用 methods 中的方法
			this.getUser();
		},
		methods: {
			getUser() {
			  // getUserProfile 是外部导入的方法，不需要使用 this
			  getUserProfile().then(res => {
			    this.user = res.data;
			    // 调用 list 方法，也需要使用 this
			    this.list();
			  })
			},
			list() {
				selectCollectionList({ username: this.user.userName }).then(res => {
					console.log(res);
					this.collection = res.rows; // 假设 res.data 包含集合列表
					// 遍历 collection 并更新每个元素
					this.collection.forEach((item, index) => {
						getGoodByName({ productId: item.productId }).then(res => {
							// 更新 collection 数组中的每个元素，而不是直接更新 collection
							this.$set(this.collection, index, {
								...this.collection[index],
								imageUrl: res.rows[0].imageUrl,
								productName: res.rows[0].name,
								price: res.rows[0].price
							});
						});
					});
				});
			},
			qxsc(id){
				this.ids.push(id.toString());
				delectshoucang(this.ids).then(res=>{
					uni.navigateTo({
					    url: '/pages/chenglongtian/shoucang/shoucang'
					});
				})
			}
		}
	}
</script>

<style>
	.*{
		margin: 0;
		padding: 0;
	}
	.scroll-view_H {
	  background-color: #f5f5f5;
	}
	.scroll-view_V {
	  background-color: #f5f5f5;
	}
	.scroll-item {
	  position: relative;
	  margin-bottom: 10rpx;
	  height: 200rpx;
	  background-color: #fff;
	  display: flex;
	}
	.image {
		height: 100%;
		width: 100%;
	}
	.imagebox{
		height: 100%;
		width: 25%;
	}
	.textbox{
		margin-top: 40rpx;
		height: 100%;
		width: 75%;
		display: flex;
		flex-direction: column;
		justify-self: center;
	}
	.delete{
		right: 0rpx;
		position: absolute;
		height: 100%;
		width: 100rpx;
		text-align: center;
		font: 1em sans-serif;
	}
	.productName{
		height: 30%;
		width: 100%;
		font-weight: bold;
	};
	.productPrice{
		height: 70%;
		width: 100%;
		font-size: small;
	};
</style>
