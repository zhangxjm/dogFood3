<template>
  <div>
    <div class="flex flex-between mb-20">
      <h2 style="margin: 0;">用户管理</h2>
    </div>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索用户名或邮箱" clearable @keyup.enter="search" style="width: 250px;" />
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    
    <el-table :data="users" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="头像" width="80">
        <template #default="{ row }">
          <el-avatar :size="40" :src="row.avatar">
            {{ row.username?.charAt(0)?.toUpperCase() }}
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="phone" label="手机号" width="130">
        <template #default="{ row }">
          {{ row.phone || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
            {{ row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="created_at" label="注册时间" width="180">
        <template #default="{ row }">
          {{ row.created_at }}
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="perPage"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchUsers"
        @current-change="fetchUsers"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const users = ref([])
const keyword = ref('')
const page = ref(1)
const perPage = ref(10)
const total = ref(0)
const loading = ref(false)

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    
    const res = await api.auth.getUsers(params)
    if (res.success) {
      users.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchUsers()
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
</style>
