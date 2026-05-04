<template>
  <div class="detail-container">
    <el-card>
      <template #header>
        <el-button type="text" @click="goBack"><el-icon><ArrowLeft /></el-icon> 返回列表</el-button>
      </template>
      
      <div v-if="loading" class="loading">加载中...</div>
      
      <div v-else class="detail-content">
        <h1 class="repair-title">{{ repair.title }}</h1>
        
        <div class="repair-meta">
          <el-tag :type="getStatusType(repair.status)">{{ getStatusText(repair.status) }}</el-tag>
          <span><el-icon><User /></el-icon> 报修人: {{ repair.userName }}</span>
          <span><el-icon><Clock /></el-icon> 创建时间: {{ formatDate(repair.createTime) }}</span>
        </div>
        
        <el-divider />
        
        <div class="repair-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="报修类型">
              <el-tag>{{ getTypeText(repair.repairType) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="房间号">{{ repair.roomNo || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="紧急程度">
              <el-tag v-if="repair.urgencyLevel === 'emergency'" type="danger">紧急</el-tag>
              <el-tag v-else-if="repair.urgencyLevel === 'low'" type="info">不急</el-tag>
              <span v-else>一般</span>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ repair.contactPhone || repair.phone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="处理人">{{ repair.handlerName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="处理时间">{{ formatDate(repair.handleTime) || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <el-divider content-position="left">问题描述</el-divider>
        
        <div class="repair-body">
          <p>{{ repair.problemDesc }}</p>
        </div>
        
        <div v-if="repair.handleResult || repair.handleNote" class="handle-section">
          <el-divider content-position="left">处理信息</el-divider>
          <div v-if="repair.handleNote" class="note-section">
            <h4>处理说明：</h4>
            <p>{{ repair.handleNote }}</p>
          </div>
          <div v-if="repair.handleResult" class="result-section">
            <h4>处理结果：</h4>
            <p>{{ repair.handleResult }}</p>
          </div>
        </div>
        
        <el-divider />
        
        <div class="action-section">
          <el-button v-if="repair.status === 'pending'" type="primary" size="large">
            等待派单
          </el-button>
          <el-button v-else-if="repair.status === 'processing'" type="warning" size="large">
            处理中
          </el-button>
          <el-button v-else-if="repair.status === 'completed'" type="success" size="large">
            已完成
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const repair = ref({
  id: route.params.id,
  title: '报修详情',
  status: 'pending',
  userName: '用户',
  createTime: new Date().toISOString(),
  repairType: 'water',
  roomNo: '',
  urgencyLevel: 'normal',
  contactPhone: '',
  problemDesc: '问题描述'
})

const formatDate = (date) => {
  if (!date) return ''
  return date.substring(0, 16).replace('T', ' ')
}

const getTypeText = (type) => {
  const texts = {
    'water': '水电维修',
    'plumbing': '管道维修',
    'electrical': '电器维修',
    'facility': '公共设施'
  }
  return texts[type] || type
}

const getStatusType = (status) => {
  const types = {
    'pending': 'warning',
    'assigned': 'primary',
    'processing': 'danger',
    'completed': 'success',
    'closed': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'pending': '待处理',
    'assigned': '已派单',
    'processing': '处理中',
    'completed': '已完成',
    'closed': '已关闭'
  }
  return texts[status] || '未知'
}

const goBack = () => {
  router.go(-1)
}

onMounted(() => {
  loading.value = false
})
</script>

<style lang="scss" scoped>
.detail-container {
  .loading { text-align: center; padding: 40px; }
  
  .detail-content {
    .repair-title {
      text-align: center;
      margin-bottom: 20px;
      font-size: 24px;
      color: #333;
    }
    
    .repair-meta {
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
    
    .repair-info {
      margin-bottom: 20px;
    }
    
    .repair-body {
      font-size: 16px;
      line-height: 2;
      color: #333;
      white-space: pre-wrap;
    }
    
    .handle-section {
      .note-section, .result-section {
        h4 { margin-bottom: 10px; }
        p { line-height: 1.8; white-space: pre-wrap; }
      }
    }
    
    .action-section {
      text-align: center;
      padding: 20px 0;
    }
  }
}
</style>
