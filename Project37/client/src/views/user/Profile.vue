<template>
  <div class="profile-container">
    <h2 class="page-title">个人信息</h2>
    
    <el-card class="info-card">
      <template #header>
        <span>基本信息</span>
      </template>
      
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">
          {{ userStore.userInfo?.username }}
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">
          {{ userStore.userInfo?.email || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ userStore.userInfo?.phone || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="收货地址">
          {{ userStore.userInfo?.address || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="用户角色">
          <el-tag :type="userStore.userInfo?.role === 'admin' ? 'danger' : 'primary'">
            {{ userStore.userInfo?.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">
          {{ userStore.userInfo?.created_at }}
        </el-descriptions-item>
      </el-descriptions>
      
      <div class="actions">
        <el-button type="primary" @click="editDialogVisible = true">编辑信息</el-button>
      </div>
    </el-card>

    <el-dialog v-model="editDialogVisible" title="编辑个人信息" width="500px">
      <el-form :model="editForm" :rules="rules" ref="editFormRef" label-width="80px">
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input
            v-model="editForm.address"
            type="textarea"
            :rows="3"
            placeholder="请输入收货地址"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo } from '@/api/auth'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const editDialogVisible = ref(false)
const editFormRef = ref(null)
const saving = ref(false)

const editForm = reactive({
  email: '',
  phone: '',
  address: ''
})

const rules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

watch(editDialogVisible, (val) => {
  if (val && userStore.userInfo) {
    editForm.email = userStore.userInfo.email || ''
    editForm.phone = userStore.userInfo.phone || ''
    editForm.address = userStore.userInfo.address || ''
  }
})

const handleSave = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        await updateUserInfo(editForm)
        userStore.updateUserInfo(editForm)
        ElMessage.success('更新成功')
        editDialogVisible.value = false
      } catch (error) {
        console.error('更新失败:', error)
      } finally {
        saving.value = false
      }
    }
  })
}
</script>

<style scoped>
.profile-container {
  padding: 10px;
}

.page-title {
  font-size: 20px;
  margin-bottom: 20px;
  color: #303133;
}

.info-card {
  margin-bottom: 20px;
}

.actions {
  margin-top: 20px;
  text-align: right;
}
</style>
