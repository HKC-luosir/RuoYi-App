<template>
	<view>
    <uni-forms :modelValue="formData">
      <uni-forms-item label="锁名称" name="lockName">
        <uni-easyinput type="text" v-model="formData.lockName" placeholder="请输入" />
      </uni-forms-item>
      <uni-forms-item label="分组" name="group">
        <uni-data-select
            v-model="formData.group"
            :localdata="groupList"
            @change="change"
        ></uni-data-select>
      </uni-forms-item>
    </uni-forms>
    <button @click="nextStep">下一步</button>
	</view>
</template>

<script>

	export default {
		data() {
			return {
        formData: {},
        groupList: [
          {
            value: 0, text: '分组一'
          }
        ],
			}
		},
		methods: {
      nextStep() {
        this.$tab.navigateTo('/pages/device/lock/add-step-second')
			},
		}
	}
</script>

<style>

</style>
