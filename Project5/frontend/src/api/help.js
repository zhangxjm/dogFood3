import request from "@/utils/request";

export function getHelpPage(params) {
  return request({
    url: "/help/page",
    method: "get",
    params,
  });
}

export function getLatestHelp(limit = 5) {
  return request({
    url: "/help/latest",
    method: "get",
    params: { limit },
  });
}

export function getHelpById(id) {
  return request({
    url: `/help/${id}`,
    method: "get",
  });
}

export function createHelp(data) {
  return request({
    url: "/help",
    method: "post",
    data,
  });
}

export function updateHelp(id, data) {
  return request({
    url: `/help/${id}`,
    method: "put",
    data,
  });
}

export function deleteHelp(id) {
  return request({
    url: `/help/${id}`,
    method: "delete",
  });
}

export function acceptHelp(id) {
  return request({
    url: `/help/${id}/accept`,
    method: "put",
  });
}

export function completeHelp(id, rating, comment) {
  return request({
    url: `/help/${id}/complete`,
    method: "put",
    params: { rating, comment },
  });
}

export function cancelHelp(id) {
  return request({
    url: `/help/${id}/cancel`,
    method: "put",
  });
}
