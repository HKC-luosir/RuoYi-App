import request from "@/utils/request";

// 查询设备详细配置列表
export function listDetailSo(query) {
  return request({
    url: "/system/detailSoSnap/list",
    method: "get",
    params: query,
  });
}

// 查询设备详细配置详细
export function getDetailSo(deviceQr) {
  return request({
    url: "/system/detailSoSnap/" + deviceQr,
    method: "get",
  });
}

// 新增设备详细配置
export function addDetailSo(data) {
  return request({
    url: "/system/detailSoSnap",
    method: "post",
    data: data,
  });
}

// 修改设备详细配置
export function updateDetailSo(data) {
  return request({
    url: "/system/detailSoSnap",
    method: "put",
    data: data,
  });
}

// 删除设备详细配置
export function delDetailSo(deviceQr) {
  return request({
    url: "/system/detailSoSnap/" + deviceQr,
    method: "delete",
  });
}

