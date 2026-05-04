<template>
    <view class="course-container">
        <!-- 搜索和筛选 -->
        <view class="search-section">
            <view class="search-box">
                <text class="search-icon">🔍</text>
                <input 
                    v-model="searchKeyword" 
                    type="text" 
                    placeholder="搜索课程..."
                    class="search-input"
                    @confirm="handleSearch"
                />
            </view>
        </view>
        
        <!-- 分类筛选 -->
        <view class="category-section" v-if="categories.length > 0">
            <scroll-view scroll-x="true" class="category-scroll">
                <view class="category-list">
                    <view 
                        class="category-item" 
                        :class="{ active: activeCategory === '' }"
                        @click="selectCategory('')"
                    >
                        <text>全部</text>
                    </view>
                    <view 
                        class="category-item" 
                        :class="{ active: activeCategory === category }"
                        v-for="category in categories" 
                        :key="category"
                        @click="selectCategory(category)"
                    >
                        <text>{{ category }}</text>
                    </view>
                </view>
            </scroll-view>
        </view>

        <!-- 课程列表 -->
        <view class="course-list">
            <view 
                class="course-card" 
                v-for="course in courses" 
                :key="course.id"
                @click="goToDetail(course.id)"
            >
                <view class="course-image">
                    <text class="placeholder-icon">💪</text>
                    <view class="course-badge" v-if="course.category">
                        <text class="badge-text">{{ course.category }}</text>
                    </view>
                </view>
                <view class="course-info">
                    <view class="course-header">
                        <text class="course-name">{{ course.name }}</text>
                        <view class="course-rating" v-if="course.trainer">
                            <text class="rating-star">⭐</text>
                            <text class="rating-value">{{ course.trainer.rating || 5.0 }}</text>
                        </view>
                    </view>
                    
                    <text class="course-desc">{{ course.description || '专业健身课程，科学训练方案' }}</text>
                    
                    <view class="course-meta">
                        <view class="meta-item">
                            <text class="meta-icon">⏱️</text>
                            <text class="meta-text">{{ course.duration }}分钟</text>
                        </view>
                        <view class="meta-item">
                            <text class="meta-icon">👥</text>
                            <text class="meta-text">{{ course.current_participants || 0 }}/{{ course.max_participants || 10 }}人</text>
                        </view>
                        <view class="meta-item" v-if="course.trainer">
                            <text class="meta-icon">👨‍🏫</text>
                            <text class="meta-text">{{ course.trainer.name }}</text>
                        </view>
                    </view>
                    
                    <view class="course-footer">
                        <view class="course-price">
                            <text class="price-symbol">¥</text>
                            <text class="price-value">{{ course.price || 0 }}</text>
                        </view>
                        <button class="btn-book" @click.stop="handleBook(course)">
                            立即预约
                        </button>
                    </view>
                </view>
            </view>
        </view>

        <!-- 空状态 -->
        <view class="empty-state" v-if="!loading && courses.length === 0">
            <text class="empty-icon">📭</text>
            <text class="empty-text">暂无课程数据</text>
        </view>

        <!-- 加载更多 -->
        <view class="load-more" v-if="hasMore">
            <text class="load-text">加载中...</text>
        </view>
    </view>
</template>

<script>
import request from '../../utils/request'

