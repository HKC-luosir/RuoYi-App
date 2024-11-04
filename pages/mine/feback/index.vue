<template>
	<view class="setting-container" :style="{height: `${windowHeight}px`}">
		<view class="menu-list">
			<textarea class="big-textarea" v-model="searchValue" style="height: 300px;"
				placeholder="请输入您的反馈内容..."></textarea>
		</view>
		<button type="primary" @click="submit">提交</button>
	</view>
</template>
import { addUserFeedback } from '@/api/system/user'
<script>
	import {
		addUserFeedback,
	} from '../../../api/system/user'
	export default {
		data() {
			return {
				windowHeight: uni.getSystemInfoSync().windowHeight,
				searchValue: '',
				successMessage: '',
				errorMessage: '',
			}
		},
		methods: {
			submit() {
				console.log("输入", this.searchValue);
				let queryData = {
					feedbackId: 1,
					content: this.searchValue,
					userId: 1,
					feedbackTime:'2024-10-30',
					updatedTime:'2024-10-30',
				}
				addUserFeedback(queryData).then((res) => {
					console.log("请求成功", res);
					this.successMessage = "反馈提交成功！"; // 设置成功提示信息
					this.errorMessage = ''; // 清空错误提示
				}).catch((error) => {
					console.error("请求失败", error);
					this.errorMessage = "提交失败，请重试。"; // 设置错误提示信息
					this.successMessage = ''; // 清空成功提示
				});
				this.searchValue = ''; // 清空输入框
			},
		}
	}
</script>

<style lang="scss" scoped>
	.page {
		background-color: #f8f8f8;
	}

	.item-box {
		background-color: #FFFFFF;
		margin: 30rpx;
		display: flex;
		flex-direction: row;
		justify-content: center;
		align-items: center;
		padding: 10rpx;
		border-radius: 8rpx;
		color: #303133;
		font-size: 32rpx;
	}

	.menu-list {
		padding: 20px
	}

	.big-textarea {
		width: 100%;
		/* 宽度设置为100% */
		height: 800px;
		/* 高度设置为300px */
		border: 1px solid #ccc;
		/* 边框样式 */
		border-radius: 5px;
		/* 边角圆润 */
		padding: 10px;
		/* 内边距 */
		font-size: 16px;
		/* 字体大小 */
	}
</style>
