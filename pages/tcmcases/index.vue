<template>
	<view class="ly-w-full ly-h-full ly-flex ly-flex-col ly-overflow-hidden">
		<!-- 搜索区域 -->
		<view class="search-container">
			<uni-icons type="search" size="18" color="#999" />
			<input class="search-input" placeholder="请输入姓名/诊断" placeholder-class="placeholder-style"
				v-model="searchText" @confirm="handleSearch" :clearable="true" />
		</view>

		<!-- 就诊记录列表 -->
		<mescroll-uni @init="mescrollInit" class="info-list" @down="downCallback" @up="upCallback" :up="upOption"
			:down="downOption" :fixed="false">
			<!-- 长按底部出现选择：编辑/删除 -->
			<view v-for="(record, index) in filteredRecords" :key="index" class="record-item"
				@click="handleDetail(record)" @longpress="handleLongpress(record)">
				<view class="info ly-flex ly-justify-between ly-items-center">
					<view class="avatar"> <text>{{ record.patientName.charAt(0) }}</text></view>
					<view class="info ly-flex ly-justify-between ly-items-center">
						<view class="name-line">
							<text class="name">{{ record.patientName }}</text>
							<image class="sex" v-if="record.sex == '0'" src="@/static/images/boy.png" mode="widthFix">
							</image>
							<image class="sex" v-else src="@/static/images/girl.png" mode="widthFix"></image>
							<text class=""> | </text>
							<text class="meta">{{ record.age }}岁</text>
						</view>
						<text class="time">{{ formatTimeString(record.createTime) }}</text>
					</view>
				</view>
				<view class="diagnosis">诊断: {{ record.what }}</view>
				<image class="copy" src="@/static/images/copy.png" @click.stop="handleCopy(record)" mode="widthFix">
				</image>
			</view>
		</mescroll-uni>

		<!-- 悬浮添加按钮 -->
		<view class="add-button" @click="handleAdd">
			<text class="plus">+</text>
		</view>
		<uni-popup ref="popupRef" type="bottom" background-color="#f7f7f7">
			<view class="custom-action-sheet-content">
				<view class="action-sheet-item" @click="handleAction(0)">编辑</view>
				<view class="action-sheet-item delete-item" @click="handleAction(1)">删除</view>
				<view class="action-sheet-cancel" @click="closeActionSheet">取消</view>
			</view>
		</uni-popup>
	</view>
</template>

<script setup>
import {
	ref,
	reactive,
	computed,
	getCurrentInstance,
	nextTick,
	onMounted
} from 'vue'
import useMescroll from "@/uni_modules/mescroll-uni/hooks/useMescroll.js";
const {
	proxy
} = getCurrentInstance()
import {
	getCaseList,
	deleteCase,
	addCase,
	getCaseDetail
} from '@/api/tcm/case'
// 导航标签
const tabs = ['病案记录', '就诊人']
const currentTab = ref(0)
const {
	mescrollInit,
	downCallback,
	getMescroll
} = useMescroll()
const upOption = {
	page: {
		size: 10 // 每页数据的数量
	},
	noMoreSize: 4, //如果列表已无数据,可设置列表的总数量要大于半页才显示无更多数据;避免列表数据过少(比如只有一条数据),显示无更多数据会不好看; 默认5
	empty: {
		tip: '~ 点击+号添加病案 ~', // 提示
	}
}
const defaultSort = ref({ prop: "caseId", order: "descending" });
const downOption = {
	auto: false // 是否自动触发下拉刷新
}
const visible = ref(false)
const searchList = ref([])
// 搜索词
const searchText = ref('')
const isOpenRefresh = ref(false)
const loadingStatus = ref('more')
const popupRef = ref(null)
let currentRecord = null
// 就诊记录数据
const records = ref()
const page = reactive({
	pageNum: 1,
	pageSize: 10
})
const upCallback = (mescroll) => {
	console.log(mescroll, '0000')
	getCaseList({
		pageNo: mescroll.num,
		pageSize: mescroll.size,
		keyword: searchText.value,
		orderByColumn: defaultSort.value.prop,
		isAsc: defaultSort.value.order
	}).then(res => {
		const curPageData = res.data.rows || [] // 当前页数据
		if (mescroll.num == 1) records.value = []; // 第一页需手动制空列表
		records.value = records.value.concat(curPageData); //追加新数据
		mescroll.endByPage(curPageData.length, res.data.total); //必传参数(当前页的数据个数, 总页数)
	}).catch(() => {
		mescroll.endErr(); // 请求失败, 结束加载
	})
}

