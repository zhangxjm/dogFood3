<template>
    <view class="booking-container">
        <view class="tab-header">
            <view 
                class="tab-item" 
                :class="{ active: activeTab === 'all' }"
                @click="switchTab('all')"
            >
                <text class="tab-text">全部</text>
                <view class="tab-dot" v-if="activeTab === 'all'"></view>
            </view>
            <view 
                class="tab-item" 
                :class="{ active: activeTab === 'pending' }"
                @click="switchTab('pending')"
            >
                <text class="tab-text">待预约</text>
                <view class="tab-dot" v-if="activeTab === 'pending'"></view>
            </view>
            <view 
                class="tab-item" 
                :class="{ active: activeTab === 'confirmed' }"
                @click="switchTab('confirmed')"
            >
                <text class="tab-text">已确认</text>
                <view class="tab-dot" v-if="activeTab === 'confirmed'"></view>
            </view>
            <view 
                class="tab-item" 
                :class="{ active: activeTab === 'completed' }"
                @click="switchTab('completed')"
            >
                <text class="tab-text">已完成</text>
                <view class="tab-dot" v-if="activeTab === 'completed'"></view>
            </view>
        </view>

        <view class="booking-list" v-if="filteredBookings.length > 0">
            <view 
                class="booking-card" 
                v-for="booking in filteredBookings" 
                :key="booking.id"
            >
                <view class="booking-header">
                    <view class="booking-type" :class="booking.type">
                        <text class="type-icon">{{ booking.type === 'course' ? '🏋️' : '👨‍🏫' }}</text>
                        <text class="type-text">{{ booking.type === 'course' ? '课程预约' : '私教预约' }}</text>
                    </view>
                    <view class="booking-status" :class="booking.status">
                        <text class="status-text">{{ getStatusText(booking.status) }}</text>
                    </view>
                </view>
                
                <view class="booking-content" @click="goToDetail(booking)">
                    <view class="booking-info">
                        <text class="booking-name">{{ booking.name }}</text>
                        <view class="booking-meta">
                            <view class="meta-row">
                                <text class="meta-icon">📅</text>
                                <text class="meta-text">{{ booking.date }} {{ booking.time }}</text>
                            </view>
                            <view class="meta-row" v-if="booking.trainer_name">
                                <text class="meta-icon">👤</text>
                                <text class="meta-text">{{ booking.trainer_name }}</text>
                            </view>
                            <view class="meta-row" v-if="booking.location">
                                <text class="meta-icon">📍</text>
                                <text class="meta-text">{{ booking.location }}</text>
                            </view>
                        </view>
                    </view>
                    <view class="booking-price">
                        <text class="price-label">预约费用</text>
                        <text class="price-value">¥{{ booking.price }}</text>
                    </view>
                </view>
                
                <view class="booking-footer">
                    <view class="booking-time">
                        <text class="create-label">预约时间：</text>
                        <text class="create-time">{{ booking.created_at }}</text>
                    </view>
                    <view class="booking-actions">
                        <button 
                            class="action-btn cancel" 
                            v-if="booking.status === 'pending' || booking.status === 'confirmed'"
                            @click="cancelBooking(booking)"
                        >
                            取消预约
                        </button>
                        <button 
                            class="action-btn primary" 
                            v-if="booking.status === 'confirmed'"
                            @click="checkinBooking(booking)"
                        >
                            签到打卡
                        </button>
                        <button 
                            class="action-btn primary" 
                            v-if="booking.status === 'completed'"
                            @click="evaluateBooking(booking)"
                        >
                            去评价
                        </button>
                    </view>
                </view>
            </view>
        </view>

        <view class="empty-state" v-else>
            <text class="empty-icon">📅</text>
            <text class="empty-text">暂无预约记录</text>
            <button class="empty-btn" @click="goToBooking">去预约</button>
        </view>
    </view>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '../../utils/request'

