<template>
  <div class="detail-container">
    <el-card>
      <template #header>
        <el-button type="text" @click="goBack"><el-icon><ArrowLeft /></el-icon> 返回列表</el-button>
      </template>
      
      <div v-if="loading" class="loading">加载中...</div>
      
      <div v-else class="detail-content">
        <h1 class="activity-title">{{ activity.activityName }}</h1>
        
        <div class="activity-tags">
          <el-tag v-if="activity.isVolunteer === 1" type="success">志愿者活动</el-tag>
          <el-tag v-if="activity.activityType === 'culture'">文化娱乐</el-tag>
          <el-tag v-if="activity.activityType === 'sports'">体育运动</el-tag>
          <el-tag v-if="activity.activityType === 'volunteer'">志愿服务</el-tag>
          <el-tag v-if="activity.activityType === 'festival'">节日活动</el-tag>
          <el-tag :type="getStatusType(activity.activityStatus)">{{ getStatusText(activity.activityStatus) }}</el-tag>
        </div>
        
        <el-divider />
        
        <div v-if="activity.coverImage" class="cover-image">
          <el-image :src="activity.coverImage" :preview-src-list="[activity.coverImage]" fit="contain" />
        </div>
        
        <div class="activity-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="活动地点">{{ activity.activityLocation || '待定' }}</el-descriptions-item>
            <el-descriptions-item label="活动时间">
              {{ formatDate(activity.startTime) }} 至 {{ formatDate(activity.endTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="报名截止">{{ formatDate(activity.registrationDeadline) }}</el-descriptions-item>
            <el-descriptions-item label="参与人数">
              {{ activity.currentParticipants || 0 }}/{{ activity.maxParticipants || '不限' }}人
            </el-descriptions-item>
            <el-descriptions-item label="组织者">{{ activity.organizerName || '社区' }}</el-descriptions-item>
            <el-descriptions-item label="浏览量">{{ activity.viewCount || 0 }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <el-divider content-position="left">活动详情</el-divider>
        
        <div class="activity-body">
          <p v-html="activity.content"></p>
          <p v-if="!activity.content">{{ activity.description || '暂无详细描述' }}</p>
        </div>
        
        <el-divider />
        
        <div class="action-section" v-if="canRegister">
          <el-button 
            type="primary" 
            size="large" 
            :loading="actionLoading"
            @click="handleRegister"
          >
            立即报名
          </el-button>
          <el-button 
            v-if="myRegistration"
            type="danger" 
            size="large"
            @click="handleCancel"
          >
            取消报名
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getActivityById, registerActivity, cancelRegistration, getMyRegistration } from '@/api/activity'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const actionLoading = ref(false)
const activity = ref({})
const myRegistration = ref(null)

const canRegister = computed(() => {
  const status = activity.value.activityStatus
  return status === 'published' || status === 'registration'
})

const formatDate = (date) => {
  if (!date) return '待定'
  return date.substring(0, 16).replace('T', ' ')
}

const getStatusType = (status) => {
  const types = {
    'draft': 'info',
    'published': 'primary',
    'registration': 'success',
    'ongoing': 'warning',
    'finished': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'draft': '草稿',
    'published': '已发布',
    'registration': '报名中',
    'ongoing': '进行中',
    'finished': '已结束'
  }
  return texts[status] || '未知'
}

const goBack = () => {
  router.go(-1)
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getActivityById(route.params.id)
    activity.value = res.data || {}
    
    try {
      const regRes = await getMyRegistration(route.params.id)
      myRegistration.value = regRes.data
    } catch (e) {
      // 可能未登录或未报名
    }
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  try {
    await ElMessageBox.confirm('确定要报名参加此活动吗？', '提示', { type: 'warning' })
    actionLoading.value = true
    await registerActivity(route.params.id, 1)
    ElMessage.success('报名成功')
    fetchData()
  } catch (e) {
    console.error(e)
  } finally {
    actionLoading.value = false
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', { type: 'warning' })
    actionLoading.value = true
    await cancelRegistration(route.params.id)
    ElMessage.success('已取消报名')
    fetchData()
  } catch (e) {
    console.error(e)
  } finally {
    actionLoading.value = false
  }
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.detail-container {
  .loading { text-align: center; padding: 40px; }
  
  .detail-content {
    .activity-title {
      text-align: center;
      margin-bottom: 20px;
      font-size: 24px;
      color: #333;
    }
    
    .activity-tags {
      display: flex;
      justify-content: center;
      gap: 10px;
      flex-wrap: wrap;
    }
    
    .cover-image {
      text-align: center;
      margin-bottom: 20px;
      
      :deep(.el-image) {
        max-width: 100%;
        max-height: 400px;
      }
    }
    
    .activity-info {
      margin-bottom: 20px;
    }
    
    .activity-body {
      font-size: 16px;
      line-height: 2;
      color: #333;
      white-space: pre-wrap;
    }
    
    .action-section {
      text-align: center;
      padding: 20px 0;
      
      .el-button {
        margin: 0 10px;
        min-width: 120px;
      }
    }
  }
}
</style>
