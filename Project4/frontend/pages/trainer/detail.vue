<template>
    <view class="trainer-detail-container">
        <view class="trainer-header" v-if="trainer">
            <view class="trainer-avatar">
                <text class="avatar-text">{{ trainer.name?.charAt(0) || '教' }}</text>
            </view>
            <view class="trainer-info">
                <text class="trainer-name">{{ trainer.name || '张教练' }}</text>
                <view class="trainer-rating">
                    <text class="rating-star">⭐</text>
                    <text class="rating-value">{{ trainer.rating || 5.0 }}</text>
                    <text class="rating-count">({{ trainer.rating_count || 0 }}评价)</text>
                </view>
                <view class="trainer-meta">
                    <text class="meta-text">{{ trainer.experience || 0 }}年经验</text>
                    <text class="meta-divider">|</text>
                    <text class="meta-text">{{ trainer.booking_count || 0 }}次预约</text>
                </view>
            </view>
        </view>

        <view class="trainer-price-section" v-if="trainer">
            <view class="price-info">
                <text class="price-label">预约价格</text>
                <view class="price-value">
                    <text class="currency">¥</text>
                    <text class="amount">{{ trainer.price_per_hour || 200 }}</text>
                    <text class="unit">/小时</text>
                </view>
            </view>
            <button class="book-btn" @click="goToBooking">立即预约</button>
        </view>

        <view class="trainer-section">
            <view class="section-header">
                <text class="section-title">擅长领域</text>
            </view>
            <view class="specialization-list">
                <text class="specialization-tag" v-for="(spec, index) in specializations" :key="index">{{ spec }}</text>
            </view>
        </view>

        <view class="trainer-section">
            <view class="section-header">
                <text class="section-title">个人简介</text>
            </view>
            <view class="bio-content">
                <text class="bio-text">{{ trainer?.bio || '该教练拥有丰富的健身指导经验，擅长根据学员的身体状况和健身目标制定个性化训练计划。教学风格严谨而不失趣味，帮助学员在轻松愉快的氛围中达成健身目标。' }}</text>
            </view>
        </view>

        <view class="trainer-section">
            <view class="section-header">
                <text class="section-title">可预约时间</text>
            </view>
            <view class="schedule-section">
                <view class="date-selector">
                    <scroll-view scroll-x>
                        <view class="date-list">
                            <view 
                                class="date-item" 
                                v-for="(date, index) in dates" 
                                :key="index"
                                :class="{ active: activeDate === index }"
                                @click="selectDate(index)"
                            >
                                <text class="date-day">{{ date.day }}</text>
                                <text class="date-week">{{ date.weekday }}</text>
                            </view>
                        </view>
                    </scroll-view>
                </view>
                <view class="time-slots">
                    <view class="time-slot-item" v-for="(slot, index) in timeSlots" :key="index">
                        <view class="time-info">
                            <text class="time-text">{{ slot.time }}</text>
                            <text class="time-status" :class="slot.available ? 'available' : 'full'">
                                {{ slot.available ? '可预约' : '已约满' }}
                            </text>
                        </view>
                        <button 
                            class="slot-btn" 
                            :class="{ disabled: !slot.available }"
                            :disabled="!slot.available"
                            @click="selectTime(slot)"
                        >
                            {{ slot.available ? '选择' : '已满' }}
                        </button>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script>
import request from '../../utils/request'

export default {
    data() {
        return {
            trainerId: null,
            trainer: null,
            specializations: [],
            activeDate: 0,
            dates: [],
            timeSlots: []
        }
    },
    
    onLoad(options) {
        this.trainerId = options.id
        this.initDates()
        this.initTimeSlots()
        this.loadTrainerDetail()
    },
    
    methods: {
        initDates() {
            const today = new Date()
            const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
            this.dates = []
            for (let i = 0; i < 7; i++) {
                const date = new Date(today)
                date.setDate(today.getDate() + i)
                this.dates.push({
                    day: i === 0 ? '今天' : i === 1 ? '明天' : `${date.getDate()}`,
                    weekday: weekdays[date.getDay()],
                    date: date
                })
            }
        },
        
        initTimeSlots() {
            this.timeSlots = [
                { time: '09:00 - 10:00', available: true },
                { time: '10:00 - 11:00', available: true },
                { time: '11:00 - 12:00', available: false },
                { time: '14:00 - 15:00', available: true },
                { time: '15:00 - 16:00', available: true },
                { time: '16:00 - 17:00', available: false },
                { time: '17:00 - 18:00', available: true },
                { time: '19:00 - 20:00', available: true },
                { time: '20:00 - 21:00', available: true }
            ]
        },
        
        async loadTrainerDetail() {
            try {
                const res = await request.get(`/api/trainer/detail/${this.trainerId}`)
                if (res.code === 200) {
                    this.trainer = res.data.trainer
                    if (this.trainer.specialization) {
                        this.specializations = this.trainer.specialization.split(/[,，]/)
                    }
                }
            } catch (error) {
                console.error('加载教练详情失败:', error)
                this.trainer = {
                    id: this.trainerId,
                    name: '张教练',
                    specialization: '力量训练,增肌,减脂',
                    experience: 5,
                    rating: 4.8,
                    rating_count: 128,
                    price_per_hour: 200,
                    booking_count: 256,
                    bio: '该教练拥有丰富的健身指导经验，擅长根据学员的身体状况和健身目标制定个性化训练计划。教学风格严谨而不失趣味，帮助学员在轻松愉快的氛围中达成健身目标。'
                }
                this.specializations = ['力量训练', '增肌', '减脂']
            }
        },
        
        selectDate(index) {
            this.activeDate = index
        },
        
        selectTime(slot) {
            if (!slot.available) return
            uni.showToast({
                title: '请点击下方立即预约按钮',
                icon: 'none'
            })
        },
        
        goToBooking() {
            uni.navigateTo({
                url: `/pages/booking/create?type=trainer&trainer_id=${this.trainerId}`
            })
        }
    }
}
</script>

