<template>
	<view class="mine-container" :style="{height: `${windowHeight}px`}">
		<image class="logo" src="@/static/logo.png"></image>
		<view class="content-section">
			<view class="menu-list">
				<view class="list-cell list-cell-arrow" v-for="(item,i) in noticeList" :key="i">
					<view class="menu-item-box">
						<view class="iconfont icon-community menu-icon"></view>
						<view>{{item.noticeTitle}}</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>


<script>
import { listNotice } from '@/api/system/notice'
import checkUpdate from '@/uni_modules/uni-upgrade-center-app/utils/check-update-nvue'
  export default {
    data() {
      return {
		noticeList: []
      }
    },
	created() {
		this.checkUpgrade()
		this.getNotices()
	},
    methods: {
		checkUpgrade(){
			checkUpdate();
		},
	//获取通知列表
      getNotices() {
		  let q = {}
		q.pageSize = 10
		q.pageNum = 1
        listNotice(q).then(res => {
          if (res.code === 200) {
            this.noticeList = res.rows
          }
        })
      },
    }
  }
</script>

<style lang="scss">
	page {
		background-color: #f5f6f7;
	}

	.mine-container {
		width: 100%;
		height: 100%;


		.header-section {
			padding: 15px 15px 45px 15px;
			background-color: #3c96f3;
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
					font-size: 18px;
					line-height: 30px;
				}
			}
		}

		.content-section {
			position: relative;
			top: -50px;

			.mine-actions {
				margin: 15px 15px;
				padding: 20px 0px;
				border-radius: 8px;
				background-color: white;

				.action-item {
					.icon {
						font-size: 28px;
					}

					.text {
						display: block;
						font-size: 13px;
						margin: 8px 0px;
					}
				}
			}
		}
	}

	.content {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.logo {
		height: 200rpx;
		width: 900rpx;
		margin-top: 200rpx;
		margin-left: auto;
		margin-right: auto;
		margin-bottom: 50rpx;
	}
 
</style>