function refresh() {
	console.log('refresh')
	getMescroll().resetUpScroll();
	getMescroll().scrollTo(0)
}


// 过滤就诊记录
const filteredRecords = computed(() => {
	return records.value
})

onMounted(() => {
	uni.$off('refreshCaseList');
	uni.$on('refreshCaseList', refresh);
})
/**
 * 新增
 */
function handleAdd() {
	// proxy.$tab.navigateTo('/pages/tcmcases/addCase');
	proxy.$tab.navigateTo('/pages/patients/select');
}
// 详情
function handleDetail(item) {
	//
	uni.navigateTo({
		url: "/pages/tcmcases/detail?id=" + item.caseId,
	})
}
function handleEdit(item, type = 0) {
	//0:新增  1：编辑 2：复制
	uni.navigateTo({
		url: "/pages/tcmcases/addCase?type=" + type + "&id=" + item.caseId,
	})
}
function handleCopy(item) {
	handleEdit(item, 2)
	// getCaseDetail({
	// 	caseId:item.caseId
	// }).then(res => {
	// 	console.log(res, '0000')
	// 	let resp = res.data
	// 	addCase({
	// 		...resp,
	// 		id:item.caseId,
	// 		age: item.age
	// 	}).then(res => {
	// 		console.log(res, '0000')
	// 		if (res.code === 200) {
	// 			uni.showToast({
	// 				title: '复制成功',
	// 				icon: 'success'
	// 			})
	// 		}
	// 		refresh()
	// 	})
	// })
}
/**
 * 搜索功能
 */
function handleSearch() {
	// 重置分页
	page.pageNum = 1
	// 重新获取数据
	const mescroll = getMescroll()
	if (mescroll) {
		mescroll.resetUpScroll()
	}
}

// 格式化时间的主函数
function formatTimeString(timeString) {
	const inputDate = new Date(timeString);
	const now = new Date();

	// 获取日期的年、月、日部分（忽略时间）
	const inputDateOnly = new Date(inputDate.getFullYear(), inputDate.getMonth(), inputDate.getDate());
	const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
	const yesterday = new Date(today);
	yesterday.setDate(yesterday.getDate() - 1);

	// 格式化时间部分，确保两位数显示
	const hours = inputDate.getHours().toString().padStart(2, '0');
	const minutes = inputDate.getMinutes().toString().padStart(2, '0');
	// const seconds = inputDate.getSeconds().toString().padStart(2, '0');
	const timePart = `${hours}:${minutes}`;

	// 比较日期并返回相应格式
	if (inputDateOnly.getTime() === today.getTime()) {
		return `今天 ${timePart}`;
	} else if (inputDateOnly.getTime() === yesterday.getTime()) {
		return `昨天 ${timePart}`;
	} else {
		// 格式化日期部分，确保两位数显示
		const year = inputDate.getFullYear();
		const month = (inputDate.getMonth() + 1).toString().padStart(2, '0');
		const day = inputDate.getDate().toString().padStart(2, '0');
		return `${year}-${month}-${day} ${timePart}`;
	}
}
// 长按出现选择：编辑/删除
// function handleLongpress(record) {
// 	console.log(record, '0000')
// 	uni.showActionSheet({
// 		itemList: ['编辑', '删除'],
// 		itemColor: "#f43f3b",
// 		success: (res) => {
// 			console.log(res, '0000')
// 			if (res.tapIndex === 0) {
// 				handleEdit(record, 1)
// 			} else if (res.tapIndex === 1) {
// 				handleDelete(record)
// 			}
// 		},
// 		fail: (err) => {
// 			console.log(err, '0000')
// 		},
// 		complete: (res) => {
// 			console.log(res, '0000')
// 		}
// 	})
// }
// 长按出现选择：编辑/删除
function handleLongpress(record) {
  console.log(record, '0000')
  currentRecord = record
  popupRef.value.open()
}

