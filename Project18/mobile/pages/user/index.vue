<template>
  <view class="page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="header-content" v-if="isLoggedIn">
        <image class="avatar" :src="userInfo.avatar || '/static/default-avatar.png'" mode="aspectFill" />
        <view class="user-info">
          <text class="nickname">{{ userInfo.nickname || '用户' }}</text>
          <view class="user-meta">
            <text class="city">📍 {{ userInfo.city || '未设置' }}</text>
          </view>
        </view>
        <view class="settings-btn" @tap="goToSettings">
          <text class="settings-icon">⚙️</text>
        </view>
      </view>
      <view class="header-content" v-else @tap="goToLogin">
        <view class="login-prompt">
          <text class="login-text">点击登录</text>
          <text class="login-subtext">登录后体验更多功能</text>
        </view>
      </view>
    </view>

    <scroll-view scroll-y class="content">
      <view class="stats-card" v-if="isLoggedIn">
        <view class="stats-row">
          <view class="stat-item" @tap="goToMyProducts">
            <text class="stat-value">{{ stats.my_products || 0 }}</text>
            <text class="stat-label">我的发布</text>
          </view>
          <view class="stat-item" @tap="goToMyBuys">
            <text class="stat-value">{{ stats.my_buys || 0 }}</text>
            <text class="stat-label">我买到的</text>
          </view>
          <view class="stat-item" @tap="goToFavorites">
            <text class="stat-value">{{ stats.favorites || 0 }}</text>
            <text class="stat-label">我的收藏</text>
          </view>
        </view>
      </view>

      <view class="menu-section">
        <view class="section-header">
          <text class="section-title">交易管理</text>
        </view>
        
        <view class="menu-item" @tap="goToMyProducts">
          <view class="menu-left">
            <text class="menu-icon">📦</text>
            <text class="menu-text">我的发布</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <view class="menu-item" @tap="goToMyBuys">
          <view class="menu-left">
            <text class="menu-icon">🛒</text>
            <text class="menu-text">我买到的</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <view class="menu-item" @tap="goToMessages">
          <view class="menu-left">
            <text class="menu-icon">💬</text>
            <text class="menu-text">我的消息</text>
          </view>
          <view class="menu-right">
            <view v-if="unreadCount > 0" class="unread-badge">
              <text class="unread-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
            </view>
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <view class="menu-item" @tap="goToFavorites">
          <view class="menu-left">
            <text class="menu-icon">❤️</text>
            <text class="menu-text">我的收藏</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>
      </view>

      <view class="menu-section">
        <view class="section-header">
          <text class="section-title">其他功能</text>
        </view>
        
        <view class="menu-item" @tap="goToPublish">
          <view class="menu-left">
            <text class="menu-icon">➕</text>
            <text class="menu-text">发布商品</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <view class="menu-item" @tap="goToHelp">
          <view class="menu-left">
            <text class="menu-icon">❓</text>
            <text class="menu-text">帮助中心</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <view class="menu-item" @tap="goToFeedback">
          <view class="menu-left">
            <text class="menu-icon">📝</text>
            <text class="menu-text">意见反馈</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>

        <view class="menu-item" @tap="goToAbout">
          <view class="menu-left">
            <text class="menu-icon">ℹ️</text>
            <text class="menu-text">关于我们</text>
          </view>
          <view class="menu-right">
            <text class="menu-arrow">›</text>
          </view>
        </view>
      </view>

      <view class="logout-section" v-if="isLoggedIn">
        <view class="logout-btn" @tap="handleLogout">
          <text class="logout-text">退出登录</text>
        </view>
      </view>

      <view class="bottom-space"></view>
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
        <view class="tabbar-item" @tap="goToMessages">
          <view class="tabbar-icon-wrapper">
            <text class="tabbar-icon">💬</text>
            <view v-if="unreadCount > 0" class="tabbar-badge">
              <text class="badge-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
            </view>
          </view>
          <text class="tabbar-text">消息</text>
        </view>
        <view class="tabbar-item tabbar-active">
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
import { user, chat } from '@/api'

