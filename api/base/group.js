import request from '@/utils/request'


// 获取分组列表
export function getGroupList() {
  return request({
    url: '/tai-apartment/group/list',
    method: 'get'
  })
}

