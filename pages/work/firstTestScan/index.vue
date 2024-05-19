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
				//todo
			</view>
		</uni-section>
		<view class="input-item">
		    <input v-model="task.feedbackRemark" placeholder="请输入现场反馈" />
		</view>
		<view class="input-item">
		    <input v-model="scanResult" placeholder="扫码结果将显示在这里" disabled />
		    <button @click="scanCode">扫码</button>
		</view>


		<uni-section title="现场照片" type="line">
			<view class="example-body">
				<uni-file-picker limit="9" title="最多选择9张图片" @select="upload"></uni-file-picker>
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

	export default {
		data() {
			return {
				workOrderId: undefined,
				task: {

				},
				  scanResult: '' // 添加扫码结果的数据属性
			}
		},
		onLoad(options) {
			// 解析参数  
			this.getOrderTempDetail(options.workOrderId)
			// 现在可以在页面中使用这些参数了  
		},
		created() {},
		methods: {
			 // 响应扫码按钮点击事件
			    scanCode() {
			        uni.scanCode({
			            success: (res) => {
			                this.scanResult = res.result; // 将扫码结果赋值给scanResult
			            },
			            fail: (err) => {
			                console.error('扫码失败', err);
			                uni.showToast({
			                    title: '扫码失败，请重试',
			                    icon: 'none'
			                });
			            }
			        });
			    },
			//提交
			handleSubmit(){
				
			},
			//上传图片
			upload(e) {
				//todo
				 uni.uploadFile({
				        url: 'your_upload_url', // 上传图片的接口地址
				        filePath: e.tempFilePaths[0], // 选择的图片文件路径
				        name: 'file', // 服务器接收图片的字段名
				        formData: {
				            // 可以附加其他参数
				        },
				        success: (uploadRes) => {
				            // 上传成功，处理返回的数据
				            console.log(uploadRes);
				            uni.showToast({
				                title: '上传成功',
				                icon: 'success'
				            });
				        },
				        fail: (error) => {
				            // 上传失败
				            console.error(error);
				            uni.showToast({
				                title: '上传失败，请稍后重试',
				                icon: 'none'
				            });
				        }
				    });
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
</style>