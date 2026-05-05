<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">{{ pageTitle }}</view>
    </view>

    <view class="content">
      <view class="filter-bar">
        <view class="filter-left">
          <view 
            class="filter-item"
            :class="{ 'active': sortBy === 'default' }"
            @tap="changeSort('default')"
          >
            <text class="filter-text">综合</text>
          </view>
          <view 
            class="filter-item"
            :class="{ 'active': sortBy === 'newest' }"
            @tap="changeSort('newest')"
          >
            <text class="filter-text">最新</text>
          </view>
          <view 
            class="filter-item price-item"
            :class="{ 'active': sortBy === 'price_asc' || sortBy === 'price_desc' }"
            @tap="togglePriceSort"
          >
            <text class="filter-text">价格</text>
            <view class="price-arrows">
              <text class="arrow-up" :class="{ 'active': sortBy === 'price_asc' }">▲</text>
              <text class="arrow-down" :class="{ 'active': sortBy === 'price_desc' }">▼</text>
            </view>
          </view>
        </view>
        <view class="filter-right" @tap="toggleFilter">
          <text class="filter-icon">⚙️</text>
          <text class="filter-text-small">筛选</text>
        </view>
      </view>

      <view v-if="showFilterPanel" class="filter-panel">
        <view class="filter-section">
          <text class="filter-title">价格区间</text>
          <view class="price-ranges">
            <view 
              v-for="(range, index) in priceRanges" 
              :key="index"
              class="price-tag"
              :class="{ 'active': selectedPriceRange === index }"
              @tap="selectPriceRange(index)"
            >
              <text class="price-tag-text">{{ range.label }}</text>
            </view>
          </view>
          <view class="custom-price">
            <input 
              class="price-input" 
              v-model="minPrice" 
              placeholder="最低价"
              type="digit"
            />
            <text class="price-separator">-</text>
            <input 
              class="price-input" 
              v-model="maxPrice" 
              placeholder="最高价"
              type="digit"
            />
          </view>
        </view>

        <view class="filter-section">
          <text class="filter-title">成色</text>
          <view class="condition-list">
            <view 
              v-for="(item, index) in conditionOptions" 
              :key="index"
              class="condition-tag"
              :class="{ 'active': selectedConditions.includes(item.value) }"
              @tap="toggleCondition(item.value)"
            >
              <text class="condition-text">{{ item.label }}</text>
            </view>
          </view>
        </view>

        <view class="filter-actions">
          <view class="reset-btn" @tap="resetFilter">
            <text class="reset-text">重置</text>
          </view>
          <view class="confirm-btn" @tap="confirmFilter">
            <text class="confirm-text">确定</text>
          </view>
        </view>
      </view>

      <scroll-view 
        scroll-y 
        class="products-scroll"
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
            @tap="goToDetail(product.id)"
          >
            <image class="product-image" :src="product.cover_image || '/static/default-product.png'" mode="aspectFill" />
            <view class="product-info">
              <text class="product-title">{{ product.title }}</text>
              <view class="product-price-row">
                <text class="product-price">¥{{ product.price }}</text>
                <text v-if="product.original_price" class="product-original-price">¥{{ product.original_price }}</text>
              </view>
              <view class="product-meta">
                <text class="product-city">{{ product.city }}</text>
                <text class="product-views">{{ product.view_count || 0 }}人看过</text>
              </view>
            </view>
          </view>
        </view>

        <view v-else-if="loaded && !loading" class="empty-state">
          <text class="empty-icon">📦</text>
          <text class="empty-text">暂无商品</text>
          <text class="empty-hint">快来发布第一个商品吧</text>
        </view>

        <view v-if="loading" class="loading-state">
          <text class="loading-text">加载中...</text>
        </view>

        <view v-if="!hasMore && products.length > 0" class="no-more">
          <text class="no-more-text">没有更多了</text>
        </view>

        <view class="bottom-space"></view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { onLoad } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { product } from '@/api'

