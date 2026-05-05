<template>
  <el-container class="main-container">
    <el-header class="main-header">
      <div class="header-left">
        <el-icon class="logo-icon"><Running /></el-icon>
        <span class="app-name">校园跑腿代办平台</span>
      </div>
      
      <el-menu 
        :default-active="activeMenu" 
        class="header-menu" 
        mode="horizontal"
        :ellipsis="false"
      >
        <el-menu-item index="/home" @click="router.push('/home')">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/orders" @click="router.push('/orders')">
          <el-icon><Document /></el-icon>
          <span>订单大厅</span>
        </el-menu-item>
        <el-menu-item index="/publish" @click="router.push('/publish')">
          <el-icon><Plus /></el-icon>
          <span>发布订单</span>
        </el-menu-item>
        <el-menu-item index="/my-orders" @click="router.push('/my-orders')">
          <el-icon><List /></el-icon>
          <span>我的订单</span>
        </el-menu-item>
        <el-menu-item index="/profile" @click="router.push('/profile')">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
        <el-menu-item 
          v-if="userStore.isAdmin" 
          index="/admin" 
          @click="router.push('/admin')"
        >
          <el-icon><Setting /></el-icon>
          <span>管理后台</span>
        </el-menu-item>
      </el-menu>
      
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" icon="UserFilled" />
            <span class="username">{{ userStore.user?.username }}</span>
            <el-icon><CaretBottom /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-main class="main-content">
      <slot />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/order')) return '/orders'
  return path
})

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
        ElMessage.success('已退出登录')
        router.push('/login')
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
.main-container {
  min-height: 100vh;
}

.main-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
  height: 60px !important;
}

.header-left {
  display: flex;
  align-items: center;
  margin-right: 30px;
}

.logo-icon {
  font-size: 28px;
  color: #409eff;
  margin-right: 8px;
}

.app-name {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.header-menu {
  flex: 1;
  border-bottom: none;
}

.header-menu :deep(.el-menu-item) {
  height: 60px;
  line-height: 60px;
}

.header-right {
  margin-left: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.username {
  margin: 0 8px;
  color: #303133;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
