<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="8">
        <el-card>
          <div class="user-info-card text-center">
            <el-avatar :size="100" class="user-avatar">
              {{ username.charAt(0).toUpperCase() }}
            </el-avatar>
            <h2 class="username">{{ username }}</h2>
            <p class="email text-secondary" v-if="userInfo.email">{{ userInfo.email }}</p>
            <div class="user-stats mt-20">
              <el-row>
                <el-col :span="8">
                  <div class="stat-item">
                    <div class="stat-value text-primary">{{ stats.total_errors || 0 }}</div>
                    <div class="stat-label">错题数</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-item">
                    <div class="stat-value text-success">{{ stats.favorite_count || 0 }}</div>
                    <div class="stat-label">收藏数</div>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-item">
                    <div class="stat-value text-warning">{{ reviewPerformance.accuracy || 0 }}%</div>
                    <div class="stat-label">正确率</div>
                  </div>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>个人设置</span>
            </div>
          </template>

          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="basic">
              <el-form
                ref="basicFormRef"
                :model="basicForm"
                :rules="basicRules"
                label-width="100px"
              >
                <el-form-item label="用户名">
                  <el-input v-model="userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="basicForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="basicForm.phone" placeholder="请输入手机号" maxlength="11" />
                </el-form-item>
                <el-form-item label="性别" prop="gender">
                  <el-select v-model="basicForm.gender" placeholder="请选择性别" style="width: 200px;">
                    <el-option label="男" value="male" />
                    <el-option label="女" value="female" />
                    <el-option label="未知" value="unknown" />
                  </el-select>
                </el-form-item>
                <el-form-item label="年级" prop="grade">
                  <el-select v-model="basicForm.grade" placeholder="请选择年级" style="width: 200px;">
                    <el-option label="一年级" value="grade1" />
                    <el-option label="二年级" value="grade2" />
                    <el-option label="三年级" value="grade3" />
                    <el-option label="四年级" value="grade4" />
                    <el-option label="五年级" value="grade5" />
                    <el-option label="六年级" value="grade6" />
                    <el-option label="七年级" value="grade7" />
                    <el-option label="八年级" value="grade8" />
                    <el-option label="九年级" value="grade9" />
                    <el-option label="高一" value="grade10" />
                    <el-option label="高二" value="grade11" />
                    <el-option label="高三" value="grade12" />
                    <el-option label="大学" value="college" />
                    <el-option label="其他" value="other" />
                  </el-select>
                </el-form-item>
                <el-form-item label="学校">
                  <el-input v-model="basicForm.school" placeholder="请输入学校名称" />
                </el-form-item>
                <el-form-item label="个人简介">
                  <el-input
                    v-model="basicForm.bio"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入个人简介"
                    maxlength="500"
                    show-word-limit
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="submitting" @click="handleSaveBasic">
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
                label-width="120px"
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
                <el-form-item label="确认新密码" prop="new_password2">
                  <el-input
                    v-model="passwordForm.new_password2"
                    type="password"
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="changingPassword" @click="handleChangePassword">
                    确认修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { storeToRefs } from 'pinia'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateUserProfile, changePassword } from '@/api/user'
import { getDashboardStats, getReviewPerformance } from '@/api/statistics'

const userStore = useUserStore()
const { userInfo, username } = storeToRefs(userStore)

const activeTab = ref('basic')
const basicFormRef = ref(null)
const passwordFormRef = ref(null)
const submitting = ref(false)
const changingPassword = ref(false)

const stats = ref({})
const reviewPerformance = ref({})

const basicForm = reactive({
  email: '',
  phone: '',
  gender: 'unknown',
  grade: null,
  school: '',
  bio: ''
})

const passwordForm = reactive({
  old_password: '',
  new_password: '',
  new_password2: ''
})

const validatePass2 = (rule, value, callback) => {
  if (value !== passwordForm.new_password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const basicRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules = {
  old_password: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  new_password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 个字符', trigger: 'blur' }
  ],
  new_password2: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validatePass2, trigger: 'blur' }
  ]
}

const fetchStats = async () => {
  try {
    const [statsRes, reviewRes] = await Promise.all([
      getDashboardStats(),
      getReviewPerformance(30)
    ])

    if (statsRes.code === 200) {
      stats.value = statsRes.data
    }
    if (reviewRes.code === 200) {
      reviewPerformance.value = reviewRes.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const handleSaveBasic = async () => {
  if (!basicFormRef.value) return

  await basicFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await updateUserProfile(basicForm)
        if (res.code === 200) {
          ElMessage.success('保存成功')
          userStore.setUserInfo(res.data)
        }
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      changingPassword.value = true
      try {
        const res = await changePassword(passwordForm)
        if (res.code === 200) {
          ElMessage.success('密码修改成功')
          passwordForm.old_password = ''
          passwordForm.new_password = ''
          passwordForm.new_password2 = ''
        }
      } catch (error) {
        console.error('密码修改失败:', error)
      } finally {
        changingPassword.value = false
      }
    }
  })
}

watch(() => userInfo.value, (val) => {
  if (val) {
    basicForm.email = val.email || ''
    basicForm.phone = val.phone || ''
    basicForm.gender = val.gender || 'unknown'
    basicForm.grade = val.grade || null
    basicForm.school = val.school || ''
    basicForm.bio = val.bio || ''
  }
}, { immediate: true, deep: true })

onMounted(() => {
  fetchStats()
})
</script>

<style lang="scss" scoped>
.profile-page {
  .user-info-card {
    .user-avatar {
      background-color: #409eff;
      color: #fff;
      font-size: 36px;
      font-weight: 600;
    }

    .username {
      font-size: 20px;
      color: #303133;
      margin: 15px 0 5px;
    }

    .email {
      font-size: 14px;
    }

    .user-stats {
      padding-top: 15px;
      border-top: 1px solid #f0f0f0;

      .stat-item {
        text-align: center;

        .stat-value {
          font-size: 24px;
          font-weight: 600;
        }

        .stat-label {
          font-size: 12px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }

  .card-header {
    font-weight: 600;
    font-size: 16px;
  }

  .mt-20 {
    margin-top: 20px;
  }
}
</style>
