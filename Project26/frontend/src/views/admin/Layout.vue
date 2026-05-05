<template>
  <div class="admin-layout">
    <div class="admin-sidebar">
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/campsites">
          <el-icon><OfficeBuilding /></el-icon>
          <span>营地管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/sessions">
          <el-icon><Calendar /></el-icon>
          <span>场次管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/equipment">
          <el-icon><Box /></el-icon>
          <span>装备管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reviews">
          <el-icon><ChatLineSquare /></el-icon>
          <span>评价管理</span>
        </el-menu-item>
        <el-menu-item index="/campsites">
          <el-icon><Back /></el-icon>
          <span>返回前台</span>
        </el-menu-item>
      </el-menu>
    </div>
    
    <div class="admin-main">
      <div class="admin-header">
        <span style="font-size: 16px; font-weight: 600;">露营预订管理后台</span>
        <div class="flex gap-15">
          <span>{{ userStore.user?.username }}</span>
          <el-button link @click="handleLogout">退出登录</el-button>
        </div>
      </div>
      
      <div class="admin-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  DataAnalysis,
  OfficeBuilding,
  Calendar,
  Box,
  Document,
  User,
  ChatLineSquare,
  Back
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>
