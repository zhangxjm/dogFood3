import request from "@/utils/request";

export function getNoticePage(params) {
  return request({
    url: "/notice/page",
    method: "get",
    params,
  });
}

export function getLatestNotices(limit = 5) {
  return request({
    url: "/notice/latest",
    method: "get",
    params: { limit },
  });
}

export function getNoticeById(id) {
  return request({
    url: `/notice/${id}`,
    method: "get",
  });
}

export function createNotice(data) {
  return request({
    url: "/notice",
    method: "post",
    data,
  });
}

export function updateNotice(id, data) {
  return request({
    url: `/notice/${id}`,
    method: "put",
    data,
  });
}

export function deleteNotice(id) {
  return request({
    url: `/notice/${id}`,
    method: "delete",
  });
}

export function publishNotice(id) {
  return request({
    url: `/notice/${id}/publish`,
    method: "put",
  });
}

export function offlineNotice(id) {
  return request({
    url: `/notice/${id}/offline`,
    method: "put",
  });
}

export function updateNoticeTop(id, isTop) {
  return request({
    url: `/notice/${id}/top`,
    method: "put",
    params: { isTop },
  });
}
