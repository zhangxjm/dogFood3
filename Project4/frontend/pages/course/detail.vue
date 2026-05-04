<template>
    <view class="course-detail-container">
        <view class="course-header" v-if="course">
            <view class="course-image">
                <text class="placeholder-icon">💪</text>
            </view>
            <view class="course-info">
                <text class="course-name">{{ course.name }}</text>
                <view class="course-meta">
                    <view class="meta-item">
                        <text class="meta-icon">⏱️</text>
                        <text class="meta-text">{{ course.duration }}分钟</text>
                    </view>
                    <view class="meta-item">
                        <text class="meta-icon">👥</text>
                        <text class="meta-text">{{ course.current_participants || 0 }}/{{ course.max_participants }}人</text>
                    </view>
                </view>
                <view class="course-tags">
                    <text class="tag tag-primary">{{ course.category || '健身' }}</text>
                    <text class="tag tag-default" v-if="course.difficulty">难度: {{ course.difficulty }}</text>
                </view>
            </view>
        </view>

        <view class="course-price-section" v-if="course">
            <view class="price-info">
                <text class="price-label">课程价格</text>
                <view class="price-value">
                    <text class="currency">¥</text>
                    <text class="amount">{{ course.price }}</text>
                    <text class="unit">/次</text>
                </view>
            </view>
            <button class="book-btn" @click="goToBooking">立即预约</button>
        </view>

        <view class="course-description">
            <view class="section-header">
                <text class="section-title">课程介绍</text>
            </view>
            <view class="description-content">
                <text class="description-text">{{ course?.description || '该课程是一门综合性的健身课程，适合各水平的健身爱好者参与。课程内容包括热身、主训练和拉伸三个部分，帮助您全面提升身体素质。' }}</text>
            </view>
        </view>

        <view class="trainer-section" v-if="trainer">
            <view class="section-header">
                <text class="section-title">授课教练</text>
            </view>
            <view class="trainer-card" @click="goToTrainerDetail">
                <view class="trainer-avatar">
                    <text class="avatar-text">{{ trainer.name?.charAt(0) || '教' }}</text>
                </view>
                <view class="trainer-info">
                    <view class="trainer-header">
                        <text class="trainer-name">{{ trainer.name || '张教练' }}</text>
                        <view class="trainer-rating">
                            <text class="rating-star">⭐</text>
                            <text class="rating-value">{{ trainer.rating || 4.8 }}</text>
                        </view>
                    </view>
                    <text class="trainer-specialization">{{ trainer.specialization || '专业健身教练' }}</text>
                    <text class="trainer-experience">{{ trainer.experience || 5 }}年经验</text>
                </view>
            </view>
        </view>

        <view class="schedule-section">
            <view class="section-header">
                <text class="section-title">课程安排</text>
            </view>
            <view class="schedule-list">
                <view class="schedule-item" v-for="(schedule, index) in schedules" :key="index">
                    <view class="schedule-date">
                        <text class="date-day">{{ schedule.day }}</text>
                        <text class="date-week">{{ schedule.weekday }}</text>
                    </view>
                    <view class="schedule-time">
                        <text class="time-text">{{ schedule.time }}</text>
                    </view>
                    <view class="schedule-status">
                        <text class="status-available" v-if="schedule.available">可预约</text>
                        <text class="status-full" v-else>已满</text>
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
            courseId: null,
            course: null,
            trainer: null,
            schedules: [
                { day: '今天', weekday: '周一', time: '14:00 - 15:00', available: true },
                { day: '明天', weekday: '周二', time: '10:00 - 11:00', available: true },
                { day: '后天', weekday: '周三', time: '16:00 - 17:00', available: false },
                { day: '01-20', weekday: '周四', time: '14:00 - 15:00', available: true }
            ]
        }
    },
    
    onLoad(options) {
        this.courseId = options.id
        this.loadCourseDetail()
    },
    
    methods: {
        async loadCourseDetail() {
            try {
                const res = await request.get(`/api/course/detail/${this.courseId}`)
                if (res.code === 200) {
                    this.course = res.data.course
                    if (this.course.trainer_id) {
                        this.loadTrainer(this.course.trainer_id)
                    }
                }
            } catch (error) {
                console.error('加载课程详情失败:', error)
                this.course = {
                    id: this.courseId,
                    name: '基础力量训练',
                    description: '该课程是一门综合性的健身课程，适合各水平的健身爱好者参与。课程内容包括热身、主训练和拉伸三个部分，帮助您全面提升身体素质。',
                    duration: 60,
                    price: 199,
                    category: '力量训练',
                    max_participants: 10,
                    current_participants: 5,
                    difficulty: '中级'
                }
                this.trainer = {
                    id: 1,
                    name: '张教练',
                    specialization: '力量训练,增肌',
                    experience: 5,
                    rating: 4.8
                }
            }
        },
        
        async loadTrainer(trainerId) {
            try {
                const res = await request.get(`/api/trainer/detail/${trainerId}`)
                if (res.code === 200) {
                    this.trainer = res.data.trainer
                }
            } catch (error) {
                console.error('加载教练信息失败:', error)
            }
        },
        
        goToBooking() {
            uni.navigateTo({
                url: `/pages/booking/create?type=course&course_id=${this.courseId}`
            })
        },
        
        goToTrainerDetail() {
            if (this.trainer?.id) {
                uni.navigateTo({
                    url: `/pages/trainer/detail?id=${this.trainer.id}`
                })
            }
        }
    }
}
</script>

