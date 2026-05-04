<template>
    <view class="login-container">
        <view class="logo-section">
            <view class="logo">
                <text class="logo-icon">🏋️</text>
            </view>
            <text class="app-name">健身房预约系统</text>
            <text class="app-slogan">专业健身，科学训练</text>
        </view>
        
        <view class="form-section">
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">👤</text>
                    <text>用户名/手机号</text>
                </view>
                <input 
                    v-model="formData.username" 
                    type="text" 
                    placeholder="请输入用户名或手机号"
                    class="input-field"
                />
            </view>
            
            <view class="input-group">
                <view class="input-label">
                    <text class="icon">🔒</text>
                    <text>密码</text>
                </view>
                <input 
                    v-model="formData.password" 
                    type="password" 
                    placeholder="请输入密码"
                    class="input-field"
                />
            </view>
            
            <button 
                class="btn-login" 
                :disabled="loading"
                @click="handleLogin"
            >
                <text v-if="loading">登录中...</text>
                <text v-else>登 录</text>
            </button>
            
            <view class="link-section">
                <navigator url="/pages/user/register" class="link">
                    <text>没有账号？立即注册</text>
                </navigator>
            </view>
        </view>
        
        <view class="footer-section">
            <text class="admin-hint" @click="quickLoginAdmin">
                管理员登录：用户名 admin，密码 admin123
            </text>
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
                password: ''
            },
            loading: false
        }
    },
    
    methods: {
        ...mapActions(['login']),
        
        async handleLogin() {
            if (!this.formData.username) {
                uni.showToast({
                    title: '请输入用户名或手机号',
                    icon: 'none'
                })
                return
            }
            
            if (!this.formData.password) {
                uni.showToast({
                    title: '请输入密码',
                    icon: 'none'
                })
                return
            }
            
            this.loading = true
            
            try {
                await this.login(this.formData)
                
                uni.showToast({
                    title: '登录成功',
                    icon: 'success'
                })
                
                setTimeout(() => {
                    uni.switchTab({
                        url: '/pages/home/index'
                    })
                }, 1000)
                
            } catch (error) {
                console.error('登录失败:', error)
            } finally {
                this.loading = false
            }
        },
        
        quickLoginAdmin() {
            this.formData.username = 'admin'
            this.formData.password = 'admin123'
        }
    }
}
</script>

<style scoped>
.login-container {
    min-height: 100vh;
    background: linear-gradient(180deg, #4CAF50 0%, #66BB6A 50%, #F5F5F5 50%);
    display: flex;
    flex-direction: column;
    padding: 0 40rpx;
}

.logo-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding-top: 120rpx;
    padding-bottom: 80rpx;
}

.logo {
    width: 160rpx;
    height: 160rpx;
    background: #FFFFFF;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);
}

.logo-icon {
    font-size: 80rpx;
}

.app-name {
    font-size: 40rpx;
    font-weight: bold;
    color: #FFFFFF;
    margin-top: 30rpx;
}

.app-slogan {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.8);
    margin-top: 10rpx;
}

.form-section {
    background: #FFFFFF;
    border-radius: 24rpx;
    padding: 40rpx;
    box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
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

.btn-login {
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

.btn-login[disabled] {
    opacity: 0.7;
}

.link-section {
    display: flex;
    justify-content: center;
    margin-top: 30rpx;
}

.link {
    color: #4CAF50;
    font-size: 26rpx;
}

.footer-section {
    flex: 1;
    display: flex;
    align-items: flex-end;
    justify-content: center;
    padding-bottom: 40rpx;
}

.admin-hint {
    font-size: 24rpx;
    color: #999999;
    text-align: center;
    line-height: 1.6;
}
</style>
