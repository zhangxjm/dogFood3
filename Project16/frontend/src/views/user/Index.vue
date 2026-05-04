<template>
  <el-container class="user-container">
    <AppHeader />
    <el-main class="user-main">
      <div class="page-container">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="sidebar-card">
              <div class="user-info">
                <el-avatar :size="80" icon="User" />
                <div class="name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</div>
                <div class="username">@{{ userStore.userInfo?.username }}</div>
              </div>
              <el-menu
                :default-active="activeMenu"
                router
                background-color="#fff"
                text-color="#303133"
                active-text-color="#409eff"
              >
                <el-menu-item index="/user/profile">
                  <el-icon><User /></el-icon>
                  <span>个人信息</span>
                </el-menu-item>
                <el-menu-item index="/user/submissions">
                  <el-icon><EditPen /></el-icon>
                  <span>我的投稿</span>
                </el-menu-item>
                <el-menu-item index="/user/favorites">
                  <el-icon><Collection /></el-icon>
                  <span>我的收藏</span>
                </el-menu-item>
              </el-menu>
            </el-card>
          </el-col>
          
          <el-col :span="18">
            <router-view />
          </el-col>
        </el-row>
      </div>
    </el-main>
    <AppFooter />
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
</script>

<style lang="scss" scoped>
.user-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.user-main {
  flex: 1;
}

.sidebar-card {
  .user-info {
    text-align: center;
    padding: 20px 0;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 15px;
    
    .name {
      font-size: 18px;
      font-weight: bold;
      margin-top: 15px;
      color: #303133;
    }
    
    .username {
      font-size: 14px;
      color: #909399;
      margin-top: 5px;
    }
  }
  
  .el-menu {
    border-right: none;
  }
}
</style>
