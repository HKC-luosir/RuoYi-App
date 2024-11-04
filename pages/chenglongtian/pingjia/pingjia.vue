<template>
	<view class="container">
		<uni-card is-full :is-shadow="false">
		  <picker mode="selector" :range="array" @change="bindPickerChange">
			  <view class="picker">
				选择商品：{{ array[index] }}
			  </view>
			</picker>
			<text class="uni-h6">真实、有趣的分享更受欢迎哦</text>
		</uni-card>
		<uni-section title="描述相符"  type="line" padding>
			<uni-rate allow-half v-model="descriptionRating" @change="onChange" />
		</uni-section>
		<uni-section title="物流服务"  type="line" padding>
			<uni-rate allow-half v-model="logisticsRating" @change="onChange" />
		</uni-section>
		<uni-section title="服务态度"  type="line" padding>
			<uni-rate allow-half v-model="serviceRating" @change="onChange" />
		</uni-section>

		<view class="input-container">
			<input  v-model="contentValue" placeholder="请输入您的评价内容..." style="height: 150px; text-align:left;"></textarea>
			<button @click="submitComment">发布</button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				descriptionRating: 0,
				logisticsRating: 0,
				serviceRating: 0,
				comment: '',
				contentValue: '',
				 array: ['商品1', '商品2', '商品3', '商品4', '商品5'],
				      index: 0 // 默认选中的索引
			}
		},
		onLoad() {
			// 模拟动态赋值
			setTimeout(() => {
				this.descriptionRating = 3;
				this.logisticsRating = 4;
				this.serviceRating = 5;
			}, 1000);
		},
		methods: {
			  bindPickerChange: function(e) {
			      // 更新选中的索引
			      this.index = e.target.value;
			    },
			onChange(e) {
				console.log('评分发生改变:' + JSON.stringify(e));
			},
			submitComment() {
				if (this.comment) {
					console.log('提交的评价:', this.comment);
					// 这里可以添加逻辑来处理评价提交
					this.comment = ''; // 清空输入框
				} else {
					alert('请填写评价内容');
				}
			}
		}
	}
</script>

<style>
.input-container {
	margin-top: 20px;
}

.input-container input {
	width: 100%;
	padding: 10px;
	border: 1px solid #ccc;
	border-radius: 5px;
	margin-bottom: 10px;
}

.input-container button {
	background-color: #007bff;
	color: white;
	border: none;
	padding: 10px 20px;
	border-radius: 5px;
	cursor: pointer;
}
</style>
