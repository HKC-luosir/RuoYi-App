<template>
  <view>
		<view style="width: 750rpx ;height: 750rpx;">
		    <l-signature disableScroll  ref="signatureRef" :penColor="penColor" :penSize="penSize" :openSmooth="openSmooth" ></l-signature>
		</view>
		<view style="display: flex;">
		    <button @click="onClick('clear')">清空</button>
		    <button @click="onClick('undo')">撤消</button>
		    <button @click="onClick('save')">保存</button>
		    <!-- uvue 不支持 openSmooth -->
		    <button @click="onClick('openSmooth')">压感{{openSmooth?'开':'关'}}</button>
		</view>
  </view>
</template>

<script>
	import config from '@/config'
	export default {
		data() {
			return {
				BaseUrl: "",
				title: 'Hello',
				penColor: 'red',
				penSize: 5,
				openSmooth: true
			}
		},
		onLoad(options) {
			// 解析参数  
			this.BaseUrl = config.baseUrl + "/"
		},
		methods: {
			onClick(type) {
				 if(type == 'openSmooth') {
					 this.openSmooth = !this.openSmooth
					 return
				 }
				if (type == 'save') {
					this.$modal.confirm('确定保存吗').then(() => {
						this.$refs.signatureRef.canvasToTempFilePath({
							success: (res) => {
								// 是否为空画板 无签名
								// 生成图片的临时路径
								// H5 生成的是base64
								this.uploadFilePromise(res.tempFilePath, "签字")
							}
						})
						return
					})
				}
				if (this.$refs.signatureRef) {
					this.$refs.signatureRef[type]()
				}
			},
			uploadFilePromise(url, name) {
				return new Promise((resolve, reject) => {
					uni.$u.http.upload(`${this.BaseUrl}system/oss/upload`, {
						params: {},
						/* 会加在url上 */
						// #ifdef APP-PLUS || H5
						files: [], // 需要上传的文件列表。使用 files 时，filePath 和 name 不生效。App、H5（ 2.6.15+）
						// #endif
						filePath: url, // 要上传文件资源的路径。
						// 注：如果局部custom与全局custom有同名属性，则后面的属性会覆盖前面的属性，相当于Object.assign(全局，局部)
						custom: {
							auth: true
						}, // 可以加一些自定义参数，在拦截器等地方使用。比如这里我加了一个auth，可在拦截器里拿到，如果true就传token
						name: 'file', // 文件对应的 key , 开发者在服务器端通过这个 key 可以获取到文件二进制内容
						// #ifdef H5 || APP-PLUS
						timeout: 60000, // H5(HBuilderX 2.9.9+)、APP(HBuilderX 2.9.9+)
						// #endif
						header: {
							Authorization: uni.getStorageSync("token")
						},
						/* 会与全局header合并，如有同名属性，局部覆盖全局 */
						formData: {}, // HTTP 请求中其他额外的 form data
						// 返回当前请求的task, options。请勿在此处修改options。非必填
						getTask: (task, options) => {},
					}).then((res) => {
						let pages = getCurrentPages() // 获取当前页面栈的实例，以数组形式按栈的顺序给出，第一个元素为首页，最后一个元素为当前页面。
						let prevPage = pages[pages.length - 2] //上一页页面实例
						uni.navigateBack({
							delta: 1,
							success: () => {
								prevPage.$vm.getSignature(res.data) // 给上一页绑定方法otherFun,传参地址id
							}
						})
						resolve(res.data.data.url)
						// 返回的res.data 已经进行JSON.parse
					}).catch(err => {
			
					})
				})
			},
		}
	}
</script>


<style lang="scss" scoped>
</style>
