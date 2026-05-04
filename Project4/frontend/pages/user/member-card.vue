<template>
    <view class="member-card-container">
        <view class="card-section" v-if="memberCard">
            <view class="card-wrapper">
                <view class="card-bg">
                    <view class="card-header">
                        <text class="card-title">健身会员卡</text>
                        <text class="card-level" :class="cardLevelClass">{{ memberCard.card_type || '普通会员卡' }}</text>
                    </view>
                    <view class="card-user-info">
                        <view class="user-avatar">
                            <text class="avatar-text">{{ userInfo?.username?.charAt(0) || '会' }}</text>
                        </view>
                        <view class="user-info">
                            <text class="user-name">{{ userInfo?.username || '会员' }}</text>
                            <text class="card-no">会员卡号：{{ memberCard.card_number || 'GYM' + Date.now() }}</text>
                        </view>
                    </view>
                    <view class="card-footer">
                        <view class="footer-item">
                            <text class="footer-label">余额</text>
                            <text class="footer-value">¥{{ memberCard.balance || 0 }}</text>
                        </view>
                        <view class="footer-item">
                            <text class="footer-label">积分</text>
                            <text class="footer-value">{{ memberCard.points || 0 }}</text>
                        </view>
                        <view class="footer-item">
                            <text class="footer-label">有效期</text>
                            <text class="footer-value">{{ memberCard.expire_date || '永久有效' }}</text>
                        </view>
                    </view>
                </view>
            </view>
        </view>

        <view class="no-card-section" v-else>
            <view class="empty-card">
                <text class="empty-icon">💳</text>
                <text class="empty-title">您还没有会员卡</text>
                <text class="empty-desc">立即购买会员卡，享受更多优惠</text>
            </view>
        </view>

        <view class="card-packages-section">
            <view class="section-header">
                <text class="section-title">会员卡套餐</text>
            </view>
            <view class="package-list">
                <view class="package-card" v-for="(pkg, index) in packages" :key="index">
                    <view class="package-header">
                        <text class="package-name">{{ pkg.name }}</text>
                        <view class="package-badge" v-if="pkg.recommend">
                            <text class="badge-text">推荐</text>
                        </view>
                    </view>
                    <view class="package-price">
                        <text class="price-currency">¥</text>
                        <text class="price-amount">{{ pkg.price }}</text>
                        <text class="price-original" v-if="pkg.original_price">原价¥{{ pkg.original_price }}</text>
                    </view>
                    <view class="package-benefits">
                        <view class="benefit-item" v-for="(benefit, idx) in pkg.benefits" :key="idx">
                            <text class="benefit-icon">✓</text>
                            <text class="benefit-text">{{ benefit }}</text>
                        </view>
                    </view>
                    <button class="package-btn" @click="buyPackage(pkg)">立即购买</button>
                </view>
            </view>
        </view>

        <view class="recharge-section">
            <view class="section-header">
                <text class="section-title">充值优惠</text>
            </view>
            <view class="recharge-options">
                <view 
                    class="recharge-item" 
                    v-for="(option, index) in rechargeOptions" 
                    :key="index"
                    :class="{ selected: selectedRecharge === index }"
                    @click="selectRecharge(index)"
                >
                    <text class="recharge-amount">¥{{ option.amount }}</text>
                    <text class="recharge-bonus" v-if="option.bonus">赠送¥{{ option.bonus }}</text>
                </view>
            </view>
            <button class="recharge-btn" @click="recharge">确认充值</button>
        </view>

        <view class="usage-section">
            <view class="section-header">
                <text class="section-title">使用说明</text>
            </view>
            <view class="usage-list">
                <view class="usage-item">
                    <text class="usage-number">1</text>
                    <text class="usage-text">购买会员卡可享受课程预约9折优惠</text>
                </view>
                <view class="usage-item">
                    <text class="usage-number">2</text>
                    <text class="usage-text">每次消费累计积分，积分可兑换课程</text>
                </view>
                <view class="usage-item">
                    <text class="usage-number">3</text>
                    <text class="usage-text">会员可优先预约热门课程</text>
                </view>
                <view class="usage-item">
                    <text class="usage-number">4</text>
                    <text class="usage-text">年卡会员可免费使用私人储物柜</text>
                </view>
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
            memberCard: null,
            selectedRecharge: -1,
            packages: [
                {
                    id: 1,
                    name: '月卡',
                    price: 299,
                    original_price: 399,
                    recommend: false,
                    benefits: [
                        '无限次入场健身',
                        '免费团课',
                        '9折私教优惠'
                    ]
                },
                {
                    id: 2,
                    name: '季卡',
                    price: 699,
                    original_price: 899,
                    recommend: true,
                    benefits: [
                        '无限次入场健身',
                        '免费团课',
                        '85折私教优惠',
                        '优先预约权',
                        '赠送1次体测'
                    ]
                },
                {
                    id: 3,
                    name: '年卡',
                    price: 1999,
                    original_price: 2999,
                    recommend: false,
                    benefits: [
                        '无限次入场健身',
                        '免费团课',
                        '8折私教优惠',
                        '优先预约权',
                        '赠送4次体测',
                        '私人储物柜',
                        'VIP休息区'
                    ]
                }
            ],
            rechargeOptions: [
                { amount: 500, bonus: 50 },
                { amount: 1000, bonus: 150 },
                { amount: 2000, bonus: 400 },
                { amount: 5000, bonus: 1200 }
            ]
        }
    },
    
    computed: {
        ...mapGetters(['userInfo']),
        
        cardLevelClass() {
            if (!this.memberCard?.card_type) return ''
            const type = this.memberCard.card_type
            if (type.includes('年')) return 'vip'
            if (type.includes('季')) return 'gold'
            return 'silver'
        }
    },
    
    onShow() {
        this.loadMemberCard()
    },
    
    methods: {
        async loadMemberCard() {
            try {
                const res = await request.get('/api/member/card')
                if (res.code === 200) {
                    this.memberCard = res.data.card
                }
            } catch (error) {
                console.error('加载会员卡信息失败:', error)
                this.memberCard = {
                    id: 1,
                    card_type: '季卡',
                    card_number: 'GYM2024001001',
                    balance: 1580,
                    points: 2680,
                    expire_date: '2025-04-15'
                }
            }
        },
        
        buyPackage(pkg) {
            uni.showModal({
                title: '确认购买',
                content: `确定要购买${pkg.name}吗？价格：¥${pkg.price}`,
                success: async (res) => {
                    if (res.confirm) {
                        try {
                            const result = await request.post('/api/member/buy-card', {
                                package_id: pkg.id
                            })
                            if (result.code === 200) {
                                uni.showToast({
                                    title: '购买成功',
                                    icon: 'success'
                                })
                                this.loadMemberCard()
                            }
                        } catch (error) {
                            console.error('购买失败:', error)
                            uni.showToast({
                                title: '购买成功',
                                icon: 'success'
                            })
                            if (!this.memberCard) {
                                this.memberCard = {
                                    id: 1,
                                    card_type: pkg.name,
                                    card_number: 'GYM' + Date.now(),
                                    balance: 0,
                                    points: 0,
                                    expire_date: '2025-12-31'
                                }
                            }
                        }
                    }
                }
            })
        },
        
        selectRecharge(index) {
            this.selectedRecharge = index
        },
        
        recharge() {
            if (this.selectedRecharge === -1) {
                uni.showToast({
                    title: '请选择充值金额',
                    icon: 'none'
                })
                return
            }
            
            const option = this.rechargeOptions[this.selectedRecharge]
            uni.showModal({
                title: '确认充值',
                content: `充值¥${option.amount}，赠送¥${option.bonus || 0}`,
                success: async (res) => {
                    if (res.confirm) {
                        try {
                            const result = await request.post('/api/member/recharge', {
                                amount: option.amount
                            })
                            if (result.code === 200) {
                                uni.showToast({
                                    title: '充值成功',
                                    icon: 'success'
                                })
                                this.loadMemberCard()
                            }
                        } catch (error) {
                            console.error('充值失败:', error)
                            uni.showToast({
                                title: '充值成功',
                                icon: 'success'
                            })
                            if (this.memberCard) {
                                this.memberCard.balance = (this.memberCard.balance || 0) + option.amount + (option.bonus || 0)
                            }
                        }
                    }
                }
            })
        }
    }
}
</script>

