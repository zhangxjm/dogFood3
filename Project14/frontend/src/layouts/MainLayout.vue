<template>
  <div class="main-layout">
    <header class="main-header">
      <div class="container flex-between" style="height: 100%">
        <div class="flex align-center" style="gap: 30px">
          <router-link to="/home" class="flex align-center" style="gap: 10px">
            <el-icon :size="32" color="#409eff"><Game /></el-icon>
            <span style="font-size: 20px; font-weight: bold; color: #333">剧本杀预约系统</span>
          </router-link>
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            background-color="#fff"
            text-color="#333"
            active-text-color="#409eff"
            style="border-bottom: none"
          >
            <el-menu-item index="/home">
              <router-link to="/home">首页</router-link>
            </el-menu-item>
            <el-menu-item index="/scripts">
              <router-link to="/scripts">剧本列表</router-link>
            </el-menu-item>
            <el-menu-item index="/sessions">
              <router-link to="/sessions">场次列表</router-link>
            </el-menu-item>
            <el-menu-item index="/rooms">
              <router-link to="/rooms">包间展示</router-link>
            </el-menu-item>
          </el-menu>
        </div>
        <div class="flex align-center" style="gap: 20px">
          <template v-if="isAuthenticated">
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
                  <el-dropdown-item command="my-bookings">
                    <el-icon><Ticket /></el-icon>
                    我的预约
                  </el-dropdown-item>
                  <el-dropdown-item command="my-sessions">
                    <el-icon><Calendar /></el-icon>
                    我的场次
                  </el-dropdown-item>
                  <el-dropdown-item command="my-reviews">
                    <el-icon><ChatDotRound /></el-icon>
                    我的评价
                  </el-dropdown-item>
                  <el-dropdown-item command="consumption-records">
                    <el-icon><Wallet /></el-icon>
                    消费记录
                  </el-dropdown-item>
                  <el-dropdown-item command="admin" v-if="isAdmin">
                    <el-icon><Setting /></el-icon>
                    管理后台
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="goLogin">
              <el-icon><User /></el-icon>
              登录
            </el-button>
            <el-button @click="goRegister">
              <el-icon><Edit /></el-icon>
              注册
            </el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="main-content">
      <router-view />
    </main>
    <footer class="main-footer">
      <div class="text-center">
        <p>剧本杀门店预约管理系统 &copy; 2024</p>
        <p style="font-size: 12px; color: #999; margin-top: 5px">
          技术支持：Django + DRF + Vue3 + Element Plus
        </p>
      </div>
    </footer>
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
const isAuthenticated = computed(() => userStore.isAuthenticated)
const isAdmin = computed(() => userStore.isAdmin)
const userInfo = computed(() => userStore.userInfo)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'my-bookings':
      router.push('/my-bookings')
      break
    case 'my-sessions':
      router.push('/my-sessions')
      break
    case 'my-reviews':
      router.push('/my-reviews')
      break
    case 'consumption-records':
      router.push('/consumption-records')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/home')
      break
  }
}

const goLogin = () => {
  router.push('/login')
}

const goRegister = () => {
  router.push('/register')
}
</script>
