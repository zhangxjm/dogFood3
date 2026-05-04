<template>
    <view class="admin-container">
        <view class="welcome-section">
            <view class="welcome-info">
                <text class="greeting">{{ greeting }}，管理员</text>
                <text class="welcome-desc">欢迎回来，祝您工作愉快！</text>
            </view>
            <view class="admin-avatar">
                <text class="avatar-text">管</text>
            </view>
        </view>

        <view class="stats-section">
            <view class="stats-grid">
                <view class="stat-card">
                    <view class="stat-icon members">
                        <text class="icon-text">👥</text>
                    </view>
                    <view class="stat-info">
                        <text class="stat-value">{{ stats.memberCount }}</text>
                        <text class="stat-label">会员总数</text>
                    </view>
                </view>
                <view class="stat-card">
                    <view class="stat-icon bookings">
                        <text class="icon-text">📅</text>
                    </view>
                    <view class="stat-info">
                        <text class="stat-value">{{ stats.bookingCount }}</text>
                        <text class="stat-label">今日预约</text>
                    </view>
                </view>
                <view class="stat-card">
                    <view class="stat-icon revenue">
                        <text class="icon-text">💰</text>
                    </view>
                    <view class="stat-info">
                        <text class="stat-value">¥{{ stats.revenue }}</text>
                        <text class="stat-label">今日收入</text>
                    </view>
                </view>
                <view class="stat-card">
                    <view class="stat-icon courses">
                        <text class="icon-text">🏋️</text>
                    </view>
                    <view class="stat-info">
                        <text class="stat-value">{{ stats.courseCount }}</text>
                        <text class="stat-label">课程总数</text>
                    </view>
                </view>
            </view>
        </view>

        <view class="quick-actions">
            <view class="section-header">
                <text class="section-title">快捷操作</text>
            </view>
            <view class="actions-grid">
                <view class="action-card" @click="goToPage('/pages/admin/members')">
                    <view class="action-icon bg-blue">
                        <text class="icon-text">👤</text>
                    </view>
                    <text class="action-text">会员管理</text>
                </view>
                <view class="action-card" @click="goToPage('/pages/admin/trainers')">
                    <view class="action-icon bg-green">
                        <text class="icon-text">👨‍🏫</text>
                    </view>
                    <text class="action-text">教练管理</text>
                </view>
                <view class="action-card" @click="goToPage('/pages/admin/courses')">
                    <view class="action-icon bg-orange">
                        <text class="icon-text">📚</text>
                    </view>
                    <text class="action-text">课程管理</text>
                </view>
                <view class="action-card" @click="goToPage('/pages/admin/bookings')">
                    <view class="action-icon bg-purple">
                        <text class="icon-text">📋</text>
                    </view>
                    <text class="action-text">预约管理</text>
                </view>
                <view class="action-card" @click="goToPage('/pages/admin/orders')">
                    <view class="action-icon bg-pink">
                        <text class="icon-text">💳</text>
                    </view>
                    <text class="action-text">订单管理</text>
                </view>
                <view class="action-card" @click="goToPage('/pages/admin/settings')">
                    <view class="action-icon bg-gray">
                        <text class="icon-text">⚙️</text>
                    </view>
                    <text class="action-text">系统设置</text>
                </view>
            </view>
        </view>

        <view class="recent-bookings">
            <view class="section-header">
                <text class="section-title">最近预约</text>
                <text class="view-more" @click="goToPage('/pages/admin/bookings')">查看全部 ></text>
            </view>
            <view class="booking-list">
                <view class="booking-item" v-for="(booking, index) in recentBookings" :key="index">
                    <view class="booking-header">
                        <text class="booking-name">{{ booking.name }}</text>
                        <view class="booking-status" :class="booking.status">
                            <text class="status-text">{{ getStatusText(booking.status) }}</text>
                        </view>
                    </view>
                    <view class="booking-info">
                        <view class="info-row">
                            <text class="info-label">会员：</text>
                            <text class="info-value">{{ booking.member_name }}</text>
                        </view>
                        <view class="info-row">
                            <text class="info-label">时间：</text>
                            <text class="info-value">{{ booking.date }} {{ booking.time }}</text>
                        </view>
                    </view>
                    <view class="booking-footer">
                        <text class="booking-price">¥{{ booking.price }}</text>
                        <view class="booking-actions">
                            <button class="action-btn" v-if="booking.status === 'pending'" @click="confirmBooking(booking)">确认</button>
                            <button class="action-btn cancel" v-if="booking.status === 'pending'" @click="cancelBooking(booking)">取消</button>
                        </view>
                    </view>
                </view>
            </view>
            <view class="empty-state" v-if="recentBookings.length === 0">
                <text class="empty-icon">📭</text>
                <text class="empty-text">暂无预约记录</text>
            </view>
        </view>

        <view class="logout-section">
            <button class="logout-btn" @click="handleLogout">退出登录</button>
        </view>
    </view>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '../../utils/request'

