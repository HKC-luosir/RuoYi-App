import request from "@/utils/request";

// 查询容器管理列表
export function listContainer(query) {
  return request({
    url: "/system/container/list",
    method: "get",
    params: query,
  });
}

// 查询容器管理详细
export function getContainer(containerQr) {
  return request({
    url: "/system/container/" + containerQr,
    method: "get",
  });
}

// 新增容器管理
export function addContainer(data) {
  return request({
    url: "/system/container",
    method: "post",
    data: data,
  });
}

// 修改容器管理
export function updateContainer(data) {
  return request({
    url: "/system/container",
    method: "put",
    data: data,
  });
}

// 删除容器管理
export function delContainer(containerQr) {
  return request({
    url: "/system/container/" + containerQr,
    method: "delete",
  });
}
