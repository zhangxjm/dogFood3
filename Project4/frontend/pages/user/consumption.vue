<template>
    <view class="consumption-container">
        <view class="stats-section">
            <view class="stats-card">
                <view class="stat-item">
                    <text class="stat-value">{{ totalConsumption }}</text>
                    <text class="stat-label">累计消费(元)</text>
                </view>
                <view class="stat-divider"></view>
                <view class="stat-item">
                    <text class="stat-value">{{ totalCount }}</text>
                    <text class="stat-label">消费次数</text>
                </view>
                <view class="stat-divider"></view>
                <view class="stat-item">
                    <text class="stat-value">{{ totalPoints }}</text>
                    <text class="stat-label">累计积分</text>
                </view>
            </view>
        </view>

        <view class="filter-section">
            <view class="filter-tabs">
                <view 
                    class="filter-tab" 
                    :class="{ active: activeFilter === 'all' }"
                    @click="switchFilter('all')"
                >
                    <text class="tab-text">全部</text>
                </view>
                <view 
                    class="filter-tab" 
                    :class="{ active: activeFilter === 'course' }"
                    @click="switchFilter('course')"
                >
                    <text class="tab-text">课程</text>
                </view>
                <view 
                    class="filter-tab" 
                    :class="{ active: activeFilter === 'trainer' }"
                    @click="switchFilter('trainer')"
                >
                    <text class="tab-text">私教</text>
                </view>
                <view 
                    class="filter-tab" 
                    :class="{ active: activeFilter === 'card' }"
                    @click="switchFilter('card')"
                >
                    <text class="tab-text">会员卡</text>
                </view>
            </view>
        </view>

        <view class="record-list" v-if="filteredRecords.length > 0">
            <view 
                class="record-card" 
                v-for="(record, index) in filteredRecords" 
                :key="index"
            >
                <view class="record-header">
                    <view class="record-type" :class="record.type">
                        <text class="type-icon">{{ getTypeIcon(record.type) }}</text>
                        <text class="type-name">{{ getTypeName(record.type) }}</text>
                    </view>
                    <view class="record-amount" :class="record.amount >= 0 ? 'income' : 'expense'">
                        <text class="amount-sign">{{ record.amount >= 0 ? '+' : '' }}</text>
                        <text class="amount-value">{{ Math.abs(record.amount) }}</text>
                    </view>
                </view>
                <view class="record-content">
                    <text class="record-name">{{ record.name }}</text>
                    <view class="record-meta" v-if="record.description">
                        <text class="meta-text">{{ record.description }}</text>
                    </view>
                </view>
                <view class="record-footer">
                    <view class="record-time">
                        <text class="time-icon">🕐</text>
                        <text class="time-text">{{ record.created_at }}</text>
                    </view>
                    <view class="record-balance" v-if="record.balance !== undefined">
                        <text class="balance-label">余额：</text>
                        <text class="balance-value">¥{{ record.balance }}</text>
                    </view>
                </view>
            </view>
        </view>

        <view class="empty-state" v-else>
            <text class="empty-icon">📋</text>
            <text class="empty-text">暂无消费记录</text>
        </view>
    </view>
</template>

<script>
import request from '../../utils/request'

