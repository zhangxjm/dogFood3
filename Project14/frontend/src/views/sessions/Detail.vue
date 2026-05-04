<template>
  <div class="session-detail" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <div class="card-header" style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">场次详情</span>
          <el-button type="primary" @click="$router.back()">返回列表</el-button>
        </div>
      </template>
      
      <el-skeleton :loading="loading" animated>
        <template #default>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="场次ID">{{ session.id }}</el-descriptions-item>
            <el-descriptions-item label="剧本">
              <el-button type="text" @click="goToScriptDetail(session.script?.id)">
                {{ session.script?.title }}
              </el-button>
            </el-descriptions-item>
            <el-descriptions-item label="包间">{{ session.room?.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="主持人">{{ session.host || '未安排' }}</el-descriptions-item>
            <el-descriptions-item label="开始时间">{{ formatTime(session.start_time) }}</el-descriptions-item>
            <el-descriptions-item label="结束时间">{{ formatTime(session.end_time) }}</el-descriptions-item>
            <el-descriptions-item label="人数">
              {{ session.current_players }}/{{ session.max_players }} 人
              <el-progress 
                :percentage="(session.current_players / session.max_players) * 100" 
                style="margin-top: 10px"
              />
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(session.status)">
                {{ getStatusText(session.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="单价">
              <span style="color: #f56c6c; font-size: 18px; font-weight: bold">¥{{ session.price }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="是否拼车">
              <el-tag v-if="session.is_carpool" type="success">是</el-tag>
              <el-tag v-else type="info">否</el-tag>
            </el-descriptions-item>
          </el-descriptions>
          
          <div style="margin-top: 20px; text-align: center">
            <el-button 
              type="primary" 
              size="large" 
              @click="joinSession"
              :disabled="session.status !== 'pending'"
            >
              <el-icon><UserPlus /></el-icon>
              预约场次
            </el-button>
          </div>
        </template>
      </el-skeleton>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSessionDetail } from '@/api/sessions'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const session = ref({
  id: null,
  script: null,
  room: null,
  host: '',
  start_time: null,
  end_time: null,
  current_players: 0,
  max_players: 0,
  price: 0,
  status: 'pending',
  is_carpool: false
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
  if (id) router.push(`/scripts/${id}`)
}

const joinSession = () => {
  ElMessage.success('预约成功！')
}

const fetchSessionDetail = async () => {
  loading.value = true
  try {
    const res = await getSessionDetail(route.params.id)
    if (res) {
      session.value = res
    }
  } catch (error) {
    ElMessage.error('获取场次详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchSessionDetail()
})
</script>