<style scoped>
.course-detail-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 40rpx;
}

.course-header {
    background: #FFFFFF;
    padding: 30rpx;
    display: flex;
    gap: 20rpx;
}

.course-image {
    width: 200rpx;
    height: 200rpx;
    background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
    border-radius: 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.placeholder-icon {
    font-size: 80rpx;
}

.course-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.course-name {
    font-size: 36rpx;
    font-weight: bold;
    color: #333333;
    margin-bottom: 16rpx;
}

.course-meta {
    display: flex;
    gap: 24rpx;
    margin-bottom: 16rpx;
}

.meta-item {
    display: flex;
    align-items: center;
}

.meta-icon {
    font-size: 28rpx;
    margin-right: 8rpx;
}

.meta-text {
    font-size: 26rpx;
    color: #666666;
}

.course-tags {
    display: flex;
    gap: 12rpx;
    flex-wrap: wrap;
}

.tag {
    font-size: 22rpx;
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
}

.tag-primary {
    background: #E8F5E9;
    color: #4CAF50;
}

.tag-default {
    background: #F5F5F5;
    color: #666666;
}

.course-price-section {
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

.section-header {
    margin-bottom: 20rpx;
}

.section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.course-description,
.trainer-section,
.schedule-section {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 30rpx;
}

.description-text {
    font-size: 28rpx;
    color: #666666;
    line-height: 1.8;
}

.trainer-card {
    display: flex;
    align-items: center;
    background: #F8F9FA;
    padding: 24rpx;
    border-radius: 16rpx;
}

.trainer-avatar {
    width: 100rpx;
    height: 100rpx;
    background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
    flex-shrink: 0;
}

.avatar-text {
    font-size: 40rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.trainer-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.trainer-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.trainer-name {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.trainer-rating {
    display: flex;
    align-items: center;
}

.rating-star {
    font-size: 28rpx;
    margin-right: 4rpx;
}

.rating-value {
    font-size: 28rpx;
    color: #FF9800;
    font-weight: bold;
}

.trainer-specialization {
    font-size: 26rpx;
    color: #666666;
}

.trainer-experience {
    font-size: 24rpx;
    color: #999999;
}

.schedule-list {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}

.schedule-item {
    display: flex;
    align-items: center;
    background: #F8F9FA;
    padding: 24rpx;
    border-radius: 16rpx;
}

.schedule-date {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 100rpx;
    flex-shrink: 0;
}

.date-day {
    font-size: 30rpx;
    font-weight: bold;
    color: #333333;
}

.date-week {
    font-size: 22rpx;
    color: #999999;
}

.schedule-time {
    flex: 1;
    margin-left: 20rpx;
}

.time-text {
    font-size: 28rpx;
    color: #666666;
}

.status-available {
    font-size: 24rpx;
    color: #4CAF50;
    background: #E8F5E9;
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
}

.status-full {
    font-size: 24rpx;
    color: #999999;
    background: #F5F5F5;
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
}
</style>
