import request from "@/utils/request";

export function getConveniencePage(params) {
  return request({
    url: "/convenience/page",
    method: "get",
    params,
  });
}

export function getLatestConvenience(limit = 5) {
  return request({
    url: "/convenience/latest",
    method: "get",
    params: { limit },
  });
}

export function getConvenienceById(id) {
  return request({
    url: `/convenience/${id}`,
    method: "get",
  });
}

export function createConvenience(data) {
  return request({
    url: "/convenience",
    method: "post",
    data,
  });
}

export function updateConvenience(id, data) {
  return request({
    url: `/convenience/${id}`,
    method: "put",
    data,
  });
}

export function deleteConvenience(id) {
  return request({
    url: `/convenience/${id}`,
    method: "delete",
  });
}

export function publishConvenience(id) {
  return request({
    url: `/convenience/${id}/publish`,
    method: "put",
  });
}

export function offlineConvenience(id) {
  return request({
    url: `/convenience/${id}/offline`,
    method: "put",
  });
}
