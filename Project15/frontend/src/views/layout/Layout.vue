<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <el-icon :size="32" color="#fff">
          <School />
        </el-icon>
        <span v-show="!isCollapse" class="logo-text">幼儿园管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="linear-gradient(180deg, #6c5ce7, #a29bfe)"
        text-color="#fff"
        active-text-color="#ffeaa7"
        class="side-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>

        <el-sub-menu v-if="userStore.role === 0" index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/user">用户管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu v-if="userStore.role !== 2" index="school">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>校园管理</span>
          </template>
          <el-menu-item index="/class">班级管理</el-menu-item>
          <el-menu-item index="/child">幼儿档案</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="notify">
          <template #title>
            <el-icon><Bell /></el-icon>
            <span>信息通知</span>
          </template>
          <el-menu-item index="/notice">校园通知</el-menu-item>
          <el-menu-item index="/recipe">每日食谱</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="activity">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>教学活动</span>
          </template>
          <el-menu-item index="/growth">成长动态</el-menu-item>
          <el-menu-item index="/homework">作业管理</el-menu-item>
          <el-menu-item index="/activity">亲子活动</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/leave">
          <el-icon><EditPen /></el-icon>
          <template #title>请假管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle !== '首页'">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="36" class="user-avatar">
                {{ userStore.realName?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.realName }}</span>
              <el-tag :type="roleTagType" size="small" class="role-tag">
                {{ userStore.getRoleName() }}
              </el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import {
  School,
  HomeFilled,
  Setting,
  OfficeBuilding,
  Bell,
  Calendar,
  EditPen,
  Fold,
  Expand
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const activeMenu = ref(route.path)

const currentTitle = computed(() => {
  return (route.meta?.title as string) || '首页'
})

const roleTagType = computed(() => {
  switch (userStore.role) {
    case 0:
      return 'danger'
    case 1:
      return 'primary'
    default:
      return 'success'
  }
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
      .then(() => {
        userStore.logout()
        router.push('/login')
        ElMessage.success('退出成功')
      })
      .catch(() => {})
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background: linear-gradient(180deg, #6c5ce7, #a29bfe);
  transition: width 0.3s;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-text {
  margin-left: 10px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}

.side-menu {
  border-right: none;
  background: transparent !important;
}

.layout-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-icon {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
  color: #666;
  transition: color 0.3s;
}

.collapse-icon:hover {
  color: #6c5ce7;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.user-avatar {
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  font-weight: 600;
}

.user-name {
  margin: 0 10px;
  color: #333;
}

.role-tag {
  margin-left: 5px;
}

.layout-main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>