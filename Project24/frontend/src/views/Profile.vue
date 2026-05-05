<template>
  <div class="profile">
    <h1 class="page-title">个人中心</h1>
    
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      
      <el-form
        :model="profileForm"
        :rules="profileRules"
        ref="profileFormRef"
        label-width="100px"
        style="max-width: 500px"
      >
        <el-form-item label="用户名">
          <el-input v-model="profileForm.username" :disabled="true" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="profileForm.email" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="profileForm.phone" />
        </el-form-item>
        
        <el-form-item label="用户角色">
          <el-tag :type="getRoleTagType(userStore.user?.role)">
            {{ getRoleText(userStore.user?.role) }}
          </el-tag>
        </el-form-item>
        
        <el-divider />
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="profileForm.newPassword"
            type="password"
            show-password
            placeholder="不修改请留空"
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="profileForm.confirmPassword"
            type="password"
            show-password
            placeholder="不修改请留空"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="updateProfile" :loading="loading">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const loading = ref(false)
const profileFormRef = ref(null)

const profileForm = reactive({
  username: '',
  email: '',
  phone: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (profileForm.newPassword && value !== profileForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const profileRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  newPassword: [
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const roleMap = {
  guest: { text: '普通用户', type: '' },
  host: { text: '房东', type: 'primary' },
  admin: { text: '管理员', type: 'success' }
}

const getRoleText = (role) => roleMap[role]?.text || role
const getRoleTagType = (role) => roleMap[role]?.type || ''

const updateProfile = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const updateData = {
          email: profileForm.email,
          phone: profileForm.phone
        }
        
        if (profileForm.newPassword) {
          updateData.password = profileForm.newPassword
        }
        
        await userStore.updateUser(updateData)
        ElMessage.success('修改成功')
        
        profileForm.newPassword = ''
        profileForm.confirmPassword = ''
      } catch (error) {
        console.error('更新个人信息失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  if (userStore.user) {
    profileForm.username = userStore.user.username
    profileForm.email = userStore.user.email
    profileForm.phone = userStore.user.phone || ''
  }
})
</script>

<style scoped>
.profile {
  max-width: 800px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 24px;
}

.profile-card {
  border-radius: 12px;
}

.card-header {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}
</style>
