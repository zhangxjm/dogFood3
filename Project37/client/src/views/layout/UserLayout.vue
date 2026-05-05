<template>
  <el-container class="user-layout">
    <el-header class="header">
      <div class="logo">
        <el-icon :size="24" color="#409eff"><ShoppingBag /></el-icon>
        <router-link to="/home" class="title">零食订阅平台</router-link>
      </div>
      <div class="nav">
        <router-link to="/home" class="nav-item">首页</router-link>
        <router-link to="/packages" class="nav-item">套餐列表</router-link>
        <router-link to="/user/profile" class="nav-item active">个人中心</router-link>
        <template v-if="userStore.isAdmin">
          <router-link to="/admin/dashboard" class="nav-item">管理后台</router-link>
        </template>
        <el-button type="text" @click="handleLogout" class="nav-item">退出登录</el-button>
      </div>
    </el-header>

    <el-container class="main-container">
      <el-aside width="200px" class="aside">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#fff"
          text-color="#606266"
          active-text-color="#409eff"
        >
          <el-menu-item index="/user/profile">
            <el-icon><User /></el-icon>
            <span>个人信息</span>
          </el-menu-item>
          <el-menu-item index="/user/subscriptions">
            <el-icon><Document /></el-icon>
            <span>我的订阅</span>
          </el-menu-item>
          <el-menu-item index="/user/orders">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.handleLogout()
    ElMessage.success('已退出登录')
    router.push('/home')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退出登录失败:', error)
    }
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo .title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  text-decoration: none;
}

.nav {
  display: flex;
  gap: 30px;
  align-items: center;
}

.nav-item {
  color: #606266;
  font-size: 16px;
  transition: color 0.3s;
  text-decoration: none;
}

.nav-item:hover, .nav-item.active {
  color: #409eff;
}

.main-container {
  max-width: 1200px;
  margin: 20px auto;
  flex-direction: row;
}

.aside {
  background-color: #fff;
  border-radius: 4px;
  margin-right: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.main {
  background-color: #fff;
  border-radius: 4px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.el-menu {
  border-right: none;
}
</style>
