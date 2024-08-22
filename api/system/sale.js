import request from "@/utils/request";

// 查询销售单列表
export function listSale(query) {
  return request({
    url: "/system/sale/list",
    method: "get",
    params: query,
  });
}

// 查询销售单详细
export function getSale(saleId) {
  return request({
    url: "/system/sale/" + saleId,
    method: "get",
  });
}

// 新增销售单
export function addSale(data) {
  return request({
    url: "/system/sale",
    method: "post",
    data: data,
  });
}

// 修改销售单
export function updateSale(data) {
  return request({
    url: "/system/sale",
    method: "put",
    data: data,
  });
}

// 删除销售单
export function delSale(saleId) {
  return request({
    url: "/system/sale/" + saleId,
    method: "delete",
  });
}

// 获取单号
// 查询销售单详细
export function addSaleBase(data) {
  return request({
    url: "/system/sale/base",
    method: "post",
    params: data,
  });
}

// 查询销售单详细
export function getSaleFlow(saleId) {
  return request({
    url: "/system/sale/all/" + saleId,
    method: "get",
  });
}
