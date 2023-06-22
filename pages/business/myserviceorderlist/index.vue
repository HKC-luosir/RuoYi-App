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
			<u-list :show-scrollbar="true" scroll-into-view="true" style="height: 71vh;">
			        <u-swipe-action >
						<u-swipe-action-item 
						:options="options" 
						:threshold="10"
						@click="deleteItem"
						v-for="(item, index) in 100" 
						:key="index" >
							<u-list-item>
								<u-cell 
								:title="`客户-${index + 1}`"
								:value="`待处理 \n 2023-01-${index + 1}`"
								label="greshwtssssssssss"
								>
									</u-tag>
								</u-cell>
							</u-list-item>
						</u-swipe-action-item>
			        </u-swipe-action>
			      </u-list>
		</uni-card>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				show1:true,
				keyword: '',
				list: ['待处理', '待评价', '待分配', '待审核', '已分配', '已完成'],
				// 或者如下，也可以配置keyName参数修改对象键名
				// list: [{name: '未付款'}, {name: '待评价'}, {name: '已付款'}],
				curNow: 0,
				// 删除按钮的样式
				options: [{
					icon: 'trash-fill',
					style: {
						backgroundColor: '#f56c6c',
						width: '40px',
						height: '40px',
						borderRadius: '100px',
						margin: '0 6px'
					}
				}]
			}
		},

		methods: {
			printKeyWord() {
				console.log(this.keyword);
			},

			sectionChange(index) {
				this.curNow = index;
				console.log(this.list[index]);
			},
			
			deleteItem(index) {
				console.log('click', index);
				uni.showModal({
					title: '温馨提示',
					content: '确定要删除吗？',
					success: res => {
						if (res.confirm) {
							this.show1 = false
						}
					}
				})
			},
		}
	}
</script>

<style>
	.title-text {
		font-weight: bold;
		font-size: 18px;
	}
	.u-cell-left {
		background-color: aqua;
	}
	.u-cell-right {
		background-color: beige;
	}
</style>