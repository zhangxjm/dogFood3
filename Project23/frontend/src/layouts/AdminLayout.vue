<template>
  <el-container class="admin-container">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-logo">
        <el-icon :size="28"><School /></el-icon>
        <span class="admin-logo-text">培训考试管理</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="admin-menu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/course-categories">
          <el-icon><FolderOpened /></el-icon>
          <span>课程分类</span>
        </el-menu-item>
        <el-menu-item index="/admin/courses">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/questions">
          <el-icon><EditPen /></el-icon>
          <span>题库管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/exam-papers">
          <el-icon><Document /></el-icon>
          <span>试卷管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/exam-records">
          <el-icon><List /></el-icon>
          <span>考试记录</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <div class="bread-crumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>
              <router-link to="/">首页</router-link>
            </el-breadcrumb-item>
            <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-button type="primary" text @click="goToFront">
            <el-icon><Monitor /></el-icon>
            前台页面
          </el-button>
          <el-dropdown trigger="click">
            <span class="username">
              <el-icon :size="18" style="margin-right: 5px;"><UserFilled /></el-icon>
              {{ userStore.userInfo?.realName || userStore.userInfo?.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="admin-content">
        <router-view />
      </el-main>
    </el-container>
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

const pageTitle = computed(() => {
  const titles = {
    '/admin/dashboard': '数据概览',
    '/admin/users': '用户管理',
    '/admin/course-categories': '课程分类',
    '/admin/courses': '课程管理',
    '/admin/questions': '题库管理',
    '/admin/exam-papers': '试卷管理',
    '/admin/exam-records': '考试记录'
  }
  return titles[route.path] || route.meta.title || ''
})

const goToFront = () => {
  router.push('/courses')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-container {
  height: 100vh;
}

.admin-aside {
  background: #304156;
}

.admin-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #263445;
  color: #fff;
}

.admin-logo-text {
  font-size: 16px;
  font-weight: bold;
  margin-left: 10px;
}

.admin-menu {
  border-right: none;
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 20px;
}

.bread-crumb {
  color: #97a8be;
}

.bread-crumb a {
  color: #97a8be;
  text-decoration: none;
}

.header-right {
  display: flex;
  align-items: center;
}

.username {
  cursor: pointer;
  display: flex;
  align-items: center;
  margin-left: 20px;
}

.admin-content {
  background: #f0f2f5;
}
</style>
