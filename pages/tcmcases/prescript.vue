<template>
	<view class="container">
		<view class="example">
			<uni-easyinput suffixIcon="search" v-model="keyword" placeholder="输入中药、方剂的名称或拼音首字母"
				@input="searchMaterials"></uni-easyinput>
			<view class="search-result-section" v-if="searchList.length">
				<view v-for="(ele, index) in searchList" :key="index" :class="computeClass(ele.type)">
					<uni-tag :text="ele.originName" @click="chooseMaterial(ele)"></uni-tag>
				</view>
			</view>
			<view class="search-result-section">
				<view v-for="(item, index) in grammages" :key="index">
					<uni-tag :text="item.label" @click="chooseWeight(item)"></uni-tag>
				</view>
			</view>
			<view class="search-result-section">
				<view v-for="(item, index) in dealWays" :key="index">
					<uni-tag :text="item.label" @click="chooseWay(item)"></uni-tag>
				</view>
				<uni-icons type="clear" size="20" @click="handleDelete"></uni-icons>

			</view>
			<view class="prescript-content">
				<uni-easyinput type="textarea" autoHeight placeholder="请输入中药处方" v-model="prescriptContent.materials"
					:clear-icon="false" />
			</view>
			<!-- 服用方法 -->
			<view class="take-way ly-flex ly-items-center">
				<view class="ly-flex ly-items-center ly-flex-1">
					总共<uni-number-box v-model="prescriptContent.medicines" :min="1" :max="99"></uni-number-box>剂
				</view>
				<view class="ly-flex ly-items-center ly-flex-1 ly-justify-end">
					一剂<uni-number-box v-model="prescriptContent.takeTimes" :min="0.5" :max="99"
						:step="0.5"></uni-number-box>天
				</view>
			</view>
			<view class="ly-flex ly-items-center when">
				何时服 <uni-easyinput v-model="prescriptContent.whenTake" placeholder="输入何时服用"></uni-easyinput>
			</view>
			<uni-data-checkbox mode="tag" v-model="prescriptContent.whenTake" :localdata="useWhens"></uni-data-checkbox>
			<view class="ly-flex ly-items-center" style="margin-top: 24rpx;">
				<uni-easyinput type="textarea" v-model="prescriptContent.extra" placeholder="请输入医嘱、禁忌等" maxlength="200" :clearable="true" />
			</view>
			<view class="submit-area">
				<button class="submit-btn" @click="submit">提交</button>
			</view>
		</view>
	</view>
</template>

<script setup>
import {
	ref,
	computed,
	reactive,
	getCurrentInstance
} from 'vue';
import {
	onReady,
	onLoad
} from '@dcloudio/uni-app';
import {
	parseTime
} from '@/utils/common.js';
import {
	getPatientDetails,
	editPatient
} from '@/api/tcm/patient.js';
import {
	getMedicineList,
	getComposeDetail
} from '@/api/tcm/case.js'

const {
	proxy
} = getCurrentInstance()

	const keyword = ref();
	const prescriptContent = reactive({
		materials: '',
		medicines: 1,
		takeTimes: 1,
		whenTake: '',
		extra: ''
	});
	const compostStr = ref()
	//id,keywords,type,originName,originId
	let searchList = ref([
		// {
		// 	"id": 1,
		// 	"type": "ZHONGYAO",
		// 	"originName": "黄芪"
		// },
		// {
		// 	"id": 2,
		// 	"type": "ZHONGYAO",
		// 	"originName": "党参"
		// },
		// {
		// 	"id": 3,
		// 	"type": "FANGJI",
		// 	"originName": "四君子汤"
		// },
		// {
		// 	"id": 4,
		// 	"type": "ZHONGYAO",
		// 	"originName": "阿胶"
		// }
	]);

	//克数
	const grammages = ref([{
			"label": "3g",
			"value": 3
		}, {
			"label": "6g",
			"value": 6
		},
		{
			"label": "9g",
			"value": 9
		}, 
		{
			"label": "10g",
			"value": 10
		},{
			"label": "12g",
			"value": 12
		}, {
			"label": "15g",
			"value": 15
		},
		{
			"label": "20g",
			"value": 20
		}, {
			"label": "30g",
			"value": 30
		}
	]);

//煎煮方式
const dealWays = ref([{
	"label": "先",
	"value": "先煎"
}, {
	"label": "后",
	"value": "后下"
},
{
	"label": "包",
	"value": "包煎"
}, {
	"label": "另",
	"value": "另煎"
}, {
	"label": "冲",
	"value": "冲服"
},
{
	"label": "捣",
	"value": "捣碎"
}, {
	"label": "烊",
	"value": "烊化"
}
]);

