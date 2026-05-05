<template>
  <div class="package-list-container">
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
      <div class="page-header">
        <h1>套餐列表</h1>
        <p>选择适合您的零食订阅套餐</p>
      </div>

      <el-row :gutter="20">
        <el-col :span="8" v-for="pkg in packages" :key="pkg.id">
          <el-card shadow="hover" class="package-card">
            <div class="package-image">
              <el-icon :size="80" color="#c0c4cc"><ShoppingBag /></el-icon>
            </div>
            <div class="package-info">
              <div class="status-badge" :class="pkg.status">
                {{ pkg.status === 'active' ? '在售' : '下架' }}
              </div>
              <h3>{{ pkg.name }}</h3>
              <p class="description">{{ pkg.description }}</p>
              <div class="price-row">
                <span class="price">¥{{ pkg.price }}</span>
                <span class="duration">{{ pkg.duration }}天订阅</span>
              </div>
              <div class="actions">
                <el-button type="primary" @click="handleSubscribe(pkg)" :disabled="pkg.status !== 'active'">
                  立即订阅
                </el-button>
                <el-button @click="viewDetail(pkg.id)">查看详情</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-pagination
        v-if="total > 0"
        class="pagination"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[8, 16, 24]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchPackages"
        @current-change="fetchPackages"
      />
    </el-main>

    <el-dialog v-model="subscribeDialogVisible" title="确认订阅" width="500px">
      <el-form :model="subscribeForm" label-width="80px">
        <el-form-item label="套餐">
          <span>{{ selectedPackage?.name }}</span>
        </el-form-item>
        <el-form-item label="价格">
          <span style="color: #f56c6c; font-weight: bold; font-size: 20px;">¥{{ selectedPackage?.price }}</span>
        </el-form-item>
        <el-form-item label="时长">
          <span>{{ selectedPackage?.duration }}天</span>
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
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getPackages, createSubscription, createOrder } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const packages = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(8)

const subscribeDialogVisible = ref(false)
const selectedPackage = ref(null)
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

const viewDetail = (id) => {
  router.push(`/packages/${id}`)
}

const handleSubscribe = (pkg) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  selectedPackage.value = pkg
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
      packageId: selectedPackage.value.id
    })

    await createOrder({
      subscriptionId: subRes.data.id,
      address: subscribeForm.address,
      phone: subscribeForm.phone,
      remark: subscribeForm.remark
    })

    ElMessage.success('订阅成功！')
    subscribeDialogVisible.value = false
    subscribeForm.address = ''
    subscribeForm.phone = ''
    subscribeForm.remark = ''
    router.push('/user/subscriptions')
  } catch (error) {
    console.error('订阅失败:', error)
  } finally {
    subscribing.value = false
  }
}

const fetchPackages = async () => {
  try {
    const res = await getPackages({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    packages.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取套餐列表失败:', error)
  }
}

onMounted(() => {
  fetchPackages()
})
</script>

<style scoped>
.package-list-container {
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

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-header h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  color: #909399;
  font-size: 16px;
}

.package-card {
  margin-bottom: 20px;
}

.package-image {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.status-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 10px;
}

.status-badge.active {
  background-color: #e1f3d8;
  color: #67c23a;
}

.status-badge.inactive {
  background-color: #f4f4f5;
  color: #909399;
}

.package-info h3 {
  margin: 0 0 10px;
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
  margin-bottom: 15px;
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

.actions {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
</style>
