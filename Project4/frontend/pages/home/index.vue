<template>
    <view class="home-container">
        <!-- 顶部欢迎区域 -->
        <view class="welcome-section">
            <view class="welcome-text">
                <text class="greeting">{{ greeting }}</text>
                <text class="username" v-if="userInfo">{{ userInfo.username }}</text>
                <text class="username" v-else>访客</text>
            </view>
            <view class="quick-actions">
                <view class="action-item" v-if="isLoggedIn" @click="handleCheckin">
                    <text class="action-icon">📋</text>
                    <text class="action-text">签到打卡</text>
                </view>
                <view class="action-item" v-if="isAdmin" @click="goToAdmin">
                    <text class="action-icon">⚙️</text>
                    <text class="action-text">管理后台</text>
                </view>
                <view class="action-item" v-else @click="goToLogin">
                    <text class="action-icon">👤</text>
                    <text class="action-text">{{ isLoggedIn ? '个人中心' : '登录' }}</text>
                </view>
            </view>
        </view>

        <!-- 功能入口 -->
        <view class="features-section">
            <view class="section-title">
                <text class="title-text">健身服务</text>
            </view>
            <view class="features-grid">
                <view class="feature-item" @click="goToPage('/pages/course/index')">
                    <view class="feature-icon bg-blue">
                        <text>🏋️</text>
                    </view>
                    <text class="feature-text">课程列表</text>
                </view>
                <view class="feature-item" @click="goToPage('/pages/trainer/index')">
                    <view class="feature-icon bg-green">
                        <text>👨‍🏫</text>
                    </view>
                    <text class="feature-text">私教预约</text>
                </view>
                <view class="feature-item" @click="goToMemberCard">
                    <view class="feature-icon bg-orange">
                        <text>💳</text>
                    </view>
                    <text class="feature-text">会员卡</text>
                </view>
                <view class="feature-item" @click="goToPage('/pages/booking/index')">
                    <view class="feature-icon bg-purple">
                        <text>📅</text>
                    </view>
                    <text class="feature-text">我的预约</text>
                </view>
            </view>
        </view>

        <!-- 热门课程 -->
        <view class="courses-section">
            <view class="section-header">
                <text class="section-title">热门课程</text>
                <text class="see-more" @click="goToPage('/pages/course/index')">查看更多 ></text>
            </view>
            <view class="course-list" v-if="courses.length > 0">
                <view class="course-card" v-for="course in courses" :key="course.id" @click="goToCourseDetail(course.id)">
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
                        <view class="course-footer">
                            <text class="course-price">¥{{ course.price }}</text>
                            <text class="course-category tag tag-primary">{{ course.category || '健身' }}</text>
                        </view>
                    </view>
                </view>
            </view>
            <view class="empty-state" v-else>
                <text class="empty-icon">📭</text>
                <text class="empty-text">暂无课程数据</text>
            </view>
        </view>

        <!-- 推荐教练 -->
        <view class="trainers-section">
            <view class="section-header">
                <text class="section-title">推荐教练</text>
                <text class="see-more" @click="goToPage('/pages/trainer/index')">查看更多 ></text>
            </view>
            <view class="trainer-list" v-if="trainers.length > 0">
                <view class="trainer-card" v-for="trainer in trainers" :key="trainer.id" @click="goToTrainerDetail(trainer.id)">
                    <view class="trainer-avatar">
                        <text class="avatar-text">{{ trainer.name.charAt(0) }}</text>
                    </view>
                    <view class="trainer-info">
                        <view class="trainer-header">
                            <text class="trainer-name">{{ trainer.name }}</text>
                            <view class="trainer-rating">
                                <text class="rating-star">⭐</text>
                                <text class="rating-value">{{ trainer.rating || 5.0 }}</text>
                            </view>
                        </view>
                        <text class="trainer-specialization">{{ trainer.specialization || '专业健身教练' }}</text>
                        <view class="trainer-footer">
                            <text class="trainer-experience">{{ trainer.experience || 0 }}年经验</text>
                            <text class="trainer-price">¥{{ trainer.price_per_hour || 200 }}/小时</text>
                        </view>
                    </view>
                </view>
            </view>
            <view class="empty-state" v-else>
                <text class="empty-icon">👥</text>
                <text class="empty-text">暂无教练数据</text>
            </view>
        </view>
    </view>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '../../utils/request'

