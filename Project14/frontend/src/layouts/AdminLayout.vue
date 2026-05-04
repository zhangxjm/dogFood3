<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div style="padding: 20px; text-align: center; border-bottom: 1px solid rgba(255,255,255,0.1)">
        <h3 style="color: #fff; margin: 0">剧本杀管理系统</h3>
      </div>
      <el-menu
        class="nav-menu"
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>控制台</span>
        </el-menu-item>
        <el-sub-menu index="script-manage">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>剧本管理</span>
          </template>
          <el-menu-item index="/admin/categories">分类管理</el-menu-item>
          <el-menu-item index="/admin/tags">标签管理</el-menu-item>
          <el-menu-item index="/admin/scripts">剧本列表</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/admin/sessions">
          <el-icon><Calendar /></el-icon>
          <span>场次管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/rooms">
          <el-icon><OfficeBuilding /></el-icon>
          <span>包间管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/bookings">
          <el-icon><Ticket /></el-icon>
          <span>预约管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reviews">
          <el-icon><ChatDotRound /></el-icon>
          <span>评价管理</span>
        </el-menu-item>
      </el-menu>
    </aside>
    <div class="admin-main">
      <header class="admin-header">
        <div class="flex align-center" style="gap: 10px">
          <el-button text @click="goHome">
            <el-icon><ArrowLeft /></el-icon>
            返回前台
          </el-button>
        </div>
        <div class="flex align-center" style="gap: 20px">
          <el-dropdown @command="handleCommand">
            <div class="flex align-center cursor-pointer" style="gap: 10px">
              <el-avatar :size="32">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span>{{ userInfo?.nickname || userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const userInfo = computed(() => userStore.userInfo)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
      break
  }
}

const goHome = () => {
  router.push('/home')
}
</script>
