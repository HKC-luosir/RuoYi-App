import request from "@/utils/request";

// 查询销售出库设备列表
export function listSaleIoDevice(query) {
  return request({
    url: "/system/saleIoDevice/list",
    method: "get",
    params: query,
  });
}

// 查询销售出库设备详细
export function getSaleIoDevice(saleIoDeviceId) {
  return request({
    url: "/system/saleIoDevice/" + saleIoDeviceId,
    method: "get",
  });
}

// 新增销售出库设备
export function addSaleIoDevice(data) {
  return request({
    url: "/system/saleIoDevice",
    method: "post",
    data: data,
  });
}

// 修改销售出库设备
export function updateSaleIoDevice(data) {
  return request({
    url: "/system/saleIoDevice",
    method: "put",
    data: data,
  });
}

// 删除销售出库设备
export function delSaleIoDevice(saleIoDeviceId) {
  return request({
    url: "/system/saleIoDevice/" + saleIoDeviceId,
    method: "delete",
  });
}

// 批量新增销售出库设备
export function addSaleIoDeviceBatch(data) {
  return request({
    url: "/system/saleIoDevice/batch",
    method: "post",
    data: data,
  });
}

// 批量修改销售出库设备
export function updateSaleIoDeviceBatch(data) {
  return request({
    url: "/system/saleIoDevice/batch",
    method: "put",
    data: data,
  });
}
