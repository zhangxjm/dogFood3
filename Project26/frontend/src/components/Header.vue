<template>
  <header class="header">
    <div class="header-content">
      <router-link to="/" class="logo">
        <el-icon :size="24"><Location /></el-icon>
        露营预订平台
      </router-link>
      
      <nav class="nav">
        <router-link to="/campsites">营地列表</router-link>
        <router-link to="/equipment">装备租赁</router-link>
        <router-link v-if="userStore.isLoggedIn" to="/orders">我的订单</router-link>
        <router-link v-if="userStore.isAdmin" to="/admin/dashboard">管理后台</router-link>
      </nav>
      
      <div class="user-actions">
        <template v-if="userStore.isLoggedIn">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link" style="display: flex; align-items: center; gap: 8px; cursor: pointer;">
              <el-avatar :size="32">
                <img v-if="userStore.user?.avatar" :src="userStore.user.avatar" alt="avatar" />
                <el-icon v-else><User /></el-icon>
              </el-avatar>
              {{ userStore.user?.username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin">管理后台</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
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
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { Location, User, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const handleCommand = (command) => {
  switch (command) {
    case 'orders':
      router.push('/orders')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
}
</script>
