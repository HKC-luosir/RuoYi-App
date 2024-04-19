<template>
	<view>
    <uni-grid :column="3" :showBorder="false" @change="changeGrid">
      <uni-grid-item>
        <picker @change="bindPickerChange" :value="groupIndex" :range="groupList">
          <view class="uni-input">{{groupList[groupIndex]}}</view>
        </picker>
      </uni-grid-item>
      <uni-grid-item>
        <picker @change="bindPickerChange" :value="groupIndex" :range="groupList">
          <view class="uni-input">{{groupList[groupIndex]}}</view>
        </picker>
      </uni-grid-item>
      <uni-grid-item>
        <picker @change="bindPickerChange" :value="groupIndex" :range="groupList">
          <view class="uni-input">{{groupList[groupIndex]}}</view>
        </picker>
      </uni-grid-item>
    </uni-grid>
    <view :key="lock.deviceId" v-for="lock in lockList">
      {{ `设备名称: ${lock.deviceName}; MAC: ${lock.MAC}` }}
    </view>
    <uni-fab
        :pattern="pattern"
        :horizontal="horizontal"
        :vertical="vertical"
        :direction="direction"
        @fabClick="addLock"
    ></uni-fab>
	</view>
</template>

<script>

	export default {
		data() {
			return {
        groupIndex: 0,
        groupList: [
            '分组一'
        ],
				lockList: [],
        directionStr: '垂直',
        horizontal: 'right',
        vertical: 'bottom',
        direction: 'horizontal',
        pattern: {
          color: '#7A7E83',
          backgroundColor: '#fff',
          selectedColor: '#007AFF',
          buttonColor: '#007AFF',
          iconColor: '#fff'
        },
			}
		},
		methods: {
      addLock() {
        this.$tab.navigateTo('/pages/device/lock/add-step-first')
      },
		}
	}
</script>

<style>

</style>
