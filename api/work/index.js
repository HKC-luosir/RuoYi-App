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
export function getupBoxWork(data) {
    return request({
      url: '/wms/receiptOrder/upBoxWork',
      method: 'post',
      data:data
    })
}
// 执行入库完成操作
export function getdetailEndWork(data) {
  return request({
    url: '/wms/receiptOrder/detailEndWork',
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

// 获取仓库容器明细及所在库位明细和容器内物料明细-APP
export function getInfoByCodeApp(code) {
  return request({
    url: '/wms/box/getInfoByCode/'+code,
    method: 'get'
  })
}



// 通过出库单号获取出库单详细信息
export function getOutboundInfoByCode(code) {
  return request({
    url: '/wms/shipmentOrder/getInfoByCode/'+code,
    method: 'get'
  })
}
// 执行出库操作
export function getOutboundUpBoxWork(data) {
  return request({
    url: '/wms/shipmentOrder/downBoxWork',
    method: 'post',
    data:data
  })
}
// 执行出库完成操作
export function getOutboundDetailEndWork(data) {
  return request({
    url: '/wms/shipmentOrder/detailEndWork',
    method: 'post',
    data:data
  })
}

// 执行出库完成操作
export function getInventoryPage(query, pageReq) {
  return request({
    url: '/wms/item/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}


//盘库
export function addOrUpdateWmsInventoryCheck(data) {
  return request({
    url: '/wms/inventoryCheck/add-or-update',
    method: 'post',
    data: data
  })
}

