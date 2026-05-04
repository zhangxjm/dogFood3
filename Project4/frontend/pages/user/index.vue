<template>
    <view class="user-container">
        <!-- 用户信息区域 -->
        <view class="user-header" v-if="isLoggedIn">
            <view class="user-info">
                <view class="avatar">
                    <text class="avatar-text">{{ userInfo?.username?.charAt(0) || '用' }}</text>
                </view>
                <view class="info-text">
                    <text class="username">{{ userInfo?.username || '用户' }}</text>
                    <view class="user-meta">
                        <text class="member-level tag tag-primary">{{ memberInfo?.member_level || '普通会员' }}</text>
                        <text class="phone" v-if="userInfo?.phone">{{ userInfo.phone }}</text>
                    </view>
                </view>
            </view>
            
            <!-- 会员数据 -->
            <view class="stats-section">
                <view class="stat-item">
                    <text class="stat-value">{{ memberInfo?.total_points || 0 }}</text>
                    <text class="stat-label">积分</text>
                </view>
                <view class="stat-item">
                    <text class="stat-value">{{ memberInfo?.remaining_times || 0 }}</text>
                    <text class="stat-label">剩余次数</text>
                </view>
                <view class="stat-item">
                    <text class="stat-value">¥{{ memberInfo?.balance || 0 }}</text>
                    <text class="stat-label">余额</text>
                </view>
            </view>
        </view>
        
        <!-- 未登录状态 -->
        <view class="login-prompt" v-else @click="goToLogin">
            <view class="prompt-icon">👤</view>
            <text class="prompt-text">点击登录查看个人信息</text>
        </view>

        <!-- 功能菜单 -->
        <view class="menu-section">
            <view class="menu-group">
                <view class="menu-item" @click="goToPage('/pages/booking/index')">
                    <view class="menu-icon bg-blue">📅</view>
                    <view class="menu-content">
                        <text class="menu-title">我的预约</text>
                        <text class="menu-desc">查看和管理预约记录</text>
                    </view>
                    <text class="menu-arrow">›</text>
                </view>
                
                <view class="menu-item" @click="goToPage('/pages/user/member-card')">
                    <view class="menu-icon bg-orange">💳</view>
                    <view class="menu-content">
                        <text class="menu-title">我的会员卡</text>
                        <text class="menu-desc">查看会员卡信息和购买套餐</text>
                    </view>
                    <text class="menu-arrow">›</text>
                </view>
                
                <view class="menu-item" @click="goToPage('/pages/user/consumption')">
                    <view class="menu-icon bg-green">📋</view>
                    <view class="menu-content">
                        <text class="menu-title">消费记录</text>
                        <text class="menu-desc">查看消费和签到记录</text>
                    </view>
                    <text class="menu-arrow">›</text>
                </view>
            </view>
            
            <view class="menu-group">
                <view class="menu-item" @click="goToPage('/pages/user/profile')">
                    <view class="menu-icon bg-purple">⚙️</view>
                    <view class="menu-content">
                        <text class="menu-title">个人信息</text>
                        <text class="menu-desc">编辑个人资料和密码</text>
                    </view>
                    <text class="menu-arrow">›</text>
                </view>
                
                <view class="menu-item" v-if="isAdmin" @click="goToPage('/pages/admin/index')">
                    <view class="menu-icon bg-red">🔧</view>
                    <view class="menu-content">
                        <text class="menu-title">管理后台</text>
                        <text class="menu-desc">会员、教练、课程管理</text>
                    </view>
                    <text class="menu-arrow">›</text>
                </view>
            </view>
            
            <view class="menu-group" v-if="isLoggedIn">
                <view class="menu-item logout-btn" @click="handleLogout">
                    <view class="menu-icon bg-gray">🚪</view>
                    <view class="menu-content">
                        <text class="menu-title logout-text">退出登录</text>
                    </view>
                </view>
            </view>
        </view>

        <!-- 底部信息 -->
        <view class="footer-section">
            <text class="version-text">健身房预约系统 v1.0.0</text>
        </view>
    </view>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'
import request from '../../utils/request'