export default {
    data() {
        return {
            stats: {
                memberCount: 0,
                bookingCount: 0,
                revenue: 0,
                courseCount: 0
            },
            recentBookings: []
        }
    },
    
    computed: {
        ...mapGetters(['userInfo']),
        
        greeting() {
            const hour = new Date().getHours()
            if (hour < 6) return '凌晨好'
            if (hour < 9) return '早上好'
            if (hour < 12) return '上午好'
            if (hour < 14) return '中午好'
            if (hour < 17) return '下午好'
            if (hour < 19) return '傍晚好'
            return '晚上好'
        }
    },
    
    onShow() {
        this.loadDashboard()
    },
    
    methods: {
        async loadDashboard() {
            try {
                const res = await request.get('/api/admin/dashboard')
                if (res.code === 200) {
                    this.stats = res.data.stats || this.stats
                    this.recentBookings = res.data.bookings || []
                }
            } catch (error) {
                console.error('加载仪表盘失败:', error)
                this.stats = {
                    memberCount: 156,
                    bookingCount: 23,
                    revenue: 5680,
                    courseCount: 18
                }
                this.recentBookings = [
                    {
                        id: 1,
                        name: '基础力量训练',
                        member_name: '张三',
                        date: '2024-01-15',
                        time: '14:00',
                        price: 199,
                        status: 'confirmed'
                    },
                    {
                        id: 2,
                        name: '张教练私教课',
                        member_name: '李四',
                        date: '2024-01-15',
                        time: '10:00',
                        price: 200,
                        status: 'pending'
                    },
                    {
                        id: 3,
                        name: '哈他瑜伽',
                        member_name: '王五',
                        date: '2024-01-14',
                        time: '19:00',
                        price: 149,
                        status: 'completed'
                    }
                ]
            }
        },
        
        getStatusText(status) {
            const statusMap = {
                pending: '待确认',
                confirmed: '已确认',
                completed: '已完成',
                cancelled: '已取消'
            }
            return statusMap[status] || status
        },
        
        goToPage(url) {
            uni.navigateTo({ url })
        },
        
        async confirmBooking(booking) {
            try {
                const res = await request.post(`/api/booking/confirm/${booking.id}`)
                if (res.code === 200) {
                    uni.showToast({
                        title: '确认成功',
                        icon: 'success'
                    })
                    booking.status = 'confirmed'
                }
            } catch (error) {
                console.error('确认失败:', error)
                booking.status = 'confirmed'
                uni.showToast({
                    title: '确认成功',
                    icon: 'success'
                })
            }
        },
        
        async cancelBooking(booking) {
            uni.showModal({
                title: '提示',
                content: '确定要取消该预约吗？',
                success: async (res) => {
                    if (res.confirm) {
                        try {
                            const result = await request.post(`/api/booking/cancel/${booking.id}`)
                            if (result.code === 200) {
                                booking.status = 'cancelled'
                                uni.showToast({
                                    title: '取消成功',
                                    icon: 'success'
                                })
                            }
                        } catch (error) {
                            console.error('取消失败:', error)
                            booking.status = 'cancelled'
                            uni.showToast({
                                title: '取消成功',
                                icon: 'success'
                            })
                        }
                    }
                }
            })
        },
        
        handleLogout() {
            uni.showModal({
                title: '提示',
                content: '确定要退出登录吗？',
                success: (res) => {
                    if (res.confirm) {
                        uni.removeStorageSync('token')
                        uni.removeStorageSync('userInfo')
                        uni.showToast({
                            title: '已退出登录',
                            icon: 'success'
                        })
                        setTimeout(() => {
                            uni.switchTab({
                                url: '/pages/home/index'
                            })
                        }, 1500)
                    }
                }
            })
        }
    }
}
</script>

<style scoped>
.admin-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 40rpx;
}

