import { defineStore } from "pinia";
import { ref, computed } from "vue";
import { authApi } from "../api";

export const useAuthStore = defineStore("auth", () => {
  const user = ref(null);
  const isLoggedIn = computed(() => user.value !== null);

  async function login(username, password) {
    const response = await authApi.login(username, password);
    user.value = response.data.user;
    localStorage.setItem("user", JSON.stringify(response.data.user));
    return response;
  }

  async function register(username, password) {
    return await authApi.register(username, password);
  }

  async function logout() {
    try {
      await authApi.logout();
    } catch (e) {
      console.error("Logout error:", e);
    }
    user.value = null;
    localStorage.removeItem("user");
  }

  function checkAuth() {
    const storedUser = localStorage.getItem("user");
    if (storedUser) {
      user.value = JSON.parse(storedUser);
    }
  }

  return {
    user,
    isLoggedIn,
    login,
    register,
    logout,
    checkAuth,
  };
});
