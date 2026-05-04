import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";
import { getToken, clearAuth } from "./auth";
import router from "@/router";

const request = axios.create({
  baseURL: "/api",
  timeout: 30000,
  headers: {
    "Content-Type": "application/json",
  },
});

request.interceptors.request.use(
  (config) => {
    const token = getToken();
    if (token) {
      config.headers["Authorization"] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  },
);

request.interceptors.response.use(
  (response) => {
    const res = response.data;
    if (res.code !== 200) {
      ElMessage.error(res.message || "请求失败");

      if (res.code === 401) {
        ElMessageBox.confirm("登录已过期，请重新登录", "提示", {
          confirmButtonText: "重新登录",
          cancelButtonText: "取消",
          type: "warning",
        }).then(() => {
          clearAuth();
          router.push("/login");
        });
      }
      return Promise.reject(new Error(res.message || "请求失败"));
    }
    return res;
  },
  (error) => {
    console.error("请求错误:", error);
    ElMessage.error(error.message || "网络错误");
    return Promise.reject(error);
  },
);

export default request;
