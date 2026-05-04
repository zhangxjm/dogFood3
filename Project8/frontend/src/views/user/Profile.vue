<template>
  <div class="profile-page container">
    <div class="page-header">
      <h1 class="page-title">个人中心</h1>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="card">
          <div class="user-info-card text-center">
            <el-avatar :size="80" :src="userStore.user?.avatar">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
            
            <h3 class="mt-20">{{ userStore.user?.username }}</h3>
            <el-tag :type="userStore.userRole === 'company' ? 'success' : 'primary'" size="large" class="mt-10">
              {{ userStore.userRole === 'company' ? '企业用户' : '学生用户' }}
            </el-tag>
            
            <div class="user-stats mt-20">
              <el-divider />
              
              <div v-if="userStore.userRole === 'student'" class="stats-grid">
                <div class="stat-item" @click="$router.push('/my-applications')">
                  <div class="stat-value">{{ userStats.applications_count || 0 }}</div>
                  <div class="stat-label">申请次数</div>
                </div>
                <div class="stat-item" @click="$router.push('/favorites')">
                  <div class="stat-value">{{ userStats.favorites_count || 0 }}</div>
                  <div class="stat-label">收藏岗位</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ userStats.completed_count || 0 }}</div>
                  <div class="stat-label">已完成</div>
                </div>
              </div>
              
              <div v-else class="stats-grid">
                <div class="stat-item" @click="$router.push('/my-jobs')">
                  <div class="stat-value">{{ userStats.jobs_count || 0 }}</div>
                  <div class="stat-label">发布岗位</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ userStats.active_jobs_count || 0 }}</div>
                  <div class="stat-label">在招岗位</div>
                </div>
                <div class="stat-item" @click="$router.push('/applications')">
                  <div class="stat-value">{{ userStats.pending_applications_count || 0 }}</div>
                  <div class="stat-label">待处理申请</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :span="16">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane label="基本信息" name="basic">
            <el-form
              ref="basicFormRef"
              :model="basicForm"
              :rules="basicRules"
              label-width="100px"
            >
              <el-form-item label="用户名">
                <el-input v-model="basicForm.username" disabled />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="basicForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              
              <el-form-item label="真实姓名" v-if="userStore.userRole === 'student'" prop="real_name">
                <el-input v-model="basicForm.real_name" placeholder="请输入真实姓名" />
              </el-form-item>
              
              <el-form-item label="企业名称" v-if="userStore.userRole === 'company'" prop="company_name">
                <el-input v-model="basicForm.company_name" placeholder="请输入企业名称" />
              </el-form-item>
              
              <el-form-item label="企业简介" v-if="userStore.userRole === 'company'">
                <el-input
                  v-model="basicForm.company_desc"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入企业简介"
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="saveBasicInfo">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
              style="max-width: 500px;"
            >
              <el-form-item label="原密码" prop="old_password">
                <el-input
                  v-model="passwordForm.old_password"
                  type="password"
                  placeholder="请输入原密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="新密码" prop="new_password">
                <el-input
                  v-model="passwordForm.new_password"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item label="确认密码" prop="confirm_password">
                <el-input
                  v-model="passwordForm.confirm_password"
                  type="password"
                  placeholder="请确认新密码"
                  show-password
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="changingPassword" @click="changePassword">
                  修改密码
                </el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import api from '@/api'
import { UserFilled } from '@element-plus/icons-vue'

const userStore = useUserStore()

const activeTab = ref('basic')
const saving = ref(false)
const changingPassword = ref(false)
const basicFormRef = ref(null)
const passwordFormRef = ref(null)

const userStats = reactive({
  applications_count: 0,
  favorites_count: 0,
  completed_count: 0,
  jobs_count: 0,
  active_jobs_count: 0,
  pending_applications_count: 0
})

const basicForm = reactive({
  username: '',
  email: '',
  phone: '',
  real_name: '',
  company_name: '',
  company_desc: ''
})

const basicRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordForm = reactive({
  old_password: '',
  new_password: '',
  confirm_password: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请确认新密码'))
  } else if (value !== passwordForm.new_password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  old_password: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  new_password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirm_password: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loadUserStats = async () => {
  try {
    const response = await api.user.getStats()
    if (response.success) {
      Object.assign(userStats, response.data)
    }
  } catch (error) {
    console.error('加载用户统计失败:', error)
  }
}

const initForm = () => {
  if (userStore.user) {
    basicForm.username = userStore.user.username || ''
    basicForm.email = userStore.user.email || ''
    basicForm.phone = userStore.user.phone || ''
    basicForm.real_name = userStore.user.real_name || ''
    basicForm.company_name = userStore.user.company_name || ''
    basicForm.company_desc = userStore.user.company_desc || ''
  }
}

const saveBasicInfo = async () => {
  const valid = await basicFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  saving.value = true
  try {
    const updateData = {
      email: basicForm.email,
      phone: basicForm.phone
    }
    
    if (userStore.userRole === 'student') {
      updateData.real_name = basicForm.real_name
    } else {
      updateData.company_name = basicForm.company_name
      updateData.company_desc = basicForm.company_desc
    }
    
    const response = await userStore.updateProfile(updateData)
    if (response.success) {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  changingPassword.value = true
  try {
    const response = await userStore.changePassword(
      passwordForm.old_password,
      passwordForm.new_password
    )
    if (response.success) {
      ElMessage.success('密码修改成功')
      passwordForm.old_password = ''
      passwordForm.new_password = ''
      passwordForm.confirm_password = ''
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    changingPassword.value = false
  }
}

onMounted(() => {
  initForm()
  loadUserStats()
})
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 60px - 200px);
}

.user-info-card {
  padding: 20px;
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
  }
  
  .stat-item {
    text-align: center;
    cursor: pointer;
    padding: 10px;
    border-radius: 4px;
    transition: background-color 0.3s;
    
    &:hover {
      background-color: #f5f7fa;
    }
    
    .stat-value {
      font-size: 24px;
      font-weight: bold;
      color: #409eff;
    }
    
    .stat-label {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.profile-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
  
  :deep(.el-tab-pane) {
    padding: 0 20px;
  }
}
</style>
