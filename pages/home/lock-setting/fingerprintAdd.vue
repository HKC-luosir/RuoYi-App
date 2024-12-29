<template>
	<view class="content">
		<tai-card padding="64rpx 48rpx 80rpx">
			<view class="tai-card__content">
				<view class="text-center u-font-lg">
					添加过程中，请根据提示，在指纹采集器上进行多次的抬起，按压
				</view>
				<view class="margin-top-lg" style="height: 200rpx"></view>
				<u-button
					class="margin-tb-xl"
					type="primary"
					size="medium"
					style="width: 100%"
					:customStyle="{'width': '100%'}"
					@click="addFingerprint"
				>
					开始添加
				</u-button>
			</view>
		</tai-card>
	</view>
</template>

<script>
	import TaiCard from '@/components/tai-card/index.vue'
	export default {
		components: {
			TaiCard
		},
		data() {
			return {
				total: 0,
				lockData: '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',
				
			}
		},
		methods: {
			addFingerprint() {
				uni.showLoading();
				requirePlugin("myPlugin", ({ addFingerprint }) => {
					// 蓝牙开锁
					addFingerprint({
						startDate: 0,
						endDate: 0,
						lockData: this.lockData,
						callback: (res) => {
							console.log(res);
							if (res.type == 2) {
								uni.showLoading({
									title: "请按手指添加指纹"
								})
							} else if (res.type == 3) {
								uni.showLoading({
									title: `当前录入${res.currentCount}/${res.totalCount}`
								});
							}
						},
					}).then(res => {
						console.log(res);
						uni.hideLoading();
						uni.showToast({title: res.errorMsg || "操作失败", icon: 'none'});
						if (res.errorCode == 0) {
							// 此处可以更新电量信息
							console.log("电量：>>>", res.electricQuantity);
						}
					});
				});
			}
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