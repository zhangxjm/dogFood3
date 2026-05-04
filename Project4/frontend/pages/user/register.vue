<template>
    <view class="register-container">
        <view class="header">
            <view class="back-btn" @click="goBack">
                <text class="icon">←</text>
            </view>
            <text class="title">用户注册</text>
            <view class="placeholder"></view>
        </view>
        
        <view class="form-section">
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">👤</text>
                    <text>用户名 *</text>
                </view>
                <input 
                    v-model="formData.username" 
                    type="text" 
                    placeholder="请输入用户名"
                    class="input-field"
                    maxlength="20"
                />
            </view>
            
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">📱</text>
                    <text>手机号</text>
                </view>
                <input 
                    v-model="formData.phone" 
                    type="number" 
                    placeholder="请输入手机号"
                    class="input-field"
                    maxlength="11"
                />
            </view>
            
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">📧</text>
                    <text>邮箱</text>
                </view>
                <input 
                    v-model="formData.email" 
                    type="text" 
                    placeholder="请输入邮箱"
                    class="input-field"
                />
            </view>
            
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">🔒</text>
                    <text>密码 *</text>
                </view>
                <input 
                    v-model="formData.password" 
                    type="password" 
                    placeholder="请输入密码（至少6位）"
                    class="input-field"
                />
            </view>
            
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">🔒</text>
                    <text>确认密码 *</text>
                </view>
                <input 
                    v-model="formData.confirmPassword" 
                    type="password" 
                    placeholder="请再次输入密码"
                    class="input-field"
                />
            </view>
            
            <button 
                class="btn-register" 
                :disabled="loading"
                @click="handleRegister"
            >
                <text v-if="loading">注册中...</text>
                <text v-else>注 册</text>
            </button>
            
            <view class="link-section">
                <text class="text-muted">已有账号？</text>
                <navigator url="/pages/user/login" class="link">
                    <text>立即登录</text>
                </navigator>
            </view>
        </view>
    </view>
</template>

<script>
import { mapActions } from 'vuex'

export default {
    data() {
        return {
            formData: {
                username: '',
                phone: '',
                email: '',
                password: '',
                confirmPassword: ''
            },
            loading: false
        }
    },
    
    methods: {
        ...mapActions(['register']),
        
        goBack() {
            uni.navigateBack()
        },
        
        validateForm() {
            if (!this.formData.username) {
                uni.showToast({
                    title: '请输入用户名',
                    icon: 'none'
                })
                return false
            }
            
            if (this.formData.username.length < 3) {
                uni.showToast({
                    title: '用户名至少3位',
                    icon: 'none'
                })
                return false
            }
            
            if (this.formData.phone && !/^1[3-9]\d{9}$/.test(this.formData.phone)) {
                uni.showToast({
                    title: '请输入正确的手机号',
                    icon: 'none'
                })
                return false
            }
            
            if (this.formData.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.formData.email)) {
                uni.showToast({
                    title: '请输入正确的邮箱',
                    icon: 'none'
                })
                return false
            }
            
            if (!this.formData.password) {
                uni.showToast({
                    title: '请输入密码',
                    icon: 'none'
                })
                return false
            }
            
            if (this.formData.password.length < 6) {
                uni.showToast({
                    title: '密码至少6位',
                    icon: 'none'
                })
                return false
            }
            
            if (this.formData.password !== this.formData.confirmPassword) {
                uni.showToast({
                    title: '两次密码不一致',
                    icon: 'none'
                })
                return false
            }
            
            return true
        },
        
        async handleRegister() {
            if (!this.validateForm()) {
                return
            }
            
            this.loading = true
            
            try {
                const registerData = {
                    username: this.formData.username,
                    password: this.formData.password,
                    phone: this.formData.phone || undefined,
                    email: this.formData.email || undefined
                }
                
                await this.register(registerData)
                
                uni.showToast({
                    title: '注册成功',
                    icon: 'success'
                })
                
                setTimeout(() => {
                    uni.switchTab({
                        url: '/pages/home/index'
                    })
                }, 1000)
                
            } catch (error) {
                console.error('注册失败:', error)
            } finally {
                this.loading = false
            }
        }
    }
}
</script>

<style scoped>
.register-container {
    min-height: 100vh;
    background: #F5F5F5;
}

.header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20rpx;
    height: 88rpx;
    background: #4CAF50;
}

.back-btn {
    padding: 10rpx;
}

.back-btn .icon {
    font-size: 40rpx;
    color: #FFFFFF;
}

.title {
    font-size: 34rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.placeholder {
    width: 60rpx;
}

.form-section {
    background: #FFFFFF;
    margin: 30rpx;
    border-radius: 20rpx;
    padding: 40rpx;
    box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.input-group {
    margin-bottom: 30rpx;
}

.input-label {
    display: flex;
    align-items: center;
    margin-bottom: 16rpx;
    color: #666666;
    font-size: 28rpx;
}

.input-label .icon {
    margin-right: 12rpx;
}

.input-field {
    width: 100%;
    height: 88rpx;
    padding: 0 24rpx;
    border: 2rpx solid #E0E0E0;
    border-radius: 12rpx;
    font-size: 30rpx;
    box-sizing: border-box;
}

.input-field:focus {
    border-color: #4CAF50;
}

.btn-register {
    width: 100%;
    height: 96rpx;
    background: linear-gradient(90deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border-radius: 12rpx;
    font-size: 32rpx;
    font-weight: bold;
    border: none;
    margin-top: 20rpx;
}

.btn-register[disabled] {
    opacity: 0.7;
}

.link-section {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 40rpx;
}

.text-muted {
    color: #999999;
    font-size: 26rpx;
}

.link {
    color: #4CAF50;
    font-size: 26rpx;
    margin-left: 10rpx;
}
</style>
