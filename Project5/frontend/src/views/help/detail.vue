<template>
  <div class="detail-container">
    <el-card>
      <template #header>
        <el-button type="text" @click="goBack"><el-icon><ArrowLeft /></el-icon> 返回列表</el-button>
      </template>
      
      <div v-if="loading" class="loading">加载中...</div>
      
      <div v-else class="detail-content">
        <h1 class="help-title">{{ help.title }}</h1>
        
        <div class="help-meta">
          <el-tag :type="getStatusType(help.status)">{{ getStatusText(help.status) }}</el-tag>
          <span><el-icon><User /></el-icon> 发布者: {{ help.userName }}</span>
          <span><el-icon><Clock /></el-icon> 发布时间: {{ formatDate(help.createTime) }}</span>
        </div>
        
        <el-divider />
        
        <div class="help-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="求助类型">
              <el-tag>{{ getTypeText(help.helpType) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="求助地点">{{ help.location || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="截止时间">{{ formatDate(help.deadline) || '无' }}</el-descriptions-item>
            <el-descriptions-item label="报酬说明">{{ help.reward || '无' }}</el-descriptions-item>
            <el-descriptions-item label="联系方式">{{ help.contactWay || help.phone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="浏览量">{{ help.viewCount || 0 }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <el-divider content-position="left">求助详情</el-divider>
        
        <div class="help-body">
          <p>{{ help.content }}</p>
        </div>
        
        <div v-if="help.helperName" class="helper-section">
          <el-divider content-position="left">帮助信息</el-divider>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="帮助者">{{ help.helperName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ help.helperPhone || '未提供' }}</el-descriptions-item>
            <el-descriptions-item label="接受时间">{{ formatDate(help.acceptTime) }}</el-descriptions-item>
            <el-descriptions-item label="完成时间">{{ formatDate(help.completeTime) || '-' }}</el-descriptions-item>
          </el-descriptions>
          
          <div v-if="help.rating" class="rating-section">
            <span>评价: </span>
            <el-rate v-model="help.rating" disabled />
            <span v-if="help.comment"> ({{ help.comment }})</span>
          </div>
        </div>
        
        <el-divider />
        
        <div class="action-section" v-if="help.status === 'published'">
          <el-button type="primary" size="large" @click="handleAccept">
            接受帮助
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHelpById, acceptHelp } from '@/api/help'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const help = ref({})

const formatDate = (date) => {
  if (!date) return ''
  return date.substring(0, 16).replace('T', ' ')
}

const getStatusType = (status) => {
  const types = {
    'published': 'primary',
    'helping': 'warning',
    'completed': 'success',
    'cancelled': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'published': '已发布',
    'helping': '帮助中',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return texts[status] || '未知'
}

const getTypeText = (type) => {
  const texts = {
    'daily': '日常代劳',
    'care': '陪护照顾',
    'study': '学习辅导',
    'other': '其他'
  }
  return texts[type] || type
}

const goBack = () => {
  router.go(-1)
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getHelpById(route.params.id)
    help.value = res.data || {}
  } finally {
    loading.value = false
  }
}

const handleAccept = async () => {
  try {
    await ElMessageBox.confirm('确定要接受这个求助吗？', '提示', { type: 'warning' })
    await acceptHelp(route.params.id)
    ElMessage.success('接受成功，请尽快联系求助者')
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.detail-container {
  .loading { text-align: center; padding: 40px; }
  
  .detail-content {
    .help-title {
      text-align: center;
      margin-bottom: 20px;
      font-size: 24px;
      color: #333;
    }
    
    .help-meta {
      display: flex;
      justify-content: center;
      gap: 20px;
      flex-wrap: wrap;
      font-size: 14px;
      color: #999;
      
      span {
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }
    
    .help-info {
      margin-bottom: 20px;
    }
    
    .help-body {
      font-size: 16px;
      line-height: 2;
      color: #333;
      white-space: pre-wrap;
    }
    
    .helper-section {
      .rating-section {
        margin-top: 15px;
        display: flex;
        align-items: center;
        gap: 10px;
      }
    }
    
    .action-section {
      text-align: center;
      padding: 20px 0;
    }
  }
}
</style>
