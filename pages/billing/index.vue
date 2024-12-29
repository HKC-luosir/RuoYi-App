<template>
	<view class="container">
		<view class="list-bar" :style="{paddingBottom: sattleMoney > 0 ? '140rpx' : '32rpx'}">
			<view class="list-item" @click="handleCheck(item, index)" v-for="(item, index) in list" :key="index">
				<view class="list-item__checkbox" :class="{'is-active': item.checked}">
					<u-icon name="checkbox-mark" color="#FFF"></u-icon>
				</view>
				<view class="list-item__content">
					<view class="">{{ item.billName }}</view>
					<view class="">{{ item.builderName }}{{ item.roomName }}</view>
					<view class="">应付时间：{{ item.paymentDueDate }}</view>
				</view>
				<view class="list-item__arrow-right">
					<view class="list-item__billing">{{ item.money }}元</view>
					<u-icon name="arrow-right"></u-icon>
				</view>
				<view class="list-item__tip" v-if="item.overdue">
					已逾期
				</view>
			</view>
			<u-loadmore :status="status" />
		</view>
		<view class="settle-bar" v-if="sattleMoney > 0">
			<view class="settle-money">
				{{ sattleMoney.toFixed(2) }} 元
			</view>
			<u-button type="success" size="medium">去支付</u-button>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				check: false,
				status: 'loadmore',
				roomId: "",
				list: [{
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-01-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-02-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-03-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-04-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-05-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-06-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-07-01',
					money: '550.00',
					checked: false,
					overdue: true
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-08-01',
					money: '550.00',
					checked: false,
					overdue: false
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-09-01',
					money: '550.00',
					checked: false,
					overdue: false
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-10-01',
					money: '550.00',
					checked: false,
					overdue: false
				}]
			}
		},
		computed: {
			sattleMoney() {
				let total = 0
				this.list.forEach(item => {
					if (item.checked) {
						total += Number(item.money)
					}
				})
				return total
			}
		},
		onReachBottom() {
			if (this.list.length >= 12) {
				this.status = 'nomore'
			} else {
				this.getList()
			}
		},
		onLoad({roomId}) {
			this.roomId = roomId;
		},
		methods: {
			handleCheck(row, index) {
				// 账单点击事件
				if (row.checked) {
					this.list.forEach((item, originIndex) => {
						if (originIndex >= index) {
							item.checked = false
						}
					})
					return
				}
				this.list.forEach((item, originIndex) => {
					if (originIndex <= index) {
						item.checked = true
					}
				})
			},
			getList() {
				this.status = 'loading'
				let moreList = [{
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-11-01',
					money: '550.00',
					checked: false,
					overdue: false
				}, {
					billName: 'A101租金',
					builderName: '朝花夕拾',
					roomName: 'A101',
					paymentDueDate: '2024-12-01',
					money: '550.00',
					checked: false,
					overdue: false
				}]
				moreList.forEach(item => {
					this.list.push(item)
				})
				this.status = 'loadmore'
			}
		}
	}
</script>

<style lang="scss" scoped>
	.list-bar {
		height: 100%;
		// margin-bottom: 140rpx;
		padding: 32rpx;
		overflow-y: auto;
	}

	.list-item {
		position: relative;
		width: 100%;
		padding: 32rpx 32rpx 32rpx 20rpx;
		background-color: #FFF;
		border-radius: 10rpx;
		margin-bottom: 20rpx;
		box-sizing: border-box;
		display: flex;
		align-items: center;
	}
	.list-item__checkbox {
		width: 40rpx;
		height: 40rpx;
		border-radius: 50%;
		border: 1px solid #bababa;
		margin-right: 32rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	.list-item__checkbox.is-active {
		background-color: dodgerblue;
		border: unset;
	}
	.list-item__content {
		line-height: 1.4em;
	}
	.list-item__arrow-right {
		position: absolute;
		right: 32rpx;
		top: 50%;
		transform: translateY(-50%);
		display: flex;
		align-items: center;
	}
	.list-item__billing {
		margin-right: 20rpx;
		color: #ff9900;
	}
	.list-item__tip {
		position: absolute;
		right: 0;
		top: 0;
		padding: 4rpx 12rpx;
		font-size: 20rpx;
		border-bottom-left-radius: 10rpx;
		border-top-right-radius: 10rpx;
		color: #fa3534;
		background-color: #fdf6ec;
	}

	.settle-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		width: 100%;
		height: 120rpx;
		padding: 0 32rpx 0 20rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		background-color: #fff;
		box-shadow: 0 -2rpx 8rpx 2rpx #eee;
		z-index: 9;
	}
	.settle-money {
		font-size: 36rpx;
		color: #ff9900;
	}
</style>
