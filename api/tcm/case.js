import request from '@/utils/request'



// 查询医案列表
export function getCaseList(query) {
  return request({
    url: '/tcm/case/list',
    method: 'get',
	params: query
  })
}