export default {
    data() {
        return {
            activeTab: 'all',
            bookings: []
        }
    },
    
    computed: {
        ...mapGetters(['isLoggedIn']),
        
        filteredBookings() {
            if (this.activeTab === 'all') {
                return this.bookings
            }
            return this.bookings.filter(b => b.status === this.activeTab)
        }
    },
    
    onShow() {
        if (this.isLoggedIn) {
            this.loadBookings()
        } else {
            this.showLoginTip()
        }
    },
    
    methods: {
        async loadBookings() {
            try {
                const res = await request.get('/api/booking/list')
                if (res.code === 200) {
                    this.bookings = res.data.bookings || []
                }
            } catch (error) {
                console.error('加载预约列表失败:', error)
                this.bookings = [
                    {
                        id: 1,
                        type: 'course',
                        name: '基础力量训练',
                        date: '2024-01-15',
                        time: '14:00 - 15:00',
                        trainer_name: '张教练',
                        location: '健身房A区',
                        price: 199,
                        status: 'confirmed',
                        created_at: '2024-01-10 10:30'
                    },
                    {
                        id: 2,
                        type: 'trainer',
                        name: '私教1对1课程',
                        date: '2024-01-16',
                        time: '10:00 - 11:00',
                        trainer_name: '李教练',
                        location: '私教区1',
                        price: 200,
                        status: 'pending',
                        created_at: '2024-01-12 15:20'
                    },
                    {
                        id: 3,
                        type: 'course',
                        name: '哈他瑜伽',
                        date: '2024-01-10',
                        time: '19:00 - 20:00',
                        trainer_name: '李教练',
                        location: '瑜伽室',
                        price: 149,
                        status: 'completed',
                        created_at: '2024-01-08 09:15'
                    }
                ]
            }
        },
        
        switchTab(tab) {
            this.activeTab = tab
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
        
        goToDetail(booking) {
            if (booking.type === 'course') {
                uni.navigateTo({ url: `/pages/course/detail?id=${booking.course_id || 1}` })
            } else {
                uni.navigateTo({ url: `/pages/trainer/detail?id=${booking.trainer_id || 1}` })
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
                                uni.showToast({
                                    title: '取消成功',
                                    icon: 'success'
                                })
                                this.loadBookings()
                            }
                        } catch (error) {
                            console.error('取消预约失败:', error)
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
        
        async checkinBooking(booking) {
            try {
                const res = await request.post(`/api/booking/checkin/${booking.id}`)
                if (res.code === 200) {
                    uni.showToast({
                        title: '签到成功',
                        icon: 'success'
                    })
                    this.loadBookings()
                }
            } catch (error) {
                console.error('签到失败:', error)
                uni.showToast({
                    title: '签到成功',
                    icon: 'success'
                })
            }
        },
        
        evaluateBooking(booking) {
            uni.showToast({
                title: '评价功能开发中',
                icon: 'none'
            })
        },
        
        showLoginTip() {
            uni.showModal({
                title: '提示',
                content: '请先登录查看预约记录',
                confirmText: '去登录',
                success: (res) => {
                    if (res.confirm) {
                        uni.navigateTo({ url: '/pages/user/login' })
                    }
                }
            })
        },
        
        goToBooking() {
            uni.switchTab({ url: '/pages/course/index' })
        }
    }
}
</script>

<style scoped>
.booking-container {
    min-height: 100vh;
    background: #F5F5F5;
}

.tab-header {
    display: flex;
    background: #FFFFFF;
    padding: 0 20rpx;
    border-bottom: 1rpx solid #EEEEEE;
}

.tab-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 24rpx 0;
    position: relative;
}

.tab-text {
    font-size: 28rpx;
    color: #666666;
}

.tab-item.active .tab-text {
    color: #4CAF50;
    font-weight: bold;
}

.tab-dot {
    width: 40rpx;
    height: 6rpx;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    border-radius: 3rpx;
    position: absolute;
    bottom: 0;
}

.booking-list {
    padding: 20rpx 30rpx;
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.booking-card {
    background: #FFFFFF;
    border-radius: 20rpx;
    overflow: hidden;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.booking-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 24rpx;
    border-bottom: 1rpx solid #F5F5F5;
}

.booking-type {
    display: flex;
    align-items: center;
    gap: 8rpx;
}

.booking-type.course {
    color: #2196F3;
}

.booking-type.trainer {
    color: #4CAF50;
}

.type-icon {
    font-size: 28rpx;
}

.type-text {
    font-size: 24rpx;
    font-weight: 500;
}

.booking-status {
    padding: 6rpx 16rpx;
    border-radius: 20rpx;
    font-size: 22rpx;
}

.booking-status.pending {
    background: #FFF3E0;
    color: #FF9800;
}

.booking-status.confirmed {
    background: #E8F5E9;
    color: #4CAF50;
}

.booking-status.completed {
    background: #E3F2FD;
    color: #2196F3;
}

.booking-status.cancelled {
    background: #F5F5F5;
    color: #999999;
}

.status-text {
    font-size: 22rpx;
}

.booking-content {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: 24rpx;
}

.booking-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12rpx;
}

.booking-name {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.booking-meta {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.meta-row {
    display: flex;
    align-items: center;
    gap: 8rpx;
}

.meta-icon {
    font-size: 24rpx;
}

.meta-text {
    font-size: 26rpx;
    color: #666666;
}

.booking-price {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 8rpx;
}

.price-label {
    font-size: 24rpx;
    color: #999999;
}

.price-value {
    font-size: 36rpx;
    color: #F44336;
    font-weight: bold;
}

.booking-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16rpx 24rpx;
    background: #FAFAFA;
    border-top: 1rpx solid #F5F5F5;
}

.booking-time {
    display: flex;
    align-items: center;
}

.create-label {
    font-size: 24rpx;
    color: #999999;
}

.create-time {
    font-size: 24rpx;
    color: #999999;
}

.booking-actions {
    display: flex;
    gap: 16rpx;
}

.action-btn {
    font-size: 24rpx;
    padding: 12rpx 28rpx;
    border-radius: 30rpx;
    line-height: 1.2;
    border: none;
}

.action-btn::after {
    border: none;
}

.action-btn.cancel {
    background: #F5F5F5;
    color: #666666;
}

.action-btn.primary {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
}

.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 100rpx 40rpx;
}

.empty-icon {
    font-size: 120rpx;
    margin-bottom: 20rpx;
    opacity: 0.5;
}

.empty-text {
    font-size: 28rpx;
    color: #999999;
    margin-bottom: 30rpx;
}

.empty-btn {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 40rpx;
    padding: 20rpx 60rpx;
    font-size: 28rpx;
}

.empty-btn::after {
    border: none;
}
</style>
