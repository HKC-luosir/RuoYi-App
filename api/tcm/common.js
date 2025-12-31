import request from '@/utils/request'

// 删除文件
export function deleteFile(query) {
  return request({
    url: '/tcm/common/files/remove',
    method: 'post',
  	data: query
  })
}