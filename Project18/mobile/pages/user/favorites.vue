<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">我的收藏</view>
      <view class="edit-btn" @tap="toggleEditMode">
        <text class="edit-text">{{ isEditMode ? '完成' : '编辑' }}</text>
      </view>
    </view>

    <view v-if="isEditMode && selectedItems.length > 0" class="edit-bar">
      <view class="select-all" @tap="toggleSelectAll">
        <view class="checkbox" :class="{ 'active': isAllSelected }">
          <text class="check-icon" v-if="isAllSelected">✓</text>
        </view>
        <text class="select-text">全选</text>
      </view>
      <view class="delete-btn" @tap="batchDelete">
        <text class="delete-text">删除 ({{ selectedItems.length }})</text>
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
      <view v-if="products.length > 0" class="products-grid">
        <view 
          v-for="product in products" 
          :key="product.id"
          class="product-card"
          :class="{ 'select-mode': isEditMode }"
          @tap="handleCardClick(product)"
        >
          <view v-if="isEditMode" class="checkbox-wrapper" @tap.stop="toggleSelect(product.id)">
            <view class="checkbox" :class="{ 'active': selectedItems.includes(product.id) }">
              <text class="check-icon" v-if="selectedItems.includes(product.id)">✓</text>
            </view>
          </view>
          
          <image class="product-image" :src="product.cover_image || '/static/default-product.png'" mode="aspectFill" />
          <view class="product-info">
            <text class="product-title">{{ product.title }}</text>
            <view class="product-price-row">
              <text class="product-price">¥{{ product.price }}</text>
              <text v-if="product.original_price" class="product-original-price">¥{{ product.original_price }}</text>
            </view>
            <view class="product-meta">
              <text class="product-city">{{ product.city }}</text>
              <text class="product-time">{{ formatTime(product.created_at) }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-else-if="loaded && !loading" class="empty-state">
        <text class="empty-icon">❤️</text>
        <text class="empty-text">暂无收藏的商品</text>
        <text class="empty-hint">去逛逛，收藏心仪的宝贝吧</text>
        <view class="empty-action" @tap="goToIndex">
          <text class="action-text">去逛逛</text>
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
import { favorite, product } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    
    const statusBarHeight = ref(0)
    const isEditMode = ref(false)
    const selectedItems = ref([])

    const products = ref([])
    const page = ref(1)
    const pageSize = ref(20)
    const total = ref(0)
    const loading = ref(false)
    const loaded = ref(false)
    const refreshing = ref(false)
    const hasMore = ref(true)

    const isAllSelected = computed(() => {
      return products.value.length > 0 && selectedItems.value.length === products.value.length
    })

    const goBack = () => {
      if (isEditMode.value) {
        isEditMode.value = false
        selectedItems.value = []
        return
      }
      uni.navigateBack()
    }

    const toggleEditMode = () => {
      isEditMode.value = !isEditMode.value
      if (!isEditMode.value) {
        selectedItems.value = []
      }
    }

    const toggleSelect = (id) => {
      const index = selectedItems.value.indexOf(id)
      if (index > -1) {
        selectedItems.value.splice(index, 1)
      } else {
        selectedItems.value.push(id)
      }
    }

    const toggleSelectAll = () => {
      if (isAllSelected.value) {
        selectedItems.value = []
      } else {
        selectedItems.value = products.value.map(p => p.id)
      }
    }

    const batchDelete = () => {
      if (selectedItems.value.length === 0) {
        uni.showToast({ title: '请选择要删除的商品', icon: 'none' })
        return
      }

      uni.showModal({
        title: '提示',
        content: `确定删除选中的 ${selectedItems.value.length} 个商品吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await favorite.batchRemove(selectedItems.value)
              uni.showToast({ title: '删除成功', icon: 'success' })
              isEditMode.value = false
              selectedItems.value = []
              loadFavorites(true)
            } catch (e) {
              console.error('删除失败', e)
              uni.showToast({ title: '删除失败', icon: 'none' })
            }
          }
        }
      })
    }

    const loadFavorites = async (isRefresh = false) => {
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

        const res = await favorite.getList(params)
        const newItems = res.favorites || []

        if (isRefresh) {
          products.value = newItems
        } else {
          products.value = [...products.value, ...newItems]
        }

        total.value = res.total || 0
        hasMore.value = newItems.length >= pageSize.value
        page.value++

      } catch (e) {
        console.error('加载收藏列表失败', e)
      } finally {
        loading.value = false
        loaded.value = true
        refreshing.value = false
      }
    }

    const onRefresh = () => {
      refreshing.value = true
      loadFavorites(true)
    }

    const loadMore = () => {
      if (hasMore.value && !loading.value) {
        loadFavorites()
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

    const handleCardClick = (product) => {
      if (isEditMode.value) {
        toggleSelect(product.id)
      } else {
        goToDetail(product.id)
      }
    }

    const goToDetail = (productId) => {
      uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
    }

    const goToIndex = () => {
      uni.switchTab({ url: '/pages/index/index' })
    }

    onLoad(() => {
      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    onShow(() => {
      loadFavorites()
    })

    return {
      statusBarHeight,
      isEditMode,
      selectedItems,
      isAllSelected,
      products,
      loading,
      loaded,
      refreshing,
      hasMore,
      goBack,
      toggleEditMode,
      toggleSelect,
      toggleSelectAll,
      batchDelete,
      onRefresh,
      loadMore,
      formatTime,
      handleCardClick,
      goToDetail,
      goToIndex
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
}

.edit-btn {
  width: 100rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.edit-text {
  font-size: 28rpx;
  color: #FF6B35;
}

.edit-bar {
  position: fixed;
  top: 88rpx;
  left: 0;
  right: 0;
  z-index: 99;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #e0e0e0;
}

.select-all {
  display: flex;
  align-items: center;
}

.checkbox {
  width: 36rpx;
  height: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx solid #ddd;
  border-radius: 6rpx;
}

.checkbox.active {
  background-color: #FF6B35;
  border-color: #FF6B35;
}

.check-icon {
  font-size: 24rpx;
  color: #fff;
}

.select-text {
  font-size: 26rpx;
  color: #333;
  margin-left: 12rpx;
}

.delete-btn {
  padding: 12rpx 32rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 30rpx;
}

.delete-text {
  font-size: 26rpx;
  color: #fff;
}

.content {
  flex: 1;
  margin-top: 88rpx;
}

.products-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  padding: 20rpx;
}

.product-card {
  width: calc(50% - 10rpx);
  background-color: #fff;
  border-radius: 12rpx;
  overflow: hidden;
  position: relative;
}

.product-card.select-mode {
  padding-bottom: 0;
}

.checkbox-wrapper {
  position: absolute;
  top: 16rpx;
  left: 16rpx;
  z-index: 10;
}

.product-image {
  width: 100%;
  height: 280rpx;
}

.product-info {
  padding: 16rpx;
}

.product-title {
  font-size: 26rpx;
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
  margin-top: 10rpx;
}

.product-city {
  font-size: 20rpx;
  color: #999;
}

.product-time {
  font-size: 20rpx;
  color: #999;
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
