import request from '@/utils/request'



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