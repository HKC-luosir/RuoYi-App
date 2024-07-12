import request from "@/utils/request";

// 查询型号库列表
export function listModelLibrary(query) {
  return request({
    url: "/system/modelLibrary/list",
    method: "get",
    params: query,
  });
}
export function listBeforeModelLibrary(query) {
  return request({
    url: "/system/before-warehouse-setting/modelLibrary/list",
    method: "get",
    params: query,
  });
}
// 查询型号库详细
export function getModelLibrary(deviceModelId) {
  return request({
    url: "/system/modelLibrary/" + deviceModelId,
    method: "get",
  });
}

// 新增型号库
export function addModelLibrary(data) {
  return request({
    url: "/system/modelLibrary",
    method: "post",
    data: data,
  });
}

// 修改型号库
export function updateModelLibrary(data) {
  return request({
    url: "/system/modelLibrary",
    method: "put",
    data: data,
  });
}

// 删除型号库
export function delModelLibrary(deviceModelId) {
  return request({
    url: "/system/modelLibrary/" + deviceModelId,
    method: "delete",
  });
}