function handleAction(index) {
  closeActionSheet()
  if (index === 0) {
    handleEdit(currentRecord, 1)
  } else if (index === 1) {
    // 删除操作添加确认对话框
    handleDelete(currentRecord)
  }
}

function closeActionSheet() {
  popupRef.value.close()
}
// 在你的方法中替换原来的 showActionSheet
// function handleLongpress(record) {
//   currentRecord = record;
//   showCustomActionSheet.value = true;
// }

// function handleAction(index) {
//   showCustomActionSheet.value = false;
//   if (index === 0) {
//     handleEdit(currentRecord, 1)
//   } else if (index === 1) {
//     handleDelete(currentRecord)
//   }
// }
//删除，弹出二次确认框
function handleDelete(record) {
	console.log(record, '0000')
	uni.showModal({
		title: '提示',
		content: '确定删除该病案吗？',
		success: (res) => {
			if(res.confirm){
				console.log(res, '0000')
				deleteCase([record.caseId]).then(res => {
					console.log(res, '0000')
					if (res.code === 200) {
						uni.showToast({
							title: '删除成功',
							icon: 'success'
						})
					}
					refresh()
				})
			}
		},
		fail: (err) => {
			console.log(err, '0000')
		},
		complete: (res) => {
			console.log(res, '0000')
		}
	})
}
</script>

<style lang="scss" scoped>
/* 全局样式 - 医患风格 */
page {
	background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
	height: 100%;
}

.ly-w-full {
	background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
	// min-height: 100vh;
}

.placeholder-style {
	color: #94a3b8;
	font-size: 30rpx;
}

/* 搜索区域样式 */
.search-container {
	display: flex;
	align-items: center;
	background: #fff;
	margin: 32rpx;
	margin: 16rpx 24rpx;
	border-radius: 20rpx;
	box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
	border: 1rpx solid #f1f5f9;

	.search-input {
		flex: 1;
		// margin-left: 16rpx;
		font-size: 30rpx;
		color: #1e293b;
	}
}

/* 病案记录卡片 - 医患风格 */
.record-item {
	//   display: flex;
	background: #fff;
	border-radius: 20rpx;
	padding: 32rpx;
	margin: 0 32rpx 24rpx;
	box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
	border: 1rpx solid #f1f5f9;
	transition: all 0.3s ease;
	position: relative;

	&::before {
		content: '';
		position: absolute;
		left: 0;
		top: 0;
		bottom: 0;
		width: 6rpx;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		border-radius: 20rpx 0 0 20rpx;
	}

	&:active {
		transform: translateY(2rpx);
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.12);
	}
}

