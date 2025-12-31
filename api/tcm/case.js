import request from '@/utils/request'

//即将废弃使用

// 查询医案列表
export function getCaseList(query) {
  return request({
    url: '/tcm/case/list',
    method: 'get',
	params: query
  })
}


// 查询中药列表
export function getMedicineList(query) {
  return request({
    url: '/tcm/search/shortcut',
    method: 'get',
	params: query
  })
}

// 查询方剂详情
export function getComposeDetail(query) {
  return request({
    url: '/tcm/search/compose/detail',
    method: 'get',
	params: query
  })
}

// 新增医案
export function addCase(query) {
  return request({
    url: '/tcm/case/create',
    method: 'post',
	data: query
  })
}

// 编辑医案
export function updateCase(query) {
  return request({
    url: '/tcm/case/edit/'+query.id,
    method: 'put',
	data: query
  })
}

// 获取病案详情
export function getCaseDetail(query) {
  return request({
    url: '/tcm/case/details',
    method: 'get',
	params: query
  })
}

// 获取上一个下一个
export function getCaseNextDetail(query) {
  return request({
    url: '/tcm/case/offset',
    method: 'get',
  	params: query
  })
}

// 删除病案
export function deleteCase(query) {
  return request({
    url: '/tcm/case/delete',
    method: 'post',
  	data: query
  })
}

// 删除文件
export function deleteFile(query) {
  return request({
    url: '/tcm/common/files/remove',
    method: 'post',
  	data: query
  })
}