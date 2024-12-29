import request from '@/utils/request'
import { AES_Decrypt } from "../../utils/crypto.js"

const CLIENT_ID = "a163727efee147dda77351d363592473";
const CLIENT_SECRET = "a4ae7b1b754f1f004e3f91322b064563";

// 用户登录
export function updateUserPwd(params) {
  const data = {
    "client_id": CLIENT_ID,
    "client_secret": CLIENT_SECRET,
    "grant_type": "password",
    "redirect_uri": "http://www.sciener.cn",
	...params
  }
  return request({
    url: '/oauth2/token',
    method: 'POST',
    params: data
  })
}

export function initialize(params) {
  const data = {
    "client_id": CLIENT_ID,
    "accessToken": AES_Decrypt(wx.getStorageSync('access_token')),
    "date": Date.now(),
    ...params
  }
  return request({
    url: 'https://cnapi.ttlock.com/v3/lock/initialize',
    method: 'POST',
    params: data
  })
}

export function deleteLock(params) {
  const data = {
    "client_id": CLIENT_ID,
    // "accessToken": AES_Decrypt(wx.getStorageSync('access_token')),
    "date": Date.now(),
    ...params
  }
  return request({
    url: 'https://cnapi.ttlock.com/v3/lock/delete',
    method: 'POST',
    params: data
  })
}

/* 获取我名下关联的门锁列表 */
export function associatedLock() {
	return request({
	  url: '/wechat/device/my-list',
	  method: 'get'
	})
}

/* 远程开锁 */
export function remoteUnlock(lockId) {
	return request({
	  url: `/tai-device/lock/unlock/${lockId}`,
	  method: 'post'
	})
}

/* 更新门锁电量 */
export function uploadQuantity(lockId, data) {
	return request({
	  url: `/tai-device/lock/upload-quantity/${lockId}`,
	  method: 'post',
	  data,
	})
}

/* 添加密码 */
export function addPwd(data) {
	return request({
	  url: `/tai-device/lock/add-pwd`,
	  method: 'post',
	  data,
	})
}