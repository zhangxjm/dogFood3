<template>
  <el-card class="admin-card">
    <template #header>
      <div class="card-header">
        <span>用户管理</span>
      </div>
    </template>
    
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="状态">
        <el-select v-model="searchForm.is_active" placeholder="全部状态" clearable @change="handleSearch">
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
        </el-select>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="searchForm.role" placeholder="全部角色" clearable @change="handleSearch">
          <el-option label="管理员" value="admin" />
          <el-option label="普通用户" value="user" />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词">
        <el-input
          v-model="searchForm.keyword"
          placeholder="用户名/昵称/邮箱"
          clearable
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </el-form-item>
    </el-form>
    
    <div v-loading="loading" class="table-wrapper">
      <el-empty v-if="users.length === 0" description="暂无用户数据" />
      
      <el-table v-else :data="users" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="100">
          <template #default="scope">
            {{ scope.row.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="150">
          <template #default="scope">
            {{ scope.row.email || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'admin' ? 'warning' : 'info'">
              {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="is_active" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.is_active ? 'success' : 'danger'">
              {{ scope.row.is_active ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="注册时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.id !== currentUserId"
              :type="scope.row.is_active ? 'warning' : 'success'"
              link
              @click="handleToggleActive(scope.row)"
            >
              {{ scope.row.is_active ? '禁用' : '启用' }}
            </el-button>
            <el-button
              v-if="scope.row.id !== currentUserId"
              :type="scope.row.role === 'admin' ? 'info' : 'warning'"
              link
              @click="handleMakeAdmin(scope.row)"
            >
              {{ scope.row.role === 'admin' ? '取消管理员' : '设为管理员' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div v-if="users.length > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchUsers"
        @current-change="fetchUsers"
      />
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { adminApi } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.userInfo?.id)

const loading = ref(false)
const users = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const searchForm = reactive({
  is_active: null,
  role: '',
  keyword: ''
})

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (searchForm.is_active !== null) {
      params.is_active = searchForm.is_active
    }
    if (searchForm.role) {
      params.role = searchForm.role
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const data = await adminApi.getUsers(params)
    users.value = data.items || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchUsers()
}

const handleToggleActive = (row) => {
  const action = row.is_active ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}用户"${row.username}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.toggleUserActive(row.id)
      ElMessage.success(`${action}成功`)
      fetchUsers()
    } catch (error) {
      console.error('操作失败:', error)
    }
  }).catch(() => {})
}

const handleMakeAdmin = (row) => {
  const isAdmin = row.role !== 'admin'
  const action = isAdmin ? '设为管理员' : '取消管理员'
  ElMessageBox.confirm(`确定要将用户"${row.username}"${action}吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.makeAdmin(row.id, isAdmin)
      ElMessage.success(`${action}成功`)
      fetchUsers()
    } catch (error) {
      console.error('操作失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchUsers()
})
</script>

<style lang="scss" scoped>
.admin-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
