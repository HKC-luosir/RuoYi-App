<template>
	<view class="ly-w-full ly-h-full ly-flex ly-flex-col ly-overflow-hidden">
		<!-- 搜索区域 -->
		<view style="position: relative;">
			<view class="search-container">
				<uni-icons type="search" size="18" color="#999" />
				<input class="search-input" placeholder="请输入姓名/诊断" placeholder-class="placeholder-style"
					v-model="searchText" @confirm="handleSearch" />
			</view>
			<view :class="['job-content', visible ? '' : 'hide']">
				<scroll-view class="job-items" scroll-y="true">
					<view v-for="(it, index) in searchList" :key="index"
						class="job-item tw-flex tw-items-center tw-px-3 tw-py-4" style="height: 148rpx;"
						@click="setPositon(it)">
						<!-- 岗位信息-->
						<view class="tw-flex tw-flex-col tw-ml-2 tw-mr-5" style="width: 538rpx;">
							<view class="tw-flex tw-items-center">
								<view class="tw-fs-14">{{ it.positionName }}</view>
							</view>
							<view class="tw-808080 tw-text-ellipsis tw-w-60">{{ it.organizeName }}</view>
						</view>
						<!--             是否勾选-->
						<view v-show="selectPositon.positionGradesId === it.positionGradesId">
							<image class="tw-w-4.5 tw-h-4.5" mode="scaleToFill"
								src="/static/image/staging/Selected.png"></image>
						</view>
					</view>
				</scroll-view>
			</view>
			<view v-if="visible" :class="{ 'cur-mask': true, 'fade-in': visible, 'fade-out': !visible }"
				@click="visible = false" @touchmove.stop.prevent></view>
		</view>


		<!-- 就诊记录列表 -->
		<mescroll-uni @init="mescrollInit" class="info-list" @down="downCallback" @up="upCallback" :up="upOption"
			:down="downOption" :fixed="false">
			//长按触发
			<view v-for="(record, index) in filteredRecords" :key="index" class="record-item"
				@click="handleDetail(record)" >
				<view class="info ly-flex ly-justify-between ly-items-center">
					<view class="avatar"> <text>{{ record.patientName.charAt(0) }}</text></view>
					<view class="info ly-flex ly-justify-between ly-items-center">
						<view class="name-line">
							<text class="name">{{ record.patientName }}</text>
							<image class="sex" v-if="record.sex === '0'" src="@/static/images/boy.png" mode="widthFix">
							</image>
							<image class="sex" v-else src="@/static/images/girl.png" mode="widthFix"></image>
							<text class=""> | </text>
							<text class="meta">{{ record.age }}岁</text>
						</view>
						<text class="time">{{ formatTimeString(record.createTime) }}</text>
					</view>
				</view>
				<view class="diagnosis">诊断: {{ record.what }}</view>
			</view>
		</mescroll-uni>

		<!-- 悬浮添加按钮 -->
		<view class="add-button" @click="handleAdd">
			<text class="plus">+</text>
		</view>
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
	getCaseList
} from '@/api/tcm/case'
// 导航标签
const tabs = ['医案记录', '就诊人']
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
		tip: '~ 搜索无数据 ~', // 提示
		btnText: '去看看'
	}
}

const downOption = {
	auto: false // 是否自动触发下拉刷新
}
const visible=ref(false)
const searchList=ref([])
// 搜索词
const searchText = ref('')
const isOpenRefresh = ref(false)
const loadingStatus = ref('more')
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
		keyword: searchText.value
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
	getMescroll().resetUpScroll();
	getMescroll().scrollTo(0)
}


// 过滤就诊记录
const filteredRecords = computed(() => {
	if (!searchText.value) return records.value

	const query = searchText.value.toLowerCase()
	return records.value.filter(record =>
		record.name.toLowerCase().includes(query) ||
		record.diagnosis.some(d => d.toLowerCase().includes(query))
	)
})

