<template>
  <el-container class="main-container">
    <el-header class="main-header">
      <div class="logo">
        <el-icon :size="24"><School /></el-icon>
        <span class="logo-text">企业培训考试系统</span>
      </div>
      <el-menu mode="horizontal" :default-active="activeMenu" class="header-menu" router>
        <el-menu-item index="/courses">
          <el-icon><Reading /></el-icon>
          <span>课程列表</span>
        </el-menu-item>
        <el-menu-item index="/my-courses">
          <el-icon><Collection /></el-icon>
          <span>我的课程</span>
        </el-menu-item>
        <el-menu-item index="/exams">
          <el-icon><Document /></el-icon>
          <span>考试列表</span>
        </el-menu-item>
        <el-menu-item index="/my-exams">
          <el-icon><List /></el-icon>
          <span>我的考试</span>
        </el-menu-item>
      </el-menu>
      <div class="user-info">
        <el-dropdown trigger="click">
          <span class="username">
            <el-icon :size="18" style="margin-right: 5px;"><UserFilled /></el-icon>
            {{ userStore.userInfo?.realName || userStore.userInfo?.username }}
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="goToAdmin" v-if="userStore.isAdmin">
                <el-icon><Setting /></el-icon>
                管理后台
              </el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const goToAdmin = () => {
  router.push('/admin/dashboard')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.main-container {
  height: 100vh;
}

.main-header {
  display: flex;
  align-items: center;
  background: #24292e;
  color: #fff;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  margin-right: 30px;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  margin-left: 10px;
}

.header-menu {
  flex: 1;
  background: transparent;
  border-bottom: none;
}

.header-menu .el-menu-item {
  color: rgba(255, 255, 255, 0.7);
  border-bottom: none;
  height: 60px;
  line-height: 60px;
}

.header-menu .el-menu-item:hover,
.header-menu .el-menu-item.is-active {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
  border-bottom: none;
}

.user-info {
  margin-left: 20px;
}

.username {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.main-content {
  background: #f5f7fa;
  padding: 20px;
}
</style>
