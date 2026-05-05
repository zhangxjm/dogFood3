<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="search-bar" @tap="goToSearch">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索二手数码产品</text>
      </view>
    </view>

    <view class="content">
      <view class="category-wrapper">
        <scroll-view scroll-y class="left-nav">
          <view 
            v-for="(item, index) in categories" 
            :key="item.id"
            class="nav-item"
            :class="{ 'active': activeCategoryId === item.id }"
            @tap="selectCategory(item)"
          >
            <text class="nav-text">{{ item.name }}</text>
            <view v-if="activeCategoryId === item.id" class="active-line"></view>
          </view>
        </scroll-view>

        <scroll-view scroll-y class="right-content">
          <view class="category-detail">
            <view v-if="activeCategory">
              <view class="category-header">
                <text class="category-name">{{ activeCategory.name }}</text>
                <text class="view-all" @tap="goToProductList(activeCategory)">
                  查看全部 ›
                </text>
              </view>

              <view class="child-categories" v-if="activeCategory.children && activeCategory.children.length > 0">
                <view 
                  v-for="child in activeCategory.children" 
                  :key="child.id"
                  class="child-item"
                  @tap="goToProductList(child)"
                >
                  <image class="child-icon" :src="child.icon || '/static/default-category.png'" mode="aspectFill" />
                  <text class="child-name">{{ child.name }}</text>
                </view>
              </view>

              <view class="hot-products" v-if="categoryProducts.length > 0">
                <view class="section-title">热门商品</view>
                <view class="products-grid">
                  <view 
                    v-for="product in categoryProducts" 
                    :key="product.id"
                    class="product-card"
                    @tap="goToDetail(product.id)"
                  >
                    <image class="product-image" :src="product.cover_image || '/static/default-product.png'" mode="aspectFill" />
                    <view class="product-info">
                      <text class="product-title">{{ product.title }}</text>
                      <view class="product-meta">
                        <text class="product-price">¥{{ product.price }}</text>
                        <text class="product-city">{{ product.city }}</text>
                      </view>
                    </view>
                  </view>
                </view>
              </view>

              <view class="empty-state" v-else-if="loaded">
                <text class="empty-icon">📦</text>
                <text class="empty-text">该分类暂无商品</text>
                <text class="empty-hint">快来发布第一个商品吧</text>
              </view>

              <view class="loading-state" v-else>
                <text class="loading-text">加载中...</text>
              </view>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>

    <view class="tabbar-wrapper">
      <view class="tabbar">
        <view class="tabbar-item" @tap="goToIndex">
          <text class="tabbar-icon">🏠</text>
          <text class="tabbar-text">首页</text>
        </view>
        <view class="tabbar-item tabbar-active">
          <text class="tabbar-icon">📋</text>
          <text class="tabbar-text">分类</text>
        </view>
        <view class="tabbar-item tabbar-publish" @tap="goToPublish">
          <view class="publish-btn-big">
            <text class="publish-icon">+</text>
          </view>
          <text class="tabbar-text publish-text">发布</text>
        </view>
        <view class="tabbar-item" @tap="goToMessages">
          <view class="tabbar-icon-wrapper">
            <text class="tabbar-icon">💬</text>
          </view>
          <text class="tabbar-text">消息</text>
        </view>
        <view class="tabbar-item" @tap="goToUser">
          <text class="tabbar-icon">👤</text>
          <text class="tabbar-text">我的</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { category, product } from '@/api'

