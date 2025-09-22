<template>
	<view class="container ly-flex ly-flex-col ly-overflow-hidden">
		<view class="search-container">
			<uni-icons type="search" size="18" color="#999" />
			<input class="search-input" placeholder="请输入姓名" placeholder-class="placeholder-style" v-model="searchText"
				@confirm="searchPatient" />
		</view>
		<view class="ly-flex-1 ly-overflow-y-hidden">
			<!-- <scroll-view class="patient-list" scroll-y @scrolltolower="loadMore"> -->
			<mescroll-uni @init="mescrollInit" class="info-list" @down="downCallback" @up="upCallback" :up="upOption"
				:down="downOption" :fixed="false">
				<view v-for="patient in patients" :key="patient.id" class="patient-card" @click="handleSelect(patient)">
					<view class="avatar">
						<text>{{ patient.patientName.charAt(0) }}</text>
					</view>

					<view class="info">
						<view class="basic-info">
							<text class="name">{{ patient.patientName }}</text>
							<image class="sex" v-if="patient.sex === '0'" src="@/static/images/boy.png" mode="widthFix">
							</image>
							<image class="sex" v-else src="@/static/images/girl.png" mode="widthFix"></image>
							<text class=""> | </text>
							<text class="age">{{ calculateAge(patient.birth) }}岁</text>
							<!-- <text class="sex">{{ displaySex(patient.sex) }}</text> -->
						</view>
					</view>
				</view>
			</mescroll-uni>
		</view>

		<view class="ly-flex select-btn-groups">
			<view class="" @click="handleAdd">新增</view>
			<view class="" @click="handleBack">返回</view>
		</view>
		<!-- </scroll-view> -->
		<!-- <view class="add-button" @click="handleAdd">
      <text class="plus">+</text>
    </view> -->
	</view>
</template>

<script setup>
	import {
		reactive,
		ref,
		getCurrentInstance,
		defineExpose,
		onMounted
	} from 'vue';
	import {
		getPatientList
	} from '@/api/tcm/patient.js';
	import {
		displaySex,
		calculateAge
	} from '@/utils/common.js';
	import useMescroll from "@/uni_modules/mescroll-uni/hooks/useMescroll.js";
	import {
		onReady,
		onLoad
	} from '@dcloudio/uni-app';
	const {
		proxy
	} = getCurrentInstance();
	const searchText = ref('');
	let type=''   //为1时表示重新选择
	const {
		mescrollInit,
		downCallback,
		getMescroll
	} = useMescroll()
	const upOption = {
		page: {
			size: 10 // 每页数据的数量
		},
		noMoreSize: 3, //如果列表已无数据,可设置列表的总数量要大于半页才显示无更多数据;避免列表数据过少(比如只有一条数据),显示无更多数据会不好看; 默认5
		empty: {
			tip: '~ 暂无数据 ~', // 提示
		}
	}
	const downOption = {
		auto: false // 是否自动触发下拉刷新
	}

	const defaultSort = ref({
		prop: "patientId",
		order: "descending"
	});
	const queryParam = reactive({
		pageNum: 1,
		pageSize: 20,
		patientName: '',
		orderByColumn: defaultSort.value.prop,
		isAsc: defaultSort.value.order
	});
	// 患者数据
	const patients = ref([]);

	const upCallback = (mescroll) => {
		console.log(mescroll, '0000')
		getPatientList({
			pageNum: mescroll.num,
			pageSize: mescroll.size,
			patientName: searchText.value,
			orderByColumn: defaultSort.value.prop,
			isAsc: defaultSort.value.order
		}).then(res => {
			const curPageData = res.data.rows || [] // 当前页数据
			if (mescroll.num == 1) patients.value = []; // 第一页需手动制空列表
			patients.value = patients.value.concat(curPageData); //追加新数据
			mescroll.endSuccess(curPageData.length); // 请求成功, 结束加载
		})
	}

	function searchPatient() {
		queryParam.patientName = searchText.value;
		queryParam.pageNum = 1;
		selectList();
	}

	function refresh() {
		getMescroll().resetUpScroll();
		getMescroll().scrollTo(0)
	}
	/**
	 * 新增
	 */
	function handleAdd() {
		proxy.$tab.navigateTo('/pages/patients/add');
	}

	//返回
	function handleBack() {
		uni.navigateBack()
	}
	/**
	 * 更新
	 */
	function handleSelect(value) {
		if(!type){
			uni.redirectTo({
				url: '/pages/tcmcases/addCase?type=1&person=' + JSON.stringify(value)
			})
		}else{
			uni.$emit('choosePatient',value)
			uni.navigateBack()
		}
	}

	/**
	 * 查询列表
	 */
	function selectList() {
		getPatientList(queryParam).then(res => {
			patients.value = res.data.rows;
		});
	}


	function loadMore() {
		queryParam.pageNum++;
		getPatientList(queryParam).then(res => {
			patients.value = res.data.rows;
		});
	}
	onMounted(() => {
		uni.$off('refreshPatientList');
		uni.$on('refreshPatientList', refresh);
	})
	onLoad((options)=>{
		type=options.type||''
	})
	selectList();
	defineExpose({
		refresh
	})
