<template>
  <div class="profile-page">
    <div class="container">
      <div class="profile-header">
        <h2>个人中心</h2>
      </div>

      <div class="profile-content">
        <div class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="100" class="avatar">
              {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
            </el-avatar>
            <div class="user-info">
              <h3>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h3>
              <p>用户名：{{ userStore.userInfo?.username }}</p>
              <p>
                角色：
                <el-tag :type="userStore.isAdmin ? 'danger' : 'primary'" size="small">
                  {{ userStore.isAdmin ? '管理员' : '普通用户' }}
                </el-tag>
              </p>
            </div>
          </div>

          <el-divider />

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="100px"
            class="profile-form"
          >
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSubmit">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="quick-actions">
          <div class="action-card" @click="$router.push('/orders')">
            <el-icon :size="32"><Document /></el-icon>
            <span>我的订单</span>
          </div>
          <div class="action-card" @click="$router.push('/addresses')">
            <el-icon :size="32"><Location /></el-icon>
            <span>收货地址</span>
          </div>
          <div class="action-card" @click="$router.push('/cart')">
            <el-icon :size="32"><ShoppingCart /></el-icon>
            <span>购物车</span>
          </div>
          <div v-if="userStore.isAdmin" class="action-card" @click="$router.push('/admin')">
            <el-icon :size="32"><Setting /></el-icon>
            <span>管理后台</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const rules = {
  nickname: [{ min: 2, max: 50, message: '昵称长度在 2 到 50 个字符', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const loadUserInfo = () => {
  if (userStore.userInfo) {
    form.nickname = userStore.userInfo.nickname || ''
    form.email = userStore.userInfo.email || ''
    form.phone = userStore.userInfo.phone || ''
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.updateProfile(form)
        ElMessage.success('修改成功')
      } catch (error) {
        console.error('修改失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: calc(100vh - 200px);
}

.profile-header {
  margin-bottom: 20px;

  h2 {
    margin: 0;
    font-size: 20px;
    color: #333;
  }
}

.profile-content {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 20px;
}

.profile-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 24px;
}

.avatar {
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
  font-size: 36px;
  color: white;
}

.user-info {
  h3 {
    margin: 0 0 8px 0;
    font-size: 20px;
    color: #333;
  }

  p {
    margin: 4px 0;
    font-size: 14px;
    color: #666;
  }
}

.profile-form {
  max-width: 500px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    background: linear-gradient(135deg, rgba(255, 107, 53, 0.05) 0%, rgba(255, 140, 90, 0.05) 100%);
    transform: translateX(4px);
  }

  .el-icon {
    color: #ff6b35;
  }

  span {
    font-size: 16px;
    color: #333;
    font-weight: 500;
  }
}

@media (max-width: 768px) {
  .profile-content {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .action-card {
    flex-direction: column;
    text-align: center;
  }
}
</style>