export default {
  setup() {
    const store = useStore()
    const isLoggedIn = computed(() => store.getters.isLoggedIn)
    const userInfo = computed(() => store.getters.userInfo)
    
    const statusBarHeight = ref(0)
    const loading = ref(false)
    const stats = ref({
      my_products: 0,
      my_buys: 0,
      favorites: 0
    })
    const unreadCount = ref(0)

    const loadStats = async () => {
      if (!isLoggedIn.value) return
      
      try {
        const res = await user.getStats()
        stats.value = res.stats || stats.value
      } catch (e) {
        console.error('加载统计数据失败', e)
      }
    }

    const loadUnread = async () => {
      if (!isLoggedIn.value) return
      
      try {
        const res = await chat.getSessionList()
        let total = 0
        res.sessions?.forEach(session => {
          total += session.unread_count || 0
        })
        unreadCount.value = total
      } catch (e) {
        console.error('加载未读消息失败', e)
      }
    }

    const goToLogin = () => {
      uni.navigateTo({ url: '/pages/user/login' })
    }

    const goToIndex = () => {
      uni.switchTab({ url: '/pages/index/index' })
    }

    const goToCategory = () => {
      uni.switchTab({ url: '/pages/category/index' })
    }

    const goToMyProducts = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      uni.navigateTo({ url: '/pages/user/my-products' })
    }

    const goToMyBuys = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      uni.navigateTo({ url: '/pages/user/my-buys' })
    }

    const goToMessages = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      uni.switchTab({ url: '/pages/message/index' })
    }

    const goToFavorites = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      uni.navigateTo({ url: '/pages/user/favorites' })
    }

    const goToPublish = () => {
      if (!isLoggedIn.value) {
        uni.navigateTo({ url: '/pages/user/login' })
        return
      }
      uni.navigateTo({ url: '/pages/publish/publish' })
    }

    const goToSettings = () => {
      uni.showToast({ title: '功能开发中', icon: 'none' })
    }

    const goToHelp = () => {
      uni.showToast({ title: '功能开发中', icon: 'none' })
    }

    const goToFeedback = () => {
      uni.showToast({ title: '功能开发中', icon: 'none' })
    }

    const goToAbout = () => {
      uni.showToast({ title: '功能开发中', icon: 'none' })
    }

    const handleLogout = () => {
      uni.showModal({
        title: '提示',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            store.dispatch('logout')
            uni.showToast({ title: '已退出登录', icon: 'success' })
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
      if (isLoggedIn.value) {
        loadStats()
        loadUnread()
      }
    })

    return {
      statusBarHeight,
      loading,
      isLoggedIn,
      userInfo,
      stats,
      unreadCount,
      goToLogin,
      goToIndex,
      goToCategory,
      goToMyProducts,
      goToMyBuys,
      goToMessages,
      goToFavorites,
      goToPublish,
      goToSettings,
      goToHelp,
      goToFeedback,
      goToAbout,
      handleLogout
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
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%);
  padding: 30rpx;
}

.header-content {
  display: flex;
  align-items: center;
  padding-top: 20rpx;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.user-info {
  flex: 1;
  margin-left: 24rpx;
}

.nickname {
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
}

.user-meta {
  margin-top: 8rpx;
}

.city {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

.settings-btn {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.settings-icon {
  font-size: 40rpx;
}

.login-prompt {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30rpx 0;
  width: 100%;
}

.login-text {
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
}

.login-subtext {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 8rpx;
}

.content {
  flex: 1;
  margin-top: 180rpx;
}

.stats-card {
  background-color: #fff;
  margin: -40rpx 30rpx 20rpx;
  padding: 30rpx;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.stats-row {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 40rpx;
  font-weight: bold;
  color: #FF6B35;
}

.stat-label {
  font-size: 24rpx;
  color: #666;
  margin-top: 8rpx;
}

.menu-section {
  background-color: #fff;
  margin-bottom: 20rpx;
}

.section-header {
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.section-title {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-left {
  display: flex;
  align-items: center;
}

.menu-icon {
  font-size: 36rpx;
  margin-right: 16rpx;
}

.menu-text {
  font-size: 30rpx;
  color: #333;
}

.menu-right {
  display: flex;
  align-items: center;
}

.unread-badge {
  background-color: #fa5151;
  padding: 2rpx 12rpx;
  border-radius: 20rpx;
  margin-right: 12rpx;
}

.unread-text {
  font-size: 20rpx;
  color: #fff;
}

.menu-arrow {
  font-size: 32rpx;
  color: #ccc;
}

.logout-section {
  padding: 40rpx 30rpx;
}

.logout-btn {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
  border-radius: 12rpx;
}

.logout-text {
  font-size: 30rpx;
  color: #fa5151;
}

.bottom-space {
  height: 40rpx;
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

.tabbar-badge {
  position: absolute;
  top: -8rpx;
  right: -16rpx;
  background-color: #fa5151;
  padding: 2rpx 10rpx;
  border-radius: 20rpx;
  min-width: 32rpx;
  text-align: center;
}

.badge-text {
  font-size: 18rpx;
  color: #fff;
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
