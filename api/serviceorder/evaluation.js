import request from '@/utils/request'


// 查询服务评价详细
export function getServiceEvaluation(serviceOrderId) {
  return request({
    url: '/serviceorder/serviceEvaluation/' + serviceOrderId,
    method: 'get'
  })
}

// 新增服务评价
export function addServiceEvaluation(data) {
  return request({
    url: '/serviceorder/serviceEvaluation',
    method: 'post',
    data: data
  })
}