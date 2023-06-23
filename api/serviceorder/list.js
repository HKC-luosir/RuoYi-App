import request from '@/utils/request'

// 查询服务工单列表
export function listServiceOrder(query) {
  return request({
    url: '/serviceOrder/list',
    method: 'get',
    params: query
  })
}

// 查询我的服务工单列表
export function myListServiceOrder(query) {
  return request({
    url: '/serviceOrder/myList',
    method: 'get',
    params: query
  })
}


// 查询服务工单详细
export function getServiceOrder(serviceOrderId) {
  return request({
    url: '/serviceOrder/' + serviceOrderId,
    method: 'get'
  })
}

// 新增服务工单
export function addServiceOrder(data) {
  return request({
    url: '/serviceOrder/',
    method: 'post',
    data: data
  })
}

// 认领服务工单
export function claimOrder(id) {
  return request({
    url: '/serviceOrder/claim/'+ id,
    method: 'get'
  })
}


// 接受 服务工单
export function acceptOrder(id) {
  return request({
    url: '/serviceOrder/accept/'+ id,
    method: 'get'
  })
}


// 移交 服务工单
export function transferOrder(data) {
  return request({
    url: '/serviceOrder/transfer/',
    method: 'put',
    data: data
  })
}


// 指派 服务工单
export function assignOrder(data) {
  return request({
    url: '/serviceOrder/assign/',
    method: 'put',
    data: data
  })
}


// 完成处理
export function completeHandle(presentServiceOrderId) {
  return request({
    url: '/serviceOrder/completeHandle/' + presentServiceOrderId,
    method: 'get'
  })
}

// 审核通过
export function passApproved(data) {
  return request({
    url: '/serviceOrder/passApproved',
    method: 'put',
    data: data
  })
}

// 删除服务工单
export function delServiceOrder(id) {
  return request({
    url: '/serviceOrder/' + id,
    method: 'delete'
  })
}
