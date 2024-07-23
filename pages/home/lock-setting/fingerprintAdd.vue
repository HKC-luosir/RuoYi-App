<template>
	<view class="content">
		<tai-card padding="64rpx 48rpx 80rpx">
			<view class="tai-card__content">
				<view class="text-center u-font-lg">
					添加过程中，请根据提示，在指纹采集器上进行多次的抬起，按压
				</view>
				<view class="margin-top-lg" style="height: 400rpx;width: 150rpx;background-color: azure;">
					
				</view>
				<u-button class="margin-tb-xl" type="primary" size="medium" style="width: 100%" :customStyle="{'width': '100%'}">开始添加</u-button>
			</view>
		</tai-card>
	</view>
</template>

<script>
	import TaiCard from '@/components/tai-card/index.vue'
	export default {
		components: {
			TaiCard
		}
	}
</script>

<style lang="scss" scoped>
	.content {
		padding: 32rpx;
	}
	.tai-card__content {
		width: 100%;
		display: flex;
		flex-direction: column;
		align-items: center;
		/deep/ .u-size-medium {
			width: 100%;
			height: 80rpx;
			line-height: 80rpx;
		}
	}
</style>