export default {
    data() {
        return {
            loading: false
        }
    },
    
    computed: {
        ...mapGetters(['isLoggedIn', 'isAdmin', 'userInfo', 'memberInfo'])
    },
    
    onShow() {
        if (this.isLoggedIn) {
            this.loadUserInfo()
        }
    },
    
    methods: {
        ...mapActions(['logout', 'getUserInfo']),
        
        async loadUserInfo() {
            try {
                await this.getUserInfo()
            } catch (error) {
                console.error('加载用户信息失败:', error)
            }
        },
        
        goToLogin() {
            uni.navigateTo({ url: '/pages/user/login' })
        },
        
        goToPage(url) {
            if (!this.isLoggedIn && url !== '/pages/user/login') {
                uni.showToast({
                    title: '请先登录',
                    icon: 'none'
                })
                setTimeout(() => {
                    uni.navigateTo({ url: '/pages/user/login' })
                }, 1500)
                return
            }
            uni.navigateTo({ url })
        },
        
        async handleLogout() {
            uni.showModal({
                title: '提示',
                content: '确定要退出登录吗？',
                success: async (res) => {
                    if (res.confirm) {
                        try {
                            await this.logout()
                            uni.showToast({
                                title: '已退出登录',
                                icon: 'success'
                            })
                        } catch (error) {
                            console.error('退出登录失败:', error)
                        }
                    }
                }
            })
        }
    }
}
</script>

<style scoped>
.user-container {
    min-height: 100vh;
    background: #F5F5F5;
}

/* 用户头部 */
.user-header {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    padding: 40rpx 30rpx;
    border-radius: 0 0 40rpx 40rpx;
}

.user-info {
    display: flex;
    align-items: center;
    margin-bottom: 30rpx;
}

.avatar {
    width: 120rpx;
    height: 120rpx;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 24rpx;
    border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.avatar-text {
    font-size: 48rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.info-text {
    flex: 1;
    display: flex;
    flex-direction: column;
}

.username {
    font-size: 36rpx;
    font-weight: bold;
    color: #FFFFFF;
    margin-bottom: 12rpx;
}

.user-meta {
    display: flex;
    align-items: center;
    gap: 16rpx;
    flex-wrap: wrap;
}

.member-level {
    background: rgba(255, 255, 255, 0.3);
    color: #FFFFFF;
    padding: 6rpx 16rpx;
    border-radius: 20rpx;
    font-size: 24rpx;
}

.phone {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
}

/* 统计数据 */
.stats-section {
    display: flex;
    justify-content: space-around;
    background: rgba(255, 255, 255, 0.15);
    border-radius: 20rpx;
    padding: 24rpx 0;
    backdrop-filter: blur(10rpx);
}

.stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
}

.stat-value {
    font-size: 40rpx;
    font-weight: bold;
    color: #FFFFFF;
    margin-bottom: 8rpx;
}

.stat-label {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
}

/* 未登录提示 */
.login-prompt {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 80rpx 40rpx;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    border-radius: 0 0 40rpx 40rpx;
}

.prompt-icon {
    font-size: 80rpx;
    margin-bottom: 20rpx;
}

.prompt-text {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.9);
}

/* 菜单区域 */
.menu-section {
    padding: 30rpx;
}

.menu-group {
    background: #FFFFFF;
    border-radius: 20rpx;
    overflow: hidden;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.menu-item {
    display: flex;
    align-items: center;
    padding: 28rpx 24rpx;
    border-bottom: 1rpx solid #F0F0F0;
}

.menu-item:last-child {
    border-bottom: none;
}

.menu-icon {
    width: 72rpx;
    height: 72rpx;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 36rpx;
    margin-right: 20rpx;
}

.bg-blue {
    background: #E3F2FD;
}

.bg-orange {
    background: #FFF3E0;
}

.bg-green {
    background: #E8F5E9;
}

.bg-purple {
    background: #F3E5F5;
}

.bg-red {
    background: #FFEBEE;
}

.bg-gray {
    background: #F5F5F5;
}

.menu-content {
    flex: 1;
    display: flex;
    flex-direction: column;
}

.menu-title {
    font-size: 30rpx;
    font-weight: 500;
    color: #333333;
    margin-bottom: 6rpx;
}

.menu-desc {
    font-size: 24rpx;
    color: #999999;
}

.menu-arrow {
    font-size: 32rpx;
    color: #CCCCCC;
}

.logout-btn {
    justify-content: center;
}

.logout-text {
    color: #F44336;
    font-size: 32rpx;
    font-weight: 500;
}

/* 底部信息 */
.footer-section {
    display: flex;
    justify-content: center;
    padding: 40rpx 0;
}

.version-text {
    font-size: 24rpx;
    color: #CCCCCC;
}
</style>
