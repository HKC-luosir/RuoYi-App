import request from "@/utils/request";

// 查询设备详细配置列表
export function listDeviceDetailSnap(query) {
  return request({
    url: "/system/deviceDetailSnap/list",
    method: "get",
    params: query,
  });
}

// 查询设备详细配置详细
export function getDeviceDetailSnap(deviceQr) {
  return request({
    url: "/system/deviceDetailSnap/" + deviceQr,
    method: "get",
  });
}

// 新增设备详细配置
export function addDeviceDetailSnap(data) {
  return request({
    url: "/system/deviceDetailSnap",
    method: "post",
    data: data,
  });
}

// 新增设备待拆卸
export function addBeforeChaixie(data) {
  return request({
    url: "/system/deviceDetailSnap/addBeforeChaixie",
    method: "post",
    data: data,
  });
}


// 修改设备详细配置
export function updateDeviceDetailSnap(data) {
  return request({
    url: "/system/deviceDetailSnap",
    method: "put",
    data: data,
  });
}

// 删除设备详细配置
export function delDeviceDetailSnap(deviceQr) {
  return request({
    url: "/system/deviceDetailSnap/" + deviceQr,
    method: "delete",
  });
}