export default {
    data() {
        return {
            activeFilter: 'all',
            records: []
        }
    },
    
    computed: {
        totalConsumption() {
            return this.records
                .filter(r => r.amount < 0)
                .reduce((sum, r) => sum + Math.abs(r.amount), 0)
        },
        
        totalCount() {
            return this.records.filter(r => r.amount < 0).length
        },
        
        totalPoints() {
            return this.records
                .filter(r => r.points && r.points > 0)
                .reduce((sum, r) => sum + r.points, 0)
        },
        
        filteredRecords() {
            if (this.activeFilter === 'all') {
                return this.records
            }
            return this.records.filter(r => r.type === this.activeFilter)
        }
    },
    
    onShow() {
        this.loadRecords()
    },
    
    methods: {
        async loadRecords() {
            try {
                const res = await request.get('/api/member/consumption')
                if (res.code === 200) {
                    this.records = res.data.records || []
                }
            } catch (error) {
                console.error('加载消费记录失败:', error)
                this.records = [
                    {
                        id: 1,
                        type: 'course',
                        name: '基础力量训练',
                        amount: -199,
                        description: '预约课程消费',
                        balance: 1580,
                        points: 20,
                        created_at: '2024-01-15 14:30'
                    },
                    {
                        id: 2,
                        type: 'trainer',
                        name: '张教练私教课',
                        amount: -200,
                        description: '1对1私教课程',
                        balance: 1380,
                        points: 20,
                        created_at: '2024-01-14 10:15'
                    },
                    {
                        id: 3,
                        type: 'card',
                        name: '季卡购买',
                        amount: -699,
                        description: '购买季卡会员',
                        balance: 1580,
                        points: 70,
                        created_at: '2024-01-10 16:45'
                    },
                    {
                        id: 4,
                        type: 'card',
                        name: '充值',
                        amount: 1000,
                        description: '充值1000元，赠送150元',
                        balance: 2279,
                        points: 0,
                        created_at: '2024-01-08 09:20'
                    },
                    {
                        id: 5,
                        type: 'course',
                        name: '哈他瑜伽',
                        amount: -149,
                        description: '预约课程消费',
                        balance: 1129,
                        points: 15,
                        created_at: '2024-01-05 19:00'
                    }
                ]
            }
        },
        
        switchFilter(type) {
            this.activeFilter = type
        },
        
        getTypeIcon(type) {
            const iconMap = {
                course: '🏋️',
                trainer: '👨‍🏫',
                card: '💳',
                other: '📦'
            }
            return iconMap[type] || '📦'
        },
        
        getTypeName(type) {
            const nameMap = {
                course: '课程消费',
                trainer: '私教消费',
                card: '会员卡',
                other: '其他'
            }
            return nameMap[type] || '其他'
        }
    }
}
</script>

<style scoped>
.consumption-container {
    min-height: 100vh;
    background: #F5F5F5;
}

.stats-section {
    padding: 30rpx;
}

.stats-card {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    border-radius: 20rpx;
    padding: 30rpx;
    display: flex;
    justify-content: space-around;
}

.stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8rpx;
}

.stat-value {
    font-size: 40rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.stat-label {
    font-size: 22rpx;
    color: rgba(255, 255, 255, 0.8);
}

.stat-divider {
    width: 1rpx;
    background: rgba(255, 255, 255, 0.3);
}

.filter-section {
    background: #FFFFFF;
    padding: 20rpx 30rpx;
    margin-top: 20rpx;
}

.filter-tabs {
    display: flex;
    justify-content: space-around;
}

.filter-tab {
    padding: 12rpx 32rpx;
    border-radius: 30rpx;
}

.filter-tab.active {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
}

.tab-text {
    font-size: 26rpx;
    color: #666666;
}

.filter-tab.active .tab-text {
    color: #FFFFFF;
}

.record-list {
    padding: 20rpx 30rpx;
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.record-card {
    background: #FFFFFF;
    border-radius: 16rpx;
    padding: 24rpx;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.record-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;
}

.record-type {
    display: flex;
    align-items: center;
    gap: 10rpx;
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
}

.record-type.course {
    background: #E3F2FD;
}

.record-type.trainer {
    background: #E8F5E9;
}

.record-type.card {
    background: #FFF3E0;
}

.type-icon {
    font-size: 24rpx;
}

.type-name {
    font-size: 22rpx;
}

.record-type.course .type-name {
    color: #2196F3;
}

.record-type.trainer .type-name {
    color: #4CAF50;
}

.record-type.card .type-name {
    color: #FF9800;
}

.record-amount {
    display: flex;
    align-items: baseline;
}

.amount-sign {
    font-size: 24rpx;
    font-weight: bold;
}

.amount-value {
    font-size: 32rpx;
    font-weight: bold;
}

.record-amount.income .amount-sign,
.record-amount.income .amount-value {
    color: #4CAF50;
}

.record-amount.expense .amount-sign,
.record-amount.expense .amount-value {
    color: #F44336;
}

.record-content {
    margin-bottom: 16rpx;
}

.record-name {
    font-size: 30rpx;
    font-weight: 500;
    color: #333333;
    margin-bottom: 8rpx;
}

.record-meta {
    margin-top: 8rpx;
}

.meta-text {
    font-size: 24rpx;
    color: #999999;
}

.record-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 16rpx;
    border-top: 1rpx solid #F5F5F5;
}

.record-time {
    display: flex;
    align-items: center;
    gap: 8rpx;
}

.time-icon {
    font-size: 22rpx;
}

.time-text {
    font-size: 24rpx;
    color: #999999;
}

.record-balance {
    display: flex;
    align-items: center;
}

.balance-label {
    font-size: 24rpx;
    color: #999999;
}

.balance-value {
    font-size: 26rpx;
    color: #333333;
    font-weight: 500;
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
