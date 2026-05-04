import request from "@/utils/request";

export function getActivityPage(params) {
  return request({
    url: "/activity/page",
    method: "get",
    params,
  });
}

export function getUpcomingActivities(limit = 5) {
  return request({
    url: "/activity/upcoming",
    method: "get",
    params: { limit },
  });
}

export function getActivityById(id) {
  return request({
    url: `/activity/${id}`,
    method: "get",
  });
}

export function createActivity(data) {
  return request({
    url: "/activity",
    method: "post",
    data,
  });
}

export function updateActivity(id, data) {
  return request({
    url: `/activity/${id}`,
    method: "put",
    data,
  });
}

export function deleteActivity(id) {
  return request({
    url: `/activity/${id}`,
    method: "delete",
  });
}

export function publishActivity(id) {
  return request({
    url: `/activity/${id}/publish`,
    method: "put",
  });
}

export function auditActivity(id, status, remark) {
  return request({
    url: `/activity/${id}/audit`,
    method: "put",
    params: { id, status, remark },
  });
}

export function registerActivity(id, numberOfPeople) {
  return request({
    url: `/activity/${id}/register`,
    method: "post",
    params: { numberOfPeople },
  });
}

export function cancelRegistration(id) {
  return request({
    url: `/activity/${id}/register`,
    method: "delete",
  });
}

export function getActivityRegistrations(id) {
  return request({
    url: `/activity/${id}/registrations`,
    method: "get",
  });
}

export function getMyRegistration(id) {
  return request({
    url: `/activity/${id}/my-registration`,
    method: "get",
  });
}
