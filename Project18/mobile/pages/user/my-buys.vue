<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">我买到的</view>
    </view>

    <view class="tabbar">
      <view 
        v-for="(tab, index) in tabs" 
        :key="index"
        class="tab-item"
        :class="{ 'active': activeTab === index }"
        @tap="switchTab(index)"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <view v-if="activeTab === index" class="active-line"></view>
      </view>
    </view>

    <scroll-view 
      scroll-y 
      class="content"
      @scrolltolower="loadMore"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view v-if="transactions.length > 0" class="transactions-list">
        <view 
          v-for="transaction in transactions" 
          :key="transaction.id"
          class="transaction-card"
          @tap="goToDetail(transaction)"
        >
          <view class="card-header">
            <view class="seller-info">
              <image class="seller-avatar" :src="transaction.seller_avatar || '/static/default-avatar.png'" mode="aspectFill" />
              <text class="seller-name">{{ transaction.seller_nickname || '卖家' }}</text>
            </view>
            <view class="status-tag" :class="transaction.status">
              <text class="status-text">{{ getStatusText(transaction.status) }}</text>
            </view>
          </view>

          <view class="product-info" @tap.stop="goToProduct(transaction.product_id)">
            <image class="product-image" :src="transaction.product_cover || '/static/default-product.png'" mode="aspectFill" />
            <view class="product-detail">
              <text class="product-title">{{ transaction.product_title }}</text>
              <view class="product-price-row">
                <text class="product-price">¥{{ transaction.amount }}</text>
              </view>
            </view>
          </view>

          <view class="card-footer">
            <text class="order-time">下单时间: {{ formatTime(transaction.created_at) }}</text>
            <view class="card-actions">
              <view v-if="transaction.status === 'pending'" class="action-btn primary" @tap.stop="payOrder(transaction)">
                <text class="action-text">去付款</text>
              </view>
              <view v-if="transaction.status === 'shipped'" class="action-btn primary" @tap.stop="confirmReceive(transaction)">
                <text class="action-text">确认收货</text>
              </view>
              <view v-if="transaction.status === 'pending'" class="action-btn danger" @tap.stop="cancelOrder(transaction)">
                <text class="action-text">取消订单</text>
              </view>
              <view v-if="transaction.status === 'pending' || transaction.status === 'paid'" class="action-btn" @tap.stop="contactSeller(transaction)">
                <text class="action-text">联系卖家</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-else-if="loaded && !loading" class="empty-state">
        <text class="empty-icon">📦</text>
        <text class="empty-text">暂无购买记录</text>
        <text class="empty-hint">去逛逛，找到心仪的宝贝吧</text>
        <view class="empty-action" @tap="goToIndex">
          <text class="action-text">去逛逛</text>
        </view>
      </view>

      <view v-if="loading && transactions.length === 0" class="loading-state">
        <text class="loading-text">加载中...</text>
      </view>

      <view v-if="!hasMore && transactions.length > 0" class="no-more">
        <text class="no-more-text">没有更多了</text>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { useStore } from 'vuex'
