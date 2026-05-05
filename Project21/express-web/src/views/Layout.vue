<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background-color: #304156">
      <div class="logo">
        <span>快递驿站管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>快递管理</span>
          </template>
          <el-menu-item index="/package-in">快递入库</el-menu-item>
          <el-menu-item index="/package-list">库存管理</el-menu-item>
          <el-menu-item index="/pickup">取件出库</el-menu-item>
          <el-menu-item index="/pickup-records">取件记录</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/send-order">
          <el-icon><Document /></el-icon>
          <span>寄件下单</span>
        </el-menu-item>
        <el-menu-item index="/retention">
          <el-icon><Warning /></el-icon>
          <span>滞留管理</span>
        </el-menu-item>
        <el-menu-item index="/employee">
          <el-icon><User /></el-icon>
          <span>员工管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="text-align: right; font-size: 12px; background: #fff; border-bottom: 1px solid #eee">
        <div class="header-right">
          <span style="margin-right: 20px">欢迎，{{ employee.name }}</span>
          <el-button type="text" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main style="background-color: #f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const employee = ref({})

const activeMenu = computed(() => route.path)

onMounted(() => {
  const emp = localStorage.getItem('employee')
  if (emp) {
    employee.value = JSON.parse(emp)
  }
})

const logout = () => {
  localStorage.removeItem('employee')
  router.push('/login')
}
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5f;
}

.header-right {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 20px;
}

:deep(.el-menu-item.is-active) {
  background-color: #409EFF !important;
  color: #fff !important;
}
</style>
