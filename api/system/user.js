import upload from '@/utils/upload'
import request from '@/utils/request'

// 用户密码重置
export function updateUserPwd(oldPassword, newPassword) {
	const data = {
		oldPassword,
		newPassword
	}
	return request({
		url: '/system/user/profile/updatePwd',
		method: 'put',
		params: data
	})
}

// 查询用户个人信息
export function getUserProfile() {
	return request({
		url: '/system/user/profile',
		method: 'get'
	})
}

// 查询商品
export function getGood() {
	return request({
		url: '/fjx/product/list',
		method: 'get'
	})
}

// 根据商品名查询
export function getGoodByName(data) {
	return request({
		url: '/fjx/product/list',
		method: 'get',
		params: data
	})
}

// 修改用户个人信息
export function updateUserProfile(data) {
	return request({
		url: '/system/user/profile',
		method: 'put',
		data: data
	})
}

// 用户头像上传
export function uploadAvatar(data) {
	return upload({
		url: '/system/user/profile/avatar',
		name: data.name,
		filePath: data.filePath
	})
}

// 添加用户反馈信息
export function addUserFeedback(feedbackData) {
	return request({
		url: '/fjx/feedback/add',
		method: 'POST', // 使用 POST 方法来添加数据
		data: feedbackData // 发送反馈数据
	})
}

// 查询收藏信息
export function getCollection(data){
	return request({
		url:'/fjx/collection/list',
		method:'GET',
		params:data
	})
}


// 增添收藏信息
export function addCollection(data){
	return request({
		url:'/fjx/collection/add',
		method:'post',
		data:data,
	});
}
/**
 * 查询购物车列表
 */
export function getShoppingCartList(userId) {
  return request({
    url: '/fjx/cart/list',
    method: 'get',
    params: userId ,
  });
}

/**
 * 查询收货地址列表
 */
export function getAddresList(userId) {
  return request({
    url: '/fjx/address/list',
    method: 'get',
    params: userId ,
  });
}

export function getAddressListById(id){
	return request({
		url: `/fjx/address/${id}`,
		method: 'get',
	})
}
export function selectCollectionList(feedbackData) {
	return request({
		url: '/fjx/collection/list',
		method: 'GET', // 使用 POST 方法来添加数据
		data: feedbackData // 发送反馈数据
	})
}
export function delectshoucang(feedbackData) {
	return request({
		url: '/fjx/collection/delete',
		method: 'POST', // 使用 POST 方法来添加数据
		data: feedbackData // 发送反馈数据
	})
}
export function selectCollectionList(feedbackData) {
	return request({
		url: '/fjx/collection/list',
		method: 'GET', // 使用 POST 方法来添加数据
		data: feedbackData // 发送反馈数据
	})
}
export function delectshoucang(feedbackData) {
	return request({
		url: '/fjx/collection/delete',
		method: 'POST', // 使用 POST 方法来添加数据
		data: feedbackData // 发送反馈数据
	})
}