<template>
  <div class="profile-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <el-row :gutter="30">
          <el-col :span="6">
            <el-card>
              <div class="user-info-sidebar">
                <div class="avatar-section">
                  <el-avatar :size="80" :src="userStore.user?.avatar || ''">
                    <el-icon :size="40"><UserFilled /></el-icon>
                  </el-avatar>
                  <div class="username">{{ userStore.user?.username }}</div>
                </div>
                <el-menu
                  :default-active="activeMenu"
                  class="sidebar-menu"
                  @select="handleMenuSelect"
                >
                  <el-menu-item index="info">
                    <el-icon><User /></el-icon>
                    个人信息
                  </el-menu-item>
                  <el-menu-item index="orders">
                    <el-icon><Document /></el-icon>
                    我的订单
                  </el-menu-item>
                  <el-menu-item index="favorites">
                    <el-icon><Heart /></el-icon>
                    我的收藏
                  </el-menu-item>
                  <el-menu-item index="addresses">
                    <el-icon><Location /></el-icon>
                    收货地址
                  </el-menu-item>
                </el-menu>
              </div>
            </el-card>
          </el-col>
          <el-col :span="18">
            <el-card>
              <template #header>
                <span class="card-title">个人信息</span>
              </template>
              <el-form
                ref="profileFormRef"
                :model="profileForm"
                :rules="profileRules"
                label-width="80px"
                style="max-width: 500px"
              >
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" disabled />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateProfile" :loading="submitting">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { useUserStore } from '@/stores/user'
import { updateProfile } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('info')
const profileFormRef = ref(null)
const submitting = ref(false)

const profileForm = reactive({
  username: '',
  email: '',
  phone: ''
})

const profileRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

function handleMenuSelect(index) {
  switch (index) {
    case 'orders':
      router.push('/orders')
      break
    case 'favorites':
      router.push('/favorites')
      break
    case 'addresses':
      router.push('/addresses')
      break
  }
}

async function handleUpdateProfile() {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const result = await updateProfile({
      email: profileForm.email,
      phone: profileForm.phone
    })
    userStore.setUser(result)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('更新用户信息失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (userStore.user) {
    profileForm.username = userStore.user.username
    profileForm.email = userStore.user.email || ''
    profileForm.phone = userStore.user.phone || ''
  }
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.user-info-sidebar {
  text-align: center;
}

.avatar-section {
  padding: 30px 0;
  border-bottom: 1px solid #f5f5f5;
}

.username {
  margin-top: 15px;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.sidebar-menu {
  border-right: none;
  margin-top: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
}
</style>
