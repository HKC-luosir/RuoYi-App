<template>
	<view class="container">
		<!-- uni-forms表单 -->
		<uni-forms ref="form" :model="tcmCase" :rules="rules" label-width="120" label-position="top">
			<scroll-view class="form-container" scroll-y>
				<!-- 就诊人 -->
				<uni-forms-item label="就诊人" name="patientId" required>
					<view class="patient-select" v-if="tcmCase.patientId">
						<view class="patient-info">
							<text class="patient-name">{{ tcmCase.patientName }}</text>
							<text class="patient-detail">{{ tcmCase.sex == 0 ? '男' : '女' }} | {{ age }}</text>
						</view>
						<view class="patient-history">
							<text>既往史：{{ tcmCase.pastHistory ||'无' }}</text>
						</view>
					</view>
					<view class="patient-placeholder" v-else>
						<text>请选择就诊人</text>
					</view>
				</uni-forms-item>

				<!-- 主诉 -->
				<uni-forms-item label="主诉" name="chiefComplaint">
					<uni-easyinput type="textarea" v-model="tcmCase.chiefComplaint"
						placeholder="促使患者就诊的主要症状、体征及持续时间，是疾病主要矛盾的体现" autoHeight :maxlength="200"
						:show-word-limit="true" />
				</uni-forms-item>

				<!-- 望闻切诊 -->
				<uni-forms-item label="望闻切诊" name="threeChecks">
					<uni-easyinput type="textarea" v-model="tcmCase.threeChecks" :clear-icon="false"
						placeholder="简明扼要记录望、闻、切诊情况" :maxlength="200" :show-word-limit="true" />
						<!-- 附件 -->
					<view class="attachment-list ly-flex ly-flex-wrap">
						<view v-for="(item, index) in tcmCase.attachment" @click="preview(item, tcmCase.attachment)"
							class="attachment-item">
							<image mode="aspectFit" :src='getPicUrl(item)'></image>
							<view @click.stop="deleteAttachment(item)" class="delete-icon">
								<uni-icons type="clear" size="24"></uni-icons>
							</view>
						</view>

						<image src="@/static/images/upload-video.png" v-if="tcmCase.attachment.length < 6"
							@click="chooseAttachment"></image>
					</view>
				</uni-forms-item>

					<!-- 诊断 -->
					<uni-forms-item label="诊断" name="what" required>
						<uni-easyinput v-model="tcmCase.what" placeholder="请输入诊断结果" maxlength="64" :clearable="true" />
					</uni-forms-item>

					<!-- 辨证 -->
					<uni-forms-item label="辨证" name="why">
						<uni-easyinput v-model="tcmCase.why" placeholder="证型是什么" maxlength="64" :clearable="true" />
					</uni-forms-item>

					<!-- 论治 -->
					<uni-forms-item label="论治" name="how">
						<uni-easyinput v-model="tcmCase.how" placeholder="怎么治疗" maxlength="64" :clearable="true" />
					</uni-forms-item>

					<!-- 处方 -->
					<uni-forms-item label="处方" name="materials" required>
						<template #label>
							<view class="label ly-flex ly-items-center">
								<view class=" ly-flex ly-items-center ly-justify-between ly-flex-1">
									<view><text class="is-required">*</text>处方</view>
									<view class="ly-flex ly-items-center">
										<view @click="chooseMaterals" class="btn" v-if="!tcmCase.id||tcmCase.dataType=='IMAGE'">上传图片</view>
										<view @click="openPrescript(1)" class="btn" v-if="!tcmCase.id||tcmCase.dataType=='WRITE'">手工输入</view>
									</view>
								</view>
							</view>
						</template>
						<view class="prescription-area">
							<view class="prescription-text" v-if="tcmCase.dataType != 'IMAGE'"
								@click="openPrescript(2)">
								{{ tcmCase.materials || '未录入处方' }}
							</view>
							<image @click="preview(tcmCase.materials)" mode="aspectFit"
								v-if="tcmCase.materials && tcmCase.dataType == 'IMAGE'"
								:src='getPicUrl(tcmCase.materials)'>
							</image>
							<view v-if="tcmCase.materials && tcmCase.dataType === 'WRITE'" class="extra"
								@click="openPrescript(2)">
								<text>共{{ tcmCase.medicines }}剂</text>
								<text>一剂{{ tcmCase.takeTimes }}天</text>
								<text v-if="tcmCase.whenTake">{{ tcmCase.whenTake }}服用</text>
							</view>
							<view v-if="tcmCase.extra && tcmCase.dataType === 'WRITE'" class="extra">
								附注：{{ tcmCase.extra }}
							</view>
						</view>

					</uni-forms-item>

					<!-- 备注 -->
					<uni-forms-item label="备注" name="remark">
						<uni-easyinput type="textarea" v-model="tcmCase.remark" autoHeight :maxlength="200"
							:show-word-limit="true" />
					</uni-forms-item>
			</scroll-view>
		</uni-forms>

		<!-- 提交按钮 -->
		<view class="submit-area">
			<button class="submit-btn" @click="submit">提交</button>
		</view>

		<!-- 弹窗组件 -->
		<view>
			<uni-popup ref="popupRef" type="right" background-color="#F2F3F5">
				<SelectPatient @selected="onSelectedPatient" />
			</uni-popup>

		</view>
	</view>
