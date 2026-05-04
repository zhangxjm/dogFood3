<template>
  <div class="admin-users" style="padding: 20px">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">用户管理</span>
      </template>
      
      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" placeholder="搜索用户名/昵称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="filters.role" placeholder="选择角色" clearable style="width: 150px">
            <el-option label="普通玩家" value="player" />
            <el-option label="管理员" value="admin" />
            <el-option label="超级管理员" value="super_admin" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchUsers">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="users" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="头像" width="80" align="center">
          <template #default="scope">
            <el-avatar :size="40" style="background: #409eff">
              {{ scope.row.nickname?.charAt(0) || scope.row.username?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column label="手机号">
          <template #default="scope">{{ scope.row.phone || '-' }}</template>
        </el-table-column>
        <el-table-column label="邮箱">
          <template #default="scope">{{ scope.row.email || '-' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="120">
          <template #default="scope">
            <el-tag :type="getRoleType(scope.row.role)">{{ getRoleText(scope.row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="120">
          <template #default="scope">
            <span style="color: #67c23a; font-weight: bold">¥{{ scope.row.balance || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="180">
          <template #default="scope">{{ formatTime(scope.row.date_joined) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link v-if="scope.row.role !== 'super_admin'" @click="handleDisable(scope.row)">禁用</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <el-dialog v-model="showDialog" title="编辑用户" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" placeholder="选择角色" style="width: 100%">
            <el-option label="普通玩家" value="player" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="余额">
          <el-input-number v-model="form.balance" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const showDialog = ref(false)
const users = ref([])

const filters = reactive({
  keyword: '',
  role: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  username: '',
  nickname: '',
  phone: '',
  email: '',
  role: 'player',
  balance: 0
})

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'

const getRoleType = (role) => {
  const types = { player: 'info', admin: 'primary', super_admin: 'danger' }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = { player: '普通玩家', admin: '管理员', super_admin: '超级管理员' }
  return texts[role] || '未知'
}

const fetchUsers = () => {
  loading.value = true
  setTimeout(() => {
    users.value = [
      { id: 1, username: 'admin', nickname: '超级管理员', phone: '13800138000', email: 'admin@scriptkill.com', role: 'super_admin', balance: 0, date_joined: '2024-01-01 00:00:00' },
      { id: 2, username: 'player1', nickname: '玩家一号', phone: '13800138001', email: '', role: 'player', balance: 100, date_joined: '2024-01-10 12:00:00' },
      { id: 3, username: 'player2', nickname: '玩家二号', phone: '13800138002', email: '', role: 'player', balance: 50, date_joined: '2024-01-12 15:30:00' },
    ]
    pagination.total = 3
    loading.value = false
  }, 500)
}

const resetFilters = () => {
  filters.keyword = ''
  filters.role = null
  fetchUsers()
}

const handleEdit = (row) => {
  Object.assign(form, row)
  showDialog.value = true
}

const handleDisable = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要禁用用户「${row.username}」吗？`, '提示', { type: 'warning' })
    ElMessage.success('已禁用用户')
    fetchUsers()
  } catch {}
}

const handleSave = () => {
  ElMessage.success('更新成功')
  showDialog.value = false
  fetchUsers()
}

onMounted(() => {
  fetchUsers()
})
</script>
