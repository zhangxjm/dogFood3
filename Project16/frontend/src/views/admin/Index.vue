<template>
  <el-container class="admin-container">
    <el-aside width="200px" class="admin-aside">
      <div class="logo">
        <el-icon><EditPen /></el-icon>
        <span>诗词管理后台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/admin/submissions">
          <el-icon><Document /></el-icon>
          <span>投稿审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/dynasties">
          <el-icon><Collection /></el-icon>
          <span>朝代管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/authors">
          <el-icon><User /></el-icon>
          <span>作者管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Tickets /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><Avatar /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }"
              >首页</el-breadcrumb-item
            >
            <el-breadcrumb-item>{{ breadcrumbTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="User" />
              <span class="username">{{ userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="home">返回首页</el-dropdown-item>
                <el-dropdown-item command="logout" divided
                  >退出登录</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessageBox } from "element-plus";
import { useUserStore } from "@/store/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const activeMenu = computed(() => route.path);

const breadcrumbTitle = computed(() => {
  const titleMap = {
    "/admin/submissions": "投稿审核",
    "/admin/dynasties": "朝代管理",
    "/admin/authors": "作者管理",
    "/admin/categories": "分类管理",
    "/admin/users": "用户管理",
    "/admin/comments": "评论管理",
  };
  return titleMap[route.path] || "管理后台";
});

const handleCommand = (command) => {
  switch (command) {
    case "profile":
      router.push("/user/profile");
      break;
    case "home":
      router.push("/home");
      break;
    case "logout":
      ElMessageBox.confirm("确定要退出登录吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(async () => {
          userStore.logout();
          router.push("/login");
        })
        .catch(() => {});
      break;
  }
};
</script>

<style lang="scss" scoped>
.admin-container {
  height: 100vh;

  .admin-aside {
    background-color: #304156;

    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      color: #fff;
      font-size: 16px;
      font-weight: bold;
      border-bottom: 1px solid #1f2d3d;

      .el-icon {
        font-size: 24px;
      }
    }

    .el-menu {
      border-right: none;

      .el-menu-item {
        height: 50px;
        line-height: 50px;

        &.is-active {
          background-color: #263445;
        }

        &:hover {
          background-color: #263445;
        }
      }
    }
  }

  .admin-header {
    background-color: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .admin-main {
    background-color: #f0f2f5;
    padding: 20px;
  }
}
</style>
