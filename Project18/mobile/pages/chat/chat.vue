<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="back-btn" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">{{ otherUserNickname || '聊天' }}</view>
    </view>

    <scroll-view 
      scroll-y 
      class="content"
      :scroll-top="scrollTop"
      @scroll="onScroll"
    >
      <view v-if="productInfo" class="product-card" @tap="goToProduct">
        <image class="product-image" :src="productInfo.cover_image || '/static/default-product.png'" mode="aspectFill" />
        <view class="product-info">
          <text class="product-title">{{ productInfo.title }}</text>
          <view class="product-price-row">
            <text class="product-price">¥{{ productInfo.price }}</text>
          </view>
        </view>
        <text class="card-arrow">›</text>
      </view>

      <view class="messages-list" id="messagesList">
        <view 
          v-for="(msg, index) in messages" 
          :key="msg.id || index"
          class="message-item"
          :class="{ 'self': msg.is_self }"
        >
          <image 
            v-if="!msg.is_self" 
            class="avatar" 
            :src="otherUserAvatar || '/static/default-avatar.png'" 
            mode="aspectFill" 
          />
          
          <view class="message-bubble" :class="{ 'self': msg.is_self }">
            <template v-if="msg.type === 'text'">
              <text class="message-text">{{ msg.content }}</text>
            </template>
            <template v-else-if="msg.type === 'image'">
              <image class="message-image" :src="msg.content" mode="aspectFit" @tap="previewImage(msg.content)" />
            </template>
            <text class="message-time">{{ formatTime(msg.created_at) }}</text>
          </view>

          <image 
            v-if="msg.is_self" 
            class="avatar" 
            :src="userInfo.avatar || '/static/default-avatar.png'" 
            mode="aspectFill" 
          />
        </view>
      </view>

      <view v-if="loading" class="loading-state">
        <text class="loading-text">加载中...</text>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>

    <view class="input-area">
      <view class="input-wrapper">
        <view class="tool-btn" @tap="chooseImage">
          <text class="tool-icon">📷</text>
        </view>
        <view class="input-box">
          <input 
            class="message-input" 
            v-model="inputText" 
            placeholder="输入消息..."
            confirm-type="send"
            @confirm="sendMessage"
          />
        </view>
        <view class="send-btn" @tap="sendMessage" :class="{ 'active': inputText.trim() }">
          <text class="send-text">发送</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref, computed, nextTick } from 'vue'
import { useStore } from 'vuex'
import { chat, product } from '@/api'

