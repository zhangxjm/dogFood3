<template>
  <el-config-provider :locale="zhCn">
    <div class="app-container">
      <el-header v-if="isLoggedIn" class="header">
        <div class="logo">Python全栈面试题库</div>
        <el-menu
          :default-active="activeMenu"
          class="menu"
          mode="horizontal"
          router
        >
          <el-menu-item index="/quiz">在线刷题</el-menu-item>
          <el-menu-item index="/favorites">错题收藏</el-menu-item>
          <el-menu-item index="/history">答题记录</el-menu-item>
          <el-menu-item index="/stats">成绩统计</el-menu-item>
          <el-menu-item index="/admin" v-if="isAdmin">题库管理</el-menu-item>
        </el-menu>
        <div class="user-info">
          <el-text>{{ username }}</el-text>
          <el-button type="text" @click="logout">退出</el-button>
        </div>
      </el-header>
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </el-config-provider>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const route = useRoute()
const router = useRouter()

const isLoggedIn = ref(false)
const username = ref('')
const isAdmin = ref(false)

const activeMenu = computed(() => route.path)

const checkLogin = () => {
  const user = localStorage.getItem('user')
  if (user) {
    const userData = JSON.parse(user)
    isLoggedIn.value = true
    username.value = userData.username
    isAdmin.value = userData.username === 'admin'
  } else {
    isLoggedIn.value = false
    username.value = ''
    isAdmin.value = false
  }
}

const logout = () => {
  localStorage.removeItem('user')
  checkLogin()
  router.push('/login')
}

watch(
  () => route.path,
  () => {
    checkLogin()
  },
  { immediate: true }
)
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.logo {
  font-size: 20px;
  font-weight: bold;
  color: white;
}

.menu {
  flex: 1;
  margin: 0 20px;
  background: transparent;
  border-bottom: none;
}

.menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.8);
  border-bottom: none;
}

.menu :deep(.el-menu-item:hover) {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.menu :deep(.el-menu-item.is-active) {
  color: white;
  border-bottom: 2px solid white;
  background: rgba(255, 255, 255, 0.15);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
  color: white;
}

.user-info .el-text {
  color: white;
}

.user-info .el-button {
  color: white;
}

.main-content {
  flex: 1;
  padding: 20px;
  background: #f5f7fa;
}
</style>
