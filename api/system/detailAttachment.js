import request from "@/utils/request";

// 查询配件列表
export function listDetailAttachment(query) {
  return request({
    url: "/system/detailAttachment/list",
    method: "get",
    params: query,
  });
}

// 查询配件详细
export function getDetailAttachment(id) {
  return request({
    url: "/system/detailAttachment/" + id,
    method: "get",
  });
}

// 新增配件
export function addDetailAttachment(data) {
  return request({
    url: "/system/detailAttachment",
    method: "post",
    data: data,
  });
}

// 修改配件
export function updateDetailAttachment(data) {
  return request({
    url: "/system/detailAttachment",
    method: "put",
    data: data,
  });
}

// 删除配件
export function delDetailAttachment(id) {
  return request({
    url: "/system/detailAttachment/" + id,
    method: "delete",
  });
}
