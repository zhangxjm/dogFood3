<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="header-title">消息</view>
    </view>

    <scroll-view scroll-y class="content">
      <view v-if="isLoggedIn">
        <view v-if="sessions.length > 0">
          <view 
            v-for="session in sessions" 
            :key="session.id"
            class="session-item"
            @tap="goToChat(session)"
          >
            <view class="avatar-wrapper">
              <image 
                class="avatar" 
                :src="getAvatar(session) || '/static/default-avatar.png'" 
                mode="aspectFill" 
              />
              <view v-if="session.unread_count > 0" class="unread-badge">
                <text class="unread-text">{{ session.unread_count > 99 ? '99+' : session.unread_count }}</text>
              </view>
            </view>
            <view class="session-info">
              <view class="session-header">
                <text class="session-name">{{ getSessionName(session) }}</text>
                <text class="session-time">{{ formatTime(session.updated_at) }}</text>
              </view>
              <view class="session-preview">
                <text class="preview-text">{{ getLastMessage(session) }}</text>
              </view>
            </view>
          </view>
        </view>

        <view v-else-if="loaded" class="empty-state">
          <text class="empty-icon">💬</text>
          <text class="empty-text">暂无消息</text>
          <text class="empty-hint">去逛逛，和卖家聊聊吧</text>
          <view class="empty-action" @tap="goToIndex">
            <text class="action-text">去逛逛</text>
          </view>
        </view>

        <view v-else class="loading-state">
          <text class="loading-text">加载中...</text>
        </view>
      </view>

      <view v-else class="login-prompt">
        <text class="prompt-icon">🔒</text>
        <text class="prompt-title">登录后查看消息</text>
        <text class="prompt-hint">登录后即可与卖家私聊咨询</text>
        <view class="login-btn" @tap="goToLogin">
          <text class="login-text">立即登录</text>
        </view>
      </view>
    </scroll-view>

    <view class="tabbar-wrapper">
      <view class="tabbar">
        <view class="tabbar-item" @tap="goToIndex">
          <text class="tabbar-icon">🏠</text>
          <text class="tabbar-text">首页</text>
        </view>
        <view class="tabbar-item" @tap="goToCategory">
          <text class="tabbar-icon">📋</text>
          <text class="tabbar-text">分类</text>
        </view>
        <view class="tabbar-item tabbar-publish" @tap="goToPublish">
          <view class="publish-btn-big">
            <text class="publish-icon">+</text>
          </view>
          <text class="tabbar-text publish-text">发布</text>
        </view>
        <view class="tabbar-item tabbar-active">
          <text class="tabbar-icon">💬</text>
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
import { useStore } from 'vuex'
import { chat } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    const userInfo = computed(() => store.getters.userInfo)
    
    const statusBarHeight = ref(0)
    const sessions = ref([])
    const loading = ref(false)
    const loaded = ref(false)

    const loadSessions = async () => {
      if (!isLoggedIn.value) return
      
      loading.value = true
      try {
        const res = await chat.getSessionList()
        sessions.value = res.sessions || []
      } catch (e) {
        console.error('加载会话列表失败', e)
        sessions.value = []
      } finally {
        loading.value = false
        loaded.value = true
      }
    }

    const getAvatar = (session) => {
      const userId = userInfo.value?.id
      if (session.buyer_id === userId) {
        return session.seller_avatar
      }
      return session.buyer_avatar
    }

    const getSessionName = (session) => {
      const userId = userInfo.value?.id
      if (session.buyer_id === userId) {
        return session.seller_nickname || '卖家'
      }
      return session.buyer_nickname || '买家'
    }

    const getLastMessage = (session) => {
      if (!session.last_message) return ''
      
      const isSelf = session.last_message.sender_id === userInfo.value?.id
      const prefix = isSelf ? '我: ' : ''
      
      if (session.last_message.type === 'text') {
        return prefix + (session.last_message.content || '')
      } else if (session.last_message.type === 'image') {
        return prefix + '[图片]'
      }
      return prefix + '[消息]'
    }

    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      
      const now = new Date()
      const date = new Date(timeStr)
      
      const nowYear = now.getFullYear()
      const nowMonth = now.getMonth()
      const nowDate = now.getDate()
      
      const year = date.getFullYear()
      const month = date.getMonth()
      const day = date.getDate()
      
      if (year === nowYear && month === nowMonth && day === nowDate) {
        const hours = date.getHours().toString().padStart(2, '0')
        const minutes = date.getMinutes().toString().padStart(2, '0')
        return `${hours}:${minutes}`
      } else if (year === nowYear && month === nowMonth && day === nowDate - 1) {
        return '昨天'
      } else if (year === nowYear) {
        return `${month + 1}-${day}`
      } else {
        return `${year}-${month + 1}-${day}`
      }
    }

    const goToChat = (session) => {
      const otherUserId = session.buyer_id === userInfo.value?.id ? session.seller_id : session.buyer_id
      uni.navigateTo({ 
        url: `/pages/chat/chat?session_id=${session.id}&other_user_id=${otherUserId}&product_id=${session.product_id}`
      })
    }

    const goToIndex = () => {
      uni.switchTab({ url: '/pages/index/index' })
    }

    const goToCategory = () => {
      uni.switchTab({ url: '/pages/category/index' })
    }

    const goToUser = () => {
      uni.switchTab({ url: '/pages/user/index' })
    }

    const goToPublish = () => {
      uni.navigateTo({ url: '/pages/publish/publish' })
    }

    const goToLogin = () => {
      uni.navigateTo({ url: '/pages/user/login' })
    }

    onLoad(() => {
      uni.getSystemInfo({
        success: (res) => {
          statusBarHeight.value = res.statusBarHeight
        }
      })
    })

    onShow(() => {
      if (isLoggedIn.value) {
        loadSessions()
      }
    })

    return {
      statusBarHeight,
      isLoggedIn,
      sessions,
      loading,
      loaded,
      getAvatar,
      getSessionName,
      getLastMessage,
      formatTime,
      goToChat,
      goToIndex,
      goToCategory,
      goToUser,
      goToPublish,
      goToLogin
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
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #e0e0e0;
}

.header-title {
  font-size: 34rpx;
  color: #333;
  font-weight: bold;
}

.content {
  flex: 1;
  margin-top: 88rpx;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 24rpx 30rpx;
  background-color: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.avatar-wrapper {
  position: relative;
}

.avatar {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
}

.unread-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  background-color: #fa5151;
  padding: 2rpx 12rpx;
  border-radius: 20rpx;
  min-width: 36rpx;
  text-align: center;
}

.unread-text {
  font-size: 20rpx;
  color: #fff;
}

.session-info {
  flex: 1;
  margin-left: 24rpx;
}

.session-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.session-name {
  font-size: 30rpx;
  color: #333;
  font-weight: bold;
}

.session-time {
  font-size: 22rpx;
  color: #999;
}

.session-preview {
  display: flex;
  align-items: center;
}

.preview-text {
  font-size: 26rpx;
  color: #999;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.login-prompt {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 60rpx;
}

.prompt-icon {
  font-size: 100rpx;
  margin-bottom: 30rpx;
}

.prompt-title {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.prompt-hint {
  font-size: 26rpx;
  color: #999;
  margin-top: 12rpx;
}

.login-btn {
  margin-top: 40rpx;
  padding: 20rpx 80rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  border-radius: 30rpx;
}

.login-text {
  font-size: 30rpx;
  color: #fff;
  font-weight: 500;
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