/* 头像 - 医患风格 */
.avatar {
	width: 88rpx;
	height: 88rpx;
	border-radius: 50%;
	background: linear-gradient(135deg, #3b82f6, #1d4ed8);
	display: flex;
	justify-content: center;
	align-items: center;
	margin-right: 16rpx;
	box-shadow: 0 8rpx 24rpx rgba(59, 130, 246, 0.3);
	position: relative;

	&::after {
		content: '';
		position: absolute;
		inset: -2rpx;
		border-radius: 50%;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		z-index: -1;
		opacity: 0.2;
	}

	text {
		color: #fff;
		font-size: 28rpx;
		font-weight: 600;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
	}
}

/* 病案信息 - 医患风格 */
.info {
	flex: 1;
	display: flex;
	gap:16rpx;
}

.name-line {
	margin-bottom: 16rpx;
	display: flex;
	align-items: center;
	// flex-wrap: wrap;
	gap: 16rpx;
	overflow: hidden;
	.name {
		font-size: 28rpx;
		font-weight: 500;
		color: #1e293b;
		margin-right: 0;
		// overflow:hidden;
		// white-space: nowrap;
		// text-overflow: ellipsis;
	}

	.sex {
		width: 40rpx;
		height: 40rpx;
		flex-shrink: 0;
	}

	.meta {
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		color: #fff;
		padding: 6rpx 12rpx;
		border-radius: 8rpx;
		font-size: 24rpx;
		font-weight: 500;
		box-shadow: 0 2rpx 8rpx rgba(59, 130, 246, 0.3);
		flex-shrink: 0;
	}
}

.time {
	display: block;
	font-weight: 400;
	font-size: 24rpx;
	color: #7A7A7A;
	line-height: 24rpx;
	margin-bottom: 10rpx;
	flex-shrink: 0;
	white-space: nowrap;
}

.diagnosis {
	font-size: 28rpx;
	color: #64748b;
	line-height: 1.5;
	background: #f8fafc;
	padding: 16rpx 20rpx 4rpx;
	border-radius: 12rpx;
	display: -webkit-box;
	-webkit-box-orient: vertical;
	-webkit-line-clamp: 2;
	overflow: hidden;
	text-overflow: ellipsis;
	position: relative;
	margin-top: 24rpx;
}

.copy {
	width: 36rpx;
	height: 36rpx;
	position: absolute;
	right: 5rpx;
	top: 5rpx;
}

/* 添加按钮 - 医患风格 */
.add-button {
	position: fixed;
	bottom: 280rpx;
	right: 40rpx;
	width: 120rpx;
	height: 120rpx;
	background: linear-gradient(135deg, #3b82f6, #1d4ed8);
	border-radius: 50%;
	display: flex;
	justify-content: center;
	align-items: center;
	box-shadow: 0 12rpx 40rpx rgba(59, 130, 246, 0.4);
	z-index: 100;
	transition: all 0.3s ease;

	&::before {
		content: '';
		position: absolute;
		inset: -4rpx;
		border-radius: 50%;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		z-index: -1;
		opacity: 0.2;
	}

	&:active {
		transform: scale(0.95);
		box-shadow: 0 8rpx 24rpx rgba(59, 130, 246, 0.4);
	}

	.plus {
		color: #fff;
		font-size: 48rpx;
		font-weight: 300;
		text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.2);
	}
}

/* mescroll-uni 样式调整 */
:deep(.mescroll-uni) {
	background: transparent;
}

:deep(.mescroll-uni-content) {
	padding: 0;
}

/* 空状态样式 */
:deep(.mescroll-empty) {
	background: #fff;
}

/* 加载更多样式 */
:deep(.mescroll-upwarp) {
	background: #fff;
}

/* 下拉刷新样式 */
:deep(.mescroll-downwarp) {
	background: #fff;
}

/* 响应式调整 */
@media screen and (max-width: 750rpx) {
	.search-container {
		margin: 16rpx 24rpx;
		padding: 20rpx 24rpx;
		border-radius: 12rpx;
	}

	.record-item {
		margin: 0 24rpx 20rpx;
		padding: 28rpx;
		border-radius: 16rpx;
	}
}

.custom-action-sheet {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 9999;
}

.action-sheet-mask {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.4);
}

.action-sheet-content {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: #f7f7f7;
	border-top-left-radius: 20rpx;
	border-top-right-radius: 20rpx;
	padding: 20rpx 0;
}

.action-sheet-item {
	height: 100rpx;
	line-height: 100rpx;
	text-align: center;
	background-color: #ffffff;
	margin: 0 20rpx 20rpx;
	border-radius: 10rpx;
	font-size: 32rpx;
	color: #333333;
}

.delete-item {
	color: #ff0000;
	font-weight: bold;
}

.action-sheet-cancel {
	height: 100rpx;
	line-height: 100rpx;
	text-align: center;
	background-color: #ffffff;
	margin: 0 20rpx;
	border-radius: 10rpx;
	font-size: 32rpx;
	color: #333333;
}
</style>