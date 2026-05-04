<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="layout-aside">
      <div class="logo">
        <el-icon size="24"><Tools /></el-icon>
        <span>汽车维修保养管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <template #title>
            <el-icon><DataLine /></el-icon>
            <span>工作台</span>
          </template>
        </el-menu-item>
        
        <el-sub-menu index="vehicle">
          <template #title>
            <el-icon><Van /></el-icon>
            <span>车辆管理</span>
          </template>
          <el-menu-item index="/vehicle/owner">车主档案</el-menu-item>
          <el-menu-item index="/vehicle/list">车辆档案</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="brand">
          <template #title>
            <el-icon><Collection /></el-icon>
            <span>品牌管理</span>
          </template>
          <el-menu-item index="/brand/list">品牌列表</el-menu-item>
          <el-menu-item index="/brand/model">车型列表</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="parts">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>配件管理</span>
          </template>
          <el-menu-item index="/parts/category">配件分类</el-menu-item>
          <el-menu-item index="/parts/list">配件库存</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="repair">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>维修管理</span>
          </template>
          <el-menu-item index="/repair/item">维修项目</el-menu-item>
          <el-menu-item index="/repair/order">维修工单</el-menu-item>
          <el-menu-item index="/repair/record">维修记录</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="maintain">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>保养管理</span>
          </template>
          <el-menu-item index="/maintain/package">保养套餐</el-menu-item>
          <el-menu-item index="/maintain/reminder">保养提醒</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="employee" v-if="userStore.isAdmin()">
          <template #title>
            <el-icon><User /></el-icon>
            <span>员工管理</span>
          </template>
          <el-menu-item index="/employee/list">员工列表</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="log" v-if="userStore.isAdmin()">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>日志管理</span>
          </template>
          <el-menu-item index="/log/operation">操作日志</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              {{ userInfo?.empName }}
              <el-icon><ArrowDown /></el-icon>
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
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.getUserInfo())

const activeMenu = computed(() => route.path)

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched.map(item => ({
    path: item.path,
    title: item.meta.title
  }))
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
    })
  }
}
</script>

<style scoped>
.layout-container {
  height: 100%;
}

.layout-aside {
  background-color: #304156;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5b;
}

.logo span {
  margin-left: 8px;
}

.layout-header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #333;
}

.layout-main {
  background: #f0f2f5;
  padding: 20px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