import { transaction, chat } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    const userInfo = computed(() => store.getters.userInfo)
    
    const statusBarHeight = ref(0)
    const tabs = ref([
      { label: '全部', value: null },
      { label: '待付款', value: 'pending' },
      { label: '待收货', value: 'paid,shipped' },
      { label: '已完成', value: 'completed' },
      { label: '已取消', value: 'cancelled' }
    ])
    const activeTab = ref(0)

    const transactions = ref([])
    const page = ref(1)
    const pageSize = ref(20)
    const total = ref(0)
    const loading = ref(false)
    const loaded = ref(false)
    const refreshing = ref(false)
    const hasMore = ref(true)

    const goBack = () => {
      uni.navigateBack()
    }

    const switchTab = (index) => {
      activeTab.value = index
      loadTransactions(true)
    }

    const getStatusText = (status) => {
      const statusMap = {
        'pending': '待付款',
        'paid': '待发货',
        'shipped': '待收货',
        'completed': '已完成',
        'cancelled': '已取消',
        'refunded': '已退款'
      }
      return statusMap[status] || status
    }

    const loadTransactions = async (isRefresh = false) => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      
      if (loading.value) return
      
      if (isRefresh) {
        page.value = 1
        hasMore.value = true
        transactions.value = []
      }

      if (!hasMore.value) return

      loading.value = true
      
      try {
        const params = {
          page: page.value,
          page_size: pageSize.value
        }

        const status = tabs.value[activeTab.value].value
        if (status) {
          params.status = status
        }

        const res = await transaction.getMyBuys(params)
        const newItems = res.transactions || []

        if (isRefresh) {
          transactions.value = newItems
        } else {
          transactions.value = [...transactions.value, ...newItems]
        }

        total.value = res.total || 0
        hasMore.value = newItems.length >= pageSize.value
        page.value++

      } catch (e) {
        console.error('加载交易记录失败', e)
      } finally {
        loading.value = false
        loaded.value = true
        refreshing.value = false
      }
    }

    const onRefresh = () => {
      refreshing.value = true
      loadTransactions(true)
    }

    const loadMore = () => {
      if (hasMore.value && !loading.value) {
        loadTransactions()
      }
    }

    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      
      const date = new Date(timeStr)
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      
      return `${year}-${month}-${day} ${hours}:${minutes}`
    }

    const goToDetail = (transaction) => {
      uni.navigateTo({ url: `/pages/transaction/detail?id=${transaction.id}` })
    }

    const goToProduct = (productId) => {
      uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
    }

    const goToIndex = () => {
      uni.switchTab({ url: '/pages/index/index' })
    }

    const payOrder = (transaction) => {
      uni.showModal({
        title: '支付',
        content: `确认支付 ¥${transaction.amount} 吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await transaction.pay(transaction.id)
              uni.showToast({ title: '支付成功', icon: 'success' })
              loadTransactions(true)
            } catch (e) {
              console.error('支付失败', e)
              uni.showToast({ title: '支付失败', icon: 'none' })
            }
          }
        }
      })
    }

    const confirmReceive = (transaction) => {
      uni.showModal({
        title: '确认收货',
        content: '确认已收到商品吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await transaction.confirm(transaction.id)
              uni.showToast({ title: '已确认收货', icon: 'success' })
              loadTransactions(true)
            } catch (e) {
              console.error('确认收货失败', e)
              uni.showToast({ title: '操作失败', icon: 'none' })
            }
          }
        }
      })
    }

    const cancelOrder = (transaction) => {
      uni.showModal({
        title: '取消订单',
        content: '确定要取消这个订单吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await transaction.cancel(transaction.id)
              uni.showToast({ title: '已取消订单', icon: 'success' })
              loadTransactions(true)
            } catch (e) {
              console.error('取消订单失败', e)
              uni.showToast({ title: '操作失败', icon: 'none' })
            }
          }
        }
      })
    }

    const contactSeller = (transaction) => {
      uni.navigateTo({ 
        url: `/pages/chat/chat?session_id=&other_user_id=${transaction.seller_id}&product_id=${transaction.product_id}&nickname=${encodeURIComponent(transaction.seller_nickname || '')}&avatar=${encodeURIComponent(transaction.seller_avatar || '')}`
      })
    }

    onLoad(() => {
      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    onShow(() => {
      loadTransactions()
    })

    return {
      statusBarHeight,
      tabs,
      activeTab,
      transactions,
      loading,
      loaded,
      refreshing,
      hasMore,
      goBack,
      switchTab,
      getStatusText,
      onRefresh,
      loadMore,
      formatTime,
      goToDetail,
      goToProduct,
      goToIndex,
      payOrder,
      confirmReceive,
      cancelOrder,
      contactSeller
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 20rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #e0e0e0;
}

.back-btn {
  width: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-icon {
  font-size: 36rpx;
  color: #333;
}

.header-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  color: #333;
  font-weight: bold;
  margin-right: 60rpx;
}

.tabbar {
  position: fixed;
  top: 88rpx;
  left: 0;
  right: 0;
  z-index: 99;
  display: flex;
  background-color: #fff;
  border-bottom: 1rpx solid #e0e0e0;
  padding-top: 8rpx;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16rpx 0;
  position: relative;
}

.tab-text {
  font-size: 24rpx;
  color: #666;
}

.tab-item.active .tab-text {
  color: #FF6B35;
  font-weight: bold;
}

.active-line {
  position: absolute;
  bottom: 0;
  width: 48rpx;
  height: 6rpx;
  background-color: #FF6B35;
  border-radius: 3rpx;
}

.content {
  flex: 1;
  margin-top: 168rpx;
}

.transactions-list {
  padding: 20rpx;
}

.transaction-card {
  background-color: #fff;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.seller-info {
  display: flex;
  align-items: center;
}

.seller-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  margin-right: 12rpx;
}

.seller-name {
  font-size: 26rpx;
  color: #333;
}

.status-tag {
  padding: 4rpx 16rpx;
  border-radius: 4rpx;
}

.status-tag.pending {
  background-color: #fff3e0;
}

.status-tag.pending .status-text {
  color: #ff9800;
}

.status-tag.paid, .status-tag.shipped {
  background-color: #e3f2fd;
}

.status-tag.paid .status-text, .status-tag.shipped .status-text {
  color: #2196f3;
}

.status-tag.completed {
  background-color: #e8f5e9;
}

.status-tag.completed .status-text {
  color: #4caf50;
}

.status-tag.cancelled, .status-tag.refunded {
  background-color: #f5f5f5;
}

.status-tag.cancelled .status-text, .status-tag.refunded .status-text {
  color: #999;
}

.status-text {
  font-size: 22rpx;
}

.product-info {
  display: flex;
  padding: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.product-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
}

.product-detail {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-title {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.product-price-row {
  display: flex;
  align-items: baseline;
}

.product-price {
  font-size: 32rpx;
  color: #fa5151;
  font-weight: bold;
}

.card-footer {
  padding: 20rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-time {
  font-size: 22rpx;
  color: #999;
}

.card-actions {
  display: flex;
  gap: 16rpx;
}

.action-btn {
  padding: 8rpx 24rpx;
  border-radius: 30rpx;
  border: 1rpx solid #ddd;
}

.action-btn.primary {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border: none;
}

.action-btn.danger {
  border-color: #fa5151;
}

.action-text {
  font-size: 24rpx;
  color: #666;
}

.action-btn.primary .action-text {
  color: #fff;
}

.action-btn.danger .action-text {
  color: #fa5151;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 60rpx;
}

.empty-icon {
  font-size: 100rpx;
  margin-bottom: 30rpx;
}

.empty-text {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.empty-hint {
  font-size: 26rpx;
  color: #999;
  margin-top: 12rpx;
}

.empty-action {
  margin-top: 40rpx;
  padding: 16rpx 48rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 30rpx;
}

.action-text {
  font-size: 28rpx;
  color: #fff;
}

.loading-state {
  display: flex;
  justify-content: center;
  padding: 80rpx 0;
}

.loading-text {
  font-size: 26rpx;
  color: #999;
}

.no-more {
  display: flex;
  justify-content: center;
  padding: 30rpx 0;
}

.no-more-text {
  font-size: 24rpx;
  color: #999;
}

.bottom-space {
  height: 40rpx;
}
</style>
