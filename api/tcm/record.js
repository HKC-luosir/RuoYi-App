import request from '@/utils/request'



// 查询医案列表
export function getRecordList(query) {
  return request({
    url: '/tcm/record/list',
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

// 新增病案
export function addRecord(query) {
  return request({
    url: '/tcm/record/create',
    method: 'post',
	data: query
  })
}

// 编辑病案
export function updateRecord(query) {
  return request({
    url: '/tcm/record/edit',
    method: 'put',
	data: query
  })
}

// 获取病案详情
export function getRecordDetail(query) {
  return request({
    url: '/tcm/record/details',
    method: 'get',
	params: query
  })
}

// 获取上一个下一个
export function getNextTreatment(query) {
  return request({
    url: '/tcm/treatment/offset',
    method: 'get',
  	params: query
  })
}

// 获取诊治记录详情
export function getTreatmentDetails(query) {
  return request({
    url: '/tcm/treatment/details',
    method: 'get',
  	params: query
  })
}


// 添加诊治
export function addTreatment(query) {
  return request({
    url: '/tcm/treatment/create',
    method: 'post',
	data: query
  })
}

// 编辑诊治
export function updateTreatment(query) {
  return request({
    url: '/tcm/treatment/update',
    method: 'put',
	data: query
  })
}


// 删除病案
export function deleteRecord(query) {
  return request({
    url: '/tcm/record/delete',
    method: 'post',
  	data: query
  })
}