export default {
    data() {
        return {
            courses: [],
            categories: [],
            searchKeyword: '',
            activeCategory: '',
            page: 1,
            perPage: 10,
            hasMore: true,
            loading: false
        }
    },
    
    onShow() {
        this.loadData()
        this.loadCategories()
    },
    
    methods: {
        async loadCategories() {
            try {
                const res = await request.get('/api/course/categories')
                if (res.code === 200) {
                    this.categories = res.data.categories || []
                }
            } catch (error) {
                console.error('加载分类失败:', error)
            }
        },
        
        async loadData(loadMore = false) {
            if (this.loading) return
            
            this.loading = true
            
            if (!loadMore) {
                this.page = 1
                this.courses = []
                this.hasMore = true
            }
            
            try {
                const params = {
                    page: this.page,
                    per_page: this.perPage,
                    is_active: true
                }
                
                if (this.activeCategory) {
                    params.category = this.activeCategory
                }
                
                const res = await request.get('/api/course/list', params)
                
                if (res.code === 200) {
                    const newCourses = res.data.courses || []
                    
                    if (loadMore) {
                        this.courses = [...this.courses, ...newCourses]
                    } else {
                        this.courses = newCourses
                    }
                    
                    this.hasMore = this.page < res.data.pages
                    this.page++
                }
            } catch (error) {
                console.error('加载课程失败:', error)
                // 使用模拟数据
                this.courses = [
                    { 
                        id: 1, 
                        name: '基础力量训练', 
                        duration: 60, 
                        price: 199, 
                        category: '力量训练', 
                        max_participants: 10, 
                        current_participants: 5,
                        description: '适合初学者的力量训练课程，学习正确的动作姿势和训练方法。',
                        trainer: { name: '张教练', rating: 4.8 }
                    },
                    { 
                        id: 2, 
                        name: '哈他瑜伽', 
                        duration: 45, 
                        price: 149, 
                        category: '瑜伽', 
                        max_participants: 15, 
                        current_participants: 8,
                        description: '通过呼吸和体式练习，放松身心，提升柔韧性。',
                        trainer: { name: '李教练', rating: 4.9 }
                    },
                    { 
                        id: 3, 
                        name: '有氧搏击', 
                        duration: 50, 
                        price: 169, 
                        category: '有氧', 
                        max_participants: 12, 
                        current_participants: 3,
                        description: '动感十足的有氧训练，燃烧脂肪，提升心肺功能。',
                        trainer: { name: '王教练', rating: 4.7 }
                    }
                ]
                this.hasMore = false
            } finally {
                this.loading = false
            }
        },
        
        selectCategory(category) {
            this.activeCategory = category
            this.loadData()
        },
        
        handleSearch() {
            this.loadData()
        },
        
        goToDetail(id) {
            uni.navigateTo({ url: `/pages/course/detail?id=${id}` })
        },
        
        handleBook(course) {
            const token = uni.getStorageSync('token')
            if (!token) {
                uni.showToast({
                    title: '请先登录',
                    icon: 'none'
                })
                setTimeout(() => {
                    uni.navigateTo({ url: '/pages/user/login' })
                }, 1500)
                return
            }
            
            uni.navigateTo({ 
                url: `/pages/booking/create?type=course&courseId=${course.id}` 
            })
        },
        
        onReachBottom() {
            if (this.hasMore) {
                this.loadData(true)
            }
        },
        
        onPullDownRefresh() {
            this.loadData()
            this.loadCategories()
            setTimeout(() => {
                uni.stopPullDownRefresh()
            }, 1000)
        }
    }
}
</script>

<style scoped>
.course-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 40rpx;
}

/* 搜索区域 */
.search-section {
    padding: 20rpx 30rpx;
    background: #FFFFFF;
}

.search-box {
    display: flex;
    align-items: center;
    background: #F5F5F5;
    border-radius: 40rpx;
    padding: 16rpx 24rpx;
}

.search-icon {
    font-size: 28rpx;
    margin-right: 12rpx;
    opacity: 0.5;
}

.search-input {
    flex: 1;
    font-size: 28rpx;
}

/* 分类筛选 */
.category-section {
    background: #FFFFFF;
    padding: 16rpx 0;
    margin-bottom: 20rpx;
}

.category-scroll {
    white-space: nowrap;
}

.category-list {
    display: flex;
    padding: 0 20rpx;
}

.category-item {
    flex-shrink: 0;
    padding: 12rpx 28rpx;
    margin-right: 16rpx;
    background: #F5F5F5;
    border-radius: 30rpx;
    font-size: 26rpx;
    color: #666666;
}

.category-item.active {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
}

/* 课程列表 */
.course-list {
    padding: 0 30rpx;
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
    width: 200rpx;
    height: 200rpx;
    background: linear-gradient(135deg, #81C784 0%, #4CAF50 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    position: relative;
}

.placeholder-icon {
    font-size: 60rpx;
}

.course-badge {
    position: absolute;
    top: 12rpx;
    left: 12rpx;
    background: rgba(0, 0, 0, 0.3);
    padding: 4rpx 12rpx;
    border-radius: 8rpx;
}

.badge-text {
    font-size: 20rpx;
    color: #FFFFFF;
}

.course-info {
    flex: 1;
    padding: 20rpx;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.course-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8rpx;
}

.course-name {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    margin-right: 10rpx;
}

.course-rating {
    display: flex;
    align-items: center;
    flex-shrink: 0;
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

.course-desc {
    font-size: 24rpx;
    color: #999999;
    margin-bottom: 12rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
}

.course-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
    margin-bottom: 12rpx;
}

.meta-item {
    display: flex;
    align-items: center;
}

.meta-icon {
    font-size: 22rpx;
    margin-right: 6rpx;
}

.meta-text {
    font-size: 22rpx;
    color: #999999;
}

.course-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.course-price {
    display: flex;
    align-items: baseline;
}

.price-symbol {
    font-size: 24rpx;
    color: #F44336;
    font-weight: bold;
}

.price-value {
    font-size: 36rpx;
    color: #F44336;
    font-weight: bold;
}

.btn-book {
    background: linear-gradient(90deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    font-size: 24rpx;
    padding: 12rpx 28rpx;
    border-radius: 30rpx;
    border: none;
    line-height: 1.2;
}

/* 空状态 */
.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 100rpx 40rpx;
}

.empty-icon {
    font-size: 100rpx;
    margin-bottom: 20rpx;
    opacity: 0.5;
}

.empty-text {
    font-size: 28rpx;
    color: #999999;
}

/* 加载更多 */
.load-more {
    display: flex;
    justify-content: center;
    padding: 30rpx;
}

.load-text {
    font-size: 26rpx;
    color: #999999;
}
</style>
