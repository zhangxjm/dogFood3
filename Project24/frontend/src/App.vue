<template>
  <el-config-provider :locale="zhCn">
    <div class="app-container">
      <el-header class="header">
        <div class="logo" @click="router.push('/')">
          <el-icon :size="32"><House /></el-icon>
          <span class="logo-text">民宿短租</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          background-color="transparent"
          text-color="#333"
          active-text-color="#409eff"
          router
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/properties">房源列表</el-menu-item>
          <template v-if="userStore.isLoggedIn">
            <el-menu-item index="/bookings/my">我的预订</el-menu-item>
            <el-menu-item index="/favorites">我的收藏</el-menu-item>
            <el-menu-item v-if="userStore.user?.role === 'host'" index="/host/properties">房东后台</el-menu-item>
          </template>
        </el-menu>
        
        <div class="user-section">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-name">
                <el-avatar :size="32" class="avatar">
                  {{ userStore.user?.username?.charAt(0)?.toUpperCase() }}
                </el-avatar>
                {{ userStore.user?.username }}
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="showLogin = true">登录</el-button>
            <el-button @click="showRegister = true">注册</el-button>
          </template>
        </div>
      </el-header>
      
      <main class="main-content">
        <router-view />
      </main>
      
      <el-footer class="footer">
        <p>© 2024 民宿短租预订系统 - 让旅行更有家的感觉</p>
      </el-footer>
      
      <LoginDialog v-model="showLogin" @success="onLoginSuccess" />
      <RegisterDialog v-model="showRegister" @success="onRegisterSuccess" />
    </div>
  </el-config-provider>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './stores/user'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { House } from '@element-plus/icons-vue'
import LoginDialog from './components/LoginDialog.vue'
import RegisterDialog from './components/RegisterDialog.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const showLogin = ref(false)
const showRegister = ref(false)

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

const onLoginSuccess = () => {
  showLogin.value = false
}

const onRegisterSuccess = () => {
  showRegister.value = false
  showLogin.value = true
}

onMounted(() => {
  userStore.initAuth()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f5f5;
}

.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  margin-left: 8px;
  background: linear-gradient(135deg, #409eff, #67c23a);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.avatar {
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: #fff;
}

.main-content {
  flex: 1;
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.footer {
  background-color: #303133;
  color: #909399;
  text-align: center;
  padding: 20px 0;
  margin-top: auto;
}

.el-menu--horizontal {
  border-bottom: none !important;
}

.el-menu--horizontal > .el-menu-item {
  border-bottom: none !important;
}
</style>
