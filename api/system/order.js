import request from '@/utils/request'

// 查询工单列表
export function listOrder(query) {
  return request({
    url: '/system/order/list',
    method: 'get',
    params: query
  })
}

// 查询工单详细
export function getOrder(workOrderId) {
  return request({
    url: '/system/order/' + workOrderId,
    method: 'get'
  })
}

// 新增工单
export function addOrder(data) {
  return request({
    url: '/system/order',
    method: 'post',
    data: data
  })
}

// 修改工单
export function updateOrder(data) {
  return request({
    url: '/system/order',
    method: 'put',
    data: data
  })
}
//查询ma类型工单故障分类
export function getDictType(dictType) {
  return request({
    url: "/system/dict/data/type/" + dictType,
  });
}
// 删除工单
export function delOrder(workOrderId) {
  return request({
    url: '/system/order/' + workOrderId,
    method: 'delete'
  })
}
