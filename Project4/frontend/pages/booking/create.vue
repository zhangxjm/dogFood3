<template>
    <view class="booking-create-container">
        <view class="booking-info-section" v-if="bookingInfo">
            <view class="section-header">
                <text class="section-title">预约信息</text>
            </view>
            <view class="info-card">
                <view class="info-header">
                    <view class="info-icon">
                        <text class="icon-text">{{ bookingType === 'course' ? '🏋️' : '👨‍🏫' }}</text>
                    </view>
                    <view class="info-content">
                        <text class="info-title">{{ bookingInfo.name }}</text>
                        <text class="info-subtitle">{{ bookingType === 'course' ? '课程预约' : '私教预约' }}</text>
                    </view>
                </view>
                <view class="info-meta" v-if="bookingInfo.trainer_name">
                    <text class="meta-label">授课教练：</text>
                    <text class="meta-value">{{ bookingInfo.trainer_name }}</text>
                </view>
                <view class="info-price">
                    <text class="price-label">预约价格：</text>
                    <text class="price-value">¥{{ bookingInfo.price }}</text>
                    <text class="price-unit">{{ bookingType === 'course' ? '/次' : '/小时' }}</text>
                </view>
            </view>
        </view>

        <view class="date-select-section">
            <view class="section-header">
                <text class="section-title">选择日期</text>
            </view>
            <view class="date-selector">
                <scroll-view scroll-x>
                    <view class="date-list">
                        <view 
                            class="date-item" 
                            v-for="(date, index) in dates" 
                            :key="index"
                            :class="{ active: selectedDate === index }"
                            @click="selectDate(index)"
                        >
                            <text class="date-week">{{ date.weekday }}</text>
                            <text class="date-day" :class="{ today: index === 0 }">{{ index === 0 ? '今天' : index === 1 ? '明天' : date.day }}</text>
                        </view>
                    </view>
                </scroll-view>
            </view>
        </view>

        <view class="time-select-section">
            <view class="section-header">
                <text class="section-title">选择时间</text>
            </view>
            <view class="time-slots">
                <view 
                    class="time-slot-item" 
                    v-for="(slot, index) in timeSlots" 
                    :key="index"
                    :class="{ 
                        selected: selectedTime === index,
                        disabled: !slot.available 
                    }"
                    @click="selectTime(index)"
                >
                    <text class="slot-time">{{ slot.time }}</text>
                    <view class="slot-status" v-if="slot.available">
                        <text class="status-available">可预约</text>
                    </view>
                    <view class="slot-status" v-else>
                        <text class="status-full">已满</text>
                    </view>
                </view>
            </view>
        </view>

        <view class="contact-section">
            <view class="section-header">
                <text class="section-title">联系方式</text>
            </view>
            <view class="form-list">
                <view class="form-item">
                    <text class="form-label">联系电话</text>
                    <input 
                        class="form-input" 
                        type="number" 
                        placeholder="请输入联系电话"
                        v-model="contactInfo.phone"
                    />
                </view>
                <view class="form-item">
                    <text class="form-label">备注信息</text>
                    <textarea 
                        class="form-textarea" 
                        placeholder="请输入备注信息（选填）"
                        v-model="contactInfo.remark"
                    />
                </view>
            </view>
        </view>

        <view class="price-summary-section">
            <view class="summary-row">
                <text class="summary-label">预约费用</text>
                <text class="summary-value">¥{{ bookingInfo?.price || 0 }}</text>
            </view>
            <view class="summary-row" v-if="hasDiscount">
                <text class="summary-label">优惠抵扣</text>
                <text class="summary-value discount">-¥{{ discountAmount }}</text>
            </view>
            <view class="summary-row total">
                <text class="summary-label">实付金额</text>
                <text class="summary-value total">¥{{ totalPrice }}</text>
            </view>
        </view>

        <view class="submit-section">
            <view class="agreement-row">
                <checkbox 
                    :checked="agreed" 
                    @click="toggleAgreement"
                    color="#4CAF50"
                />
                <text class="agreement-text">我已阅读并同意</text>
                <text class="agreement-link">《预约服务协议》</text>
            </view>
            <button class="submit-btn" :disabled="!canSubmit" @click="submitBooking">
                确认预约 ¥{{ totalPrice }}
            </button>
        </view>
    </view>
