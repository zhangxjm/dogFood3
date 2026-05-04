import { defineStore } from "pinia";
import { login, getUserInfo } from "@/api/auth";
import {
  getToken,
  setToken,
  removeToken,
  setUser,
  removeUser,
  clearAuth,
} from "@/utils/auth";

export const useUserStore = defineStore("user", {
  state: () => ({
    token: getToken(),
    userInfo: null,
    role: "",
  }),

  getters: {
    isAdmin: (state) => state.role === "admin",
    isResident: (state) => state.role === "resident",
    isVolunteer: (state) => state.role === "volunteer",
  },

  actions: {
    async login(loginForm) {
      const res = await login(loginForm);
      const { token, ...userInfo } = res.data;
      this.token = token;
      this.userInfo = userInfo;
      this.role = userInfo.role;
      setToken(token);
      setUser(userInfo);
      return res;
    },

    async getUserInfo() {
      const res = await getUserInfo();
      this.userInfo = res.data;
      this.role = res.data.role;
      return res;
    },

    logout() {
      clearAuth();
      this.token = "";
      this.userInfo = null;
      this.role = "";
    },
  },
});
