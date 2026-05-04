import { defineStore } from "pinia";
import { login, register, getUserInfo } from "@/api/user";

export const useUserStore = defineStore("user", {
  state: () => ({
    token: localStorage.getItem("token") || "",
    userInfo: JSON.parse(localStorage.getItem("user") || "{}"),
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => {
      return state.userInfo.roles?.includes("ADMIN");
    },
  },

  actions: {
    async login(loginForm) {
      const res = await login(loginForm);
      this.token = res.data.token;
      this.userInfo = res.data.user;
      localStorage.setItem("token", res.data.token);
      localStorage.setItem("user", JSON.stringify(res.data.user));
      return res;
    },

    async register(registerForm) {
      return await register(registerForm);
    },

    async fetchUserInfo() {
      const res = await getUserInfo();
      this.userInfo = res.data;
      localStorage.setItem("user", JSON.stringify(res.data));
      return res;
    },

    logout() {
      this.token = "";
      this.userInfo = {};
      localStorage.removeItem("token");
      localStorage.removeItem("user");
    },
  },
});
