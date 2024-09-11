import request from "@/utils/request";

// 查询设备详细配置列表
export function listDetailEx(query) {
  return request({
    url: "/system/detailExSnap/list",
    method: "get",
    params: query,
  });
}

// 查询设备详细配置详细
export function getDetailEx(deviceQr) {
  return request({
    url: "/system/detailExSnap/" + deviceQr,
    method: "get",
  });
}

// 新增设备详细配置
export function addDetailEx(data) {
  return request({
    url: "/system/detailExSnap",
    method: "post",
    data: data,
  });
}
// 新增设备详细配置
export function addBeforeTest(data) {
  return request({
    url: "/system/detailExSnap/addBeforeTest",
    method: "post",
    data: data,
  });
}

// 修改设备详细配置
export function updateDetailEx(data) {
  return request({
    url: "/system/detailExSnap",
    method: "put",
    data: data,
  });
}

// 删除设备详细配置
export function delDetailEx(deviceQr) {
  return request({
    url: "/system/detailExSnap/" + deviceQr,
    method: "delete",
  });
}

// 设备数量
export function getStatistics(query) {
  return request({
    url: "/system/detail/statistics",
    method: "get",
	params: query,
  });
}