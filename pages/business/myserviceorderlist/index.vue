<template>
	<view>
		<uni-card>
			<div class="title-text">工单状态</div>
			<u-divider style="margin: 5px ;" />
			<u-subsection 
			:list="list" 
			:current="curNow" 
			mode="subsection"
			@change="sectionChange" />
			<u-divider style="margin: 5px ;" />
			<u-search v-model="keyword" :animation="true" @custom="printKeyWord" />
		</uni-card>

		<uni-card>
			<div class="title-text">工单列表</div>
			<u-divider style="margin: 5px ;" />
			<u-list :show-scrollbar="true" scroll-into-view="true" style="height: 71vh;" >
				<u-list-item v-for="(item, index) in 100" :key="index">
					<u-cell :title="`列表长度-${index + 1}`">
						<u-avatar shape="square" size="35" :src="item.url"
							customStyle="margin: -3px 5px -3px 0">
							</u-avatar>
					</u-cell>
				</u-list-item>
			</u-list>
		</uni-card>
	</view>
</template>

<script>
	import keyboard from '../../../uni_modules/uview-ui/libs/config/props/keyboard';
	export default {
		data() {
			return {
				keyword: '',
				list: ['待处理', '待评价', '待分配', '待审核', '已分配', '已完成'],
				// 或者如下，也可以配置keyName参数修改对象键名
				// list: [{name: '未付款'}, {name: '待评价'}, {name: '已付款'}],
				curNow: 0
			}
		},
		methods: {
			printKeyWord() {
				console.log(this.keyword);
			},

			sectionChange(index) {
				this.curNow = index;
			}
		}
	}
</script>

<style>
	.title-text {
		font-weight: bold;
		font-size: 18px;
	}
</style>