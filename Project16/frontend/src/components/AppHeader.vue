<template>
  <el-header class="app-header">
    <div class="header-content">
      <div class="logo">
        <router-link to="/home">
          <el-icon size="28"><Odometer /></el-icon>
          <span class="logo-text">诗词赏析平台</span>
        </router-link>
      </div>
      
      <div class="nav-menu">
        <router-link to="/home" class="nav-item">首页</router-link>
        <router-link to="/poetries" class="nav-item">诗词库</router-link>
        <router-link v-if="userStore.isLoggedIn" to="/submit" class="nav-item">我要投稿</router-link>
      </div>
      
      <div class="user-actions">
        <template v-if="userStore.isLoggedIn">
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" icon="User" />
              <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>
                  <router-link to="/user/profile">个人中心</router-link>
                </el-dropdown-item>
                <el-dropdown-item>
                  <router-link to="/user/submissions">我的投稿</router-link>
                </el-dropdown-item>
                <el-dropdown-item>
                  <router-link to="/user/favorites">我的收藏</router-link>
                </el-dropdown-item>
                <el-dropdown-item divided v-if="userStore.isAdmin">
                  <router-link to="/admin/submissions">管理后台</router-link>
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link to="/login" class="btn-login">登录</router-link>
          <router-link to="/register" class="btn-register">注册</router-link>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/home')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  height: 60px !important;
  padding: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
  }
  
  .logo {
    a {
      display: flex;
      align-items: center;
      gap: 10px;
      color: #fff;
      text-decoration: none;
      
      .logo-text {
        font-size: 20px;
        font-weight: bold;
      }
    }
  }
  
  .nav-menu {
    display: flex;
    gap: 30px;
    
    .nav-item {
      color: rgba(255, 255, 255, 0.9);
      text-decoration: none;
      font-size: 15px;
      transition: color 0.3s;
      
      &:hover, &.router-link-active {
        color: #fff;
      }
    }
  }
  
  .user-actions {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .btn-login, .btn-register {
      padding: 6px 16px;
      border-radius: 4px;
      font-size: 14px;
      text-decoration: none;
      transition: all 0.3s;
    }
    
    .btn-login {
      color: #fff;
      border: 1px solid rgba(255, 255, 255, 0.5);
      
      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }
    }
    
    .btn-register {
      background: #fff;
      color: #667eea;
      
      &:hover {
        background: rgba(255, 255, 255, 0.9);
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      color: #fff;
      
      .username {
        font-size: 14px;
      }
    }
  }
}
</style>
