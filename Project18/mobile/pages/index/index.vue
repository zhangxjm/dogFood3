<template>
  <view class="page">
    <view class="header">
      <view class="location" @tap="selectCity">
        <text class="location-icon">📍</text>
        <text class="location-text">{{ currentCity }}</text>
        <text class="arrow">▼</text>
      </view>
      <view class="search-bar" @tap="goSearch">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索二手数码产品</text>
      </view>
    </view>

    <scroll-view scroll-y class="content" @scrolltolower="loadMore">
      <view class="banner">
        <image 
          class="banner-image" 
          :src="bannerImage" 
          mode="aspectFill"
        />
        <view class="banner-text">
          <text class="banner-title">二手数码交易平台</text>
          <text class="banner-subtitle">手机、电脑、平板、耳机应有尽有</text>
        </view>
      </view>

      <view class="category-section">
        <view class="section-header">
          <text class="section-title">热门分类</text>
        </view>
        <view class="category-grid">
          <view 
            v-for="(cat, index) in displayCategories" 
            :key="cat.id" 
            class="category-item"
            @tap="goCategory(cat)"
          >
            <text class="category-icon">{{ cat.icon }}</text>
            <text class="category-name">{{ cat.name }}</text>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">同城推荐</text>
          <view class="section-more" @tap="goNearby">
            <text class="more-text">查看更多</text>
            <text class="more-arrow">></text>
          </view>
        </view>
        <view class="product-list">
          <view 
            v-for="product in nearbyProducts" 
            :key="product.id" 
            class="product-card"
            @tap="goDetail(product)"
          >
            <image 
              class="product-image" 
              :src="product.cover_image || defaultImage" 
              mode="aspectFill"
            />
            <view class="product-info">
              <text class="product-title line-clamp-2">{{ product.title }}</text>
              <view class="product-price-row">
                <text class="product-price">¥{{ product.price }}</text>
                <text v-if="product.original_price" class="product-original-price">¥{{ product.original_price }}</text>
              </view>
              <view class="product-meta">
                <text class="product-city">{{ product.city || '未知' }}</text>
                <text class="product-views">{{ product.view_count }}人看过</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-title">最新发布</text>
          <view class="section-more" @tap="goLatest">
            <text class="more-text">查看更多</text>
            <text class="more-arrow">></text>
          </view>
        </view>
        <view class="product-grid">
          <view 
            v-for="product in latestProducts" 
            :key="product.id" 
            class="product-grid-item"
            @tap="goDetail(product)"
          >
            <image 
              class="product-grid-image" 
              :src="product.cover_image || defaultImage" 
              mode="aspectFill"
            />
            <view class="product-grid-info">
              <text class="product-grid-title line-clamp-2">{{ product.title }}</text>
              <text class="product-grid-price">¥{{ product.price }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="load-more" v-if="loading">
        <text>加载中...</text>
      </view>
      
      <view class="no-more" v-if="noMore && !loading">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { useStore } from 'vuex'
import { product, category, search } from '@/api'

export default {
  setup() {
    const store = useStore()
    const currentCity = computed(() => store.getters.currentCity)
    
    const bannerImage = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=secondhand%20electronics%20market%20banner%20smartphone%20laptop%20tablet%20modern%20clean%20design&image_size=landscape_16_9')
    const defaultImage = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=smartphone%20placeholder%20product%20image%20gray%20gradient&image_size=square')
    
    const categories = ref([])
    const displayCategories = computed(() => categories.value.slice(0, 10))
    const nearbyProducts = ref([])
    const latestProducts = ref([])
    const loading = ref(false)
    const noMore = ref(false)

    const loadCategories = async () => {
      try {
        const res = await category.getList({ parent_only: true })
        categories.value = res.categories || []
      } catch (e) {
        console.error('加载分类失败', e)
      }
    }

    const loadNearbyProducts = async () => {
      try {
        const res = await search.nearby({ 
          city: currentCity.value,
          limit: 4
        })
        nearbyProducts.value = res.products || []
      } catch (e) {
        console.error('加载同城推荐失败', e)
      }
    }

    const loadLatestProducts = async () => {
      try {
        const res = await product.getLatest({ limit: 6 })
        latestProducts.value = res.products || []
      } catch (e) {
        console.error('加载最新商品失败', e)
      }
    }

    const refresh = async () => {
      loading.value = true
      await Promise.all([
        loadCategories(),
        loadNearbyProducts(),
        loadLatestProducts()
      ])
      loading.value = false
      uni.stopPullDownRefresh()
    }

    const loadMore = () => {
      if (noMore.value || loading.value) return
    }

    const selectCity = () => {
      uni.showActionSheet({
        itemList: ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京'],
        success: (res) => {
          const cities = ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京']
          store.dispatch('setCity', cities[res.tapIndex])
          loadNearbyProducts()
        }
      })
    }

    const goSearch = () => {
      uni.navigateTo({
        url: '/pages/search/index'
      })
    }

    const goCategory = (cat) => {
      uni.navigateTo({
        url: `/pages/product/list?category_id=${cat.id}&title=${encodeURIComponent(cat.name)}`
      })
    }

    const goDetail = (product) => {
      uni.navigateTo({
        url: `/pages/product/detail?id=${product.id}`
      })
    }

    const goNearby = () => {
      uni.navigateTo({
        url: `/pages/product/list?city=${encodeURIComponent(currentCity.value)}&title=同城推荐`
      })
    }

    const goLatest = () => {
      uni.navigateTo({
        url: '/pages/product/list?title=最新发布'
      })
    }

    onLoad(() => {
      refresh()
    })

    onShow(() => {
      loadLatestProducts()
    })

    onPullDownRefresh(() => {
      refresh()
    })

    onReachBottom(() => {
      loadMore()
    })

    return {
      currentCity,
      bannerImage,
      defaultImage,
      categories,
      displayCategories,
      nearbyProducts,
      latestProducts,
      loading,
      noMore,
      selectCity,
      goSearch,
      goCategory,
      goDetail,
      goNearby,
      goLatest,
      loadMore
    }
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  padding-top: calc(20rpx + var(--status-bar-height));
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
}

.location {
  display: flex;
  align-items: center;
  margin-right: 20rpx;
  padding: 10rpx 20rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 30rpx;
}

.location-icon {
  font-size: 28rpx;
  margin-right: 8rpx;
}

.location-text {
  font-size: 26rpx;
  color: #fff;
}

.arrow {
  font-size: 20rpx;
  color: #fff;
  margin-left: 6rpx;
}

.search-bar {
  flex: 1;
  display: flex;
  align-items: center;
  height: 72rpx;
  background: #fff;
  border-radius: 36rpx;
  padding: 0 24rpx;
}

.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}

.search-placeholder {
  font-size: 26rpx;
  color: #999;
}

.content {
  height: calc(100vh - 120rpx - var(--status-bar-height));
}

.banner {
  position: relative;
  margin: 20rpx;
  border-radius: 16rpx;
  overflow: hidden;
  height: 280rpx;
}

.banner-image {
  width: 100%;
  height: 100%;
}

.banner-text {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 30rpx;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
}

.banner-title {
  display: block;
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 8rpx;
}

.banner-subtitle {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

.category-section {
  background: #fff;
  margin: 0 20rpx 20rpx;
  border-radius: 16rpx;
  padding: 24rpx;
}

.section {
  background: #fff;
  margin-bottom: 20rpx;
  padding: 24rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.section-more {
  display: flex;
  align-items: center;
}

.more-text {
  font-size: 24rpx;
  color: #999;
}

.more-arrow {
  font-size: 24rpx;
  color: #999;
  margin-left: 6rpx;
}

.category-grid {
  display: flex;
  flex-wrap: wrap;
}

.category-item {
  width: 20%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0;
}

.category-icon {
  font-size: 48rpx;
  margin-bottom: 8rpx;
}

.category-name {
  font-size: 24rpx;
  color: #333;
}

.product-list {
  display: flex;
  flex-direction: column;
}

.product-card {
  display: flex;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.product-card:last-child {
  border-bottom: none;
}

.product-image {
  width: 200rpx;
  height: 150rpx;
  border-radius: 12rpx;
  background: #f5f5f5;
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
  line-height: 1.5;
}

.product-price-row {
  display: flex;
  align-items: baseline;
}

.product-price {
  font-size: 32rpx;
  font-weight: bold;
  color: #fa5151;
}

.product-original-price {
  font-size: 24rpx;
  color: #999;
  text-decoration: line-through;
  margin-left: 12rpx;
}

.product-meta {
  display: flex;
  justify-content: space-between;
}

.product-city {
  font-size: 22rpx;
  color: #999;
}

.product-views {
  font-size: 22rpx;
  color: #999;
}

.product-grid {
  display: flex;
  flex-wrap: wrap;
  margin: -10rpx;
}

.product-grid-item {
  width: 50%;
  padding: 10rpx;
  box-sizing: border-box;
}

.product-grid-image {
  width: 100%;
  height: 280rpx;
  border-radius: 12rpx;
  background: #f5f5f5;
}

.product-grid-info {
  padding: 12rpx 4rpx;
}

.product-grid-title {
  font-size: 26rpx;
  color: #333;
  line-height: 1.4;
  margin-bottom: 8rpx;
}

.product-grid-price {
  font-size: 30rpx;
  font-weight: bold;
  color: #fa5151;
}

.load-more,
.no-more {
  text-align: center;
  padding: 30rpx;
  color: #999;
  font-size: 26rpx;
}
</style>
