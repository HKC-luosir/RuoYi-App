import request from "@/utils/request";

// 查询设备详细配置列表
export function listDetail(query) {
  return request({
    url: "/system/detail/list",
    method: "get",
    params: query,
  });
}

// 查询设备详细配置详细
export function getDetail(deviceQr) {
  return request({
    url: "/system/detail/" + deviceQr,
    method: "get",
  });
}

// 新增设备详细配置
export function addDetail(data) {
  return request({
    url: "/system/detail",
    method: "post",
    data: data,
  });
}

// 修改设备详细配置
export function updateDetail(data) {
  return request({
    url: "/system/detail",
    method: "put",
    data: data,
  });
}

// 删除设备详细配置
export function delDetail(deviceQr) {
  return request({
    url: "/system/detail/" + deviceQr,
    method: "delete",
  });
}
// 查设备全数据设备详细配置
export function allDetail(deviceQr) {
  return request({
    url: "/system/detail/allData?deviceQr=" + deviceQr,
    method: "get",
  });
}

export function listDetailWhSnap(query) {
  return request({
    url: "/system/detailWhSnap/list",
    method: "get",
    params: query,
  });
}

export function updateDetailWhSnap(data) {
  return request({
    url: "/system/detailWhSnap",
    method: "put",
    data: data,
  });
}

// 删除设备详细配置
export function getStatistics(query) {
  return request({
    url: "/system/detail/statistics",
    method: "get",
	params: query,
  });
}