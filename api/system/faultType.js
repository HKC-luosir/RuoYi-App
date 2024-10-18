import request from "@/utils/request";

// 查询容器操作列表
export function listFaultType(query) {
  return request({
    url: "/system/faultType/list",
    method: "get",
    params: query,
  });
}