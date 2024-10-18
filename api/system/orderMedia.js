import request from '@/utils/request'

// 查询工单文件映射列表
export function listOrderMedia(query) {
  return request({
    url: '/system/orderMedia/list',
    method: 'get',
    params: query
  })
}

// 查询工单文件映射详细
export function getOrderMedia(mediaId) {
  return request({
    url: '/system/orderMedia/' + mediaId,
    method: 'get'
  })
}

// 新增工单文件映射
export function addOrderMedia(data) {
  return request({
    url: '/system/orderMedia',
    method: 'post',
    data: data
  })
}

// 修改工单文件映射
export function updateOrderMedia(data) {
  return request({
    url: '/system/orderMedia',
    method: 'put',
    data: data
  })
}

// 删除工单文件映射
export function delOrderMedia(mediaId) {
  return request({
    url: '/system/orderMedia/' + mediaId,
    method: 'delete'
  })
}
