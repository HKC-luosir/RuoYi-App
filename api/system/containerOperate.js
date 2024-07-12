import request from "@/utils/request";

// 查询容器操作列表
export function listContainerOperate(query) {
  return request({
    url: "/system/containerOperate/list",
    method: "get",
    params: query,
  });
}

// 查询容器操作详细
export function getContainerOperate(operateId) {
  return request({
    url: "/system/containerOperate/" + operateId,
    method: "get",
  });
}

// 新增容器操作
export function addContainerOperate(data) {
  return request({
    url: "/system/containerOperate",
    method: "post",
    data: data,
  });
}

// 修改容器操作
export function updateContainerOperate(data) {
  return request({
    url: "/system/containerOperate",
    method: "put",
    data: data,
  });
}
// 删除容器操作
export function delContainerOperate(operateId) {
  return request({
    url: "/system/containerOperate/" + operateId,
    method: "delete",
  });
}

// 批量新增
export function addContainerOperateBatch(data) {
  return request({
    url: "/system/containerOperate/batch",
    method: "post",
    data: data,
  });
}

export function updateContainerOperateBatch(data) {
  return request({
    url: "/system/containerOperate/batch",
    method: "put",
    data: data,
  });
}
// 查询容器操作汇总详细
export function listContainerOperateStock(query) {
  return request({
    url: "/system/containerOperate/stockList",
    method: "get",
    params: query,
  });
}
export function updateContainerOperateStock(data) {
  return request({
    url: "/system/containerOperate/update",
    method: "put",
    data: data,
  });
}
export function delContainerOperateStockBatch(data) {
  return request({
    url: "/system/containerOperate/deleteBatch",
    method: "delete",
    data: data,
  });
}
