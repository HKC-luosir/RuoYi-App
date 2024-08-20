import request from '@/utils/request'

// 查询设备基础属性列表
export function listDetailPropertiesValue(query) {
  return request({
    url: '/system/detailPropertiesValue/list',
    method: 'get',
    params: query
  })
}

// 查询设备基础属性详细
export function getDetailPropertiesValue(id) {
  return request({
    url: '/system/detailPropertiesValue/' + id,
    method: 'get'
  })
}

// 新增设备基础属性
export function addDetailPropertiesValue(data) {
  return request({
    url: '/system/detailPropertiesValue',
    method: 'post',
    data: data
  })
}

// 修改设备基础属性
export function updateDetailPropertiesValue(data) {
  return request({
    url: '/system/detailPropertiesValue',
    method: 'put',
    data: data
  })
}

// 删除设备基础属性
export function delDetailPropertiesValue(id) {
  return request({
    url: '/system/detailPropertiesValue/' + id,
    method: 'delete'
  })
}
