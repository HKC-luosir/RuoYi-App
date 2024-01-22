<template>
	<view>
		<view>
			<button @click="startScan">扫描智能锁</button>
			<button @click='stopScan'>停止扫描</button>
			<button @click='handleStopAllOperations'>停止所有操作</button>
		</view>
		<view>{{ state }}</view>
	</view>
</template>

<script>
	const plugin = requirePlugin("myPlugin")
	
	export default {
		data() {
			return {
				state: '',
				lockList: []
			}
		},
		methods: {
			startScan() {
				this.state = '正在搜索蓝牙设备',
				this.lockList = []
				plugin.startScanBleDevice((lockDevice, lockList) => {
					console.log(lockDevice)
					console.log(lockList)
					this.lockList = lockList
				})
			},
			stopScan() {
				this.state = '正在停止搜索蓝牙设备'
				plugin.stopScanBleDevice().then(res => {
				    console.log(res)
					this.lockList = []
				    this.state = res.errorCode === 0 ? "蓝牙设备已停止扫描" : res.errorMsg
				})
			},
			handleStopAllOperations() {
				
			},
		}
	}
</script>

<style>

</style>
