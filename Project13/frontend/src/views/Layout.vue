<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="header-left">
        <router-link to="/" class="logo">
          <el-icon><Promotion /></el-icon>
          <span>旅游门票预约系统</span>
        </router-link>
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          mode="horizontal"
          router
        >
          <el-menu-item index="/attraction">
            <el-icon><Location /></el-icon>
            景点列表
          </el-menu-item>
          <el-menu-item v-if="userStore.isLoggedIn" index="/order">
            <el-icon><Ticket /></el-icon>
            我的订单
          </el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin/dashboard">
            <el-icon><Setting /></el-icon>
            管理后台
          </el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <template v-if="userStore.isLoggedIn">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{
                userStore.userInfo.realName || userStore.userInfo.username
              }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided
                  >退出登录</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link to="/login">
            <el-button type="primary">登录</el-button>
          </router-link>
          <router-link to="/register">
            <el-button>注册</el-button>
          </router-link>
        </template>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
    <el-footer class="footer">
      <p>旅游景区门票预约管理系统 ©2024 Created</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { useUserStore } from "@/stores/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const activeMenu = computed(() => {
  const path = route.path;
  if (path.startsWith("/admin")) return "/admin/dashboard";
  if (path.startsWith("/order")) return "/order";
  return "/attraction";
});

const handleCommand = (command) => {
  if (command === "logout") {
    userStore.logout();
    ElMessage.success("已退出登录");
    router.push("/login");
  } else if (command === "profile") {
    ElMessage.info("功能开发中");
  }
};
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px !important;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: #409eff;
  font-size: 18px;
  font-weight: bold;
  margin-right: 30px;
}

.logo .el-icon {
  font-size: 24px;
  margin-right: 8px;
}

.nav-menu {
  border-bottom: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.username {
  margin: 0 8px;
  color: #606266;
}

.main {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}

.footer {
  background-color: #fff;
  text-align: center;
  padding: 20px;
  color: #909399;
  height: 60px !important;
  line-height: 20px;
}
</style>
