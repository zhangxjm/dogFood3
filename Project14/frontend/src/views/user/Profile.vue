<template>
  <div class="user-profile" style="padding: 20px; max-width: 800px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">个人中心</span>
      </template>
      
      <el-skeleton :loading="loading" animated>
        <template #default>
          <el-row :gutter="20">
            <el-col :span="6" style="text-align: center">
              <el-avatar :size="100" style="background: #409eff">
                {{ userInfo.nickname?.charAt(0) || userInfo.username?.charAt(0) }}
              </el-avatar>
              <div style="margin-top: 15px">
                <el-button type="primary" size="small">修改头像</el-button>
              </div>
            </el-col>
            <el-col :span="18">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
                <el-descriptions-item label="昵称">{{ userInfo.nickname || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="手机号">{{ userInfo.phone || '未绑定' }}</el-descriptions-item>
                <el-descriptions-item label="邮箱">{{ userInfo.email || '未设置' }}</el-descriptions-item>
                <el-descriptions-item label="角色">
                  <el-tag :type="userInfo.role === 'player' ? 'info' : 'primary'">
                    {{ getRoleText(userInfo.role) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="余额">
                  <span style="color: #f56c6c; font-weight: bold">¥{{ userInfo.balance || 0 }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="注册时间" :span="2">
                  {{ formatTime(userInfo.date_joined) }}
                </el-descriptions-item>
              </el-descriptions>
              
              <div style="margin-top: 20px">
                <el-button type="primary" @click="showEdit = true">
                  <el-icon><Edit /></el-icon>
                  编辑资料
                </el-button>
                <el-button type="danger" @click="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-button>
              </div>
            </el-col>
          </el-row>
        </template>
      </el-skeleton>
    </el-card>
    
    <el-dialog v-model="showEdit" title="编辑资料" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const userStore = useUserStore()
const router = useRouter()

const loading = ref(false)
const showEdit = ref(false)

const userInfo = ref({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  role: 'player',
  balance: 0,
  date_joined: null
})

const editForm = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getRoleText = (role) => {
  const roles = { player: '普通玩家', admin: '管理员', super_admin: '超级管理员' }
  return roles[role] || '未知'
}

const fetchUserInfo = async () => {
  loading.value = true
  try {
    await userStore.fetchUserInfo()
    userInfo.value = { ...userStore.userInfo }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

const saveProfile = () => {
  ElMessage.success('保存成功')
  showEdit.value = false
  fetchUserInfo()
}

const logout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>
