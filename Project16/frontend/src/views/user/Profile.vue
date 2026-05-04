<template>
  <el-card class="profile-card">
    <template #header>
      <span>个人信息</span>
    </template>
    
    <el-form
      ref="profileFormRef"
      :model="profileForm"
      :rules="profileRules"
      label-width="100px"
      class="profile-form"
    >
      <el-form-item label="用户名">
        <el-input :value="userStore.userInfo?.username" disabled />
      </el-form-item>
      
      <el-form-item label="角色">
        <el-tag :type="userStore.userInfo?.role === 'admin' ? 'danger' : 'info'">
          {{ userStore.userInfo?.role === 'admin' ? '管理员' : '普通用户' }}
        </el-tag>
      </el-form-item>
      
      <el-form-item label="昵称" prop="nickname">
        <el-input
          v-model="profileForm.nickname"
          placeholder="请输入昵称"
          maxlength="50"
        />
      </el-form-item>
      
      <el-form-item label="邮箱" prop="email">
        <el-input
          v-model="profileForm.email"
          placeholder="请输入邮箱"
        />
      </el-form-item>
      
      <el-form-item label="个人简介">
        <el-input
          v-model="profileForm.bio"
          type="textarea"
          :rows="3"
          placeholder="请输入个人简介（选填）"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="handleSave">
          保存修改
        </el-button>
      </el-form-item>
    </el-form>
    
    <el-divider />
    
    <div class="password-section">
      <h4>修改密码</h4>
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="120px"
        class="password-form"
      >
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            placeholder="请输入当前密码"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码（至少6位）"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">
            修改密码
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { userApi } from '@/api'

const userStore = useUserStore()

const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const loading = ref(false)
const passwordLoading = ref(false)

const profileForm = reactive({
  nickname: '',
  email: '',
  bio: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules = {
  nickname: [
    { max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度至少 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loadUserInfo = () => {
  const user = userStore.userInfo
  if (user) {
    profileForm.nickname = user.nickname || ''
    profileForm.email = user.email || ''
    profileForm.bio = user.bio || ''
  }
}

const handleSave = async () => {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    const updateData = {}
    if (profileForm.nickname) updateData.nickname = profileForm.nickname
    if (profileForm.email) updateData.email = profileForm.email
    if (profileForm.bio) updateData.bio = profileForm.bio
    
    await userApi.updateUser(updateData)
    ElMessage.success('个人信息更新成功')
    
    await userStore.fetchUserInfo()
  } catch (error) {
    console.error('更新个人信息失败:', error)
  } finally {
    loading.value = false
  }
}

const handleChangePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  passwordLoading.value = true
  try {
    await userApi.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    ElMessage.success('密码修改成功')
    
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordFormRef.value.resetFields()
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    passwordLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.profile-card {
  .profile-form,
  .password-form {
    max-width: 500px;
  }
  
  .password-section {
    h4 {
      margin-bottom: 20px;
      color: #303133;
    }
  }
}
</style>