</template>
<script setup>
	import {
		ossUpload
	} from '@/js_sdk/jason-alioss-upload/oss.js'
	import {
		ref,
		computed,
		getCurrentInstance
	} from 'vue';
	import {
		onReady,
		onLoad
	} from '@dcloudio/uni-app';
	import {
		parseTime,
		calculateAge
	} from '@/utils/common.js';
	import {
		addCase,
		updateCase,
		getCaseDetail
	} from '@/api/tcm/case.js';
	import SelectPatient from '@/pages/patients/select.vue';
	import Prescript from '@/pages/tcmcases/prescript.vue';
	import {
		mediaPreviewUrl
	} from '@/utils/common'
	import {
		deleteFile
	} from '../../api/tcm/case';
	const {
		proxy
	} = getCurrentInstance();
	// 创建ref对象，初始值为null
	const popupRef = ref(null);
	const readType = ref(0)

	const tcmCase = ref({
		dataType: "WRITE",
		patientId: '',
		patientName: "",
		sex: "",
		birth: '',
		age: Number,
		phonenumber: "",
		address: "",
		pastHistory: "",
		chiefComplaint: "",
		threeChecks: "",
		what: "",
		why: "",
		how: "",
		materials: "",
		attachment: [],
		medicines: "",
		takeTimes: "",
		whenTake: "",
		extra: "",
		remark: "",
	});

	// 年龄计算
	const age = computed(() => {
		if (!tcmCase.value.birth) return ''
		return calculateAge(tcmCase.value.birth) + '岁'
	})

	const sexs = [{
		text: '男',
		value: "0"
	}, {
		text: '女',
		value: "1"
	}]
	const rules = ref({
		what: {
			rules: [{
				required: true,
				errorMessage: '诊断不能为空'
			}]
		},
		materials: {
			rules: [{
				required: true,
				errorMessage: '处方不能为空'
			}]
		},
		phonenumber: {
			rules: [{
				required: true,
				errorMessage: '手机号码不能为空'
			}, {
				pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
				errorMessage: '请输入正确的手机号码'
			}]
		},
		email: {
			rules: [{
				required: true,
				errorMessage: '地址不能为空'
			}]
		}
	})

	function getDetails(id) {

	}

	function getPicUrl(url) {
		return url.indexOf('http') == -1 ? mediaPreviewUrl + url : url
	}

	function gotoPrescript() {
		uni.navigateBack();
	}


	function submit(ref) {
		proxy.$refs.form.validate().then(res => {
			let api = tcmCase.value.id ? updateCase : addCase
			api({
				...tcmCase.value,
				age: age.value.slice(0, -1)
			}).then(res => {
				proxy.$modal.msgSuccess(tcmCase.value.id ? "更新成功" : "新增成功");
				uni.$emit('refreshCaseList');
				uni.navigateBack();
			})
		})
	}

	function openPrescript(type) {
		if (tcmCase.value.dataType === 'WRITE'&& tcmCase.value.materials) {
			let params = {
				materials: tcmCase.value.materials,
				medicines: tcmCase.value.medicines,
				takeTimes: tcmCase.value.takeTimes,
				whenTake: tcmCase.value.whenTake,
				extra: tcmCase.value.extra
			}
			uni.navigateTo({
				url: "/pages/tcmcases/prescript?params=" + JSON.stringify(params)
			})
		}else{
			uni.navigateTo({
				url: "/pages/tcmcases/prescript"
			})
		}
		if (tcmCase.value.dataType === 'IMAGE'&& tcmCase.value.materials) {
			chooseMaterals()
		}
	}

	function openSelectPatient() {
		// popupRef.value.open()
		//传递了type表示是重新选择
		uni.navigateTo({
			url: '/pages/patients/select?type=1'
		})

	}

	function onSelectedPatient(p) {
		// tcmCase.value=p;
		//防止被复制到remark字段
		p.remark = '';
		Object.keys(p).forEach(key => {
			if (key in p) {
				tcmCase.value[key] = p[key];
			}
		});

		if (popupRef.value) {
			popupRef.value.close()
		}
	}

	//上传处方
	function chooseMaterals() {
		uni.showActionSheet({
			itemList: ['相册', '拍照', '微信聊天'],
			success: function(res) {
				chooseImg(1, (data) => {
					if(tcmCase.value.dataType == 'IMAGE'&&tcmCase.value.materials){
						deleteFile(tcmCase.value.materials).then(res=>{
							tcmCase.value.materials = data[0]
						})
					}else{
						tcmCase.value.dataType = 'IMAGE'
						tcmCase.value.materials = data[0]
						tcmCase.value.medicines = ''
						tcmCase.value.takeTimes = ''
						tcmCase.value.whenTake = ''
						tcmCase.value.extra = ''
					}
					
				}, res.tapIndex)
			},
			fail: function(res) {
				console.log(res.errMsg);
			}
		});
	}
	//选择附件
	function chooseAttachment() {
		uni.showActionSheet({
			itemList: ['相册', '拍照', '微信聊天'],
			success: function(res) {
				chooseImg(6 - tcmCase.value.attachment.length, (data) => {
					console.log(data)
					tcmCase.value.attachment = tcmCase.value.attachment.concat(data)
				}, res.tapIndex)
			},
			fail: function(res) {
				console.log(res.errMsg);
			}
		});

	}
	// 选择图片
	const chooseImg = (count, callback, type) => {
		let dir = ''
		let year = new Date().getFullYear()
		let month = new Date().getMonth() + 1
		let date = new Date().getDate()
		dir = 'img/' + year + '/' + month + '/' + date + '/'
		if (type !== 2) {
			console.log(type)
			uni.chooseImage({
				count,
				sourceType: type ? ['camera'] : ['album'],
				success: async (file) => {
					let imgs = []
					let uploadCount = 0 // 添加计数器

					// 使用 Promise.all 确保所有上传完成
					const uploadPromises = file.tempFilePaths.map(async (item, index) => {
						try {
							const {
								success,
								data
							} = await ossUpload(item, file.tempFiles[index].path, dir)
							if (success) {
								console.log(data)
								imgs[index] = data // 保持索引位置
							}
							return success
						} catch (error) {
							console.error('上传失败:', error)
							return false
						}
					})

					// 等待所有上传完成
					Promise.all(uploadPromises).then(results => {
						// 过滤掉上传失败的项
						const successfulUploads = imgs.filter(img => img !== undefined)
						callback(successfulUploads)
					})
				},
				fail(res) {
					console.log(res)
				}
			})
		} else {
			uni.chooseMessageFile({
				count,
				type: 'image',
				success: async (file) => {
					let imgs = []
					// file.tempFiles.map(async (item, index) => {
					// 	const {
					// 		success,
					// 		data
					// 	} = await ossUpload(item.path, file.tempFiles[index].path, dir)
					// 	if (success) {
					// 		console.log(data)
					// 		imgs.push(data)
					// 		if (index === file.tempFiles.length - 1) {
					// 			callback(imgs)
					// 		}
					// 	}
					// 	console.log(index, file.tempFiles.length)

					// })
					// 使用 Promise.all 确保所有上传完成
					const uploadPromises = file.tempFiles.map(async (item, index) => {
						try {
							const {
								success,
								data
							} = await ossUpload(item.path, file.tempFiles[index].path, dir)
							if (success) {
								console.log(data)
								imgs[index] = data // 保持索引位置
							}
							return success
						} catch (error) {
							console.error('上传失败:', error)
							return false
						}
					})

					// 等待所有上传完成
					Promise.all(uploadPromises).then(results => {
						// 过滤掉上传失败的项
						const successfulUploads = imgs.filter(img => img !== undefined)
						callback(successfulUploads)
					})
				}
			})
		}
	}
	// 预览图片
	function preview(url, list) {
		let previewList = list ? list : [url]
		previewList = previewList.map(item => {
			return getPicUrl(item)
		})
		uni.previewImage({
			current: getPicUrl(url),
			urls: previewList
		})
	}
	// 删除附件
	function deleteAttachment(url) {
		deleteFile([url]).then(res => {
			tcmCase.value.attachment = tcmCase.value.attachment.filter(item => item !== url)
		})
	}
	onReady(() => {
		// openSelectPatient()
		proxy.$refs.form.setRules(rules.value);
		uni.$off('sendPrescript')
		uni.$off('choosePatient')
		uni.$on('sendPrescript', (prescriptContent) => {
			if (tcmCase.value.materials && tcmCase.value.dataType == 'IMAGE') {
				deleteFile([tcmCase.value.materials]).then(res => {
					tcmCase.value.materials = ''
					tcmCase.value = {
						...tcmCase.value,
						...prescriptContent,
						dataType: 'WRITE'
					}
				}).catch(() => {
					tcmCase.value = {
						...tcmCase.value,
						...prescriptContent,
						dataType: 'WRITE'
					}
				})
			} else {
				tcmCase.value = {
					...tcmCase.value,
					...prescriptContent,
					dataType: 'WRITE'
				}
			}

			console.log(tcmCase.value)
		})
		uni.$on('choosePatient', (resp) => {
			onSelectedPatient(resp)
		})
	});
	onLoad(async (options) => {
		readType.value = options.type
		console.log(options)
		if (options.type == 1) {
			uni.setNavigationBarTitle({
				title: '编辑病案'
			})
		}
		if (options.id) {
			let {
				data
			} = await getCaseDetail({
				caseId: options.id
			})
			console.log(data)
			Object.keys(data).forEach(key => {
				if (key in data) {
					tcmCase.value[key] = data[key];
				}
			});
			if (options.type == 1) {
				tcmCase.value.id = options.id
			}
			// tcmCase.value=resp
		}
		if (options.person) {
			let person = JSON.parse(options.person)
			onSelectedPatient(person)
		}
	})
