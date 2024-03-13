import request from "@/utils/request";

// 查询评论列表
export function listOrderReply(query) {
  return request({
    url: "/system/orderReply/list",
    method: "get",
    params: query,
  });
}

// 查询评论详细
export function getOrderReply(workOrderReplyId) {
  return request({
    url: "/system/orderReply/" + workOrderReplyId,
    method: "get",
  });
}

// 新增评论
export function addOrderReply(data) {
  return request({
    url: "/system/orderReply",
    method: "post",
    data: data,
  });
}

// 修改评论
export function updateOrderReply(data) {
  return request({
    url: "/system/orderReply",
    method: "put",
    data: data,
  });
}

// 删除评论
export function delOrderReply(workOrderReplyId) {
  return request({
    url: "/system/orderReply/" + workOrderReplyId,
    method: "delete",
  });
}