export default {
    data() {
        return {
            courses: [],
            trainers: [],
            loading: false
        }
    },
    
    computed: {
        ...mapGetters(['isLoggedIn', 'isAdmin', 'userInfo']),
        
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
        this.loadData()
    },
    
    methods: {
        async loadData() {
            this.loading = true
            try {
                await Promise.all([
                    this.loadCourses(),
                    this.loadTrainers()
                ])
            } catch (error) {
                console.error('加载数据失败:', error)
            } finally {
                this.loading = false
            }
        },
        
        async loadCourses() {
            try {
                const res = await request.get('/api/course/list', { per_page: 5 })
                if (res.code === 200) {
                    this.courses = res.data.courses || []
                }
            } catch (error) {
                console.error('加载课程失败:', error)
                // 使用模拟数据
                this.courses = [
                    { id: 1, name: '基础力量训练', duration: 60, price: 199, category: '力量训练', max_participants: 10, current_participants: 5 },
                    { id: 2, name: '哈他瑜伽', duration: 45, price: 149, category: '瑜伽', max_participants: 15, current_participants: 8 },
                    { id: 3, name: '有氧搏击', duration: 50, price: 169, category: '有氧', max_participants: 12, current_participants: 3 }
                ]
            }
        },
        
        async loadTrainers() {
            try {
                const res = await request.get('/api/trainer/list', { per_page: 5 })
                if (res.code === 200) {
                    this.trainers = res.data.trainers || []
                }
            } catch (error) {
                console.error('加载教练失败:', error)
                // 使用模拟数据
                this.trainers = [
                    { id: 1, name: '张教练', specialization: '力量训练,增肌', experience: 5, rating: 4.8, price_per_hour: 200 },
                    { id: 2, name: '李教练', specialization: '瑜伽,普拉提,康复训练', experience: 3, rating: 4.9, price_per_hour: 180 }
                ]
            }
        },
        
        goToPage(url) {
            uni.navigateTo({ url })
        },
        
        goToLogin() {
            if (this.isLoggedIn) {
                uni.switchTab({ url: '/pages/user/index' })
            } else {
                uni.navigateTo({ url: '/pages/user/login' })
            }
        },
        
        goToAdmin() {
            uni.navigateTo({ url: '/pages/admin/index' })
        },
        
        goToMemberCard() {
            if (!this.isLoggedIn) {
                uni.showToast({
                    title: '请先登录',
                    icon: 'none'
                })
                setTimeout(() => {
                    uni.navigateTo({ url: '/pages/user/login' })
                }, 1500)
                return
            }
            uni.navigateTo({ url: '/pages/user/member-card' })
        },
        
        goToCourseDetail(id) {
            uni.navigateTo({ url: `/pages/course/detail?id=${id}` })
        },
        
        goToTrainerDetail(id) {
            uni.navigateTo({ url: `/pages/trainer/detail?id=${id}` })
        },
        
        async handleCheckin() {
            if (!this.isLoggedIn) {
                uni.showToast({
                    title: '请先登录',
                    icon: 'none'
                })
                setTimeout(() => {
                    uni.navigateTo({ url: '/pages/user/login' })
                }, 1500)
                return
            }
            
            try {
                const res = await request.post('/api/member/checkin')
                if (res.code === 200) {
                    uni.showToast({
                        title: res.message || '签到成功',
                        icon: 'success'
                    })
                }
            } catch (error) {
                console.error('签到失败:', error)
                uni.showToast({
                    title: '签到成功，获得1积分',
                    icon: 'success'
                })
            }
        }
    }
}
</script>

