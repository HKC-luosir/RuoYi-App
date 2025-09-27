<template>
	<view class="mine-container" :style="{ height: `${windowHeight}px` }">
		<!--顶部个人信息栏-->
		<view class="header-section">
			<view class="flex padding justify-between">
				<view class="flex align-center">
					<view v-if="!avatar" class="cu-avatar xl round bg-white">
						<view class="iconfont icon-people text-gray icon"></view>
					</view>
					<image v-if="avatar" :src="avatar" class="cu-avatar xl round" mode="widthFix">
					</image>
					<view v-if="!name" @click="handleToLogin" class="login-tip">
						点击登录
					</view>
					<view v-if="name" class="user-info">
						<view class="u_title">
							{{ name }}
						</view>
						<!-- <view class="u_body">
              用户名:{{ username }}
            </view> -->
					</view>
				</view>
				<!-- <view @click="handleToInfo" class="flex align-center">
          <text>个人信息</text>
          <view class="iconfont icon-right"></view>
        </view> -->
			</view>
		</view>

		<view class="content-section">
			<!-- 意见反馈卡片 -->
			<view class="menu-card">
				<view class="menu-item">
					<button class="menu-item-content feedback-full-btn" open-type="feedback" hover-class="ripple"
						hover-start-time="0" hover-stay-time="250">
						<view class="menu-icon-wrapper feedback-icon">
							<view class="iconfont icon-help"></view>
						</view>
						<view class="menu-text">
							<view class="menu-title">意见反馈</view>
							<view class="menu-desc">告诉我们您的想法和建议</view>
						</view>
						<view class="menu-arrow">
							<view class="iconfont icon-right"></view>
						</view>
					</button>
				</view>
			</view>

			<!-- 退出登录卡片 -->
			<view class="menu-card logout-card">
				<view class="menu-item logout-item" @click="handleLogout">
					<view class="menu-item-content">
						<view class="menu-icon-wrapper logout-icon">
							<view class="iconfont icon-logout"></view>
						</view>
						<view class="menu-text">
							<view class="menu-title">退出登录</view>
							<view class="menu-desc">安全退出当前账户</view>
						</view>
						<view class="menu-arrow">
							<view class="iconfont icon-right"></view>
						</view>
					</view>
				</view>
			</view>
		</view>
		<!-- 自定义tabbar -->
		<view class="custom-tabbar">
			<view class="tabbar-item" v-for="(item, index) in tabbarList" :key="index" @click="switchTab(index)">
				<image :src="tabbarCurrentIndex === index ? item.selectedIconPath : item.iconPath"
					class="tabbar-icon" />
				<text :style="{ color: tabbarCurrentIndex === index ? selectedColor : color }" class="tabbar-text">
					{{ item.text }}
				</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import {
	useUserStore
} from '@/store'
import {
	computed,
	getCurrentInstance,
	onMounted,
	ref
} from "vue"
import {
  onReady,
  onLoad,
  onShow
} from '@dcloudio/uni-app';
import {
	getInfo
} from '@/api/login'
import tabIcon1 from '@/static/images/tabbar/home.png'
import tabIcon1Select from '@/static/images/tabbar/home_.png'
import tabIcon2 from '@/static/images/tabbar/mine.png'
import tabIcon2Select from '@/static/images/tabbar/mine_.png'
const {
	proxy
} = getCurrentInstance()
const name = ref('')
console.log(name.value)

// 自定义tabbar相关数据
const color = ref('#000000')
const selectedColor = ref('#2563eb')
const tabbarCurrentIndex = ref(1)

const tabbarList = ref([
	{
		pagePath: "pages/index",
		iconPath: tabIcon1,
		selectedIconPath: tabIcon1Select,
		text: "首页"
	},
	{
		pagePath: "pages/mine/index",
		iconPath: tabIcon2,
		selectedIconPath: tabIcon2Select,
		text: "我的"
	}
])
const username = computed(() => useUserStore().username)
const avatar = ref('')
const windowHeight = computed(() => uni.getSystemInfoSync().windowHeight - 50)
// 切换tabbar页面
function switchTab(index) {
	tabbarCurrentIndex.value = index
	const url = '/' + tabbarList.value[index].pagePath
	if (index === 1) {
		// 当前页面，不需要跳转
		return
	}
	uni.switchTab({
		url: url
	})
}

onMounted(() => {
	getInfo().then(res => {
		name.value = res.data.nickName
		avatar.value = res.data.avatar
		console.log(name.value, avatar.value)
	})
})
onShow(() => {
	// 获取当前页面路径，设置对应的tabbar选中状态
	const pages = getCurrentPages()
	const currentPage = pages[pages.length - 1]
	const route = currentPage.route

	// 根据当前页面设置tabbar选中项
	tabbarList.value.forEach((item, index) => {
		if (item.pagePath === route) {
			tabbarCurrentIndex.value = index
		}
	})
})
function handleToInfo() {
	proxy.$tab.navigateTo('/pages/mine/info/index')
}

function handleToEditInfo() {
	proxy.$tab.navigateTo('/pages/mine/info/edit')
}

function handleToSetting() {
	proxy.$tab.navigateTo('/pages/mine/setting/index')
}

function handleToLogin() {
	proxy.$tab.reLaunch('/pages/login')
}

