import upload from '@/utils/upload'
import request from '@/utils/request'

// 获取入库单详细信息
export function getreceiptOrder(id) {
    return request({
      url: '/wms/receiptOrder/'+id,
      method: 'get'
    })
}
  
// 修改入库单
export function updateReceiptOrder(data) {
return request({
    url: '/wms/receiptOrder',
    method: 'put',
    data: data
})
}

// 执行入库操作
export function getupBoxWork(id) {
    return request({
      url: '/wms/receiptOrder/upBoxWork',
      method: 'post',
      data:data
    })
}

// 通过入库单号获取入库单详细信息
export function getInfoByCode(code) {
    return request({
      url: '/wms/receiptOrder/getInfoByCode/'+code,
      method: 'get'
    })
}


// 通过获取状态
/***
 * wms_receipt_type 入库类型
 * wms_receipt_status入库状态
 * wms_shipment_type 出库类型 
 * wms_shipment_status 出库状态
 * ***/
export function getdictType(code) {
    return request({
      url: '/system/dict/data/type/'+code,
      method: 'get'
    })
}