onMounted(() => {
	uni.$off('refreshPatientList');
	uni.$on('refreshPatientList', refresh);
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
function handleEdit(item) {
	//0:新增  1：编辑
	uni.navigateTo({
		url: "/pages/tcmcases/addCase?type=1&id=" + item.caseId,
	})
}
/**
 * 搜索功能
 */
function handleSearch() {
	getCaseList({
		keyword: searchText.value,
		pageNo: 1,
		pageSize: 9999
	}).then(res => {
		searchList.value = res.data.rows || [] // 当前页数据
	}).catch(() => {
	})
	// // 重置分页
	// page.pageNum = 1
	// // 重新获取数据
	// const mescroll = getMescroll()
	// if (mescroll) {
	// 	mescroll.resetUpScroll()
	// }
}

/**
 * 刷新
 */
function onRefresh() {
	isOpenRefresh.value = true
	nextTick(() => {
		page.pageNum = 0
		getDataList()
	})
}

// 获取列表数据
function getDataList() {
	loadingStatus.value = 'loading'
	page.pageNum++
	let list = [{
		name: '欧阳雪花',
		age: 24,
		gender: '女',
		time: '今天 13:50',
		diagnosis: ['营卫不和', '胸痹']
	},
	{
		name: '李花花',
		age: 24,
		gender: '女',
		time: '昨天 16:00',
		diagnosis: ['营卫不和', '心肾不交']
	},
	{
		name: '张小宝',
		age: 4,
		gender: '男',
		time: '2024-06-15',
		diagnosis: ['营卫不和', '脾虚内湿']
	},
	{
		name: '张小宝',
		age: 4,
		gender: '男',
		time: '2024-06-15',
		diagnosis: ['营卫不和', '脾虚内湿']
	},
	{
		name: '张小宝',
		age: 4,
		gender: '男',
		time: '2024-06-15',
		diagnosis: ['营卫不和', '脾虚内湿']
	},
	{
		name: '张小宝',
		age: 4,
		gender: '男',
		time: '2024-06-15',
		diagnosis: ['营卫不和', '脾虚内湿']
	}

	]
	if (page.pageNum == 1) {
		records.value = list
	} else {
		records.value = [...records.value, ...list]
	}
	isOpenRefresh.value = false
	if (page.pageNum * page.pageSize >= records.value.length) {
		loadingStatus.value = 'no-more'
		return
	} else {
		loadingStatus.value = 'more'
	}
}
/**
 * 滚动到底部
 */
function onScrollToLower() {
	// if(loadingStatus.value == 'loading'||loadingStatus.value == 'no-more'){
	//   return
	// }
	getDataList()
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
</script>

<style lang="scss" scoped>
.job-content {
  width: 100%;
  max-height: 566rpx;
  overflow: auto;
  background-color: #fff;
  position: absolute;
  z-index: 10072;
  border-radius: 0 0 16rpx 16rpx;
  transition: all 0.5s; /* 控制 top 属性的过渡效果 */
  //pointer-events: auto;
  .job-items {
    display: flex;
    flex-direction: column;
    padding: 24rpx 32rpx 40rpx;
    height: 100%;
    box-sizing: border-box;

    .job-item {
      border-radius: 8px;
      margin-bottom: 24rpx;

      &:last-child {
        margin-bottom: 0;
        border-radius: 0;
        border-bottom: 2rpx solid #E7EAF2;
      }

      &.active {
        border: 4rpx solid #3C6DF8;
        background: #F5F6FA;
        border-radius: 8px;
      }
    }
  }
}
.hide {
  max-height: 0;
  transition: all 0.5s; /* 控制 top 属性的过渡效果 */
}
.cur-mask {
  width: 100%;
  height: calc(100vh - 116rpx);
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 10070;
  transition: all 0.5s;
  transform: scale(1, 1);
  top: 116rpx;
  right: 0;
  position: fixed;
}

.fade-in {
  opacity: 0.5; /* 显示时的透明度 */
  pointer-events: auto; /* 允许遮罩层接收点击事件 */
}

.fade-out {
  opacity: 0; /* 隐藏时的透明度 */
}
.container {
	background-color: #fff; // 浅灰色背景
	min-height: 100vh;
}




.record-list {
	height: 100%;
	// margin-bottom: 60rpx;
}

.record-item {
	// display: flex;
	background: white;
	border-radius: 10rpx;
	padding: 24rpx;
	margin-bottom: 16rpx;
	border: 1rpx solid #eee;
	// box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

	.avatar {
		width: 88rpx;
		height: 88rpx;
		border-radius: 50%;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		display: flex;
		justify-content: center;
		align-items: center;
		margin-right: 32rpx;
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

	.info {
		flex: 1;

		.name-line {
			display: flex;
			align-items: center;
			flex-wrap: wrap;
			gap: 16rpx;

			.name {
				font-size: 32rpx;
				font-weight: bold;
			}

			.sex {
				width: 40rpx;
				height: 40rpx;
			}

			.meta {
				background: linear-gradient(135deg, #3b82f6, #1d4ed8);
				color: #fff;
				padding: 6rpx 12rpx;
				border-radius: 8rpx;
				font-size: 24rpx;
				font-weight: 500;
				box-shadow: 0 2rpx 8rpx rgba(59, 130, 246, 0.3);
			}
		}

		.time {
			display: block;
			font-weight: 400;
			font-size: 24rpx;
			color: #7A7A7A;
			line-height: 24rpx;
			margin-bottom: 10rpx;
		}


	}

	.diagnosis {
		font-size: 28rpx;
		color: #333;
		margin-left: 120rpx;
		font-size: 28rpx;
		color: #64748b;
		line-height: 1.5;
		background: #f8fafc;
		padding: 16rpx 20rpx 4rpx;
		border-radius: 12rpx;
		// border: 1rpx solid #e2e8f0;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
		text-overflow: ellipsis;
		position: relative;
	}
}
</style>