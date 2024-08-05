import request from "@/utils/request";

// 查询仓库货位模块列表
export function listLocation(query) {
  return request({
    url: "/system/location/list",
    method: "get",
    params: query,
  });
}
// 查询仓库货位模块列表
export function listSnapLocation(query) {
  return request({
    url: "/system/locationSnap/list",
    method: "get",
    params: query,
  });
}

// 查询仓库货位模块详细
export function getLocation(id) {
  return request({
    url: "/system/location/" + id,
    method: "get",
  });
}

// 新增仓库货位模块
export function addLocation(data) {
  return request({
    url: "/system/location",
    method: "post",
    data: data,
  });
}

// 修改仓库货位模块
export function updateLocation(data) {
  return request({
    url: "/system/location",
    method: "put",
    data: data,
  });
}

// 删除仓库货位模块
export function delLocation(id) {
  return request({
    url: "/system/location/" + id,
    method: "delete",
  });
}
