import request from "@/utils/request";

// 查询复检故障设备列表
export function listDoubleDevice(query) {
  return request({
    url: "/system/doubleDevice/list",
    method: "get",
    params: query,
  });
}

// 查询复检故障设备详细
export function getDoubleDevice(id) {
  return request({
    url: "/system/doubleDevice/" + id,
    method: "get",
  });
}

// 新增复检故障设备
export function addDoubleDevice(data) {
  return request({
    url: "/system/doubleDevice",
    method: "post",
    data: data,
  });
}

// 修改复检故障设备
export function updateDoubleDevice(data) {
  return request({
    url: "/system/doubleDevice",
    method: "put",
    data: data,
  });
}

// 删除复检故障设备
export function delDoubleDevice(id) {
  return request({
    url: "/system/doubleDevice/" + id,
    method: "delete",
  });
}
