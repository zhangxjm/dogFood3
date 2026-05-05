<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="logo-box">
          <el-icon size="48" color="#409EFF"><Food /></el-icon>
          <h1>美食菜谱分享</h1>
        </div>
        <p class="welcome-text">欢迎回来，美食爱好者</p>
        <div class="features">
          <div class="feature-item">
            <el-icon><Check /></el-icon>
            <span>分享你的美食作品</span>
          </div>
          <div class="feature-item">
            <el-icon><Check /></el-icon>
            <span>发现美味佳肴</span>
          </div>
          <div class="feature-item">
            <el-icon><Check /></el-icon>
            <span>收藏喜欢的菜谱</span>
          </div>
        </div>
      </div>
      <div class="login-right">
        <h2>登录账号</h2>
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keyup.enter.prevent="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="用户名"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          <span>还没有账号？</span>
          <el-button type="text" @click="$router.push('/register')">立即注册</el-button>
        </div>
        <el-divider>或</el-divider>
        <div class="quick-login">
          <p>测试账号（默认用户）：</p>
          <p>用户名: admin / 密码: admin123 (管理员)</p>
          <p>用户名: user / 密码: user123 (普通用户)</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.login(loginForm.username, loginForm.password)
        ElMessage.success('登录成功')
        const redirect = route.query.redirect || '/'
        router.push(redirect)
      } catch (error) {
        console.error('Login failed:', error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 900px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  display: flex;
  overflow: hidden;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 40px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.logo-box {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.logo-box h1 {
  font-size: 28px;
  margin: 0;
}

.welcome-text {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 40px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  opacity: 0.9;
}

.feature-item .el-icon {
  background: rgba(255, 255, 255, 0.2);
  padding: 4px;
  border-radius: 50%;
}

.login-right {
  width: 400px;
  padding: 60px 50px;
}

.login-right h2 {
  font-size: 28px;
  color: #333;
  margin-bottom: 30px;
}

.login-form {
  margin-bottom: 30px;
}

.login-btn {
  width: 100%;
}

.login-footer {
  text-align: center;
  color: #666;
}

.quick-login {
  text-align: center;
  font-size: 12px;
  color: #999;
}

.quick-login p {
  margin: 5px 0;
}
</style>