<style scoped>
.trainer-detail-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 40rpx;
}

.trainer-header {
    background: #FFFFFF;
    padding: 40rpx 30rpx;
    display: flex;
    align-items: center;
    gap: 24rpx;
}

.trainer-avatar {
    width: 160rpx;
    height: 160rpx;
    background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.avatar-text {
    font-size: 64rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.trainer-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12rpx;
}

.trainer-name {
    font-size: 40rpx;
    font-weight: bold;
    color: #333333;
}

.trainer-rating {
    display: flex;
    align-items: center;
    gap: 8rpx;
}

.rating-star {
    font-size: 28rpx;
}

.rating-value {
    font-size: 28rpx;
    color: #FF9800;
    font-weight: bold;
}

.rating-count {
    font-size: 24rpx;
    color: #999999;
}

.trainer-meta {
    display: flex;
    align-items: center;
    gap: 16rpx;
}

.meta-text {
    font-size: 26rpx;
    color: #666666;
}

.meta-divider {
    font-size: 26rpx;
    color: #DDDDDD;
}

.trainer-price-section {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 30rpx;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.price-info {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.price-label {
    font-size: 26rpx;
    color: #999999;
}

.price-value {
    display: flex;
    align-items: baseline;
}

.currency {
    font-size: 28rpx;
    color: #F44336;
    font-weight: bold;
}

.amount {
    font-size: 48rpx;
    color: #F44336;
    font-weight: bold;
}

.unit {
    font-size: 24rpx;
    color: #999999;
    margin-left: 8rpx;
}

.book-btn {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 40rpx;
    padding: 20rpx 60rpx;
    font-size: 30rpx;
    font-weight: bold;
}

.book-btn::after {
    border: none;
}

.trainer-section {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 30rpx;
}

.section-header {
    margin-bottom: 20rpx;
}

.section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.specialization-list {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
}

.specialization-tag {
    font-size: 26rpx;
    color: #4CAF50;
    background: #E8F5E9;
    padding: 12rpx 24rpx;
    border-radius: 30rpx;
}

.bio-text {
    font-size: 28rpx;
    color: #666666;
    line-height: 1.8;
}

.date-selector {
    margin-bottom: 24rpx;
}

.date-list {
    display: flex;
    gap: 16rpx;
    padding: 0 30rpx;
}

.date-item {
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16rpx 28rpx;
    background: #F5F5F5;
    border-radius: 16rpx;
}

.date-item.active {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
}

.date-day {
    font-size: 30rpx;
    font-weight: bold;
    color: #333333;
}

.date-item.active .date-day {
    color: #FFFFFF;
}

.date-week {
    font-size: 22rpx;
    color: #999999;
    margin-top: 4rpx;
}

.date-item.active .date-week {
    color: rgba(255, 255, 255, 0.8);
}

.time-slots {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}

.time-slot-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: #F8F9FA;
    padding: 24rpx;
    border-radius: 16rpx;
}

.time-info {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.time-text {
    font-size: 30rpx;
    color: #333333;
    font-weight: 500;
}

.time-status {
    font-size: 24rpx;
}

.time-status.available {
    color: #4CAF50;
}

.time-status.full {
    color: #999999;
}

.slot-btn {
    font-size: 26rpx;
    color: #FFFFFF;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    border: none;
    border-radius: 30rpx;
    padding: 12rpx 32rpx;
    line-height: 1.2;
}

.slot-btn::after {
    border: none;
}

.slot-btn.disabled {
    background: #DDDDDD;
    color: #999999;
}
</style>