export default {
  setup() {
    const store = useStore()
    const userInfo = computed(() => store.getters.userInfo)
    
    const statusBarHeight = ref(0)
    const sessionId = ref(null)
    const otherUserId = ref(null)
    const productId = ref(null)
    const otherUserNickname = ref('')
    const otherUserAvatar = ref('')
    const productInfo = ref(null)
    
    const messages = ref([])
    const inputText = ref('')
    const loading = ref(false)
    const scrollTop = ref(0)

    const loadMessages = async () => {
      if (!sessionId.value) return
      
      loading.value = true
      try {
        const res = await chat.getMessages(sessionId.value)
        messages.value = res.messages || []
        scrollToBottom()
      } catch (e) {
        console.error('加载消息失败', e)
      } finally {
        loading.value = false
      }
    }

    const loadProductInfo = async () => {
      if (!productId.value) return
      
      try {
        const res = await product.getDetail(productId.value)
        productInfo.value = res.product
      } catch (e) {
        console.error('加载商品信息失败', e)
      }
    }

    const scrollToBottom = () => {
      nextTick(() => {
        scrollTop.value = 999999
      })
    }

    const goBack = () => {
      uni.navigateBack()
    }

    const goToProduct = () => {
      if (productId.value) {
        uni.navigateTo({ url: `/pages/product/detail?id=${productId.value}` })
      }
    }

    const onScroll = (e) => {
      
    }

    const chooseImage = () => {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: async (res) => {
          uni.showLoading({ title: '发送中...' })
          
          try {
            const tempFilePath = res.tempFilePaths[0]
            
            const messageData = {
              session_id: sessionId.value,
              other_user_id: otherUserId.value,
              product_id: productId.value,
              type: 'image',
              content: tempFilePath
            }
            
            const newMessage = {
              id: Date.now(),
              is_self: true,
              type: 'image',
              content: tempFilePath,
              created_at: new Date().toISOString()
            }
            
            messages.value.push(newMessage)
            scrollToBottom()
            inputText.value = ''
            
            uni.hideLoading()
          } catch (e) {
            uni.hideLoading()
            console.error('发送图片失败', e)
            uni.showToast({ title: '发送失败', icon: 'none' })
          }
        }
      })
    }

    const sendMessage = async () => {
      if (!inputText.value.trim()) return
      
      const content = inputText.value.trim()
      inputText.value = ''

      const newMessage = {
        id: Date.now(),
        is_self: true,
        type: 'text',
        content: content,
        created_at: new Date().toISOString()
      }
      
      messages.value.push(newMessage)
      scrollToBottom()

      try {
        await chat.sendMessage({
          session_id: sessionId.value,
          other_user_id: otherUserId.value,
          product_id: productId.value,
          type: 'text',
          content: content
        })
      } catch (e) {
        console.error('发送消息失败', e)
        uni.showToast({ title: '发送失败', icon: 'none' })
      }
    }

    const previewImage = (url) => {
      uni.previewImage({
        urls: [url],
        current: url
      })
    }

    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      
      const date = new Date(timeStr)
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      
      return `${hours}:${minutes}`
    }

    onLoad((options) => {
      if (options.session_id) {
        sessionId.value = options.session_id
      }
      if (options.other_user_id) {
        otherUserId.value = options.other_user_id
      }
      if (options.product_id) {
        productId.value = options.product_id
      }
      if (options.nickname) {
        otherUserNickname.value = decodeURIComponent(options.nickname)
      }
      if (options.avatar) {
        otherUserAvatar.value = decodeURIComponent(options.avatar)
      }

      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    onShow(() => {
      loadMessages()
      loadProductInfo()
    })

    return {
      statusBarHeight,
      userInfo,
      otherUserNickname,
      otherUserAvatar,
      productInfo,
      messages,
      inputText,
      loading,
      scrollTop,
      goBack,
      goToProduct,
      onScroll,
      chooseImage,
      sendMessage,
      previewImage,
      formatTime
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
  margin-bottom: 120rpx;
}

.product-card {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: #fff;
  margin: 20rpx;
  border-radius: 12rpx;
}

.product-image {
  width: 100rpx;
  height: 100rpx;
  border-radius: 8rpx;
}

.product-info {
  flex: 1;
  margin-left: 20rpx;
}

.product-title {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price-row {
  margin-top: 8rpx;
}

.product-price {
  font-size: 28rpx;
  color: #fa5151;
  font-weight: bold;
}

.card-arrow {
  font-size: 32rpx;
  color: #ccc;
}

.messages-list {
  padding: 20rpx;
}

.message-item {
  display: flex;
  margin-bottom: 24rpx;
}

.message-item.self {
  flex-direction: row-reverse;
}

.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.message-bubble {
  max-width: 65%;
  margin: 0 16rpx;
  padding: 16rpx 20rpx;
  background-color: #fff;
  border-radius: 12rpx;
  position: relative;
}

.message-bubble.self {
  background-color: #FF6B35;
}

.message-text {
  font-size: 28rpx;
  color: #333;
  line-height: 1.5;
  word-break: break-all;
}

.message-bubble.self .message-text {
  color: #fff;
}

.message-image {
  max-width: 400rpx;
  max-height: 400rpx;
  border-radius: 8rpx;
}

.message-time {
  font-size: 20rpx;
  color: #999;
  display: block;
  margin-top: 8rpx;
  text-align: right;
}

.message-bubble.self .message-time {
  color: rgba(255, 255, 255, 0.7);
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

.bottom-space {
  height: 40rpx;
}

.input-area {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 100;
  background-color: #fff;
  border-top: 1rpx solid #e0e0e0;
  padding-bottom: env(safe-area-inset-bottom);
}

.input-wrapper {
  display: flex;
  align-items: center;
  padding: 16rpx 20rpx;
}

.tool-btn {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
}

.tool-icon {
  font-size: 40rpx;
}

.input-box {
  flex: 1;
  height: 72rpx;
  background-color: #f5f5f5;
  border-radius: 36rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
}

.message-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
  color: #333;
}

.send-btn {
  width: 100rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 16rpx;
  background-color: #f5f5f5;
  border-radius: 36rpx;
}

.send-btn.active {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
}

.send-text {
  font-size: 28rpx;
  color: #999;
}

.send-btn.active .send-text {
  color: #fff;
}
</style>