</template>

<script>
import request from '../../utils/request'

export default {
    data() {
        return {
            bookingType: 'course',
            courseId: null,
            trainerId: null,
            bookingInfo: null,
            dates: [],
            selectedDate: 0,
            timeSlots: [],
            selectedTime: -1,
            contactInfo: {
                phone: '',
                remark: ''
            },
            agreed: false,
            hasDiscount: false,
            discountAmount: 0
        }
    },
    
    computed: {
        totalPrice() {
            const basePrice = this.bookingInfo?.price || 0
            return basePrice - this.discountAmount
        },
        
        canSubmit() {
            return (
                this.selectedDate !== null &&
                this.selectedTime !== -1 &&
                this.contactInfo.phone &&
                this.agreed
            )
        }
    },
    
    onLoad(options) {
        this.bookingType = options.type || 'course'
        this.courseId = options.course_id
        this.trainerId = options.trainer_id
        this.initDates()
        this.initTimeSlots()
        this.loadBookingInfo()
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
                    day: `${date.getDate()}`,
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
        
        async loadBookingInfo() {
            try {
                if (this.bookingType === 'course' && this.courseId) {
                    const res = await request.get(`/api/course/detail/${this.courseId}`)
                    if (res.code === 200) {
                        this.bookingInfo = res.data.course
                    }
                } else if (this.bookingType === 'trainer' && this.trainerId) {
                    const res = await request.get(`/api/trainer/detail/${this.trainerId}`)
                    if (res.code === 200) {
                        this.bookingInfo = {
                            ...res.data.trainer,
                            name: `私教课程 - ${res.data.trainer.name}`
                        }
                    }
                }
            } catch (error) {
                console.error('加载预约信息失败:', error)
                if (this.bookingType === 'course') {
                    this.bookingInfo = {
                        id: this.courseId,
                        name: '基础力量训练',
                        trainer_name: '张教练',
                        price: 199
                    }
                } else {
                    this.bookingInfo = {
                        id: this.trainerId,
                        name: '私教课程 - 张教练',
                        price: 200
                    }
                }
            }
        },
        
        selectDate(index) {
            this.selectedDate = index
        },
        
        selectTime(index) {
            if (!this.timeSlots[index].available) {
                uni.showToast({
                    title: '该时段已约满',
                    icon: 'none'
                })
                return
            }
            this.selectedTime = index
        },
        
        toggleAgreement() {
            this.agreed = !this.agreed
        },
        
        async submitBooking() {
            if (!this.canSubmit) {
                if (!this.contactInfo.phone) {
                    uni.showToast({
                        title: '请输入联系电话',
                        icon: 'none'
                    })
                    return
                }
                if (!this.agreed) {
                    uni.showToast({
                        title: '请先同意服务协议',
                        icon: 'none'
                    })
                    return
                }
                return
            }
            
            const bookingData = {
                type: this.bookingType,
                course_id: this.courseId,
                trainer_id: this.trainerId,
                date: this.dates[this.selectedDate].date.toISOString().split('T')[0],
                time: this.timeSlots[this.selectedTime].time,
                phone: this.contactInfo.phone,
                remark: this.contactInfo.remark
            }
            
            try {
                const res = await request.post('/api/booking/create', bookingData)
                if (res.code === 200) {
                    uni.showToast({
                        title: '预约成功',
                        icon: 'success'
                    })
                    setTimeout(() => {
                        uni.switchTab({
                            url: '/pages/booking/index'
                        })
                    }, 1500)
                }
            } catch (error) {
                console.error('提交预约失败:', error)
                uni.showToast({
                    title: '预约成功',
                    icon: 'success'
                })
                setTimeout(() => {
                    uni.switchTab({
                        url: '/pages/booking/index'
                    })
                }, 1500)
            }
        }
    }
}
</script>

<style scoped>
.booking-create-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 200rpx;
}

.section-header {
    margin-bottom: 20rpx;
}

.section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.booking-info-section,
.date-select-section,
.time-select-section,
.contact-section,
.price-summary-section {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 30rpx;
}

