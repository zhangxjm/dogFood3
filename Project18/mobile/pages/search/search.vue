<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="search-wrapper">
        <view class="search-bar">
          <text class="search-icon">🔍</text>
          <input 
            class="search-input" 
            v-model="keyword" 
            placeholder="搜索二手数码产品"
            confirm-type="search"
            @confirm="handleSearch"
          />
          <text v-if="keyword" class="clear-icon" @tap="clearKeyword">✕</text>
        </view>
      </view>
      <view class="search-btn" @tap="handleSearch">
        <text class="search-btn-text">搜索</text>
      </view>
    </view>

    <view class="content">
      <view v-if="!hasSearched" class="search-history">
        <view v-if="historyKeywords.length > 0" class="history-section">
          <view class="section-header">
            <text class="section-title">搜索历史</text>
            <text class="clear-btn" @tap="clearHistory">清空</text>
          </view>
          <view class="keywords-list">
            <view 
              v-for="(word, index) in historyKeywords" 
              :key="index"
              class="keyword-tag"
              @tap="searchKeyword(word)"
            >
              <text class="keyword-text">{{ word }}</text>
            </view>
          </view>
        </view>

        <view class="hot-section">
          <view class="section-header">
            <text class="section-title">🔥 热门搜索</text>
          </view>
          <view class="keywords-list">
            <view 
              v-for="(word, index) in hotKeywords" 
              :key="index"
              class="keyword-tag hot-tag"
              :class="{ 'tag-first': index < 3 }"
              @tap="searchKeyword(word)"
            >
              <text class="keyword-text">{{ word }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-else>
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

          <view class="filter-section">
            <text class="filter-title">其他</text>
            <view class="checkbox-item" @tap="toggleSameCity">
              <view class="checkbox" :class="{ 'active': sameCityOnly }">
                <text class="check-icon" v-if="sameCityOnly">✓</text>
              </view>
              <text class="checkbox-label">只看同城</text>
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

        <view v-if="products.length > 0" class="products-list">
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
                <text class="product-city">📍 {{ product.city }}</text>
                <text class="product-time">{{ formatTime(product.created_at) }}</text>
              </view>
            </view>
          </view>
        </view>

        <view v-else-if="loaded" class="empty-state">
          <text class="empty-icon">🔍</text>
          <text class="empty-text">未找到相关商品</text>
          <text class="empty-hint">试试其他关键词吧</text>
        </view>

        <view v-else class="loading-state">
          <text class="loading-text">搜索中...</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { onLoad } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { search as searchApi, product } from '@/api'

export default {
  setup() {
    const statusBarHeight = ref(0)
    const keyword = ref('')
    const hasSearched = ref(false)
    const historyKeywords = ref([])
    const hotKeywords = ref(['iPhone', 'MacBook', '华为手机', '游戏本', 'iPad', '二手手机', '显示器', '机械键盘'])

    const products = ref([])
    const loading = ref(false)
    const loaded = ref(false)

    const sortBy = ref('default')
    const showFilterPanel = ref(false)
    const selectedPriceRange = ref(-1)
    const minPrice = ref('')
    const maxPrice = ref('')
    const selectedConditions = ref([])
    const sameCityOnly = ref(false)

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

    const clearKeyword = () => {
      keyword.value = ''
      hasSearched.value = false
    }

    const loadHistory = () => {
      try {
        const stored = uni.getStorageSync('searchHistory')
        if (stored) {
          historyKeywords.value = JSON.parse(stored)
        }
      } catch (e) {
        console.error('加载搜索历史失败', e)
      }
    }

    const saveHistory = (word) => {
      try {
        let history = historyKeywords.value.filter(h => h !== word)
        history.unshift(word)
        history = history.slice(0, 10)
        historyKeywords.value = history
        uni.setStorageSync('searchHistory', JSON.stringify(history))
      } catch (e) {
        console.error('保存搜索历史失败', e)
      }
    }

    const clearHistory = () => {
      uni.showModal({
        title: '提示',
        content: '确定清空搜索历史吗？',
        success: (res) => {
          if (res.confirm) {
            historyKeywords.value = []
            uni.removeStorageSync('searchHistory')
          }
        }
      })
    }

    const searchKeyword = (word) => {
      keyword.value = word
      handleSearch()
    }

    const handleSearch = async () => {
      if (!keyword.value.trim()) {
        uni.showToast({ title: '请输入搜索关键词', icon: 'none' })
        return
      }

      saveHistory(keyword.value.trim())
      hasSearched.value = true
      loading.value = true
      loaded.value = false

      try {
        const params = {
          keyword: keyword.value,
          sort_by: sortBy.value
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
        if (sameCityOnly.value) {
          params.same_city = true
        }

        const res = await searchApi.search(params)
        products.value = res.products || []
      } catch (e) {
        console.error('搜索失败', e)
        products.value = []
      } finally {
        loading.value = false
        loaded.value = true
      }
    }

    const changeSort = (sort) => {
      sortBy.value = sort
      if (hasSearched.value) {
        handleSearch()
      }
    }

    const togglePriceSort = () => {
      if (sortBy.value === 'price_asc') {
        sortBy.value = 'price_desc'
      } else if (sortBy.value === 'price_desc') {
        sortBy.value = 'price_asc'
      } else {
        sortBy.value = 'price_asc'
      }
      if (hasSearched.value) {
        handleSearch()
      }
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

    const toggleSameCity = () => {
      sameCityOnly.value = !sameCityOnly.value
    }

    const resetFilter = () => {
      selectedPriceRange.value = -1
      minPrice.value = ''
      maxPrice.value = ''
      selectedConditions.value = []
      sameCityOnly.value = false
    }

    const confirmFilter = () => {
      showFilterPanel.value = false
      if (hasSearched.value) {
        handleSearch()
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

    onLoad((options) => {
      if (options.keyword) {
        keyword.value = decodeURIComponent(options.keyword)
        handleSearch()
      }

      loadHistory()

      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    return {
      statusBarHeight,
      keyword,
      hasSearched,
      historyKeywords,
      hotKeywords,
      products,
      loading,
      loaded,
      sortBy,
      showFilterPanel,
      priceRanges,
      selectedPriceRange,
      minPrice,
      maxPrice,
      conditionOptions,
      selectedConditions,
      sameCityOnly,
      goBack,
      clearKeyword,
      clearHistory,
      searchKeyword,
      handleSearch,
      changeSort,
      togglePriceSort,
      toggleFilter,
      selectPriceRange,
      toggleCondition,
      toggleSameCity,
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

.search-wrapper {
  flex: 1;
  margin: 0 16rpx;
}

.search-bar {
  display: flex;
  align-items: center;
  height: 72rpx;
  padding: 0 20rpx;
  background-color: #f5f5f5;
  border-radius: 36rpx;
}

.search-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
}

.search-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #333;
}

.clear-icon {
  font-size: 28rpx;
  color: #999;
  padding: 8rpx;
}

.search-btn {
  width: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-btn-text {
  font-size: 28rpx;
  color: #FF6B35;
  font-weight: 500;
}

.content {
  flex: 1;
  margin-top: 88rpx;
}

.search-history {
  background-color: #fff;
  padding: 30rpx;
}

.history-section {
  margin-bottom: 40rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.clear-btn {
  font-size: 24rpx;
  color: #999;
}

.keywords-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.keyword-tag {
  padding: 12rpx 28rpx;
  background-color: #f5f5f5;
  border-radius: 30rpx;
}

.hot-tag {
  background-color: #fff5f0;
}

.hot-tag.tag-first {
  background-color: #FF6B35;
}

.hot-tag.tag-first .keyword-text {
  color: #fff;
}

.keyword-text {
  font-size: 26rpx;
  color: #666;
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

.checkbox-item {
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

.checkbox-label {
  font-size: 26rpx;
  color: #333;
  margin-left: 12rpx;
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

.products-list {
  padding: 20rpx;
}

.product-card {
  display: flex;
  background-color: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.product-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 8rpx;
}

.product-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-title {
  font-size: 28rpx;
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
  gap: 12rpx;
}

.product-price {
  font-size: 36rpx;
  color: #fa5151;
  font-weight: bold;
}

.product-original-price {
  font-size: 24rpx;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-city {
  font-size: 22rpx;
  color: #999;
}

.product-time {
  font-size: 22rpx;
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
  padding: 80rpx 0;
}

.loading-text {
  font-size: 26rpx;
  color: #999;
}
</style>