</script>

<style lang="scss" scoped>
	.container {
		background-color: #f5f5f5;
		display: flex;
		flex-direction: column;
		height: 100vh;
	}

	.form-container {
		background-color: #fff;
		flex: 1;
		// padding-bottom: 160rpx;
		margin-top: 20rpx;
		box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
	}

	.patient-select {
		background: #f8fafc;
		padding: 20rpx;
		border-radius: 12rpx;
		border: 1rpx solid #e2e8f0;
		cursor: pointer;
	}

	.patient-info {
		display: flex;
		align-items: center;
		margin-bottom: 10rpx;
	}

	.patient-name {
		font-size: 30rpx;
		color: #1A1A1A;
		font-weight: 500;
		margin-right: 20rpx;
	}

	.patient-detail {
		font-size: 26rpx;
		color: #666;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		color: #fff;
		padding: 4rpx 12rpx;
		border-radius: 6rpx;
		font-size: 24rpx;
	}

	.patient-history {
		font-size: 26rpx;
		color: #666;
		line-height: 1.4;
	}

	.patient-placeholder {
		background: #f8fafc;
		padding: 20rpx;
		border-radius: 12rpx;
		border: 1rpx dashed #cbd5e1;
		text-align: center;
		color: #94a3b8;
		font-size: 28rpx;
		cursor: pointer;
	}

	.prescription-area {
		background: #f8fafc;
		padding: 20rpx;
		border-radius: 12rpx;
		border: 1rpx solid #e2e8f0;
		cursor: pointer;
		min-height: 80rpx;
		margin-top: 20rpx;

		// display: flex;
		// align-items: center;
		.extra {
			font-size: 24rpx;
			color: #AAAAB4;
			margin-top: 12rpx;

			text {
				margin-right: 12rpx;
			}
		}
	}

	.prescription-text {
		font-size: 28rpx;
		color: #1A1A1A;
		flex: 1;
		line-height: 60rpx;
	}

	.attachment-list {
		gap: 12rpx;

		image {
			width: 200rpx;
			height: 200rpx;
		}

		.attachment-item {
			position: relative;
		}

		.delete-icon {
			position: absolute;
			right: -2px;
			top: -2px;
			z-index: 99;
		}

	}

	.btn {
		margin-left: 24rpx;
		color: #fff;
		font-size: 24rpx;
		padding: 4rpx 12rpx;
		border-radius: 4rpx;

		&:first-child {
			background: #19be6b;
		}

		&:last-child {
			background: #3C6DF8;
		}
	}

	.submit-area {
		padding: 40rpx 30rpx;
		background-color: #fff;
		position: relative;
		bottom: 0;
		left: 0;
		right: 0;
		width: 100%;
		border-top: 1rpx solid #E7EAF2;
		box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
		backdrop-filter: blur(10rpx);
	}

	.submit-btn {
		background-color: #3C6DF8;
		color: #fff;
		border-radius: 8rpx;
		height: 80rpx;
		line-height: 80rpx;
		font-size: 30rpx;
		border: none;
	}

	/* uni-forms组件样式调整 */
	:deep(.uni-forms-item) {
		padding: 24rpx 32rpx 16rpx;
		border-bottom: 24rpx solid #F8F9FA;
		margin-bottom: 0;
	}

	:deep(.uni-forms-item__label),
	.label {
		font-size: 30rpx;
		color: #333;
		font-weight: normal;
		padding-bottom: 0 !important;

		&::before {
			content: '';
			width: 4rpx;
			height: 24rpx;
			background: linear-gradient(135deg, #3b82f6, #1d4ed8);
			border-radius: 2rpx;
			margin-right: 12rpx;
		}
	}

	:deep(.is-required) {
		color: #f56c6c;
		margin-right: 3rpx;
	}

	:deep(.uni-forms-item__content) {
		// margin-top: 20rpx;
	}

	:deep(.uni-easyinput__content),
	:deep(.uni-easyinput__content-textarea) {
		border: none;
		padding: 0;
		border-radius: 8rpx;
		font-size: 28rpx;
	}

	// 占位符样式
	:deep(.uni-input-placeholder),
	:deep(.uni-textarea-placeholder) {
		font-size: 30rpx !important;
		color: #AAAAB4;
	}

	:deep(.uni-easyinput__content-input),
	:deep(.uni-easyinput__content-textarea) {
		padding: 0 !important;
	}

	:deep(.uni-easyinput__content-input),
	:deep(.uni-textarea-textarea) {
		font-size: 30rpx;
		color: #1A1A1A;
	}

	/* 错误提示样式 */
	:deep(.uni-forms-item__error) {
		color: #f56c6c;
		font-size: 24rpx;
		margin-top: 10rpx;
		position: relative;
	}
</style>