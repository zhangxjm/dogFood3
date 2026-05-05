<template>
  <div class="package-detail-container">
    <el-header class="header">
      <div class="logo">
        <el-icon :size="24" color="#409eff"><ShoppingBag /></el-icon>
        <router-link to="/home" class="title">零食订阅平台</router-link>
      </div>
      <div class="nav">
        <router-link to="/home" class="nav-item">首页</router-link>
        <router-link to="/packages" class="nav-item active">套餐列表</router-link>
        <template v-if="userStore.isLoggedIn">
          <router-link to="/user/profile" class="nav-item">个人中心</router-link>
          <el-button type="text" @click="handleLogout" class="nav-item">退出登录</el-button>
        </template>
        <template v-else>
          <router-link to="/login" class="nav-item">登录</router-link>
          <router-link to="/register" class="nav-item">注册</router-link>
        </template>
      </div>
    </el-header>

    <el-main class="main" v-loading="loading">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item>
          <router-link to="/home">首页</router-link>
        </el-breadcrumb-item>
        <el-breadcrumb-item>
          <router-link to="/packages">套餐列表</router-link>
        </el-breadcrumb-item>
        <el-breadcrumb-item>{{ pkg.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <el-card class="detail-card">
        <el-row :gutter="40">
          <el-col :span="10">
            <div class="package-image">
              <el-icon :size="120" color="#c0c4cc"><ShoppingBag /></el-icon>
            </div>
          </el-col>
          <el-col :span="14">
            <div class="package-header">
              <h1>{{ pkg.name }}</h1>
              <el-tag :type="pkg.status === 'active' ? 'success' : 'info'">
                {{ pkg.status === 'active' ? '在售' : '下架' }}
              </el-tag>
            </div>
            <p class="description">{{ pkg.description }}</p>
            <div class="price-info">
              <span class="price">¥{{ pkg.price }}</span>
              <span class="duration">{{ pkg.duration }}天订阅</span>
            </div>
            <div class="meta-info">
              <div class="meta-item">
                <el-icon><Clock /></el-icon>
                <span>订阅时长: {{ pkg.duration }}天</span>
              </div>
              <div class="meta-item">
                <el-icon><Calendar /></el-icon>
                <span>创建时间: {{ pkg.created_at }}</span>
              </div>
            </div>
            <div class="actions">
              <el-button type="primary" size="large" @click="handleSubscribe" :disabled="pkg.status !== 'active'">
                立即订阅
              </el-button>
              <el-button size="large" @click="goBack">返回列表</el-button>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <el-card class="snacks-card" v-if="pkg.snacks && pkg.snacks.length > 0">
        <template #header>
          <span>套餐包含零食</span>
        </template>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in pkg.snacks" :key="item.id">
            <el-card shadow="hover" class="snack-item">
              <div class="snack-image">
                <el-icon :size="50" color="#c0c4cc"><Food /></el-icon>
              </div>
              <div class="snack-info">
                <h4>{{ item.name }}</h4>
                <p class="category">{{ item.category }}</p>
                <p class="snack-price">¥{{ item.price }} × {{ item.quantity }}</p>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-card>
    </el-main>

    <el-dialog v-model="subscribeDialogVisible" title="确认订阅" width="500px">
      <el-form :model="subscribeForm" label-width="80px">
        <el-form-item label="套餐">
          <span>{{ pkg.name }}</span>
        </el-form-item>
        <el-form-item label="价格">
          <span style="color: #f56c6c; font-weight: bold; font-size: 20px;">¥{{ pkg.price }}</span>
        </el-form-item>
        <el-form-item label="时长">
          <span>{{ pkg.duration }}天</span>
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input
            v-model="subscribeForm.address"
            type="textarea"
            :rows="3"
            placeholder="请输入收货地址"
          />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="subscribeForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="subscribeForm.remark" type="textarea" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="subscribeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="subscribing" @click="confirmSubscribe">
          确认订阅
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getPackageById, createSubscription, createOrder } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const pkg = ref({})
const subscribeDialogVisible = ref(false)
const subscribing = ref(false)
const subscribeForm = reactive({
  address: '',
  phone: '',
  remark: ''
})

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

const goBack = () => {
  router.push('/packages')
}

const handleSubscribe = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  subscribeDialogVisible.value = true
}

const confirmSubscribe = async () => {
  if (!subscribeForm.address) {
    ElMessage.warning('请输入收货地址')
    return
  }

  subscribing.value = true
  try {
    const subRes = await createSubscription({
      packageId: pkg.value.id
    })

    await createOrder({
      subscriptionId: subRes.data.id,
      address: subscribeForm.address,
      phone: subscribeForm.phone,
      remark: subscribeForm.remark
    })

    ElMessage.success('订阅成功！')
    subscribeDialogVisible.value = false
    router.push('/user/subscriptions')
  } catch (error) {
    console.error('订阅失败:', error)
  } finally {
    subscribing.value = false
  }
}

const fetchPackage = async () => {
  loading.value = true
  try {
    const res = await getPackageById(route.params.id)
    pkg.value = res.data
  } catch (error) {
    console.error('获取套餐详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPackage()
})
</script>

<style scoped>
.package-detail-container {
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
  text-decoration: none;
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
  text-decoration: none;
}

.nav-item:hover, .nav-item.active {
  color: #409eff;
}

.main {
  flex: 1;
  padding: 30px 40px;
  background-color: #f5f7fa;
}

.breadcrumb {
  margin-bottom: 20px;
}

.detail-card {
  padding: 30px;
  margin-bottom: 20px;
}

.package-image {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.package-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.package-header h1 {
  margin: 0;
  font-size: 28px;
  color: #303133;
}

.description {
  color: #606266;
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 20px;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 15px;
  margin-bottom: 20px;
}

.price-info .price {
  font-size: 36px;
  font-weight: bold;
  color: #f56c6c;
}

.price-info .duration {
  font-size: 16px;
  color: #909399;
}

.meta-info {
  margin-bottom: 30px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  margin-bottom: 10px;
}

.actions {
  display: flex;
  gap: 15px;
}

.snacks-card {
  padding: 20px;
}

.snack-item {
  text-align: center;
  margin-bottom: 15px;
}

.snack-image {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;
}

.snack-info h4 {
  margin: 0 0 5px;
  font-size: 14px;
  color: #303133;
}

.snack-info .category {
  margin: 0 0 5px;
  font-size: 12px;
  color: #909399;
}

.snack-info .snack-price {
  margin: 0;
  font-size: 14px;
  color: #f56c6c;
  font-weight: bold;
}
</style>