</script>

<style lang="scss" scoped>
	.container {
		height: 100vh;
		width: 750rpx;

	}

	/* 全局样式 - 选择人员风格 */
	page {
		background: #f5f5f5;
		height: 100%;
	}

	.ly-w-full {
		background: #f5f5f5;
		min-height: 100vh;
	}


	.search-container {
		background: #fff;
		margin: 16rpx 24rpx;
		padding: 20rpx 24rpx;
		border-radius: 12rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
		border: 1rpx solid #e8e8e8;
		display: flex;
		align-items: center;
		// gap: 16rpx;
	}

	.search-input {
		flex: 1;
		font-size: 28rpx;
		color: #333;
		border: none;
		outline: none;
		background: transparent;
	}

	.placeholder-style {
		color: #999;
		font-size: 28rpx;
	}

	/* 人员卡片 - 选择列表风格 */
	.patient-card {
		display: flex;
		align-items: center;
		background: #fff;
		border-radius: 12rpx;
		padding: 24rpx 32rpx;
		margin: 0 24rpx 16rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
		border: 1rpx solid #e8e8e8;
		transition: all 0.2s ease;
		position: relative;

		&:active {
			background: #f8f9fa;
			transform: scale(0.98);
		}

		&.selected {
			background: #f0f7ff;
			border-color: #3C6DF8;
			box-shadow: 0 2rpx 8rpx rgba(24, 144, 255, 0.15);
		}
	}

	/* 头像 - 选择列表风格 */
	.avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		background: #3C6DF8;
		display: flex;
		justify-content: center;
		align-items: center;
		margin-right: 24rpx;
		position: relative;

		text {
			color: #fff;
			font-size: 26rpx;
			font-weight: 500;
		}
	}

	/* 人员信息 - 选择列表风格 */
	.info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.basic-info {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12rpx;

		.sex {
			width: 32rpx;
			height: 32rpx;
		}
	}

	.name {
		font-size: 30rpx;
		font-weight: 500;
		color: #333;
		margin-right: 0;
	}

	.age {
		background: #f0f0f0;
		color: #666;
		padding: 4rpx 8rpx;
		border-radius: 6rpx;
		font-size: 22rpx;
		font-weight: 400;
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
		margin: 40rpx 24rpx;
		border-radius: 12rpx;
		padding: 60rpx 40rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
		border: 1rpx solid #e8e8e8;
	}

	/* 加载更多样式 */
	:deep(.mescroll-upwarp) {
		background: #fff;
		margin: 0 24rpx 40rpx;
		border-radius: 12rpx;
		padding: 30rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
		border: 1rpx solid #e8e8e8;
	}

	/* 下拉刷新样式 */
	:deep(.mescroll-downwarp) {
		background: #fff;
		margin: 0 24rpx;
		border-radius: 12rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
		border: 1rpx solid #e8e8e8;
	}

	/* 响应式调整 */
	@media screen and (max-width: 750rpx) {
		.search-container {
			margin: 16rpx 20rpx;
			padding: 20rpx 24rpx;
			border-radius: 12rpx;
		}

		.patient-card {
			margin: 0 20rpx 16rpx;
			padding: 20rpx 24rpx;
			border-radius: 12rpx;
		}
	}

	.select-btn-groups {
		width: 749rpx;
		height: 144rpx;
		background: #FFFFFF;
		justify-content: space-between;
		padding: 24rpx 32rpx;
		box-sizing: border-box;
		box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
		backdrop-filter: blur(10rpx);

		view:first-child {
			width: 327rpx;
			height: 88rpx;
			border-radius: 8rpx;
			background: #3C6DF8;
			border-radius: 8rpx;
			font-weight: 500;
			font-size: 32rpx;
			color: #FFFFFF;
			line-height: 88rpx;
			text-align: center;
		}

		view:last-child {
			width: 327rpx;
			height: 88rpx;
			border-radius: 8rpx;
			border: 1px solid #CCCCCC;
			font-weight: 500;
			font-size: 32rpx;
			color: #1A1A1A;
			line-height: 88rpx;
			text-align: center;
		}
	}
</style>