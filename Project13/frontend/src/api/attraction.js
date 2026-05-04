import request from "@/utils/request";

export function getAttractionList() {
  return request.get("/attraction/list");
}

export function getAttractionDetail(id) {
  return request.get(`/attraction/detail/${id}`);
}

export function getAttractionPage(params) {
  return request.get("/attraction/page", { params });
}

export function createAttraction(data) {
  return request.post("/attraction", data);
}

export function updateAttraction(data) {
  return request.put("/attraction", data);
}

export function deleteAttraction(id) {
  return request.delete(`/attraction/${id}`);
}
