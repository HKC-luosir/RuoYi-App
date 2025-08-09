import request from '@/utils/request'



// 查询就诊人列表
export function getPatientList(query) {
  return request({
    url: '/tcm/patient/list',
    method: 'get',
	params: query
  })
}


// 查询就诊人详情
export function getPatientDetails(id) {
  return request({
    url: '/tcm/patient/details',
    method: 'get',
	params:{"patientId":id}
  })
}

// 创建就诊人
export function createPatient(patientObj) {
  return request({
    url: '/tcm/patient/create',
    method: 'post',
	data:patientObj
  })
}

// 修改就诊人
export function editPatient(patientObj) {
  return request({
    url: '/tcm/patient/edit',
    method: 'put',
	data:patientObj
  })
}

// 删除就诊人
export function deletePatients(ids) {
  return request({
    url: '/tcm/patient/delete',
    method: 'post',
	data:[...ids]
  })
}