import request from '@/utils/request'

// 查询设备属性映射列表
export function listTypeProperties(query) {
  return request({
    url: '/system/typeProperties/list',
    method: 'get',
    params: query
  })
}

// 查询设备属性映射详细
export function getTypeProperties(id) {
  return request({
    url: '/system/typeProperties/' + id,
    method: 'get'
  })
}

// 新增设备属性映射
export function addTypeProperties(data) {
  return request({
    url: '/system/typeProperties',
    method: 'post',
    data: data
  })
}

// 修改设备属性映射
export function updateTypeProperties(data) {
  return request({
    url: '/system/typeProperties',
    method: 'put',
    data: data
  })
}

// 删除设备属性映射
export function delTypeProperties(id) {
  return request({
    url: '/system/typeProperties/' + id,
    method: 'delete'
  })
}
