<template>
  <el-header class="app-header">
    <div class="header-container flex-between">
      <div class="logo" @click="goHome">
        <el-icon :size="30" color="#ff6b6b"><Flower /></el-icon>
        <span class="logo-text">鲜花商城</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="header-menu"
        mode="horizontal"
        background-color="transparent"
        text-color="#333"
        active-text-color="#ff6b6b"
      >
        <el-menu-item index="home" @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          首页
        </el-menu-item>
        <el-menu-item index="products" @click="goProducts">
          <el-icon><Goods /></el-icon>
          商品
        </el-menu-item>
        <el-menu-item index="cart" @click="goCart">
          <el-icon><ShoppingCartFull /></el-icon>
          购物车
          <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge" />
        </el-menu-item>
      </el-menu>
      <div class="header-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索鲜花..."
          style="width: 200px"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon @click="handleSearch"><Search /></el-icon>
          </template>
        </el-input>
        <template v-if="userStore.isLoggedIn">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.user?.avatar || ''">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                <el-dropdown-item command="addresses">收货地址</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="text" @click="goLogin">登录</el-button>
          <el-button type="text" @click="goRegister">注册</el-button>
        </template>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const searchKeyword = ref('')

const activeMenu = computed(() => {
  const path = route.path
  if (path === '/') return 'home'
  if (path.startsWith('/products')) return 'products'
  if (path === '/cart') return 'cart'
  return ''
})

const cartCount = computed(() => cartStore.totalItems)

watch(
  () => userStore.isLoggedIn,
  (isLoggedIn) => {
    if (isLoggedIn) {
      cartStore.fetchCart()
    }
  },
  { immediate: true }
)

function goHome() {
  router.push('/')
}

function goProducts() {
  router.push('/products')
}

function goCart() {
  router.push('/cart')
}

function goLogin() {
  router.push('/login')
}

function goRegister() {
  router.push('/register')
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push(`/products?keyword=${encodeURIComponent(searchKeyword.value)}`)
  } else {
    router.push('/products')
  }
}

function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'favorites':
      router.push('/favorites')
      break
    case 'addresses':
      router.push('/addresses')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
        cartStore.clearCart()
        router.push('/')
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-container {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  color: #ff6b6b;
}

.header-menu {
  border-bottom: none;
  flex: 1;
  margin-left: 40px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.username {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cart-badge {
  margin-left: 8px;
}
</style>
