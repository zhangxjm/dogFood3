<template>
  <view class="page">
    <view class="header">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">登录</view>
      <view class="header-right"></view>
    </view>

    <view class="content">
      <view class="logo-section">
        <text class="logo-icon">📱</text>
        <text class="logo-text">二手数码商城</text>
        <text class="logo-subtitle">安全、可靠的二手交易平台</text>
      </view>

      <view class="form-section">
        <view class="form-item">
          <text class="form-label">用户名</text>
          <input 
            class="form-input" 
            v-model="form.username" 
            placeholder="请输入用户名或手机号"
            type="text"
          />
        </view>

        <view class="form-item">
          <text class="form-label">密码</text>
          <view class="password-input-wrapper">
            <input 
              class="password-input" 
              v-model="form.password" 
              :password="!showPassword"
              placeholder="请输入密码"
              type="text"
            />
            <view class="password-toggle" @tap="showPassword = !showPassword">
              <text class="toggle-icon">{{ showPassword ? '🙈' : '👁️' }}</text>
            </view>
          </view>
        </view>

        <view class="form-options">
          <view class="remember-me">
            <checkbox :checked="rememberMe" @tap="rememberMe = !rememberMe" />
            <text class="remember-text">记住我</text>
          </view>
          <view class="forgot-password" @tap="goForgot">
            <text class="forgot-text">忘记密码？</text>
          </view>
        </view>

        <view class="submit-btn" :class="{ 'btn-disabled': loading }" @tap="handleLogin">
          <text v-if="loading" class="loading-text">登录中...</text>
          <text v-else class="submit-text">登 录</text>
        </view>

        <view class="register-link">
          <text class="register-text">还没有账号？</text>
          <text class="register-action" @tap="goRegister">立即注册</text>
        </view>
      </view>

      <view class="other-login">
        <view class="divider-line">
          <view class="divider"></view>
          <text class="divider-text">其他登录方式</text>
          <view class="divider"></view>
        </view>

        <view class="login-methods">
          <view class="login-method" @tap="loginWechat">
            <text class="method-icon">💬</text>
            <text class="method-text">微信登录</text>
          </view>
          <view class="login-method" @tap="loginPhone">
            <text class="method-icon">📱</text>
            <text class="method-text">手机号登录</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { useStore } from 'vuex'
import { auth } from '@/api'

export default {
  setup() {
    const store = useStore()
    
    const form = ref({
      username: '',
      password: ''
    })
    const showPassword = ref(false)
    const rememberMe = ref(false)
    const loading = ref(false)

    const goBack = () => {
      uni.navigateBack()
    }

    const goForgot = () => {
      uni.showToast({
        title: '功能开发中',
        icon: 'none'
      })
    }

    const goRegister = () => {
      uni.navigateTo({
        url: '/pages/user/register'
      })
    }

    const handleLogin = async () => {
      if (!form.value.username) {
        uni.showToast({
          title: '请输入用户名',
          icon: 'none'
        })
        return
      }
      if (!form.value.password) {
        uni.showToast({
          title: '请输入密码',
          icon: 'none'
        })
        return
      }

      loading.value = true
      
      try {
        const res = await auth.login({
          username: form.value.username,
          password: form.value.password
        })
        
        store.dispatch('setToken', res.access_token)
        store.dispatch('setUserInfo', res.user)
        
        uni.showToast({
          title: '登录成功',
          icon: 'success'
        })
        
        setTimeout(() => {
          uni.switchTab({
            url: '/pages/index/index'
          })
        }, 1000)
        
      } catch (e) {
        console.error('登录失败', e)
      } finally {
        loading.value = false
      }
    }

    const loginWechat = () => {
      uni.showToast({
        title: '微信登录开发中',
        icon: 'none'
      })
    }

    const loginPhone = () => {
      uni.showToast({
        title: '手机号登录开发中',
        icon: 'none'
      })
    }

    onLoad((options) => {
      if (options.redirect) {
        console.log('需要重定向到:', options.redirect)
      }
    })

    return {
      form,
      showPassword,
      rememberMe,
      loading,
      goBack,
      goForgot,
      goRegister,
      handleLogin,
      loginWechat,
      loginPhone
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background-color: #fff;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  padding-top: calc(20rpx + var(--status-bar-height));
  background-color: #fff;
}

.back-btn {
  width: 60rpx;
}

.back-icon {
  font-size: 36rpx;
  color: #333;
}

.header-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
}

.header-right {
  width: 60rpx;
}

.content {
  padding: 40rpx 50rpx;
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 80rpx;
}

.logo-icon {
  font-size: 120rpx;
  margin-bottom: 20rpx;
}

.logo-text {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.logo-subtitle {
  font-size: 24rpx;
  color: #999;
}

.form-section {
  margin-bottom: 60rpx;
}

.form-item {
  margin-bottom: 40rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 16rpx;
}

.form-input {
  width: 100%;
  height: 90rpx;
  padding: 0 30rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 30rpx;
  color: #333;
  background-color: #fafafa;
}

.form-input:focus {
  border-color: #FF6B35;
  background-color: #fff;
}

.password-input-wrapper {
  display: flex;
  align-items: center;
  height: 90rpx;
  padding: 0 30rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  background-color: #fafafa;
}

.password-input {
  flex: 1;
  height: 100%;
  font-size: 30rpx;
  color: #333;
}

.password-toggle {
  padding: 10rpx;
}

.toggle-icon {
  font-size: 40rpx;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 50rpx;
}

.remember-me {
  display: flex;
  align-items: center;
}

.remember-text {
  font-size: 26rpx;
  color: #666;
  margin-left: 10rpx;
}

.forgot-password {
  
}

.forgot-text {
  font-size: 26rpx;
  color: #FF6B35;
}

.submit-btn {
  width: 100%;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 48rpx;
}

.submit-text,
.loading-text {
  font-size: 32rpx;
  color: #fff;
  font-weight: bold;
}

.btn-disabled {
  opacity: 0.7;
}

.register-link {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 40rpx;
}

.register-text {
  font-size: 26rpx;
  color: #666;
}

.register-action {
  font-size: 26rpx;
  color: #FF6B35;
  margin-left: 10rpx;
}

.other-login {
  margin-top: 60rpx;
}

.divider-line {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
}

.divider {
  flex: 1;
  height: 1rpx;
  background-color: #e0e0e0;
}

.divider-text {
  padding: 0 30rpx;
  font-size: 24rpx;
  color: #999;
}

.login-methods {
  display: flex;
  justify-content: center;
  gap: 60rpx;
}

.login-method {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.method-icon {
  font-size: 60rpx;
  margin-bottom: 10rpx;
}

.method-text {
  font-size: 24rpx;
  color: #666;
}
</style>
