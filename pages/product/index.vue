<template>
	<view class="container">
		<div class="product-image">
			<img :src="product.imageUrl" alt="商品名称" />
		</div>
		<div class="product-info">
			<h1>{{ product.name }}</h1>
			<p>商品描述：{{ product.description }}</p>
			<p>价格：<strong>￥{{ product.price }}</strong></p>
			<p>库存状态：<span>{{ product.stockQuantity }}</span></p>
		</div>
		<view class="action-buttons">
			<view class="btn1" @click="onCollection" :style="{color: isCollenction == true? 'red':'black'} ">
				{{this.isCollenction == true?'已收藏':'收藏'}}
			</view>
			<view class="btn-box">
				<view class="btn2" @click="addShopCar">加入购物车</view>
				<view class="btn3">立即购买</view>
			</view>
		</view>

	</view>
</template>
<script>
	import {
		getGoodByName,
		getCollection,
		addCollection,
		delCollection,
		addShop,
	} from '@/api/system/user.js'
	import store from '@/store'
	export default ({
		data() {
			return {
				// 用户信息
				user: '',
				productId: '',
				product: '', // 存放查询到的产品信息
				isCollenction: false,
				isShop:false,
			}
		},
		methods: {
			// 根据传入的id 去查询数据库 拿到商品信息

			// 收藏
			async onCollection() {
				let queryData = {
					collectionId: "123",
					productId: this.productId,
					userId: this.user.id,
					username: this.user.name,
					productName: this.product.name
				};

				if (this.isCollenction === true) {
					try {
						let id = await this.selectCollection()
						console.log("删除成功", id);
						delCollection(id)
						this.isCollenction = false;
						this.$modal.showToast('取消收藏~')
					} catch (error) {
						console.error("删除失败", error);
					}
				} else {
					console.log('添加收藏的数据:', queryData);
					try {
						addCollection(queryData);
						console.log("添加成功");
						this.isCollenction = true;
						this.$modal.showToast('收藏成功~')
					} catch (error) {
						console.error("添加失败", error);
					}
				}
			},

			// 根据收藏信息 查询收藏的id编号 然后用于删除
			async selectCollection() {
				const res = await getCollection({
					userId: this.user.id,
					productId: this.productId,
				});

				if (res.code === 200) {
					console.log("res.rows[0].id", res.rows[0].id);
					return res.rows[0].id;
				}
			},

	// 购物车
			async addShopCar() {
				let addShopCar = {
					cartId: "123",// 给成 购物车的唯一标识 字段名
					productId: this.productId,
					userId: this.user.id,
					username: this.user.name,
					quantity:'33',
				};

				if (this.isShop === false) {
					console.log('添加收藏的数据:', addShopCar);
					// 添加购物车方法 , 添加成功后 改变添加购物车按钮样式
						addShop(addShopCar);
						console.log("添加成功");
						this.isShop = true;
						this.$modal.showToast('添加成功~')
						console.log("isShop",this.isShop);
					
				}
			},

			// 根据收藏信息 查询收藏的id编号 然后用于删除

		},
		onLoad(options) {
			// 只有每次登录的时候才有
			this.user = store.state.user
			console.log("用户信息", this.user);
			this.productId = options.productId
			let queryData = {
				productId: this.productId
			}
			getGoodByName(queryData).then((res) => {
				console.log("shuju", res);
				// 拿到商品的详情信息
				this.product = res.rows[0]
			})


			// 根据用户id 商品id 进行查询  查询商品收藏
			let queryCollection = {
				productId: this.productId,
				userId: this.user.id
			}
			getCollection(queryCollection).then((res) => {
				console.log(res.rows);
				if (res.rows.length === 0) {
					console.log("数组为空");
					this.isCollenction = false
				} else {
					// 这里的判断条件 你看需不需要修改一下
					console.log("数组不为空");
					this.isCollenction = true
				}
			})
		
			
			// 查询购物车状态 如果有对应数据 this.isShop = true  如果没有 this.isShop = false 
			// 查询购物车表， 用 userId 跟 商品 id


		}
		
		
	})
</script>

<style>
	.product-image {
		width: 90%;

		text-align: center;
	}

	.product-info {
		margin: 20px;
	}

	.action-buttons {
		display: flex;
		/* 使用 Flexbox 布局 */
		justify-content: space-between;
		/* 按钮之间均匀分布 */
		padding: 10px;
		/* 内边距 */
	}

	.btn1,
	.btn2,
	.btn3 {
		display: flex;
		/* 使每个按钮都使用 Flexbox */
		align-items: center;
		/* 垂直居中对齐内容 */
		justify-content: center;
		/* 水平居中对齐内容 */
		width: 90px;
		/* 按钮宽度 */
		height: 50px;
		/* 按钮高度 */
		border-radius: 5px;
		/* 圆角 */
		cursor: pointer;
		/* 鼠标悬停时变成手形 */
	}

	.btn-box {
		display: flex;
		justify-content: flex-end;
	}

	.btn1 {}

	.btn2 {
		background-color: rgb(255, 143, 23);
		/* 按钮背景色 */
		color: #fff;
		/* 按钮文字颜色 */
	}

	.btn3 {
		background-color: rgb(240, 22, 38);
		/* 按钮背景色 */
		color: #fff;
		/* 按钮文字颜色 */
	}
</style>
