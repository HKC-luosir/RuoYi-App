import request from "@/utils/request";

// 批量修改移库设备
export function updateDetailRkSnapBatch(data) {
  return request({
    url: "/system/detailRkSnap/change_location",
    method: "put",
    data: data,
  });
}
