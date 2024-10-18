import request from '@/utils/request'

// 查询工单备注列表
export function listOrderRemark(query) {
  return request({
    url: '/system/orderRemark/list',
    method: 'get',
    params: query
  })
}

// 查询工单备注详细
export function getOrderRemark(remarkTypeId) {
  return request({
    url: '/system/orderRemark/' + remarkTypeId,
    method: 'get'
  })
}

// 新增工单备注
export function addOrderRemark(data) {
  return request({
    url: '/system/orderRemark',
    method: 'post',
    data: data
  })
}

// 修改工单备注
export function updateOrderRemark(data) {
  return request({
    url: '/system/orderRemark',
    method: 'put',
    data: data
  })
}

// 删除工单备注
export function delOrderRemark(remarkTypeId) {
  return request({
    url: '/system/orderRemark/' + remarkTypeId,
    method: 'delete'
  })
}