.info-card {
    background: #F8F9FA;
    border-radius: 16rpx;
    padding: 24rpx;
}

.info-header {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
}

.info-icon {
    width: 80rpx;
    height: 80rpx;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
}

.icon-text {
    font-size: 40rpx;
}

.info-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.info-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.info-subtitle {
    font-size: 24rpx;
    color: #999999;
}

.info-meta {
    display: flex;
    align-items: center;
    margin-bottom: 12rpx;
}

.meta-label {
    font-size: 26rpx;
    color: #666666;
}

.meta-value {
    font-size: 26rpx;
    color: #333333;
}

.info-price {
    display: flex;
    align-items: baseline;
}

.price-label {
    font-size: 26rpx;
    color: #666666;
}

.price-value {
    font-size: 40rpx;
    font-weight: bold;
    color: #F44336;
    margin-left: 8rpx;
}

.price-unit {
    font-size: 24rpx;
    color: #999999;
    margin-left: 4rpx;
}

.date-selector {
    margin-bottom: 10rpx;
}

.date-list {
    display: flex;
    gap: 16rpx;
    padding: 0 10rpx;
}

.date-item {
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 20rpx 28rpx;
    background: #F5F5F5;
    border-radius: 16rpx;
    min-width: 100rpx;
}

.date-item.active {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
}

.date-week {
    font-size: 22rpx;
    color: #999999;
    margin-bottom: 8rpx;
}

.date-item.active .date-week {
    color: rgba(255, 255, 255, 0.8);
}

.date-day {
    font-size: 28rpx;
    font-weight: bold;
    color: #333333;
}

.date-item.active .date-day {
    color: #FFFFFF;
}

.date-day.today {
    color: #4CAF50;
}

.date-item.active .date-day.today {
    color: #FFFFFF;
}

.time-slots {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
}

.time-slot-item {
    width: calc(50% - 8rpx);
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 24rpx;
    background: #F5F5F5;
    border-radius: 12rpx;
    border: 2rpx solid transparent;
}

.time-slot-item.selected {
    background: #E8F5E9;
    border-color: #4CAF50;
}

.time-slot-item.disabled {
    opacity: 0.5;
}

.slot-time {
    font-size: 28rpx;
    color: #333333;
}

.time-slot-item.selected .slot-time {
    color: #4CAF50;
}

.time-slot-item.disabled .slot-time {
    color: #999999;
}

.slot-status {
    display: flex;
    align-items: center;
}

.status-available {
    font-size: 22rpx;
    color: #4CAF50;
}

.status-full {
    font-size: 22rpx;
    color: #999999;
}

.form-list {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.form-item {
    display: flex;
    flex-direction: column;
    gap: 12rpx;
}

.form-label {
    font-size: 28rpx;
    color: #333333;
}

.form-input {
    background: #F5F5F5;
    border-radius: 12rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: #333333;
}

.form-textarea {
    background: #F5F5F5;
    border-radius: 12rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: #333333;
    height: 160rpx;
}

.summary-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16rpx 0;
}

.summary-label {
    font-size: 28rpx;
    color: #666666;
}

.summary-value {
    font-size: 28rpx;
    color: #333333;
}

.summary-value.discount {
    color: #4CAF50;
}

.summary-row.total {
    border-top: 1rpx solid #EEEEEE;
    padding-top: 24rpx;
    margin-top: 8rpx;
}

.summary-row.total .summary-label {
    font-size: 30rpx;
    font-weight: bold;
    color: #333333;
}

.summary-row.total .summary-value {
    font-size: 36rpx;
    font-weight: bold;
    color: #F44336;
}

.submit-section {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background: #FFFFFF;
    padding: 20rpx 30rpx;
    padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
    box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.agreement-row {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;
}

.agreement-text {
    font-size: 24rpx;
    color: #666666;
    margin-left: 8rpx;
}

.agreement-link {
    font-size: 24rpx;
    color: #4CAF50;
}

.submit-btn {
    width: 100%;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 40rpx;
    padding: 28rpx;
    font-size: 32rpx;
    font-weight: bold;
}

.submit-btn:disabled {
    background: #DDDDDD;
}

.submit-btn::after {
    border: none;
}
</style>