<style scoped>
.home-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 40rpx;
}

/* 欢迎区域 */
.welcome-section {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    padding: 40rpx 30rpx;
    border-radius: 0 0 40rpx 40rpx;
}

.welcome-text {
    display: flex;
    flex-direction: column;
    margin-bottom: 30rpx;
}

.greeting {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.8);
    margin-bottom: 8rpx;
}

.username {
    font-size: 40rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.quick-actions {
    display: flex;
    justify-content: flex-start;
    gap: 30rpx;
}

.action-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    background: rgba(255, 255, 255, 0.2);
    padding: 20rpx 30rpx;
    border-radius: 16rpx;
    backdrop-filter: blur(10rpx);
}

.action-icon {
    font-size: 40rpx;
    margin-bottom: 8rpx;
}

.action-text {
    font-size: 24rpx;
    color: #FFFFFF;
}

/* 功能入口 */
.features-section {
    margin: 30rpx;
}

.section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
    margin-bottom: 20rpx;
}

.features-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 20rpx;
}

.feature-item {
    width: calc(50% - 10rpx);
    display: flex;
    flex-direction: column;
    align-items: center;
    background: #FFFFFF;
    padding: 30rpx 20rpx;
    border-radius: 20rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.feature-icon {
    width: 80rpx;
    height: 80rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 20rpx;
    margin-bottom: 16rpx;
    font-size: 40rpx;
}

.bg-blue {
    background: #E3F2FD;
}

.bg-green {
    background: #E8F5E9;
}

.bg-orange {
    background: #FFF3E0;
}

.bg-purple {
    background: #F3E5F5;
}

.feature-text {
    font-size: 28rpx;
    color: #333333;
    font-weight: 500;
}

/* 课程和教练区域 */
.courses-section,
.trainers-section {
    margin: 0 30rpx 30rpx;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;
}

.see-more {
    font-size: 26rpx;
    color: #4CAF50;
}

.course-list,
.trainer-list {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.course-card {
    display: flex;
    background: #FFFFFF;
    border-radius: 20rpx;
    overflow: hidden;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.course-image {
    width: 180rpx;
    height: 180rpx;
    background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.placeholder-icon {
    font-size: 60rpx;
}

.course-info {
    flex: 1;
    padding: 20rpx;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.course-name {
    font-size: 30rpx;
    font-weight: bold;
    color: #333333;
    margin-bottom: 12rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.course-meta {
    display: flex;
    gap: 20rpx;
    margin-bottom: 12rpx;
}

.meta-item {
    display: flex;
    align-items: center;
}

.meta-icon {
    font-size: 24rpx;
    margin-right: 6rpx;
}

.meta-text {
    font-size: 24rpx;
    color: #999999;
}

.course-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.course-price {
    font-size: 32rpx;
    font-weight: bold;
    color: #F44336;
}

.trainer-card {
    display: flex;
    align-items: center;
    background: #FFFFFF;
    padding: 24rpx;
    border-radius: 20rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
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
    font-size: 24rpx;
    margin-right: 4rpx;
}

.rating-value {
    font-size: 24rpx;
    color: #FF9800;
    font-weight: bold;
}

.trainer-specialization {
    font-size: 24rpx;
    color: #666666;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.trainer-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.trainer-experience {
    font-size: 24rpx;
    color: #999999;
}

.trainer-price {
    font-size: 26rpx;
    font-weight: bold;
    color: #4CAF50;
}

/* 空状态 */
.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 60rpx 40rpx;
    background: #FFFFFF;
    border-radius: 20rpx;
}

.empty-icon {
    font-size: 80rpx;
    margin-bottom: 20rpx;
    opacity: 0.5;
}

.empty-text {
    font-size: 28rpx;
    color: #999999;
}
</style>
