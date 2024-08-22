import request from "@/utils/request";

// 查询销售出库单列表
export function listSaleIo(query) {
  return request({
    url: "/system/saleIo/list",
    method: "get",
    params: query,
  });
}

// 查询销售出库单详细
export function getSaleIo(orderSaleIoId) {
  return request({
    url: "/system/saleIo/" + orderSaleIoId,
    method: "get",
  });
}

// 新增销售出库单
export function addSaleIo(data) {
  return request({
    url: "/system/saleIo",
    method: "post",
    data: data,
  });
}

// 修改销售出库单
export function updateSaleIo(data) {
  return request({
    url: "/system/saleIo",
    method: "put",
    data: data,
  });
}

// 删除销售出库单
export function delSaleIo(orderSaleIoId) {
  return request({
    url: "/system/saleIo/" + orderSaleIoId,
    method: "delete",
  });
}
