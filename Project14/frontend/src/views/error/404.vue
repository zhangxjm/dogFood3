<template>
  <div class="error-page" style="min-height: 100vh; display: flex; align-items: center; justify-content: center; background: #f5f5f5">
    <div class="text-center">
      <h1 style="font-size: 120px; color: #409eff; margin-bottom: 20px">404</h1>
      <h2 style="font-size: 24px; color: #666; margin-bottom: 10px">页面不存在</h2>
      <p style="color: #999; margin-bottom: 30px">抱歉，您访问的页面不存在或已被移除</p>
      <el-button type="primary" size="large" @click="goHome">
        <el-icon><HomeFilled /></el-icon>
        返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/home')
}
</script>
