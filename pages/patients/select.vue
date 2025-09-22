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

						<view class="history">
							<text>既往史：{{ patient.pastHistory }}</text>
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
			tip: '~ 搜索无数据 ~', // 提示
			btnText: '去看看'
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

	/* 全局样式 - 医患风格 */
	page {
		background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
		height: 100%;
	}

	.ly-w-full {
		background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
		min-height: 100vh;
	}


	.placeholder-style {
		color: #94a3b8;
		font-size: 30rpx;
	}

	/* 患者卡片 - 医患风格 */
	.patient-card {
		display: flex;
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

	/* 患者信息 - 医患风格 */
	.info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.basic-info {
		margin-bottom: 16rpx;
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 16rpx;

		.sex {
			width: 40rpx;
			height: 40rpx;
		}
	}

	.name {
		font-size: 28rpx;
		font-weight: 500;
		color: #1e293b;
		margin-right: 0;
	}

	.age {
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		color: #fff;
		padding: 6rpx 12rpx;
		border-radius: 8rpx;
		font-size: 24rpx;
		font-weight: 500;
		box-shadow: 0 2rpx 8rpx rgba(59, 130, 246, 0.3);
	}


	.history {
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
		margin: 40rpx 32rpx;
		border-radius: 20rpx;
		padding: 80rpx 40rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
		border: 1rpx solid #f1f5f9;
	}

	/* 加载更多样式 */
	:deep(.mescroll-upwarp) {
		background: #fff;
		margin: 0 32rpx 40rpx;
		border-radius: 20rpx;
		padding: 40rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
		border: 1rpx solid #f1f5f9;
	}

	/* 下拉刷新样式 */
	:deep(.mescroll-downwarp) {
		background: #fff;
		margin: 0 32rpx;
		border-radius: 20rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
		border: 1rpx solid #f1f5f9;
	}

	/* 响应式调整 */
	@media screen and (max-width: 750rpx) {
		.search-container {
			margin: 16rpx 24rpx;
			padding: 20rpx 24rpx;
			border-radius: 12rpx;
		}

		.patient-card {
			margin: 0 24rpx 20rpx;
			padding: 28rpx;
			border-radius: 16rpx;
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