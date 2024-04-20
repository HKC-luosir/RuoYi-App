<template>
	<view>
		<u-alert-tips type="warning" title="提示: 添加时请摸亮门锁密码键盘" :title-style="{textAlign: 'left'}" style="border: none;">
		</u-alert-tips>

		<uni-section class="mb-10" title="搜索中..."></uni-section>
		<uni-list>
			<uni-list-item :key="lock.deviceId" v-for="lock in lockList" :title="lock.deviceName" :note="lock.MAC"
				thumb="https://qiniu-web-assets.dcloud.net.cn/unidoc/zh/unicloudlogo.png" thumb-size="base" >
				<template v-slot:footer>
					<view style="display: flex;align-items: center;">
						<uni-icons type="plus-filled" size="30" @click="addLock(lock)"></uni-icons>
					</view>
				</template>
			</uni-list-item>
		</uni-list>
	</view>
</template>

<script>
	import UniSection from "../../../components/uni-section/uni-section";
	export default {
		components: {
			UniSection
		},
		data() {
			return {
				lockList: [{
					deviceId: 1,
					deviceName:'锁名',
					MAC: 'AC:64:02:b2:c2:03'
				}]
			}
		},
		methods: {
			startScan() {
				this.lockList = []
				requirePlugin("myPlugin").startScanBleDevice((lockDevice, lockList) => {
					this.lockList = lockList
				})
			},
			back() {
				this.$tab.navigateBack()
			},
			// 列表点击事件
			addLock(lock) {
				console.log(lock);
				this.$tab.navigateTo('/pages/device/lock/add-success')
			}
		},
		mounted() {
			// this.startScan()
		},
	}
</script>

<style lang="scss" scoped>
	/deep/.u-alert-tips {
		border: none !important;
	}
</style>
