<template>
	<view class="container">
		<uni-list>
			<uni-list-item title="临时单号" :rightText="task.workOrderId" />
			<uni-list-item title="工单标题" :rightText="task.workOrderTitle" />
			<uni-list-item title="工作内容" :rightText="task.workOrderContent" />
			<uni-list-item title="预计时间"
				:rightText="toFormatTime(task.preStartTime )+'~'+toFormatTime(task.preEndTime)" />
			<uni-list-item title="工作内容" :rightText="task.contact" />
			<uni-list-item title="地址" :rightText="task.address" />
			<uni-list-item title="备注" :rightText="task.remark" />
		</uni-list>
		<uni-section title="派单照片" type="line">
		    <view class="example-body">
		        <view class="dispatch-photos">
		            <image v-for="(photo, index) in dispatchPhotos" :src="photo" :key="index" class="dispatch-photo" @click="viewPhoto(photo)" />
		        </view>
		    </view>
		</uni-section>
		<uni-section title="现场照片" type="line">
			<view class="example-body">
			    <view class="dispatch-photos">
			        <image v-for="(photo, index) in nowPhotos" :src="photo" :key="index" class="dispatch-photo" @click="viewPhoto(photo)" />
			    </view>
			</view>
			<view class="example-body">
				<uni-file-picker limit="9" title="最多选择9张图片" @select="handleFileSelect"></uni-file-picker>
			</view>
		</uni-section>
		<view class="input-section">
			<view class="input-item">
				<input v-model="task.feedbackRemark" placeholder="请输入现场反馈" />
			</view>
		</view>
		<view class="menu-list">
			<view class="cu-list menu">
				<view class="cu-item item-box">
					<view class="content text-center" @click="handleSubmit">
						<text class="text-black">提交</text>
					</view>
				</view>
			</view>
		</view>

	</view>
</template>

<script>
	import {
		updateOrderTemp,
		getOrderTemp
	} from '@/api/system/orderTemp'
	import {
		parseDate,
		formatTime
	} from '@/utils/timeUtils'
	import upload from '@/utils/upload.js'

	export default {
		data() {
			return {
				workOrderId: undefined,
				task: {

				},
				nowImages: { //现场照片
					workOrderId: '',
					mediaType: "1005",
					mediaName: '现场照片',
					fileUrls: []
				},
				dispatchPhotos:[],
				nowPhotos:[],
				allPhotos:[]
			}
		},
		onLoad(options) {
			// 解析参数  
			this.getOrderTempDetail(options.workOrderId)
			this.workOrderId = options.workOrderId
			// 现在可以在页面中使用这些参数了  
		},
		created() {},
		methods: {
			//查看大图
			 viewPhoto(photoUrl) {
			        uni.previewImage({
			            current: photoUrl,
			            urls: this.allPhotos
			        });
			    },
			// 前往新的页面
			handleToNewPage(newPage) {
			  this.$tab.navigateTo(newPage)
			},
			//提交
			handleSubmit() {
				let d = {}
				d.workOrderId = this.workOrderId
				d.method = 'all_end'
				d.urls = this.nowImages.fileUrls
				updateOrderTemp(d).then(res =>{
					this.$modal.msg(res.msg)
					if (res.code === 200) {
						 setTimeout(() => {
						               this.$tab.reLaunch('/pages/work/orderTemp/index')
						            }, 2000);
					}
				})
			},
			// 处理文件选择事件
			handleFileSelect(event) {
				console.log('Event:', event)
				const files = event.tempFiles
				console.log('Files:', files)
				// 对每个文件执行上传操作
				files.forEach(file => {
					this.uploadFile(file)
				})
			},
			// 上传单个文件
			uploadFile(file) {
				// const formData = new FormData()
				// formData.append('file', file)

				// 调用上传函数
				upload({
					url: '/system/oss/upload', // 上传的接口地址
					filePath: file.path, // 要上传的文件路径
					formData: {} // 附加的表单数据
				}).then(response => {
					// 上传成功的处理逻辑
					console.log('上传成功', response)
					this.nowImages.fileUrls.push(response.data.url)
				}).catch(error => {
					// 上传失败的处理逻辑
					console.error('上传失败', error)
				})

			},

			//格式化时间
			toFormatTime(date) {
				if (date === null || date === undefined) {
					date = "2024-03-14 00:00:00"
				}
				return formatTime(parseDate(date));
			},
			//获取详情
			getOrderTempDetail(workOrderId) {
				getOrderTemp(workOrderId).then(res => {
					if (res.code === 200) {
						this.task = res.data;
						let dphotos = res.data.workOrderMediaVos;
						dphotos.forEach((d) => {
							this.allPhotos = d.fileUrl;
							if(d.mediaType ==='1000' ){
								this.dispatchPhotos.push(d.fileUrl)
							}else{
								this.nowPhotos.push(d.fileUrl)
							}
						})
					}
				})
			}
		}
	}
</script>
<style lang="scss">
	.page {
		background-color: #f8f8f8;
	}

	.item-box {
		background-color: #FFFFFF;
		margin: 30rpx;
		display: flex;
		flex-direction: row;
		justify-content: center;
		align-items: center;
		padding: 10rpx;
		border-radius: 8rpx;
		color: #303133;
		font-size: 32rpx;
	}

	.input-section {
		padding: 20px;
		background-color: #ffffff;
		box-shadow: 0px -2px 4px rgba(0, 0, 0, 0.1);
	}

	.input-item {
		display: flex;
		align-items: center;
	}

	.example-body {
		padding: 10px;
		padding-top: 0;
	}
	
.dispatch-photos {
    display: flex;
    flex-wrap: wrap;
}

.dispatch-photo {
    width: 100px; /* Adjust as needed */
    height: 100px; /* Adjust as needed */
    margin: 5px; /* Adjust as needed */
    object-fit: cover;
    cursor: pointer;
}

</style>