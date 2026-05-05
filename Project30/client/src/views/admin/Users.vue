<template>
  <div class="users-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="用户角色">
          <el-select v-model="filters.role" placeholder="全部角色" clearable @change="fetchUsers">
            <el-option label="全部" value="" />
            <el-option label="普通用户" value="user" />
            <el-option label="跑腿用户" value="runner" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户状态">
          <el-select v-model="filters.status" placeholder="全部状态" clearable @change="fetchUsers">
            <el-option label="全部" value="" />
            <el-option label="正常" value="active" />
            <el-option label="禁用" value="banned" />
            <el-option label="待审核" value="pending" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchUsers">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="users-card">
      <template #header>
        <span>用户列表</span>
      </template>
      
      <el-table :data="users" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="real_name" label="真实姓名" width="100" />
        <el-table-column prop="student_id" label="学号" width="100" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)">{{ getRoleText(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
              {{ row.status === 'active' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="average_rating" label="评分" width="120">
          <template #default="{ row }">
            <el-rate 
              :model-value="row.average_rating || 0" 
              disabled 
              show-score
              text-color="#ff9900"
            />
          </template>
        </el-table-column>
        <el-table-column prop="review_count" label="评价数" width="80" />
        <el-table-column prop="created_at" label="注册时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-dropdown trigger="click" @command="(command) => handleCommand(command, row)">
              <el-button type="primary" link>
                操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item 
                    v-if="row.role !== 'admin'" 
                    :command="{ type: 'status', status: row.status === 'active' ? 'banned' : 'active' }"
                  >
                    {{ row.status === 'active' ? '禁用用户' : '启用用户' }}
                  </el-dropdown-item>
                  <el-dropdown-item 
                    v-if="row.role !== 'admin'" 
                    :command="{ type: 'role', role: row.role === 'user' ? 'runner' : 'user' }"
                  >
                    {{ row.role === 'user' ? '设为跑腿' : '设为普通用户' }}
                  </el-dropdown-item>
                  <el-dropdown-item 
                    v-if="row.role !== 'admin'" 
                    :command="{ type: 'role', role: 'admin' }"
                  >
                    设为管理员
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.limit"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchUsers"
          @current-change="fetchUsers"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getUsers, updateUserStatus, updateUserRole } from '@/api/admin'

const loading = ref(false)
const users = ref([])

const filters = reactive({
  role: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  limit: 10,
  total: 0,
  pages: 0
})

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getRoleTagType = (role) => {
  const types = {
    user: 'info',
    runner: 'success',
    admin: 'danger'
  }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = {
    user: '普通用户',
    runner: '跑腿用户',
    admin: '管理员'
  }
  return texts[role] || role
}

const handleCommand = async (command, row) => {
  try {
    if (command.type === 'status') {
      const actionText = command.status === 'active' ? '启用' : '禁用'
      await ElMessageBox.confirm(
        `确定要${actionText}用户 "${row.username}" 吗？`,
        '确认操作',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      await updateUserStatus(row.id, command.status)
      ElMessage.success(`用户已${actionText}`)
    } else if (command.type === 'role') {
      const roleText = getRoleText(command.role)
      await ElMessageBox.confirm(
        `确定要将用户 "${row.username}" 设为 ${roleText} 吗？`,
        '确认操作',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      await updateUserRole(row.id, command.role)
      ElMessage.success(`用户角色已更新为 ${roleText}`)
    }
    
    fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      limit: pagination.limit
    }
    
    if (filters.role) {
      params.role = filters.role
    }
    
    if (filters.status) {
      params.status = filters.status
    }
    
    const res = await getUsers(params)
    users.value = res.users || []
    pagination.total = res.pagination?.total || 0
    pagination.pages = res.pagination?.pages || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.users-container {
  max-width: 100%;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
}

.users-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