//何时服用
const useWhens = ref([{
	text: "饭后",
	value: "饭后"
}, {
	text: "饭前",
	value: "饭前"
}, {
	text: "睡前",
	value: "睡前"
}, {
	text: "空腹",
	value: "空腹"
}]);


function searchMaterials(val) {
	if (!val) {
		searchList.value = []
		return
	}
	getMedicineList({
		keyword: val
	}).then(res => {
		searchList.value = res.data
	})
}
// 选择中药或方剂
function chooseMaterial(item) {
	keyword.value = ''
	if (item.type === 'ZHONGYAO') {
		prescriptContent.materials = !prescriptContent.materials ? item.originName : prescriptContent.materials + '，' +
			item.originName
	} else {
		getComposeDetail({
			id: item.originId
		}).then((res) => {
			let obj = res.data.team ? JSON.parse(res.data.team) : []
			let str = ''
			obj.map(item => {
				if (str.length) {
					str += '，'
				}
				str += item.name + item.weight + item.unit
			})
			compostStr.value = str
			if (prescriptContent.materials) {
				uni.showActionSheet({
					itemList: ['覆盖', '追加'],
					success: function (res) {
						// console.log('选中了第' + (res.tapIndex + 1) + '个按钮');
						if (res.tapIndex === 0) {
							prescriptContent.materials = str
						} else {
							prescriptContent.materials = !prescriptContent.materials ? str :
								prescriptContent.materials + '，' + str
						}
					},
					fail: function (res) {
						console.log(res.errMsg);
					}
				});
			} else {
				prescriptContent.materials = str
			}
			//
		})
	}
}
// 选择克数
function chooseWeight(item) {
	keyword.value = ''
	prescriptContent.materials += item.value + 'g'
}
// 选择方式
function chooseWay(item) {
	keyword.value = ''
	prescriptContent.materials += '[' + item.value + ']'
}
// 删除
function handleDelete() {
	prescriptContent.materials = prescriptContent.materials ? prescriptContent.materials.slice(0, -1) : ''
}

function submit() {
	if (!prescriptContent.materials) {
		uni.showToast({
			title: '请完善：中药处方'
		})
		return
	}
	// if (!prescriptContent.whenTake) {
	// 	uni.showToast({
	// 		title: '请完善：何时服'
	// 	})
	// 	return
	// }
	uni.$emit('sendPrescript', prescriptContent)
	uni.navigateBack()
	// proxy.$refs.form.validate().then(res => {
	// 	editPatient(patient.value).then(response => {
	// 		proxy.$modal.msgSuccess("更新成功");
	// 		//back to last
	// 		uni.navigateBack();
	// 	})
	// })
}

	function triggerGrammage(g) {

	}

	function triggerDealWay(w) {

	}

	function computeClass(type) {
		if (type == 'FANGJI') {
			return "primary";
		} else {
			return "default";
		}
	}

onLoad((options) => {
	if (options.params) {
		let params=JSON.parse(options.params)
		prescriptContent.materials=params.materials
		prescriptContent.medicines=params.medicines
		prescriptContent.takeTimes=params.takeTimes
		prescriptContent.whenTake=params.whenTake
		prescriptContent.extra=params.extra
	}
});
</script>

<style lang="scss" scoped>
	.container{
		padding-bottom:200rpx;
	}
.search-result-section {
	display: flex;
	flex-wrap: wrap;
	margin: 24rpx 0;
	border-bottom: 1px solid #E7EAF2;

	::v-deep .uni-tag {
		background: #F5F5F5;
		color: #1A1A1A;
		border: none;
		margin-right: 12rpx;
		margin-bottom: 24rpx;
		display: inline-block;
		font-weight: 400;
		font-size: 24rpx;
		min-width: 50rpx;
		text-align: center;
	}

	.primary {
		::v-deep .uni-tag {
			background: #E4EBFF;
			color: #3C6DF8;
		}
	}
}

.take-way {
	margin: 24rpx 0;

	::v-deep .uni-numbox {
		margin: 0 12rpx;
	}

}

.when {
	margin-bottom: 12rpx;

	::v-deep .uni-easyinput {
		margin-left: 12rpx;
	}
}

page {
	background-color: #ffffff;
}

.example {
	padding: 12px;
	background-color: #fff;

	.text-info {
		color: #999;
		vertical-align: middle;
	}
}

.button-group {
	margin-top: 15px;
	display: flex;
	justify-content: space-around;
}

.form-item {
	display: flex;
	align-items: center;
	flex: 1;
}

.button {
	display: flex;
	align-items: center;
	height: 35px;
	line-height: 35px;
	margin-left: 10px;
}
.submit-area {
	position:relative
}
</style>
