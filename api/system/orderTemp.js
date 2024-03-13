import request from '@/utils/request'

// 查询临时任务列表
export function listOrderTemp(query) {
  return request({
    url: '/system/orderTemp/list',
    method: 'get',
    params: query
  })
}

// 查询临时任务详细
export function getOrderTemp(workOrderId) {
  return request({
    url: '/system/orderTemp/' + workOrderId,
    method: 'get'
  })
}

// 新增临时任务
export function addOrderTemp(data) {
  return request({
    url: '/system/orderTemp',
    method: 'post',
    data: data
  })
}

// 修改临时任务
export function updateOrderTemp(data) {
  return request({
    url: '/system/orderTemp',
    method: 'put',
    data: data
  })
}

// 删除临时任务
export function delOrderTemp(workOrderId) {
  return request({
    url: '/system/orderTemp/' + workOrderId,
    method: 'delete'
  })
}
