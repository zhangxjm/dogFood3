<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="layout-aside">
      <div class="logo">
        <el-icon v-if="isCollapse" :size="30"><Van /></el-icon>
        <span v-else class="logo-text">公车调度系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        :router="true"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        
        <el-sub-menu v-if="hasMenu('vehicle')" index="vehicle">
          <template #title>
            <el-icon><Van /></el-icon>
            <span>车辆管理</span>
          </template>
          <el-menu-item index="/vehicle/list">车辆列表</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu v-if="hasMenu('dispatch')" index="dispatch">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>调度管理</span>
          </template>
          <el-menu-item index="/dispatch/my">我的申请</el-menu-item>
          <el-menu-item index="/dispatch/approve">待我审批</el-menu-item>
          <el-menu-item index="/dispatch/all">所有申请</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu v-if="hasMenu('usage')" index="usage">
          <template #title>
            <el-icon><List /></el-icon>
            <span>使用记录</span>
          </template>
          <el-menu-item index="/usage/list">使用记录列表</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu v-if="hasMenu('fuel')" index="fuel">
          <template #title>
            <el-icon><Coin /></el-icon>
            <span>油耗管理</span>
          </template>
          <el-menu-item index="/fuel/register">油耗登记</el-menu-item>
          <el-menu-item index="/fuel/list">油耗记录</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu v-if="hasMenu('maintenance')" index="maintenance">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>维保管理</span>
          </template>
          <el-menu-item index="/maintenance/list">维保记录</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu v-if="hasMenu('system')" index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">用户管理</el-menu-item>
          <el-menu-item index="/system/log">操作日志</el-menu-item>
        </el-sub-menu>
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
            <el-breadcrumb-item v-if="currentRoute.meta?.title">{{ currentRoute.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userStore.userInfo?.realName || userStore.userInfo?.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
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

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { 
  HomeFilled, Van, Document, List, Coin, Tools, Setting, User, 
  Fold, Expand 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const currentRoute = computed(() => route)

const activeMenu = computed(() => {
  return route.path
})

onMounted(() => {
  if (userStore.token && !userStore.userInfo) {
    userStore.getUserInfo()
  }
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const hasMenu = (menuCode) => {
  return userStore.menus.some(menu => menu.permissionCode === menuCode) || 
         userStore.roles.includes('ADMIN')
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: #304156;
  transition: width 0.3s;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5c;
}

.logo-text {
  margin-left: 10px;
}

.layout-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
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
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
}

.user-info .el-icon {
  margin-right: 5px;
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
