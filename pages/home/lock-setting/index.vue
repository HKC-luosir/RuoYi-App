<template>
	<view class="content">
		<tai-card padding="64rpx">
			<view class="tai-card__content">
				<view class="u-font-xl">
					大门口电梯入口
				</view>
				<view class="margin-top-lg">
					2024.07.12 12:33 - 2024.09.28:23:59
				</view>
				<view class="margin-top-xs">
					100%
				</view>
				<tai-lock size="300rpx" class="margin-top-xl">
					<uni-icons type="locked" size="48"></uni-icons>
					<view class="">点击开锁</view>
				</tai-lock>
				<view class="lock-card__footer">
					<u-button type="primary" shape="circle" size="medium" plain>单次开锁</u-button>
					<u-button type="primary" shape="circle" size="medium" plain>远程开锁</u-button>
				</view>
			</view>
		</tai-card>
		<tai-card margin="32rpx 0 0" padding="0">
			<view class="setting-item">
				<view class="icon-wrap">
					<uni-icons type="locked" size="24"></uni-icons>
				</view>
				<view class="u-font-xs">2024.07.12 12:33 - 2024.09.28:23:59</view>
				<u-button type="primary" shape="circle" size="mini" @click="openSettingpwd">设置密码</u-button>
			</view>
			<view class="setting-item">
				<view class="icon-wrap">
					<uni-icons type="locked" size="24"></uni-icons>
				</view>
				<view class="u-font-xs">2024.07.12 12:33 - 2024.09.28:23:59</view>
				<u-button type="primary" shape="circle" size="mini" @click="toFingerprintAdd">添加指纹</u-button>
			</view>
			<view class="setting-item">
				<view class="icon-wrap">
					<uni-icons type="locked" size="24"></uni-icons>
				</view>
				<view class="u-font-xs">2024.07.12 12:33 - 2024.09.28:23:59</view>
				<u-button type="primary" shape="circle" size="mini" @click="toIcCardAdd">添加房卡</u-button>
			</view>
		</tai-card>
		<u-modal v-model="show" :show-cancel-button="true" title="设置密码" negative-top="200"
			:title-style="{'padding-bottom': '32rpx', 'border-bottom': '1rpx solid #e4e7ed'}">
			<view class="setting-pwd">
				<u-field v-model="lockPwd" placeholder="输入密码" type="text"
					:error-message="false" :focus="true" :clearable="false" @click="lockPwdClick" />
			</view>
		</u-modal>
		<u-keyboard ref="uKeyboard" v-model="showKeyboard" :dot-enabled="false" mode="number" @change="keyBoardChange"
			@backspace="keyBoardBackspace" :mask="false" :tooltip="false">
		</u-keyboard>
	</view>
</template>

<script>
	import TaiCard from '@/components/tai-card/index.vue'
	import TaiLock from '@/components/tai-lock/index.vue'
	export default {
		components: {
			TaiCard,
			TaiLock
		},
		data() {
			return {
				show: false,
				showKeyboard: false,
				lockPwd: ''
			}
		},
		methods: {
			openSettingpwd() {
				this.show = true
				this.showKeyboard = true
			},
			// 设置密码输入框被点击
			lockPwdClick() {
				this.showKeyboard = true
			},
			// 按键被点击(点击退格键不会触发此事件)
			keyBoardChange(value) {
				// 将每次按键的值拼接到value变量中，注意+=写法
				this.lockPwd += value
			},
			// 退格键被点击
			keyBoardBackspace() {
				// 删除value的最后一个字符
				if(this.lockPwd.length) this.lockPwd = this.lockPwd.substr(0, this.lockPwd.length - 1);
			},
			// 去添加指纹页面
			toFingerprintAdd() {
				this.$tab.navigateTo('/pages/home/lock-setting/fingerprintAdd')
			},
			// 去添加房卡页面
			toIcCardAdd() {
				this.$tab.navigateTo('/pages/home/lock-setting/icCardAdd')
			}
		}
	}
</script>

<style lang="scss" scoped>
	.content {
		padding: 32rpx;
	}

	.tai-card__content {
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.lock-card {
		&__footer {
			width: 100%;
			margin-top: 64rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
		}
	}

	.setting-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 32rpx 48rpx;
		// border-bottom: 1rpx solid #ddd;
		box-shadow: 0 1rpx 1rpx #eee;

		&:last-child {
			border-bottom: unset;
			box-shadow: unset;
		}

		.icon-wrap {
			width: 64rpx;
			height: 64rpx;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			box-shadow: 0 0 2px 1px #ccc;
		}
	}
</style>
