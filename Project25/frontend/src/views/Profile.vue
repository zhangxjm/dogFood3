<template>
  <div class="profile">
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">
          {{ userInfo.username }}
        </el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="userInfo.role === 'ADMIN' ? 'warning' : 'info'">
            {{ userInfo.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">
          {{ userInfo.email || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ userInfo.phone || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="userInfo.status === 1 ? 'success' : 'danger'">
            {{ userInfo.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">
          {{ userInfo.createdAt }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <el-button type="primary" @click="showEditDialog = true">
        编辑信息
      </el-button>
    </el-card>
    
    <el-dialog v-model="showEditDialog" title="编辑信息" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api/auth'

const userStore = useUserStore()
const showEditDialog = ref(false)

const userInfo = computed(() => userStore.userInfo || {})

const editForm = reactive({
  email: '',
  phone: ''
})

const handleUpdate = async () => {
  try {
    const res = await authApi.getCurrentUser()
    if (res.data.code === 200) {
      userStore.userInfo = { ...userStore.userInfo, ...editForm }
      localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
      ElMessage.success('更新成功')
      showEditDialog.value = false
    }
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

onMounted(() => {
  if (userInfo.value) {
    editForm.email = userInfo.value.email || ''
    editForm.phone = userInfo.value.phone || ''
  }
})
</script>

<style lang="scss" scoped>
.profile {
}
</style>
