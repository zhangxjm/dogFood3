<template>
  <div class="home-container">
    <el-header class="header">
      <div class="logo">
        <el-icon :size="24" color="#409eff"><ShoppingBag /></el-icon>
        <span class="title">零食订阅平台</span>
      </div>
      <div class="nav">
        <router-link to="/home" class="nav-item">首页</router-link>
        <router-link to="/packages" class="nav-item">套餐列表</router-link>
        <template v-if="userStore.isLoggedIn">
          <router-link to="/user/profile" class="nav-item">个人中心</router-link>
          <template v-if="userStore.isAdmin">
            <router-link to="/admin/dashboard" class="nav-item">管理后台</router-link>
          </template>
          <el-button type="text" @click="handleLogout" class="nav-item">退出登录</el-button>
        </template>
        <template v-else>
          <router-link to="/login" class="nav-item">登录</router-link>
          <router-link to="/register" class="nav-item">注册</router-link>
        </template>
      </div>
    </el-header>

    <el-main class="main">
      <div class="banner">
        <div class="banner-content">
          <h1>美味零食，一键订阅</h1>
          <p>精选全球美味零食，每月定期配送，让味蕾享受惊喜</p>
          <el-button type="primary" size="large" @click="goToPackages">立即订阅</el-button>
        </div>
      </div>

      <div class="features">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card shadow="hover" class="feature-card">
              <el-icon :size="40" color="#409eff"><Present /></el-icon>
              <h3>精选套餐</h3>
              <p>每月精选全球美味零食，满足不同口味需求</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="feature-card">
              <el-icon :size="40" color="#67c23a"><Truck /></el-icon>
              <h3>定期配送</h3>
              <p>按时送达，省心省力，享受零食惊喜</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="feature-card">
              <el-icon :size="40" color="#e6a23c"><Coin /></el-icon>
              <h3>超值优惠</h3>
              <p>订阅即享优惠，越长期越划算</p>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <div class="hot-packages">
        <h2 class="section-title">热门套餐</h2>
        <el-row :gutter="20">
          <el-col :span="8" v-for="pkg in hotPackages" :key="pkg.id">
            <el-card shadow="hover" class="package-card" @click="goToPackageDetail(pkg.id)">
              <div class="package-image">
                <el-icon :size="80" color="#c0c4cc"><ShoppingBag /></el-icon>
              </div>
              <div class="package-info">
                <h3>{{ pkg.name }}</h3>
                <p class="description">{{ pkg.description }}</p>
                <div class="price-row">
                  <span class="price">¥{{ pkg.price }}</span>
                  <span class="duration">{{ pkg.duration }}天</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-main>

    <el-footer class="footer">
      <p>© 2024 零食订阅平台 - 让美味触手可及</p>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getPackages } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const hotPackages = ref([])

const goToPackages = () => {
  router.push('/packages')
}

const goToPackageDetail = (id) => {
  router.push(`/packages/${id}`)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.handleLogout()
    ElMessage.success('已退出登录')
    router.push('/home')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退出登录失败:', error)
    }
  }
}

const fetchPackages = async () => {
  try {
    const res = await getPackages({ status: 'active', pageSize: 3 })
    hotPackages.value = res.data.list || []
  } catch (error) {
    console.error('获取套餐列表失败:', error)
  }
}

onMounted(() => {
  fetchPackages()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo .title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.nav {
  display: flex;
  gap: 30px;
  align-items: center;
}

.nav-item {
  color: #606266;
  font-size: 16px;
  transition: color 0.3s;
}

.nav-item:hover {
  color: #409eff;
}

.main {
  flex: 1;
  padding: 0;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 100px 40px;
  text-align: center;
  color: #fff;
}

.banner h1 {
  font-size: 42px;
  margin-bottom: 20px;
}

.banner p {
  font-size: 18px;
  margin-bottom: 30px;
  opacity: 0.9;
}

.features {
  padding: 60px 40px;
  background-color: #f5f7fa;
}

.feature-card {
  text-align: center;
  padding: 30px 20px;
}

.feature-card h3 {
  margin: 20px 0 10px;
  font-size: 20px;
  color: #303133;
}

.feature-card p {
  color: #606266;
  line-height: 1.6;
}

.hot-packages {
  padding: 60px 40px;
}

.section-title {
  text-align: center;
  font-size: 28px;
  color: #303133;
  margin-bottom: 40px;
}

.package-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.package-card:hover {
  transform: translateY(-5px);
}

.package-image {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.package-info h3 {
  margin: 15px 0 10px;
  font-size: 18px;
  color: #303133;
}

.package-info .description {
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-row .price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.price-row .duration {
  color: #909399;
  font-size: 14px;
}

.footer {
  background-color: #303133;
  color: #909399;
  text-align: center;
  padding: 30px;
}
</style>