export default {
  setup() {
    const statusBarHeight = ref(0)
    const pageTitle = ref('商品列表')
    const categoryId = ref(null)
    const categoryName = ref('')

    const products = ref([])
    const page = ref(1)
    const pageSize = ref(20)
    const total = ref(0)
    const loading = ref(false)
    const loaded = ref(false)
    const refreshing = ref(false)
    const hasMore = ref(true)

    const sortBy = ref('default')
    const showFilterPanel = ref(false)
    const selectedPriceRange = ref(-1)
    const minPrice = ref('')
    const maxPrice = ref('')
    const selectedConditions = ref([])

    const priceRanges = [
      { label: '500以下', min: 0, max: 500 },
      { label: '500-2000', min: 500, max: 2000 },
      { label: '2000-5000', min: 2000, max: 5000 },
      { label: '5000-10000', min: 5000, max: 10000 },
      { label: '10000以上', min: 10000, max: null }
    ]

    const conditionOptions = [
      { label: '全新', value: 'brand_new' },
      { label: '99新', value: '99_new' },
      { label: '95新', value: '95_new' },
      { label: '90新', value: '90_new' },
      { label: '85新及以下', value: '85_new' }
    ]

    const goBack = () => {
      uni.navigateBack()
    }

    const loadProducts = async (isRefresh = false) => {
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
          page_size: pageSize.value,
          status: 'approved',
          sort_by: sortBy.value
        }

        if (categoryId.value) {
          params.category_id = categoryId.value
        }

        if (minPrice.value) {
          params.min_price = parseFloat(minPrice.value)
        }
        if (maxPrice.value) {
          params.max_price = parseFloat(maxPrice.value)
        }
        if (selectedConditions.value.length > 0) {
          params.conditions = selectedConditions.value.join(',')
        }

        const res = await product.getList(params)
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

    const changeSort = (sort) => {
      sortBy.value = sort
      loadProducts(true)
    }

    const togglePriceSort = () => {
      if (sortBy.value === 'price_asc') {
        sortBy.value = 'price_desc'
      } else if (sortBy.value === 'price_desc') {
        sortBy.value = 'price_asc'
      } else {
        sortBy.value = 'price_asc'
      }
      loadProducts(true)
    }

    const toggleFilter = () => {
      showFilterPanel.value = !showFilterPanel.value
    }

    const selectPriceRange = (index) => {
      selectedPriceRange.value = index
      if (index >= 0 && priceRanges[index]) {
        minPrice.value = priceRanges[index].min?.toString() || ''
        maxPrice.value = priceRanges[index].max?.toString() || ''
      }
    }

    const toggleCondition = (value) => {
      const index = selectedConditions.value.indexOf(value)
      if (index > -1) {
        selectedConditions.value.splice(index, 1)
      } else {
        selectedConditions.value.push(value)
      }
    }

    const resetFilter = () => {
      selectedPriceRange.value = -1
      minPrice.value = ''
      maxPrice.value = ''
      selectedConditions.value = []
    }

    const confirmFilter = () => {
      showFilterPanel.value = false
      loadProducts(true)
    }

    const goToDetail = (productId) => {
      uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
    }

    onLoad((options) => {
      if (options.category_id) {
        categoryId.value = options.category_id
      }
      if (options.category_name) {
        categoryName.value = decodeURIComponent(options.category_name)
        pageTitle.value = categoryName.value
      }
      if (options.title) {
        pageTitle.value = decodeURIComponent(options.title)
      }

      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })

      loadProducts()
    })

    return {
      statusBarHeight,
      pageTitle,
      products,
      loading,
      loaded,
      refreshing,
      hasMore,
      sortBy,
      showFilterPanel,
      priceRanges,
      selectedPriceRange,
      minPrice,
      maxPrice,
      conditionOptions,
      selectedConditions,
      goBack,
      onRefresh,
      loadMore,
      changeSort,
      togglePriceSort,
      toggleFilter,
      selectPriceRange,
      toggleCondition,
      resetFilter,
      confirmFilter,
      goToDetail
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

.content {
  flex: 1;
  margin-top: 88rpx;
  display: flex;
  flex-direction: column;
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.filter-left {
  display: flex;
  align-items: center;
  gap: 40rpx;
}

.filter-item {
  display: flex;
  align-items: center;
}

.filter-item.active .filter-text {
  color: #FF6B35;
  font-weight: 500;
}

.filter-text {
  font-size: 26rpx;
  color: #666;
}

.price-item {
  position: relative;
}

.price-arrows {
  display: flex;
  flex-direction: column;
  margin-left: 4rpx;
}

.arrow-up, .arrow-down {
  font-size: 16rpx;
  color: #999;
  line-height: 1;
}

.arrow-up.active, .arrow-down.active {
  color: #FF6B35;
}

.filter-right {
  display: flex;
  align-items: center;
}

.filter-icon {
  font-size: 28rpx;
  margin-right: 6rpx;
}

.filter-text-small {
  font-size: 24rpx;
  color: #666;
}

.filter-panel {
  background-color: #fff;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.filter-section {
  margin-bottom: 30rpx;
}

.filter-title {
  display: block;
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
  margin-bottom: 16rpx;
}

.price-ranges {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.price-tag {
  padding: 10rpx 20rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
}

.price-tag.active {
  background-color: rgba(255, 107, 53, 0.1);
}

.price-tag.active .price-tag-text {
  color: #FF6B35;
}

.price-tag-text {
  font-size: 24rpx;
  color: #666;
}

.custom-price {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.price-input {
  flex: 1;
  height: 64rpx;
  padding: 0 16rpx;
  font-size: 26rpx;
  color: #333;
  background-color: #f5f5f5;
  border-radius: 8rpx;
  text-align: center;
}

.price-separator {
  font-size: 28rpx;
  color: #999;
}

.condition-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.condition-tag {
  padding: 10rpx 24rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
  border: 2rpx solid transparent;
}

.condition-tag.active {
  background-color: rgba(255, 107, 53, 0.1);
  border-color: #FF6B35;
}

.condition-tag.active .condition-text {
  color: #FF6B35;
}

.condition-text {
  font-size: 24rpx;
  color: #666;
}

.filter-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 20rpx;
}

.reset-btn {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  border-radius: 8rpx;
}

.reset-text {
  font-size: 28rpx;
  color: #666;
}

.confirm-btn {
  flex: 2;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 8rpx;
}

.confirm-text {
  font-size: 28rpx;
  color: #fff;
  font-weight: 500;
}

.products-scroll {
  flex: 1;
  padding: 20rpx;
}

.products-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.product-card {
  width: calc(50% - 10rpx);
  background-color: #fff;
  border-radius: 12rpx;
  overflow: hidden;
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

.product-views {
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

.loading-state {
  display: flex;
  justify-content: center;
  padding: 40rpx 0;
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
