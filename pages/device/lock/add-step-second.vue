<template>
	<view>
    <uni-section class="mb-10" title="搜索中..."></uni-section>
    <uni-list>
      <uni-list-item :key="lock.deviceId" v-for="lock in lockList"
                     :title="lock.deviceName" :note="lock.MAC" showArrow
                     thumb="https://qiniu-web-assets.dcloud.net.cn/unidoc/zh/unicloudlogo.png"
                     thumb-size="base" />
    </uni-list>
	</view>
</template>

<script>

	import UniSection from "../../../components/uni-section/uni-section";
  export default {
    components: {UniSection},
    data() {
			return {
				lockList: []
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
		},
    mounted() {
      this.startScan()
    },
	}
</script>

<style>

</style>
