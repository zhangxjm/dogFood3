<template>
  <div class="my-sessions" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">我的场次</span>
      </template>
      
      <el-table :data="sessions" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="场次ID" width="100" />
        <el-table-column label="剧本">
          <template #default="scope">
            {{ scope.row.script?.title || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="包间">
          <template #default="scope">
            {{ scope.row.room?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.start_time) }}
          </template>
        </el-table-column>
        <el-table-column label="人数">
          <template #default="scope">
            {{ scope.row.current_players }}/{{ scope.row.max_players }}
          </template>
        </el-table-column>
        <el-table-column label="单价" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope.row.id)">详情</el-button>
            <el-button 
              type="danger" 
              size="small" 
              v-if="scope.row.status === 'pending'"
              @click="leaveSession(scope.row)"
            >
              退出
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="fetchSessions"
        @current-change="fetchSessions"
      />
      
      <el-empty v-if="sessions.length === 0 && !loading" description="暂无参与的场次" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getSessionList } from '@/api/sessions'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const sessions = ref([])

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const types = { pending: 'warning', in_progress: 'primary', completed: 'success', cancelled: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待开始', in_progress: '进行中', completed: '已完成', cancelled: '已取消' }
  return texts[status] || '未知'
}

const viewDetail = (id) => {
  router.push(`/sessions/${id}`)
}

const leaveSession = async (session) => {
  try {
    await ElMessageBox.confirm('确定要退出该场次吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('已退出场次')
    fetchSessions()
  } catch {
    // 用户取消
  }
}

const fetchSessions = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      page_size: pagination.value.pageSize
    }
    const res = await getSessionList(params)
    if (res) {
      sessions.value = res.results || []
      pagination.value.total = res.count || 0
    }
  } catch (error) {
    ElMessage.error('获取场次列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchSessions()
})
</script>