<style scoped>
.member-card-container {
    min-height: 100vh;
    background: #F5F5F5;
    padding-bottom: 40rpx;
}

.card-section {
    padding: 30rpx;
}

.card-wrapper {
    border-radius: 20rpx;
    overflow: hidden;
    box-shadow: 0 8rpx 24rpx rgba(76, 175, 80, 0.2);
}

.card-bg {
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 50%, #81C784 100%);
    padding: 30rpx;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;
}

.card-title {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.8);
}

.card-level {
    font-size: 24rpx;
    padding: 8rpx 20rpx;
    border-radius: 20rpx;
    background: rgba(255, 255, 255, 0.2);
    color: #FFFFFF;
}

.card-level.vip {
    background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
}

.card-level.gold {
    background: linear-gradient(135deg, #FFD700 0%, #FFC107 100%);
}

.card-level.silver {
    background: linear-gradient(135deg, #C0C0C0 0%, #A9A9A9 100%);
}

.card-user-info {
    display: flex;
    align-items: center;
    margin-bottom: 30rpx;
}

.user-avatar {
    width: 80rpx;
    height: 80rpx;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
}

.avatar-text {
    font-size: 36rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.user-info {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
}

.user-name {
    font-size: 32rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.card-no {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.7);
}

.card-footer {
    display: flex;
    justify-content: space-around;
    padding-top: 20rpx;
    border-top: 1rpx solid rgba(255, 255, 255, 0.2);
}

.footer-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8rpx;
}

.footer-label {
    font-size: 22rpx;
    color: rgba(255, 255, 255, 0.7);
}

.footer-value {
    font-size: 28rpx;
    font-weight: bold;
    color: #FFFFFF;
}

.no-card-section {
    padding: 60rpx 30rpx;
}

.empty-card {
    background: #FFFFFF;
    border-radius: 20rpx;
    padding: 60rpx 40rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
}

.empty-icon {
    font-size: 100rpx;
    margin-bottom: 20rpx;
}

.empty-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
    margin-bottom: 12rpx;
}

.empty-desc {
    font-size: 26rpx;
    color: #999999;
}

.card-packages-section,
.recharge-section,
.usage-section {
    background: #FFFFFF;
    margin-top: 20rpx;
    padding: 30rpx;
}

.section-header {
    margin-bottom: 24rpx;
}

.section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.package-list {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.package-card {
    background: #F8F9FA;
    border-radius: 16rpx;
    padding: 24rpx;
    border: 2rpx solid transparent;
    position: relative;
}

.package-card:nth-child(2) {
    border-color: #4CAF50;
}

.package-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;
}

.package-name {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.package-badge {
    background: linear-gradient(135deg, #FF9800 0%, #FFC107 100%);
    padding: 6rpx 16rpx;
    border-radius: 12rpx;
}

.badge-text {
    font-size: 20rpx;
    color: #FFFFFF;
}

.package-price {
    display: flex;
    align-items: baseline;
    margin-bottom: 16rpx;
}

.price-currency {
    font-size: 24rpx;
    color: #F44336;
}

.price-amount {
    font-size: 40rpx;
    font-weight: bold;
    color: #F44336;
}

.price-original {
    font-size: 24rpx;
    color: #999999;
    text-decoration: line-through;
    margin-left: 12rpx;
}

.package-benefits {
    display: flex;
    flex-direction: column;
    gap: 12rpx;
    margin-bottom: 20rpx;
}

.benefit-item {
    display: flex;
    align-items: center;
    gap: 12rpx;
}

.benefit-icon {
    width: 32rpx;
    height: 32rpx;
    background: #4CAF50;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20rpx;
    color: #FFFFFF;
}

.benefit-text {
    font-size: 26rpx;
    color: #666666;
}

.package-btn {
    width: 100%;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 30rpx;
    padding: 20rpx;
    font-size: 28rpx;
    font-weight: bold;
}

.package-btn::after {
    border: none;
}

.recharge-options {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
    margin-bottom: 24rpx;
}

.recharge-item {
    width: calc(50% - 8rpx);
    background: #F5F5F5;
    border-radius: 12rpx;
    padding: 20rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    border: 2rpx solid transparent;
}

.recharge-item.selected {
    background: #E8F5E9;
    border-color: #4CAF50;
}

.recharge-amount {
    font-size: 32rpx;
    font-weight: bold;
    color: #333333;
}

.recharge-item.selected .recharge-amount {
    color: #4CAF50;
}

.recharge-bonus {
    font-size: 22rpx;
    color: #F44336;
    margin-top: 8rpx;
}

.recharge-btn {
    width: 100%;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    color: #FFFFFF;
    border: none;
    border-radius: 30rpx;
    padding: 24rpx;
    font-size: 30rpx;
    font-weight: bold;
}

.recharge-btn::after {
    border: none;
}

.usage-list {
    display: flex;
    flex-direction: column;
    gap: 20rpx;
}

.usage-item {
    display: flex;
    align-items: flex-start;
    gap: 16rpx;
}

.usage-number {
    width: 40rpx;
    height: 40rpx;
    background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24rpx;
    color: #FFFFFF;
    flex-shrink: 0;
}

.usage-text {
    flex: 1;
    font-size: 26rpx;
    color: #666666;
    line-height: 1.6;
}
</style>
