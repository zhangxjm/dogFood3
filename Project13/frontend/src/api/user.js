import request from "@/utils/request";

export function login(data) {
  return request.post("/auth/login", data);
}

export function register(data) {
  return request.post("/auth/register", data);
}

export function getUserInfo() {
  return request.get("/user/info");
}

export function getUserPage(params) {
  return request.get("/user/page", { params });
}

export function updateUser(data) {
  return request.put("/user", data);
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`);
}
