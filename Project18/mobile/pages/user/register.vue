<template>
  <view class="page">
    <view class="header">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">注册</view>
      <view class="header-right"></view>
    </view>

    <view class="content">
      <view class="form-section">
        <view class="form-item">
          <text class="form-label">用户名</text>
          <input 
            class="form-input" 
            v-model="form.username" 
            placeholder="请输入用户名"
            type="text"
          />
        </view>

        <view class="form-item">
          <text class="form-label">手机号</text>
          <input 
            class="form-input" 
            v-model="form.phone" 
            placeholder="请输入手机号"
            type="number"
            maxlength="11"
          />
        </view>

        <view class="form-item">
          <text class="form-label">昵称</text>
          <input 
            class="form-input" 
            v-model="form.nickname" 
            placeholder="请输入昵称（选填）"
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
              placeholder="请输入密码（6-20位）"
              type="text"
            />
            <view class="password-toggle" @tap="showPassword = !showPassword">
              <text class="toggle-icon">{{ showPassword ? '🙈' : '👁️' }}</text>
            </view>
          </view>
        </view>

        <view class="form-item">
          <text class="form-label">确认密码</text>
          <view class="password-input-wrapper">
            <input 
              class="password-input" 
              v-model="form.confirmPassword" 
              :password="!showConfirmPassword"
              placeholder="请再次输入密码"
              type="text"
            />
            <view class="password-toggle" @tap="showConfirmPassword = !showConfirmPassword">
              <text class="toggle-icon">{{ showConfirmPassword ? '🙈' : '👁️' }}</text>
            </view>
          </view>
        </view>

        <view class="form-item">
          <text class="form-label">所在城市</text>
          <picker :value="cityIndex" :range="cities" @change="onCityChange">
            <view class="picker-input">
              <text class="picker-text">{{ form.city || '请选择城市' }}</text>
              <text class="picker-arrow">▼</text>
            </view>
          </picker>
        </view>

        <view class="agreement">
          <checkbox :checked="agreed" @tap="agreed = !agreed" />
          <text class="agreement-text">我已阅读并同意</text>
          <text class="agreement-link" @tap="showAgreement">《用户协议》</text>
          <text class="agreement-text">和</text>
          <text class="agreement-link" @tap="showPrivacy">《隐私政策》</text>
        </view>

        <view class="submit-btn" :class="{ 'btn-disabled': loading }" @tap="handleRegister">
          <text v-if="loading" class="loading-text">注册中...</text>
          <text v-else class="submit-text">注 册</text>
        </view>

        <view class="login-link">
          <text class="login-text">已有账号？</text>
          <text class="login-action" @tap="goLogin">立即登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { auth } from '@/api'

export default {
  setup() {
    const form = ref({
      username: '',
      phone: '',
      nickname: '',
      password: '',
      confirmPassword: '',
      city: '北京'
    })
    const showPassword = ref(false)
    const showConfirmPassword = ref(false)
    const agreed = ref(true)
    const loading = ref(false)
    const cityIndex = ref(0)
    const cities = ref(['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京', '重庆', '西安'])

    const goBack = () => {
      uni.navigateBack()
    }

    const goLogin = () => {
      uni.navigateTo({
        url: '/pages/user/login'
      })
    }

    const onCityChange = (e) => {
      cityIndex.value = e.detail.value
      form.value.city = cities.value[e.detail.value]
    }

    const showAgreement = () => {
      uni.showToast({
        title: '用户协议',
        icon: 'none'
      })
    }

    const showPrivacy = () => {
      uni.showToast({
        title: '隐私政策',
        icon: 'none'
      })
    }

    const validateForm = () => {
      if (!form.value.username) {
        uni.showToast({ title: '请输入用户名', icon: 'none' })
        return false
      }
      if (form.value.username.length < 3) {
        uni.showToast({ title: '用户名至少3位', icon: 'none' })
        return false
      }
      if (!form.value.phone) {
        uni.showToast({ title: '请输入手机号', icon: 'none' })
        return false
      }
      if (!/^1[3-9]\d{9}$/.test(form.value.phone)) {
        uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
        return false
      }
      if (!form.value.password) {
        uni.showToast({ title: '请输入密码', icon: 'none' })
        return false
      }
      if (form.value.password.length < 6 || form.value.password.length > 20) {
        uni.showToast({ title: '密码请设置6-20位', icon: 'none' })
        return false
      }
      if (form.value.password !== form.value.confirmPassword) {
        uni.showToast({ title: '两次密码输入不一致', icon: 'none' })
        return false
      }
      if (!agreed.value) {
        uni.showToast({ title: '请阅读并同意用户协议', icon: 'none' })
        return false
      }
      return true
    }

    const handleRegister = async () => {
      if (!validateForm()) return

      loading.value = true
      
      try {
        const res = await auth.register({
          username: form.value.username,
          phone: form.value.phone,
          nickname: form.value.nickname || form.value.username,
          password: form.value.password,
          city: form.value.city
        })
        
        uni.showToast({
          title: '注册成功',
          icon: 'success'
        })
        
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/user/login'
          })
        }, 1500)
        
      } catch (e) {
        console.error('注册失败', e)
      } finally {
        loading.value = false
      }
    }

    onLoad(() => {
      
    })

    return {
      form,
      showPassword,
      showConfirmPassword,
      agreed,
      loading,
      cityIndex,
      cities,
      goBack,
      goLogin,
      onCityChange,
      showAgreement,
      showPrivacy,
      handleRegister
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
  padding: 20rpx 50rpx;
}

.form-section {
  
}

.form-item {
  margin-bottom: 30rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 12rpx;
}

.form-input {
  width: 100%;
  height: 88rpx;
  padding: 0 30rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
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
  height: 88rpx;
  padding: 0 30rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  background-color: #fafafa;
}

.password-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #333;
}

.password-toggle {
  padding: 10rpx;
}

.toggle-icon {
  font-size: 36rpx;
}

.picker-input {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 30rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  background-color: #fafafa;
}

.picker-text {
  font-size: 28rpx;
  color: #333;
}

.picker-arrow {
  font-size: 20rpx;
  color: #999;
}

.agreement {
  display: flex;
  align-items: flex-start;
  margin-bottom: 40rpx;
  padding-top: 10rpx;
}

.agreement-text {
  font-size: 24rpx;
  color: #666;
  line-height: 1.6;
}

.agreement-link {
  font-size: 24rpx;
  color: #FF6B35;
  line-height: 1.6;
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

.login-link {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 40rpx;
}

.login-text {
  font-size: 26rpx;
  color: #666;
}

.login-action {
  font-size: 26rpx;
  color: #FF6B35;
  margin-left: 10rpx;
}
</style>