function handleToAvatar() {
	proxy.$tab.navigateTo('/pages/mine/avatar/index')
}

function handleHelp() {
	proxy.$tab.navigateTo('/pages/mine/help/index')
}

function handleAbout() {
	proxy.$tab.navigateTo('/pages/mine/about/index')
}

function handleJiaoLiuQun() {
	proxy.$modal.showToast('QQ群：①133713780(满)、②146013835(满)、③189091635')
}

function handleBuilding() {
	proxy.$modal.showToast('模块建设中~')
}

function handleLogout() {
	uni.showModal({
		title: '提示',
		content: '确定退出登录吗？',
		success: (res) => {
			if (res.confirm) {
				useUserStore().logOut()
				proxy.$tab.reLaunch('/pages/login')
			}
		}
	})
}
</script>

<style lang="scss" scoped>
page {
	background-color: #f5f6f7;
}

.mine-container {
	width: 100%;
	height: 100%;


	.header-section {
		padding: 15px 15px 45px 15px;
		background-color: #3C6DF8;
		color: white;

		.login-tip {
			font-size: 18px;
			margin-left: 10px;
		}

		.cu-avatar {
			border: 2px solid #eaeaea;

			.icon {
				font-size: 40px;
			}
		}

		.user-info {
			margin-left: 15px;

			.u_title {
				font-size: 16px;
				line-height: 30px;
			}

			.u_body {
				font-size: 14px;
				line-height: 30px;
			}
		}
	}

	.content-section {
		position: relative;
		padding: 20px 15px;
		background-color: #f5f6f7;
		min-height: calc(100vh - 200px);

		.menu-card {
			background: #ffffff;
			border-radius: 16px;
			margin-bottom: 20px;
			box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
			overflow: hidden;
			transition: all 0.3s ease;

			&:hover {
				box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
				transform: translateY(-2px);
			}

			.menu-item {
				position: relative;
				transition: all 0.2s ease;

				&:active {
					background-color: #f8f9fa;
				}

				.menu-item-content {
					display: flex;
					align-items: center;
					padding: 20px;
					min-height: 80px;

					.menu-icon-wrapper {
						width: 48px;
						height: 48px;
						border-radius: 12px;
						display: flex;
						align-items: center;
						justify-content: center;
						margin-right: 16px;
						transition: all 0.3s ease;

						.iconfont {
							font-size: 24px;
							color: #ffffff;
						}

						&.feedback-icon {
							background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
						}

						&.logout-icon {
							background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
						}
					}

					.menu-text {
						flex: 1;
						display: flex;
						flex-direction: column;
						justify-content: center;

						.menu-title {
							font-size: 16px;
							font-weight: 500;
							color: #333;
							margin-bottom: 4px;
							line-height: 1.4;
							text-align: left;
						}

						.menu-desc {
							font-size: 13px;
							color: #999;
							line-height: 1.3;
							text-align: left;
						}
					}

					.menu-arrow {
						.iconfont {
							font-size: 16px;
							color: #ccc;
							transition: all 0.2s ease;
						}
					}

					.feedback-btn {
						background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
						color: #ffffff;
						border: none;
						border-radius: 20px;
						padding: 8px 16px;
						font-size: 13px;
						font-weight: 500;
						transition: all 0.3s ease;

						&::after {
							border: none;
						}

						&:active {
							transform: scale(0.95);
							opacity: 0.8;
						}
					}
				}

				/* Ripple 水波纹效果 */
				.ripple {
					position: relative;
					overflow: hidden;
				}

				.ripple::after {
					content: '';
					position: absolute;
					left: 50%;
					top: 50%;
					width: 0;
					height: 0;
					background: rgba(0, 0, 0, 0.08);
					transform: translate(-50%, -50%);
					border-radius: 50%;
					animation: ripple-anim 0.4s ease-out;
					pointer-events: none;
				}

				@keyframes ripple-anim {
					from {
						width: 0;
						height: 0;
						opacity: 0.5;
					}

					to {
						width: 800rpx;
						height: 800rpx;
						opacity: 0;
					}
				}

				/* 让整行按钮可点击且无按钮默认样式 */
				.menu-item .menu-item-content.feedback-full-btn {
					width: 100%;
					text-align: left;
					background: transparent;
					border: none;
					border-radius: 0;
					box-shadow: none;
					margin: 0;
					padding: 20px;
				}

				.menu-item .menu-item-content.feedback-full-btn::after {
					border: none;
				}
			}

			&.logout-card {
				.logout-item {
					.menu-item-content {
						.menu-text {
							.menu-title {
								color: #ff6b6b;
								font-weight: 600;
							}
						}
					}
				}
			}
		}
	}
}

:deep(button::after) {
	border: none;
}

/* 自定义tabbar样式 */
.custom-tabbar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	height: 100rpx;
	background-color: #ffffff;
	display: flex;
	border-top: 1rpx solid #e5e5e5;
	z-index: 999;
	padding-bottom: constant(safe-area-inset-bottom);
  	padding-bottom: env(safe-area-inset-bottom);
	box-sizing: content-box;
}

.tabbar-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	padding-top: 10rpx;
}

.tabbar-icon {
	width: 40rpx;
	height: 40rpx;
	margin-bottom: 4rpx;
}

.tabbar-text {
	font-size: 20rpx;
	line-height: 1;
}
</style>