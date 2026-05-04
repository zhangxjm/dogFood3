import axios from "axios";
import { ElMessage } from "element-plus";
import router from "../router";

const api = axios.create({
  baseURL: "/api",
  timeout: 10000,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error("请先登录");
          localStorage.removeItem("user");
          router.push("/login");
          break;
        case 400:
          ElMessage.error(error.response.data?.error || "请求错误");
          break;
        case 404:
          ElMessage.error("资源不存在");
          break;
        case 500:
          ElMessage.error("服务器错误");
          break;
        default:
          ElMessage.error(error.response.data?.error || "请求失败");
      }
    } else {
      ElMessage.error("网络错误，请检查网络连接");
    }
    return Promise.reject(error);
  },
);

export const authApi = {
  login: (username, password) =>
    api.post("/auth/login", { username, password }),
  register: (username, password) =>
    api.post("/auth/register", { username, password }),
  logout: () => api.post("/auth/logout"),
  getCurrentUser: () => api.get("/auth/me"),
};

export const transactionApi = {
  getList: (params) => api.get("/transactions/", { params }),
  getById: (id) => api.get(`/transactions/${id}`),
  create: (data) => api.post("/transactions/", data),
  update: (id, data) => api.put(`/transactions/${id}`, data),
  delete: (id) => api.delete(`/transactions/${id}`),
  getSummary: (params) => api.get("/transactions/stats/summary", { params }),
};

export const categoryApi = {
  getList: (params) => api.get("/categories/", { params }),
  getById: (id) => api.get(`/categories/${id}`),
  create: (data) => api.post("/categories/", data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  delete: (id) => api.delete(`/categories/${id}`),
};

export const budgetApi = {
  getList: (params) => api.get("/budgets/", { params }),
  getById: (id) => api.get(`/budgets/${id}`),
  create: (data) => api.post("/budgets/", data),
  update: (id, data) => api.put(`/budgets/${id}`, data),
  delete: (id) => api.delete(`/budgets/${id}`),
  checkOverbudget: () => api.get("/budgets/check-overbudget"),
};

export const reportApi = {
  getMonthlySummary: (params) =>
    api.get("/reports/monthly-summary", { params }),
  getYearlySummary: (params) => api.get("/reports/yearly-summary", { params }),
  getRecentTransactions: (params) =>
    api.get("/reports/recent-transactions", { params }),
};

export default api;
