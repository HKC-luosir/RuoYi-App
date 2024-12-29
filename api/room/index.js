import request from '@/utils/request'

/* 添加密码 */
export function roomList(data) {
	return request({
	  url: `/wechat/room/my-list`,
	  method: 'get',
	  data,
	})
}