<template>
  <div class="main-layout">
    <header class="header">
      <div class="container flex-between">
        <router-link to="/" class="logo">
          <span class="logo-text">零食电商小店</span>
        </router-link>
        
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索零食..."
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
        
        <nav class="nav">
          <router-link to="/" class="nav-item">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </router-link>
          
          <router-link to="/cart" class="nav-item">
            <el-badge :value="cartCount" :hidden="cartCount === 0" class="item">
              <el-icon><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>
          
          <template v-if="userStore.isLoggedIn">
            <router-link to="/orders" class="nav-item">
              <el-icon><Document /></el-icon>
              <span>我的订单</span>
            </router-link>
            
            <el-dropdown trigger="click">
              <span class="nav-item user-dropdown">
                <el-icon><UserFilled /></el-icon>
                <span>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <router-link to="/profile">
                    <el-dropdown-item>个人中心</el-dropdown-item>
                  </router-link>
                  <router-link to="/addresses">
                    <el-dropdown-item>收货地址</el-dropdown-item>
                  </router-link>
                  <el-dropdown-item v-if="userStore.isAdmin">
                    <router-link to="/admin">管理后台</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          
          <template v-else>
            <router-link to="/login" class="nav-item">
              <el-icon><UserFilled /></el-icon>
              <span>登录</span>
            </router-link>
          </template>
        </nav>
      </div>
    </header>
    
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    
    <footer class="footer">
      <div class="container text-center">
        <p>零食电商小店 © 2024 | 仅供学习使用</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getCart } from '@/api/cart'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchKeyword = ref('')
const cartCount = ref(0)

const fetchCartCount = async () => {
  if (!userStore.isLoggedIn) {
    cartCount.value = 0
    return
  }
  try {
    const res = await getCart()
    cartCount.value = res.data.length
  } catch (error) {
    console.error('获取购物车数量失败:', error)
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      name: 'Products',
      query: { keyword: searchKeyword.value.trim() }
    })
  }
}

const handleLogout = () => {
  userStore.logout()
}

watch(
  () => userStore.isLoggedIn,
  () => {
    fetchCartCount()
  },
  { immediate: true }
)

onMounted(() => {
  if (route.query.keyword) {
    searchKeyword.value = route.query.keyword
  }
  fetchCartCount()
})
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  
  .logo {
    display: flex;
    align-items: center;
    text-decoration: none;
    
    .logo-text {
      font-size: 24px;
      font-weight: bold;
      color: white;
    }
  }
  
  .search-bar {
    flex: 0 0 400px;
    max-width: 400px;
    
    :deep(.el-input-group__append) {
      background-color: #fff;
      border-left: none;
      
      .el-button {
        background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
        border: none;
        color: white;
        
        &:hover {
          opacity: 0.9;
        }
      }
    }
  }
  
  .nav {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .nav-item {
      display: flex;
      align-items: center;
      gap: 6px;
      color: white;
      text-decoration: none;
      font-size: 14px;
      transition: opacity 0.2s;
      cursor: pointer;
      
      &:hover {
        opacity: 0.8;
      }
      
      .el-icon {
        font-size: 18px;
      }
    }
    
    .user-dropdown {
      gap: 4px;
      
      .el-icon:last-child {
        font-size: 12px;
      }
    }
  }
}

.main-content {
  flex: 1;
  padding: 20px 0;
}

.footer {
  background: #333;
  color: #999;
  padding: 30px 0;
  margin-top: auto;
  
  p {
    margin: 0;
    font-size: 14px;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
