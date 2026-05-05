<template>
  <div class="profile-page">
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="profile-card">
            <div class="avatar-section">
              <el-avatar :size="100" :src="userInfo?.avatar">
                <el-icon size="50"><User /></el-icon>
              </el-avatar>
              <div class="avatar-upload">
                <el-upload
                  :auto-upload="false"
                  :on-change="handleAvatarChange"
                  :show-file-list="false"
                  accept="image/*"
                >
                  <el-button type="primary" size="small">更换头像</el-button>
                </el-upload>
              </div>
            </div>
            <div class="user-info">
              <h2>{{ userInfo?.nickname || userInfo?.username }}</h2>
              <p class="username">@{{ userInfo?.username }}</p>
              <div class="user-stats">
                <div class="stat">
                  <span class="number">{{ recipeCount }}</span>
                  <span class="label">菜谱</span>
                </div>
                <div class="stat">
                  <span class="number">{{ favoriteCount }}</span>
                  <span class="label">收藏</span>
                </div>
                <div class="stat">
                  <span class="number">{{ likeCount }}</span>
                  <span class="label">点赞</span>
                </div>
              </div>
            </div>
            <el-menu
              :default-active="activeMenu"
              class="profile-menu"
              router
            >
              <el-menu-item index="/profile">
                <el-icon><User /></el-icon>
                基本信息
              </el-menu-item>
              <el-menu-item index="/my-recipes">
                <el-icon><Collection /></el-icon>
                我的菜谱
              </el-menu-item>
              <el-menu-item index="/favorites">
                <el-icon><Star /></el-icon>
                我的收藏
              </el-menu-item>
            </el-menu>
          </el-card>
        </el-col>
        
        <el-col :span="16">
          <el-card class="info-card">
            <template #header>
              <span><el-icon><Edit /></el-icon> 编辑个人信息</span>
            </template>
            
            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-width="100px"
              class="info-form"
            >
              <el-form-item label="用户名">
                <el-input v-model="form.username" disabled />
              </el-form-item>
              
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="form.nickname" placeholder="请输入昵称" />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="请输入邮箱" />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
              </el-form-item>
              
              <el-form-item label="个人简介">
                <el-input
                  v-model="form.bio"
                  type="textarea"
                  :rows="4"
                  placeholder="介绍一下自己吧"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="saveProfile">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const saving = ref(false)
const userInfo = ref(null)
const recipeCount = ref(0)
const favoriteCount = ref(0)
const likeCount = ref(0)

const activeMenu = computed(() => route.path)

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  bio: '',
})

const rules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' },
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
}

const fetchUserInfo = async () => {
  try {
    const response = await api.get('/api/users/me/')
    userInfo.value = response.data
    form.username = response.data.username
    form.nickname = response.data.nickname || ''
    form.email = response.data.email || ''
    form.phone = response.data.phone || ''
    form.bio = response.data.bio || ''
  } catch (error) {
    console.error('Failed to fetch user info:', error)
  }
}

const fetchStats = async () => {
  try {
    const [recipesRes, favoritesRes, likesRes] = await Promise.all([
      api.get('/api/recipes/my/'),
      api.get('/api/favorites/my_favorites/'),
      api.get('/api/likes/my_likes/'),
    ])
    recipeCount.value = recipesRes.data.count || (recipesRes.data.results || recipesRes.data).length
    favoriteCount.value = favoritesRes.data.count || (favoritesRes.data.results || favoritesRes.data).length
    likeCount.value = likesRes.data.count || (likesRes.data.results || likesRes.data).length
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

const handleAvatarChange = async (file) => {
  const formData = new FormData()
  formData.append('avatar', file.raw)
  
  try {
    const response = await api.patch('/api/users/me/', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    userInfo.value = response.data
    userStore.user = response.data
    ElMessage.success('头像更新成功')
  } catch (error) {
    console.error('Failed to update avatar:', error)
  }
}

const saveProfile = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    const data = {}
    if (form.nickname !== '') data.nickname = form.nickname
    if (form.email !== '') data.email = form.email
    if (form.phone !== '') data.phone = form.phone
    if (form.bio !== '') data.bio = form.bio
    
    const response = await api.patch('/api/users/me/', data)
    userInfo.value = response.data
    userStore.user = response.data
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('Failed to save profile:', error)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchStats()
})
</script>

<style scoped>
.profile-page {
  background: #f5f5f5;
  min-height: calc(100vh - 140px);
  padding: 20px 0;
}

.profile-card {
  text-align: center;
}

.avatar-section {
  margin-bottom: 20px;
}

.avatar-upload {
  margin-top: 12px;
}

.user-info h2 {
  font-size: 20px;
  margin-bottom: 4px;
  color: #333;
}

.user-info .username {
  color: #909399;
  font-size: 14px;
  margin-bottom: 20px;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.user-stats .stat {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.user-stats .number {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.user-stats .label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.profile-menu {
  border-right: none;
}

.profile-menu .el-menu-item {
  justify-content: flex-start;
}

.info-card {
  height: 100%;
}

.info-form {
  max-width: 500px;
}
</style>
