<template>
  <div class="sessions-list" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">可预约场次</span>
      </template>
      
      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="剧本">
          <el-select v-model="filters.script" placeholder="选择剧本" clearable style="width: 200px">
            <el-option v-for="script in scripts" :key="script.id" :label="script.title" :value="script.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="filters.date"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchSessions">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="sessions" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="剧本">
          <template #default="scope">
            <el-button type="text" @click="goToScriptDetail(scope.row.script.id)">
              {{ scope.row.script?.title }}
            </el-button>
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
            <el-progress 
              :percentage="(scope.row.current_players / scope.row.max_players) * 100" 
              :stroke-width="20"
              :format="() => `${scope.row.current_players}/${scope.row.max_players}`"
            />
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100">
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="joinSession(scope.row)"
              :disabled="scope.row.status !== 'pending'"
            >
              预约
            </el-button>
            <el-button type="text" @click="viewDetail(scope.row.id)">详情</el-button>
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
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getSessionList, getAvailableSessions } from '@/api/sessions'
import { getScriptList } from '@/api/scripts'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const sessions = ref([])
const scripts = ref([])

const filters = ref({
  script: null,
  date: null
})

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

const goToScriptDetail = (id) => {
  router.push(`/scripts/${id}`)
}

const viewDetail = (id) => {
  router.push(`/sessions/${id}`)
}

const joinSession = (session) => {
  ElMessage.success(`已预约 ${session.script?.title}`)
}

const fetchScripts = async () => {
  try {
    const res = await getScriptList({ page_size: 100 })
    if (res) {
      scripts.value = res.results || []
    }
  } catch (error) {
    console.error('获取剧本列表失败', error)
  }
}

const fetchSessions = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      page_size: pagination.value.pageSize,
      ...filters.value
    }
    const res = await getAvailableSessions(params)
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

const resetFilters = () => {
  filters.value = {
    script: null,
    date: null
  }
  fetchSessions()
}

onMounted(() => {
  fetchScripts()
  fetchSessions()
})
</script>
