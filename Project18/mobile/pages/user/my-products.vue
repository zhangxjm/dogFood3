<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">我的发布</view>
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
      <view v-if="products.length > 0" class="products-list">
        <view 
          v-for="product in products" 
          :key="product.id"
          class="product-card"
          @tap="goToDetail(product.id)"
        >
          <view class="card-image-wrapper">
            <image class="product-image" :src="product.cover_image || '/static/default-product.png'" mode="aspectFill" />
            <view class="status-badge" :class="product.status">
              <text class="status-text">{{ getStatusText(product.status) }}</text>
            </view>
          </view>
          <view class="product-info">
            <text class="product-title">{{ product.title }}</text>
            <view class="product-price-row">
              <text class="product-price">¥{{ product.price }}</text>
              <text v-if="product.original_price" class="product-original-price">¥{{ product.original_price }}</text>
            </view>
            <view class="product-meta">
              <text class="product-city">📍 {{ product.city }}</text>
              <text class="product-time">{{ formatTime(product.created_at) }}</text>
            </view>
          </view>
          <view class="card-actions">
            <view class="action-item" @tap.stop="editProduct(product)">
              <text class="action-icon">✏️</text>
              <text class="action-text">编辑</text>
            </view>
            <view v-if="product.status === 'approved'" class="action-item" @tap.stop="offlineProduct(product)">
              <text class="action-icon">📦</text>
              <text class="action-text">下架</text>
            </view>
            <view v-if="product.status === 'offline'" class="action-item" @tap.stop="relistProduct(product)">
              <text class="action-icon">📤</text>
              <text class="action-text">重新上架</text>
            </view>
            <view class="action-item action-danger" @tap.stop="deleteProduct(product)">
              <text class="action-icon">🗑️</text>
              <text class="action-text">删除</text>
            </view>
          </view>
        </view>
      </view>

      <view v-else-if="loaded && !loading" class="empty-state">
        <text class="empty-icon">📦</text>
        <text class="empty-text">暂无发布的商品</text>
        <text class="empty-hint">去发布你的第一件商品吧</text>
        <view class="empty-action" @tap="goToPublish">
          <text class="action-text">去发布</text>
        </view>
      </view>

      <view v-if="loading && products.length === 0" class="loading-state">
        <text class="loading-text">加载中...</text>
      </view>

      <view v-if="!hasMore && products.length > 0" class="no-more">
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
import { product } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    
    const statusBarHeight = ref(0)
    const tabs = ref([
      { label: '全部', value: null },
      { label: '待审核', value: 'pending' },
      { label: '已上架', value: 'approved' },
      { label: '已下架', value: 'offline' },
      { label: '已拒绝', value: 'rejected' }
    ])
    const activeTab = ref(0)

    const products = ref([])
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
      loadProducts(true)
    }

    const getStatusText = (status) => {
      const statusMap = {
        'pending': '待审核',
        'approved': '已上架',
        'rejected': '已拒绝',
        'offline': '已下架',
        'sold': '已售出'
      }
      return statusMap[status] || status
    }

    const loadProducts = async (isRefresh = false) => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      
      if (loading.value) return
      
      if (isRefresh) {
        page.value = 1
        hasMore.value = true
        products.value = []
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

        const res = await product.getMyProducts(params)
        const newProducts = res.products || []

        if (isRefresh) {
          products.value = newProducts
        } else {
          products.value = [...products.value, ...newProducts]
        }

        total.value = res.total || 0
        hasMore.value = newProducts.length >= pageSize.value
        page.value++

      } catch (e) {
        console.error('加载商品列表失败', e)
      } finally {
        loading.value = false
        loaded.value = true
        refreshing.value = false
      }
    }

    const onRefresh = () => {
      refreshing.value = true
      loadProducts(true)
    }

    const loadMore = () => {
      if (hasMore.value && !loading.value) {
        loadProducts()
      }
    }

    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      
      const now = new Date()
      const date = new Date(timeStr)
      
      const diff = now.getTime() - date.getTime()
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 30) return `${days}天前`
      
      return date.toLocaleDateString()
    }

    const goToDetail = (productId) => {
      uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
    }

    const goToPublish = () => {
      uni.navigateTo({ url: '/pages/publish/publish' })
    }

    const editProduct = (product) => {
      uni.showToast({ title: '编辑功能开发中', icon: 'none' })
    }

    const offlineProduct = (product) => {
      uni.showModal({
        title: '提示',
        content: '确定要下架这个商品吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await product.offline(product.id)
              uni.showToast({ title: '已下架', icon: 'success' })
              loadProducts(true)
            } catch (e) {
              console.error('下架失败', e)
              uni.showToast({ title: '操作失败', icon: 'none' })
            }
          }
        }
      })
    }

    const relistProduct = (product) => {
      uni.showModal({
        title: '提示',
        content: '确定要重新上架这个商品吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await product.relist(product.id)
              uni.showToast({ title: '已上架', icon: 'success' })
              loadProducts(true)
            } catch (e) {
              console.error('上架失败', e)
              uni.showToast({ title: '操作失败', icon: 'none' })
            }
          }
        }
      })
    }

    const deleteProduct = (product) => {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个商品吗？此操作不可恢复。',
        success: async (res) => {
          if (res.confirm) {
            try {
              await product.delete(product.id)
              uni.showToast({ title: '已删除', icon: 'success' })
              loadProducts(true)
            } catch (e) {
              console.error('删除失败', e)
              uni.showToast({ title: '操作失败', icon: 'none' })
            }
          }
        }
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
      loadProducts()
    })

    return {
      statusBarHeight,
      tabs,
      activeTab,
      products,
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
      goToPublish,
      editProduct,
      offlineProduct,
      relistProduct,
      deleteProduct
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
  font-size: 26rpx;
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

.products-list {
  padding: 20rpx;
}

.product-card {
  background-color: #fff;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  padding: 20rpx;
}

.card-image-wrapper {
  position: relative;
  float: left;
  width: 200rpx;
  height: 200rpx;
  margin-right: 20rpx;
}

.product-image {
  width: 100%;
  height: 100%;
  border-radius: 8rpx;
}

.status-badge {
  position: absolute;
  top: 8rpx;
  left: 8rpx;
  padding: 4rpx 12rpx;
  border-radius: 4rpx;
}

.status-badge.pending {
  background-color: rgba(255, 193, 7, 0.9);
}

.status-badge.approved {
  background-color: rgba(76, 175, 80, 0.9);
}

.status-badge.rejected {
  background-color: rgba(244, 67, 54, 0.9);
}

.status-badge.offline {
  background-color: rgba(158, 158, 158, 0.9);
}

.status-badge.sold {
  background-color: rgba(33, 150, 243, 0.9);
}

.status-text {
  font-size: 20rpx;
  color: #fff;
}

.product-info {
  overflow: hidden;
  min-height: 200rpx;
}

.product-title {
  font-size: 28rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  margin-bottom: 12rpx;
}

.product-price-row {
  display: flex;
  align-items: baseline;
  gap: 10rpx;
}

.product-price {
  font-size: 32rpx;
  color: #fa5151;
  font-weight: bold;
}

.product-original-price {
  font-size: 22rpx;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16rpx;
}

.product-city {
  font-size: 22rpx;
  color: #999;
}

.product-time {
  font-size: 22rpx;
  color: #999;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 30rpx;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f0f0f0;
  clear: both;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6rpx;
}

.action-icon {
  font-size: 28rpx;
}

.action-text {
  font-size: 24rpx;
  color: #666;
}

.action-danger .action-text {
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
