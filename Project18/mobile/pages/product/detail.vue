<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">商品详情</view>
      <view class="header-right"></view>
    </view>

    <scroll-view scroll-y class="content">
      <view class="product-images">
        <swiper class="image-swiper" indicator-dots autoplay circular>
          <swiper-item v-for="(img, index) in productImages" :key="index">
            <image class="product-image" :src="img || defaultImage" mode="aspectFill" />
          </swiper-item>
        </swiper>
      </view>

      <view class="product-info-section">
        <view class="price-row">
          <text class="current-price">¥{{ product.price }}</text>
          <text v-if="product.original_price" class="original-price">¥{{ product.original_price }}</text>
        </view>
        <view class="title-row">
          <text class="product-title">{{ product.title }}</text>
        </view>
        <view class="meta-row">
          <view class="meta-item">
            <text class="meta-icon">👁️</text>
            <text class="meta-text">{{ product.view_count || 0 }}人看过</text>
          </view>
          <view class="meta-item">
            <text class="meta-icon">❤️</text>
            <text class="meta-text">{{ product.favorite_count || 0 }}人收藏</text>
          </view>
          <view class="meta-item">
            <text class="meta-icon">💬</text>
            <text class="meta-text">{{ product.chat_count || 0 }}人咨询</text>
          </view>
        </view>
      </view>

      <view class="divider-section"></view>

      <view class="seller-section" @tap="goSellerProfile">
        <view class="seller-info">
          <image class="seller-avatar" :src="seller?.avatar || defaultAvatar" mode="aspectFill" />
          <view class="seller-detail">
            <text class="seller-name">{{ seller?.nickname || seller?.username || '未知用户' }}</text>
            <view class="seller-meta">
              <text class="seller-city">{{ seller?.city || '未知' }}</text>
              <text class="seller-products">发布了 {{ sellerProductCount }} 件商品</text>
            </view>
          </view>
        </view>
        <view class="seller-arrow">
          <text class="arrow-text">></text>
        </view>
      </view>

      <view class="divider-section"></view>

      <view class="detail-section">
        <view class="section-header">
          <text class="section-title">商品详情</text>
        </view>
        
        <view class="detail-list">
          <view class="detail-item" v-if="product.brand">
            <text class="detail-label">品牌</text>
            <text class="detail-value">{{ product.brand }}</text>
          </view>
          <view class="detail-item" v-if="product.model">
            <text class="detail-label">型号</text>
            <text class="detail-value">{{ product.model }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">成色</text>
            <text class="detail-value">{{ conditionText }}</text>
          </view>
          <view class="detail-item" v-if="product.city">
            <text class="detail-label">所在城市</text>
            <text class="detail-value">{{ product.city }}</text>
          </view>
          <view class="detail-item" v-if="product.created_at">
            <text class="detail-label">发布时间</text>
            <text class="detail-value">{{ formatDate(product.created_at) }}</text>
          </view>
        </view>

        <view class="description-section" v-if="product.description">
          <text class="section-subtitle">商品描述</text>
          <text class="description-text">{{ product.description }}</text>
        </view>
      </view>

      <view class="divider-section"></view>

      <view class="more-products-section" v-if="sellerProducts.length > 0">
        <view class="section-header">
          <text class="section-title">卖家的其他商品</text>
        </view>
        <view class="seller-products-grid">
          <view 
            v-for="item in sellerProducts" 
            :key="item.id" 
            class="seller-product-item"
            @tap="goProductDetail(item)"
          >
            <image class="seller-product-image" :src="item.cover_image || defaultImage" mode="aspectFill" />
            <view class="seller-product-info">
              <text class="seller-product-title line-clamp-2">{{ item.title }}</text>
              <text class="seller-product-price">¥{{ item.price }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view class="bottom-bar">
      <view class="action-left">
        <view class="action-item" @tap="toggleFavorite">
          <text class="action-icon">{{ isFavorite ? '❤️' : '🤍' }}</text>
          <text class="action-text">收藏</text>
        </view>
        <view class="action-item" @tap="shareProduct">
          <text class="action-icon">📤</text>
          <text class="action-text">分享</text>
        </view>
      </view>
      <view class="action-right">
        <view class="action-btn chat-btn" @tap="goChat">
          <text class="btn-text">私聊咨询</text>
        </view>
        <view class="action-btn buy-btn" @tap="handleBuy">
          <text class="btn-text">立即购买</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref, computed } from 'vue'
import { useStore } from 'vuex'
import { product, user, favorite, chat, transaction } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    
    const statusBarHeight = ref(0)
    const productId = ref(null)
    const product = ref({})
    const seller = ref(null)
    const sellerProducts = ref([])
    const sellerProductCount = ref(0)
    const isFavorite = ref(false)
    const loading = ref(false)
    
    const defaultImage = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=smartphone%20placeholder%20product%20image%20gray%20gradient&image_size=square')
    const defaultAvatar = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20user%20avatar%20gray%20circle&image_size=square')

    const productImages = computed(() => {
      if (product.value.images && product.value.images.length > 0) {
        return product.value.images
      }
      if (product.value.cover_image) {
        return [product.value.cover_image]
      }
      return [defaultImage.value]
    })

    const conditionText = computed(() => {
      const conditions = {
        'brand_new': '全新',
        '99_new': '99新',
        '95_new': '95新',
        '90_new': '90新',
        '85_new': '85新',
        '80_new': '8成新及以下'
      }
      return conditions[product.value.condition] || '95新'
    })

    const formatDate = (dateStr) => {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }

    const loadProduct = async () => {
      if (!productId.value) return
      
      loading.value = true
      try {
        const res = await product.getDetail(productId.value)
        product.value = res
        
        if (res.seller) {
          seller.value = res.seller
        }
        
        if (isLoggedIn.value) {
          checkFavorite()
        }
        
        loadSellerProducts()
      } catch (e) {
        console.error('加载商品失败', e)
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        })
      } finally {
        loading.value = false
      }
    }

    const checkFavorite = async () => {
      try {
        const res = await favorite.check(productId.value)
        isFavorite.value = res.is_favorite
      } catch (e) {
        console.error('检查收藏状态失败', e)
      }
    }

    const loadSellerProducts = async () => {
      if (!product.value.seller_id) return
      
      try {
        const res = await user.getProducts(product.value.seller_id, { limit: 6 })
        sellerProducts.value = res.products?.filter(p => p.id !== productId.value) || []
        sellerProductCount.value = res.total || 0
      } catch (e) {
        console.error('加载卖家商品失败', e)
      }
    }

    const goBack = () => {
      uni.navigateBack()
    }

    const goSellerProfile = () => {
      if (product.value.seller_id) {
        uni.navigateTo({
          url: `/pages/user/profile?id=${product.value.seller_id}`
        })
      }
    }

    const goProductDetail = (item) => {
      uni.navigateTo({
        url: `/pages/product/detail?id=${item.id}`
      })
    }

    const toggleFavorite = async () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({
          url: '/pages/user/login'
        })
        return
      }
      
      try {
        const res = await favorite.toggle({ product_id: productId.value })
        isFavorite.value = res.is_favorite
        
        uni.showToast({
          title: res.is_favorite ? '收藏成功' : '已取消收藏',
          icon: 'success'
        })
        
        if (product.value.favorite_count !== undefined) {
          product.value.favorite_count += res.is_favorite ? 1 : -1
        }
      } catch (e) {
        console.error('收藏操作失败', e)
      }
    }

    const shareProduct = () => {
      uni.showActionSheet({
        itemList: ['分享到微信好友', '分享到朋友圈', '复制链接'],
        success: (res) => {
          uni.showToast({
            title: '分享功能开发中',
            icon: 'none'
          })
        }
      })
    }

    const goChat = async () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({
          url: '/pages/user/login'
        })
        return
      }
      
      try {
        const res = await chat.createSession({ product_id: productId.value })
        uni.navigateTo({
          url: `/pages/chat/detail?session_id=${res.session_id}`
        })
      } catch (e) {
        console.error('创建会话失败', e)
      }
    }

    const handleBuy = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({
          url: '/pages/user/login'
        })
        return
      }
      
      if (product.value.is_sold) {
        uni.showToast({
          title: '商品已售出',
          icon: 'none'
        })
        return
      }
      
      uni.showModal({
        title: '确认购买',
        content: `确定要以 ¥${product.value.price} 购买此商品吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '创建订单中...' })
              
              const result = await transaction.create({
                product_id: productId.value
              })
              
              uni.hideLoading()
              
              uni.showToast({
                title: '订单创建成功',
                icon: 'success'
              })
              
              setTimeout(() => {
                uni.navigateTo({
                  url: `/pages/transaction/detail?id=${result.transaction?.id}`
                })
              }, 1000)
              
            } catch (e) {
              uni.hideLoading()
              console.error('创建订单失败', e)
            }
          }
        }
      })
    }

    onLoad((options) => {
      if (options.id) {
        productId.value = parseInt(options.id)
        loadProduct()
      }
      
      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    onShow(() => {
      if (productId.value) {
        loadProduct()
      }
    })

    return {
      statusBarHeight,
      product,
      seller,
      sellerProducts,
      sellerProductCount,
      isFavorite,
      loading,
      defaultImage,
      defaultAvatar,
      productImages,
      conditionText,
      formatDate,
      goBack,
      goSellerProfile,
      goProductDetail,
      toggleFavorite,
      shareProduct,
      goChat,
      handleBuy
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
  justify-content: space-between;
  height: 88rpx;
  padding: 0 30rpx;
  background-color: rgba(255, 255, 255, 0.95);
}

.back-btn {
  width: 60rpx;
}

.back-icon {
  font-size: 36rpx;
  color: #333;
}

.header-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
}

.header-right {
  width: 60rpx;
}

.content {
  flex: 1;
  padding-bottom: 120rpx;
  margin-top: 88rpx;
}

.product-images {
  width: 100%;
  height: 600rpx;
  background-color: #fff;
}

.image-swiper {
  width: 100%;
  height: 100%;
}

.product-image {
  width: 100%;
  height: 100%;
}

.product-info-section {
  background-color: #fff;
  padding: 30rpx;
}

.price-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 16rpx;
}

.current-price {
  font-size: 48rpx;
  font-weight: bold;
  color: #fa5151;
}

.original-price {
  font-size: 28rpx;
  color: #999;
  text-decoration: line-through;
  margin-left: 16rpx;
}

.title-row {
  margin-bottom: 20rpx;
}

.product-title {
  font-size: 32rpx;
  color: #333;
  line-height: 1.5;
  font-weight: 500;
}

.meta-row {
  display: flex;
  gap: 30rpx;
}

.meta-item {
  display: flex;
  align-items: center;
}

.meta-icon {
  font-size: 28rpx;
  margin-right: 6rpx;
}

.meta-text {
  font-size: 24rpx;
  color: #999;
}

.divider-section {
  height: 20rpx;
  background-color: #f5f5f5;
}

.seller-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  padding: 24rpx 30rpx;
}

.seller-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.seller-avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background-color: #f0f0f0;
}

.seller-detail {
  margin-left: 20rpx;
  flex: 1;
}

.seller-name {
  font-size: 30rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 8rpx;
}

.seller-meta {
  display: flex;
  gap: 16rpx;
}

.seller-city {
  font-size: 24rpx;
  color: #999;
}

.seller-products {
  font-size: 24rpx;
  color: #999;
}

.seller-arrow {
  
}

.arrow-text {
  font-size: 32rpx;
  color: #ccc;
}

.detail-section {
  background-color: #fff;
  padding: 30rpx;
}

.section-header {
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.section-subtitle {
  display: block;
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 16rpx;
}

.detail-list {
  margin-bottom: 30rpx;
}

.detail-item {
  display: flex;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  width: 160rpx;
  font-size: 28rpx;
  color: #999;
}

.detail-value {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.description-section {
  
}

.description-text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.8;
}

.more-products-section {
  background-color: #fff;
  padding: 30rpx;
}

.seller-products-grid {
  display: flex;
  flex-wrap: wrap;
  margin: -10rpx;
}

.seller-product-item {
  width: 33.33%;
  padding: 10rpx;
  box-sizing: border-box;
}

.seller-product-image {
  width: 100%;
  height: 180rpx;
  border-radius: 12rpx;
  background-color: #f5f5f5;
}

.seller-product-info {
  padding: 10rpx 4rpx;
}

.seller-product-title {
  font-size: 24rpx;
  color: #333;
  line-height: 1.3;
  margin-bottom: 6rpx;
}

.seller-product-price {
  font-size: 26rpx;
  font-weight: bold;
  color: #fa5151;
}

.bottom-space {
  height: 40rpx;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background-color: #fff;
  border-top: 1rpx solid #e0e0e0;
}

.action-left {
  display: flex;
  gap: 40rpx;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.action-icon {
  font-size: 40rpx;
  margin-bottom: 4rpx;
}

.action-text {
  font-size: 22rpx;
  color: #666;
}

.action-right {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  height: 80rpx;
  padding: 0 40rpx;
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chat-btn {
  background-color: #fff;
  border: 2rpx solid #FF6B35;
}

.chat-btn .btn-text {
  color: #FF6B35;
}

.buy-btn {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
}

.buy-btn .btn-text {
  color: #fff;
}

.btn-text {
  font-size: 28rpx;
  font-weight: 500;
}
</style>
