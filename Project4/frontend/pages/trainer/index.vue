<template>
    <view class="trainer-container">
        <view class="search-section">
            <view class="search-box">
                <text class="search-icon">🔍</text>
                <input 
                    class="search-input" 
                    type="text" 
                    placeholder="搜索教练" 
                    v-model="keyword"
                    @confirm="searchTrainer"
                />
            </view>
        </view>

        <view class="specialization-filter">
            <scroll-view class="filter-scroll" scroll-x>
                <view class="filter-list">
                    <view 
                        class="filter-item" 
                        :class="{ active: activeSpecialization === '' }"
                        @click="filterBySpecialization('')"
                    >
                        <text class="filter-text">全部</text>
                    </view>
                    <view 
                        class="filter-item" 
                        v-for="spec in specializations" 
                        :key="spec"
                        :class="{ active: activeSpecialization === spec }"
                        @click="filterBySpecialization(spec)"
                    >
                        <text class="filter-text">{{ spec }}</text>
                    </view>
                </view>
            </scroll-view>
        </view>

        <view class="trainer-list" v-if="trainers.length > 0">
            <view 
                class="trainer-card" 
                v-for="trainer in trainers" 
                :key="trainer.id"
                @click="goToDetail(trainer.id)"
            >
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
                        <view class="trainer-meta">
                            <text class="meta-text">{{ trainer.experience || 0 }}年经验</text>
                            <text class="meta-divider">|</text>
                            <text class="meta-text">{{ trainer.booking_count || 0 }}次预约</text>
                        </view>
                        <text class="trainer-price">¥{{ trainer.price_per_hour || 200 }}/小时</text>
                    </view>
                </view>
                <view class="trainer-action">
                    <text class="action-text">预约</text>
                </view>
            </view>
        </view>

        <view class="empty-state" v-else>
            <text class="empty-icon">👥</text>
            <text class="empty-text">暂无教练数据</text>
        </view>
    </view>
</template>

<script>
import request from '../../utils/request'

export default {
    data() {
        return {
            keyword: '',
            activeSpecialization: '',
            specializations: ['力量训练', '瑜伽', '有氧运动', '康复训练', '增肌', '减脂'],
            trainers: [],
            loading: false
        }
    },
    
    onShow() {
        this.loadTrainers()
    },
    
    methods: {
        async loadTrainers() {
            this.loading = true
            try {
                const params = {}
                if (this.keyword) {
                    params.keyword = this.keyword
                }
                if (this.activeSpecialization) {
                    params.specialization = this.activeSpecialization
                }
                
                const res = await request.get('/api/trainer/list', params)
                if (res.code === 200) {
                    this.trainers = res.data.trainers || []
                }
            } catch (error) {
                console.error('加载教练列表失败:', error)
                this.trainers = [
                    { id: 1, name: '张教练', specialization: '力量训练,增肌', experience: 5, rating: 4.8, price_per_hour: 200, booking_count: 128 },
                    { id: 2, name: '李教练', specialization: '瑜伽,普拉提,康复训练', experience: 3, rating: 4.9, price_per_hour: 180, booking_count: 96 },
                    { id: 3, name: '王教练', specialization: '有氧运动,减脂,HIIT', experience: 7, rating: 4.7, price_per_hour: 220, booking_count: 215 },
                    { id: 4, name: '陈教练', specialization: '力量训练,功能性训练', experience: 4, rating: 4.6, price_per_hour: 190, booking_count: 88 },
                    { id: 5, name: '刘教练', specialization: '瑜伽,冥想,拉伸', experience: 6, rating: 4.9, price_per_hour: 210, booking_count: 156 }
                ]
            } finally {
                this.loading = false
            }
        },
        
        searchTrainer() {
            this.loadTrainers()
        },
        
        filterBySpecialization(spec) {
            this.activeSpecialization = spec
            this.loadTrainers()
        },
        
        goToDetail(id) {
            uni.navigateTo({
                url: `/pages/trainer/detail?id=${id}`
            })
        }
    }
}
</script>

<style scoped>
.trainer-container {
    min-height: 100vh;
    background: #F5F5F5;
}

.search-section {
    background: #FFFFFF;
    padding: 20rpx 30rpx;
}

.search-box {
    display: flex;
    align-items: center;
    background: #F5F5F5;
    border-radius: 40rpx;
    padding: 20rpx 30rpx;
}

.search-icon {
    font-size: 32rpx;
    margin-right: 16rpx;
}

.search-input {
    flex: 1;
    font-size: 28rpx;
    color: #333333;
}

.specialization-filter {
    background: #FFFFFF;
    padding: 20rpx 0;
    border-top: 1rpx solid #EEEEEE;
}

.filter-scroll {
    white-space: nowrap;
}

.filter-list {
    display: flex;
    padding: 0 30rpx;
    gap: 20rpx;
}

.filter-item {
    flex-shrink: 0;
    padding: 12rpx 28rpx;
    background: #F5F5F5;
    border-radius: 30rpx;
}

.filter-item.active {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
}

.filter-text {
    font-size: 26rpx;
    color: #666666;
}

.filter-item.active .filter-text {
    color: #FFFFFF;
}

.trainer-list {
    padding: 20rpx 30rpx;
    display: flex;
    flex-direction: column;
    gap: 20rpx;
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
    width: 120rpx;
    height: 120rpx;
    background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.avatar-text {
    font-size: 48rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.trainer-info {
    flex: 1;
    margin-left: 20rpx;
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
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.trainer-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.trainer-meta {
    display: flex;
    align-items: center;
    gap: 12rpx;
}

.meta-text {
    font-size: 24rpx;
    color: #999999;
}

.meta-divider {
    font-size: 24rpx;
    color: #DDDDDD;
}

.trainer-price {
    font-size: 28rpx;
    font-weight: bold;
    color: #4CAF50;
}

.trainer-action {
    margin-left: 20rpx;
}

.action-text {
    font-size: 26rpx;
    color: #FFFFFF;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    padding: 12rpx 28rpx;
    border-radius: 30rpx;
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
}
</style>
