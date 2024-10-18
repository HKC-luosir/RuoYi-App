import request from '@/utils/request'

// 查询工单设备类别数量列表
export function listOrderDeviceTypeCount(query) {
  return request({
    url: '/system/orderDeviceTypeCount/list',
    method: 'get',
    params: query
  })
}

// 查询工单设备类别数量详细
export function getOrderDeviceTypeCount(id) {
  return request({
    url: '/system/orderDeviceTypeCount/' + id,
    method: 'get'
  })
}

// 新增工单设备类别数量
export function addOrderDeviceTypeCount(data) {
  return request({
    url: '/system/orderDeviceTypeCount',
    method: 'post',
    data: data
  })
}

// 修改工单设备类别数量
export function updateOrderDeviceTypeCount(data) {
  return request({
    url: '/system/orderDeviceTypeCount',
    method: 'put',
    data: data
  })
}

// 删除工单设备类别数量
export function delOrderDeviceTypeCount(id) {
  return request({
    url: '/system/orderDeviceTypeCount/' + id,
    method: 'delete'
  })
}


// 批量添加工单设备类别数量
export function addOrderDeviceTypeCountByBatch(data) {
  return request({
    url: '/system/orderDeviceTypeCount/batch',
    method: 'post',
    data: data
  })
}