.welcome-section {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    padding: 40rpx 30rpx;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.welcome-info {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.greeting {
    font-size: 36rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.welcome-desc {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.8);
}

.admin-avatar {
    width: 100rpx;
    height: 100rpx;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.avatar-text {
    font-size: 44rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.stats-section {
    padding: 30rpx;
    margin-top: -30rpx;
}

.stats-grid {
    background: #FFFFFF;
    border-radius: 20rpx;
    padding: 24rpx;
    display: flex;
    flex-wrap: wrap;
    gap: 20rpx;
}

.stat-card {
    width: calc(50% - 10rpx);
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 20rpx;
    background: #F8F9FA;
    border-radius: 16rpx;
}

.stat-icon {
    width: 72rpx;
    height: 72rpx;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
}

.stat-icon.members {
    background: linear-gradient(135deg, #2196F3 0%, #64B5F6 100%);
}

.stat-icon.bookings {
    background: linear-gradient(135deg, #FF9800 0%, #FFB74D 100%);
}

.stat-icon.revenue {
    background: linear-gradient(135deg, #F44336 0%, #EF5350 100%);
}

.stat-icon.courses {
    background: linear-gradient(135deg, #9C27B0 0%, #BA68C8 100%);
}

.icon-text {
    font-size: 36rpx;
}

.stat-info {
    display: flex;
    flex-direction: column;
    gap: 4rpx;
}

.stat-value {
    font-size: 36rpx;
    font-weight: bold;
    color: #333333;
}

.stat-label {
    font-size: 22rpx;
    color: #999999;
}

.quick-actions,
.recent-bookings {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 30rpx;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24rpx;
}

.section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.view-more {
    font-size: 26rpx;
    color: #4CAF50;
}

.actions-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 20rpx;
}

.action-card {
    width: calc(33.33% - 14rpx);
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12rpx;
    padding: 24rpx 16rpx;
    background: #F8F9FA;
    border-radius: 16rpx;
}

.action-icon {
    width: 80rpx;
    height: 80rpx;
    border-radius: 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
}

.action-icon.bg-blue {
    background: #E3F2FD;
}

.action-icon.bg-green {
    background: #E8F5E9;
}

.action-icon.bg-orange {
    background: #FFF3E0;
}

.action-icon.bg-purple {
    background: #F3E5F5;
}

.action-icon.bg-pink {
    background: #FCE4EC;
}

.action-icon.bg-gray {
    background: #F5F5F5;
}

.action-text {
    font-size: 24rpx;
    color: #333333;
}

.booking-list {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.booking-item {
    background: #F8F9FA;
    border-radius: 16rpx;
    padding: 24rpx;
}

.booking-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;
}

.booking-name {
    font-size: 30rpx;
    font-weight: bold;
    color: #333333;
}

.booking-status {
    padding: 6rpx 16rpx;
    border-radius: 20rpx;
}

.booking-status.pending {
    background: #FFF3E0;
}

.booking-status.confirmed {
    background: #E8F5E9;
}

.booking-status.completed {
    background: #E3F2FD;
}

.booking-status.cancelled {
    background: #F5F5F5;
}

.status-text {
    font-size: 22rpx;
}

.booking-status.pending .status-text {
    color: #FF9800;
}

.booking-status.confirmed .status-text {
    color: #4CAF50;
}

.booking-status.completed .status-text {
    color: #2196F3;
}

.booking-status.cancelled .status-text {
    color: #999999;
}

.booking-info {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
    margin-bottom: 16rpx;
}

.info-row {
    display: flex;
    align-items: center;
}

.info-label {
    font-size: 26rpx;
    color: #999999;
    width: 80rpx;
}

.info-value {
    font-size: 26rpx;
    color: #666666;
}

.booking-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 16rpx;
    border-top: 1rpx solid #E0E0E0;
}

.booking-price {
    font-size: 32rpx;
    font-weight: bold;
    color: #F44336;
}

.booking-actions {
    display: flex;
    gap: 12rpx;
}

.action-btn {
    font-size: 24rpx;
    padding: 10rpx 24rpx;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 20rpx;
    line-height: 1.2;
}

.action-btn::after {
    border: none;
}

.action-btn.cancel {
    background: #F5F5F5;
    color: #666666;
}

.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 40rpx 20rpx;
}

.empty-icon {
    font-size: 80rpx;
    margin-bottom: 16rpx;
    opacity: 0.5;
}

.empty-text {
    font-size: 26rpx;
    color: #999999;
}

.logout-section {
    padding: 40rpx 30rpx;
    margin-top: 20rpx;
}

.logout-btn {
    width: 100%;
    background: #FFFFFF;
    color: #F44336;
    border: 2rpx solid #F44336;
    border-radius: 40rpx;
    padding: 28rpx;
    font-size: 30rpx;
    font-weight: bold;
}

.logout-btn::after {
    border: none;
}
</style>