export default {
  setup() {
    const statusBarHeight = ref(0)
    const categories = ref([])
    const activeCategoryId = ref(null)
    const activeCategory = ref(null)
    const categoryProducts = ref([])
    const loading = ref(false)
    const loaded = ref(false)

    const loadCategories = async () => {
      loading.value = true
      try {
        const res = await category.getTree()
        categories.value = res.categories || []
        if (categories.value.length > 0) {
          activeCategoryId.value = categories.value[0].id
          activeCategory.value = categories.value[0]
          loadCategoryProducts(categories.value[0].id)
        }
      } catch (e) {
        console.error('加载分类失败', e)
      } finally {
        loading.value = false
      }
    }

    const loadCategoryProducts = async (categoryId) => {
      loaded.value = false
      try {
        const res = await product.getList({ 
          category_id: categoryId,
          status: 'approved',
          page_size: 8
        })
        categoryProducts.value = res.products || []
      } catch (e) {
        console.error('加载分类商品失败', e)
        categoryProducts.value = []
      } finally {
        loaded.value = true
      }
    }

    const selectCategory = (item) => {
      activeCategoryId.value = item.id
      activeCategory.value = item
      loadCategoryProducts(item.id)
    }

    const goToSearch = () => {
      uni.navigateTo({ url: '/pages/search/search' })
    }

    const goToIndex = () => {
      uni.switchTab({ url: '/pages/index/index' })
    }

    const goToMessages = () => {
      uni.switchTab({ url: '/pages/message/index' })
    }

    const goToUser = () => {
      uni.switchTab({ url: '/pages/user/index' })
    }

    const goToPublish = () => {
      uni.navigateTo({ url: '/pages/publish/publish' })
    }

    const goToProductList = (category) => {
      uni.navigateTo({ 
        url: `/pages/product/list?category_id=${category.id}&category_name=${encodeURIComponent(category.name)}`
      })
    }

    const goToDetail = (productId) => {
      uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
    }

    onLoad(() => {
      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
      
      loadCategories()
    })

    onShow(() => {
      
    })

    return {
      statusBarHeight,
      categories,
      activeCategoryId,
      activeCategory,
      categoryProducts,
      loading,
      loaded,
      selectCategory,
      goToSearch,
      goToIndex,
      goToMessages,
      goToUser,
      goToPublish,
      goToProductList,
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
  padding-bottom: 120rpx;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background-color: #fff;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #e0e0e0;
}

.search-bar {
  display: flex;
  align-items: center;
  height: 72rpx;
  padding: 0 24rpx;
  background-color: #f5f5f5;
  border-radius: 36rpx;
}

.search-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
}

.search-placeholder {
  font-size: 28rpx;
  color: #999;
}

.content {
  flex: 1;
  margin-top: 112rpx;
}

.category-wrapper {
  display: flex;
  height: 100%;
}

.left-nav {
  width: 180rpx;
  background-color: #f8f8f8;
  height: calc(100vh - 232rpx);
}

.nav-item {
  position: relative;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-item.active {
  background-color: #fff;
}

.nav-text {
  font-size: 26rpx;
  color: #666;
}

.nav-item.active .nav-text {
  color: #FF6B35;
  font-weight: bold;
}

.active-line {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 36rpx;
  background-color: #FF6B35;
  border-radius: 0 3rpx 3rpx 0;
}

.right-content {
  flex: 1;
  background-color: #fff;
  height: calc(100vh - 232rpx);
}

.category-detail {
  padding: 24rpx;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.category-name {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.view-all {
  font-size: 24rpx;
  color: #FF6B35;
}

.child-categories {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 30rpx;
}

.child-item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0;
}

.child-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 12rpx;
  background-color: #f5f5f5;
}

.child-name {
  font-size: 24rpx;
  color: #333;
  margin-top: 10rpx;
}

.hot-products {
  margin-top: 20rpx;
}

.section-title {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
  margin-bottom: 20rpx;
}

.products-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.product-card {
  width: calc(50% - 8rpx);
  background-color: #fafafa;
  border-radius: 12rpx;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 200rpx;
}

.product-info {
  padding: 12rpx;
}

.product-title {
  font-size: 24rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8rpx;
}

.product-price {
  font-size: 28rpx;
  color: #fa5151;
  font-weight: bold;
}

.product-city {
  font-size: 20rpx;
  color: #999;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.empty-hint {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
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

.tabbar-wrapper {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 99;
}

.tabbar {
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 100rpx;
  background-color: #fff;
  border-top: 1rpx solid #e0e0e0;
  padding-bottom: env(safe-area-inset-bottom);
}

.tabbar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  height: 100%;
  position: relative;
}

.tabbar-publish {
  flex: 1.2;
}

.publish-btn-big {
  width: 96rpx;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 50%;
  margin-top: -30rpx;
  box-shadow: 0 4rpx 12rpx rgba(255, 107, 53, 0.4);
}

.publish-icon {
  font-size: 48rpx;
  color: #fff;
  font-weight: 300;
}

.tabbar-icon-wrapper {
  position: relative;
}

.tabbar-icon {
  font-size: 40rpx;
  line-height: 1;
}

.tabbar-text {
  font-size: 22rpx;
  color: #999;
  margin-top: 4rpx;
}

.publish-text {
  margin-top: 8rpx;
}

.tabbar-active .tabbar-text {
  color: #FF6B35;
}

.tabbar-active .tabbar-icon {
  color: #FF6B35;
}
</style>
