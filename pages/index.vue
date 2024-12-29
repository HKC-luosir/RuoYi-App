<template>
	<view class="content">
		<view class="tips">
			你好，欢迎回家！
		</view>
		<u-swiper :list="list" mode="number" duration="1500" style="width:100%"></u-swiper>
		<view class="operation-bar">
			<!-- <view class="operation-item">
				<u-badge type="error" count="7" :is-dot="true" :offset="[0, 0]"></u-badge>
				<view class="icon-box">
					<u-icon name="photo"></u-icon>
				</view>
				<view class="operation-text">
					合同
				</view>
			</view> -->
			<view class="operation-item" @click="goBill">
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
			<!-- <view class="operation-item">
				<u-badge type="error" class="text-badge" count="赚佣金" :is-dot="false" :offset="[0, 0]"></u-badge>
				<view class="icon-box">
					<u-icon name="photo"></u-icon>
				</view>
				<view class="operation-text">
					房源
				</view>
			</view> -->
		</view>
		<view class="notice-bar">
			提示：您的账单已逾期，请及时支付!
		</view>
		<view class="lock-section">
			<view class="lock-bar">
				<view class="lock-item" v-if="lockList.length > 0" v-for="(item, index) in lockList" @click="toSettingLock(item)" :key="index">
					<tai-card>
						<view class="flex-row">
							<view style="height: 120rpx;width: 80rpx;background-color: beige;"></view>
							<TaiLock size="100rpx">
								<view style="font-size: 20rpx;color: dodgerblue" @click="unLock(item)">
									开锁
								</view>
							</TaiLock>	
						</view>
						<view style="margin: 16rpx 0;">
							{{item.roomInfo.buildingName}}{{item.roomInfo.name}}
						</view>
						<view class="flex-row">
							<BatteryIcon :number="item.lockInfo.electricQuantity"></BatteryIcon>
							<view class="pre-dot">
								设置密码
							</view>
						</view>
					</tai-card>
				</view>
				<view class="empty-lock" v-else>
					暂无电子钥匙，请联系管家
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import TaiCard from '@/components/tai-card/index'
	import TaiLock from '@/components/tai-lock/index.vue'
	import BatteryIcon from '@/components/battery-icon/index.vue'
	import { associatedLock } from '@/api/device/lock'
	import { roomList } from '@/api/room'
	
	export default {
		components: { TaiCard, TaiLock, BatteryIcon },
		data() {
			return {
				roomCount: 0,
				loackName: '',
				lockData: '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',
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
				],
				lockList: []
			}
		},
		methods: {
			toSettingLock(row) {
				this.$tab.navigateTo(`/pages/home/lock-setting/index?lockId=${row.lockId}`)
			},
			unLock() {
				uni.showLoading();
				requirePlugin("myPlugin", ({ controlLock }) => {
					// 蓝牙开锁
					controlLock({controlAction: 3, lockData: this.lockData }).then(res => {
						console.log(res);
						uni.hideLoading();
						uni.showToast({title: res.errorMsg, icon: 'none'});
						if (res.errorCode == 0) {
							// 此处可以更新电量信息
							console.log("电量：>>>", res.electricQuantity);
						}
					});
				});
			},
			/* 获取关联门锁列表 */
			getAssociatedLock() {
				associatedLock().then(res => {
					console.log(res.data);
					let resData = res.data;
					this.lockList = resData.map(item => {
						if (item.lockInfo) {
							item.lockInfo = JSON.parse(item.lockInfo);
						}
						return item;
					});
				})
			},
			/* 获取绑定的房间列表 */
			getRoomList() {
				roomList().then(res => {
					this.roomCount = res.data.length;
				});
			},
			/* 点击账单 */
			goBill() {
				if (this.roomCount > 0) {
					this.$tab.navigateTo('/pages/billing/roomList')
				} else {
					this.$tab.navigateTo('/pages/billing/index')
				}
			}
		},
		onLoad: function() {
			this.getAssociatedLock();
			this.getRoomList();
		}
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
		.empty-lock {
			width: 100%;
			padding: 20px 0;
			text-align: center;
		}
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
