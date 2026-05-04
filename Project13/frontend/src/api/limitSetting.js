import request from "@/utils/request";

export function getLimitSetting(attractionId) {
  return request.get(`/limit-setting/${attractionId}`);
}

export function updateLimitSetting(data) {
  return request.put("/limit-setting", data);
}

export function getDailyQuotaList(params) {
  return request.get("/limit-setting/daily-quota", { params });
}
