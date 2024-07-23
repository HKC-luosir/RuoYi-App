<template>
	<view class="content">
		<view class="tips">
			你好，欢迎回家！
		</view>
		<u-swiper :list="list" mode="number" duration="1500" style="width:100%"></u-swiper>
		<view class="operation-bar">
			<view class="operation-item">
				<u-badge type="error" count="7" :is-dot="true" :offset="[0, 0]"></u-badge>
				<view class="icon-box">
					<u-icon name="photo"></u-icon>
				</view>
				<view class="operation-text">
					合同
				</view>
			</view>
			<view class="operation-item" @click="() => this.$tab.navigateTo('/pages/billing/index')">
				<u-badge type="error" count="7" :is-dot="true" :offset="[0, 0]"></u-badge>
				<view class="icon-box">
					<u-icon name="photo"></u-icon>
				</view>
				<view class="operation-text">
					账单
				</view>
			</view>
			<view class="operation-item" @click="() => this.$tab.navigateTo('/pages/home/repair/index')">
				<u-badge type="error" count="7" :is-dot="true" :offset="[0, 0]"></u-badge>
				<view class="icon-box">
					<u-icon name="photo"></u-icon>
				</view>
				<view class="operation-text">
					报修
				</view>
			</view>
			<view class="operation-item">
				<u-badge type="error" class="text-badge" count="赚佣金" :is-dot="false" :offset="[0, 0]"></u-badge>
				<view class="icon-box">
					<u-icon name="photo"></u-icon>
				</view>
				<view class="operation-text">
					房源
				</view>
			</view>
		</view>
		<view class="notice-bar">
			提示：您的账单已逾期，请及时支付!
		</view>
		<view class="lock-section">
			<view class="lock-bar">
				<view class="lock-item" v-for="item in 5">
					<tai-card>
						<view class="flex-row">
							<view style="height: 120rpx;width: 80rpx;background-color: beige;"></view>
							<TaiLock size="100rpx">
								<view style="font-size: 20rpx;color: dodgerblue">
									开锁
								</view>
							</TaiLock>	
						</view>
						<view style="margin: 16rpx 0;">
							劲叶公寓0801
						</view>
						<view class="flex-row">
							<BatteryIcon :number="19"></BatteryIcon>
							<view class="pre-dot" @click="toSettingLock(item)">
								设置密码
							</view>
						</view>
					</tai-card>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import TaiCard from '@/components/tai-card/index'
	import TaiLock from '@/components/tai-lock/index.vue'
	import BatteryIcon from '@/components/battery-icon/index.vue'
	export default {
		components: { TaiCard, TaiLock, BatteryIcon },
		data() {
			return {
				loackName: '',
				list: [{
						image: 'https://cdn.uviewui.com/uview/swiper/1.jpg',
						title: '昨夜星辰昨夜风，画楼西畔桂堂东'
					},
					{
						image: 'https://cdn.uviewui.com/uview/swiper/2.jpg',
						title: '身无彩凤双飞翼，心有灵犀一点通'
					},
					{
						image: 'https://cdn.uviewui.com/uview/swiper/3.jpg',
						title: '谁念西风独自凉，萧萧黄叶闭疏窗，沉思往事立残阳'
					}
				],
				noticeList: [
					'您的账单已逾期，请及时支付!'
				]
			}
		},
		methods: {
			toSettingLock(row) {
				this.$tab.navigateTo('/pages/home/lock-setting/index')
			}
		},
		onLoad: function() {}
	}
</script>

<style lang="scss" scoped>
	.content {
		display: flex;
		flex-direction: column;
		// align-items: center;
		justify-content: center;
		padding: 32rpx 32rpx;
	}
	.flex-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.tips {
		margin-bottom: 12rpx;
		text-align: left;
		font-size: 32rpx;
	}

	.operation-bar {
		display: flex;
		align-items: center;
		margin-top: 24rpx;
	}

	.operation-item {
		position: relative;
		width: calc((100% - 36rpx) / 4);
		margin-right: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		height: 80rpx;
		background-color: #fff;
		border-radius: 5px;

		&:last-child {
			margin-right: 0rpx;
		}

		.icon-box {
			height: 50rpx;
			width: 50rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			border-radius: 50%;
			margin-right: 12rpx;
			background-color: aliceblue;
		}

		/deep/ .text-badge {
			.u-badge {
				font-size: 12rpx !important;
				line-height: 16rpx !important;
				top: -6rpx !important;
			}
		}
	}
	.lock-section {
		margin-top: 24rpx;
	}
	.lock-bar {
		display: flex;
		flex-wrap: wrap;
	}
	.lock-item {
		width: calc(50% - 12rpx);
		margin-right: 22rpx;
		margin-bottom: 24rpx;
		&:nth-of-type(2n) {
			margin-right: unset;
		}
	}
	.pre-dot {
		position: relative;
		font-size: 24rpx;
		color: var(--tai-tips-color);
		// color: $u-tips-color;
		&:before {
			content: '';
			position: absolute;
			width: 10rpx;
			height: 10rpx;
			border-radius: 50%;
			background-color: var(--tai-type-warning);
			left: -20rpx;
			top: 50%;
			transform: translateY(-50%);
		}
		
	}

	.notice-bar {
		margin-top: 24rpx;
		padding: 0 24rpx;
		height: 48rpx;
		line-height: 48rpx;
		font-size: 24rpx;
		color: #fa3534;
		background-color: #fdf6ec;
		border-radius: 24rpx;
	}
	
	
</style>
