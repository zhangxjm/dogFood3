<template>
  <div class="my-applications-page container">
    <div class="page-header">
      <h1 class="page-title">我的申请</h1>
      
      <el-radio-group v-model="filterStatus" size="small" @change="loadApplications">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="pending">待审核</el-radio-button>
        <el-radio-button label="reviewing">审核中</el-radio-button>
        <el-radio-button label="accepted">已录用</el-radio-button>
        <el-radio-button label="working">工作中</el-radio-button>
        <el-radio-button label="completed">已完成</el-radio-button>
        <el-radio-button label="rejected">已拒绝</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="card" v-loading="loading">
      <el-empty v-if="applications.length === 0 && !loading" description="暂无申请记录">
        <template #action>
          <el-button type="primary" @click="$router.push('/jobs')">去申请岗位</el-button>
        </template>
      </el-empty>
      
      <div v-else class="application-list">
        <div
          v-for="app in applications"
          :key="app.id"
          class="application-card"
        >
          <div class="application-header">
            <div class="job-info" @click="$router.push(`/jobs/${app.job_id}`)">
              <h4 class="job-title">{{ app.job?.title || '岗位已删除' }}</h4>
              <div class="job-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ app.job?.location || '未知' }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ app.job?.work_time || '未知' }}
                </span>
              </div>
            </div>
            <div class="status-info">
              <el-tag :type="getStatusType(app.status)" size="large">
                {{ getStatusText(app.status) }}
              </el-tag>
            </div>
          </div>
          
          <el-divider class="divider" />
          
          <div class="application-content">
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">申请时间:</span>
                <span class="info-value">{{ formatDate(app.created_at) }}</span>
              </div>
              <div class="info-item" v-if="app.company?.company_name">
                <span class="info-label">企业:</span>
                <span class="info-value">{{ app.company.company_name }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">薪资:</span>
                <span class="info-value price-text">{{ formatSalary(app.job) }}</span>
              </div>
            </div>
            
            <div class="action-btns" v-if="app.status === 'working' || app.status === 'completed'">
              <el-button
                v-if="app.status === 'working'"
                type="primary"
                size="small"
                :loading="updatingId === app.id"
                @click="handleComplete(app)"
              >
                确认完工
              </el-button>
              <el-button
                v-if="app.status === 'completed' && !app.has_review"
                type="success"
                size="small"
                @click="showReviewDialog(app)"
              >
                评价
              </el-button>
              <el-button
                v-if="app.status === 'completed' && app.has_review"
                type="info"
                size="small"
                disabled
              >
                已评价
              </el-button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.per_page"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadApplications"
          @current-change="loadApplications"
        />
      </div>
    </div>
    
    <el-dialog v-model="reviewDialogVisible" title="评价兼职" width="500px">
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="80px">
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="reviewForm.rating" :max="5" show-score />
        </el-form-item>
        <el-form-item label="评价" prop="content">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您的兼职体验..."
          />
        </el-form-item>
        <el-form-item label="匿名">
          <el-switch v-model="reviewForm.is_anonymous" />
          <span class="ml-10 text-sm text-gray">开启后将隐藏您的个人信息</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingReview" @click="submitReview">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import api from '@/api'
import { Location, Clock } from '@element-plus/icons-vue'

const loading = ref(false)
const updatingId = ref(null)
const filterStatus = ref('')
const applications = ref([])
const reviewDialogVisible = ref(false)
const reviewFormRef = ref(null)
const submittingReview = ref(false)
const currentApplication = ref(null)

const pagination = ref({
  page: 1,
  per_page: 10,
  total: 0
})

const reviewForm = reactive({
  rating: 5,
  content: '',
  is_anonymous: false
})

const reviewRules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字', trigger: 'blur' }
  ]
}

const statusMap = {
  'pending': { text: '待审核', type: 'warning' },
  'reviewing': { text: '审核中', type: 'info' },
  'accepted': { text: '已录用', type: 'success' },
  'rejected': { text: '已拒绝', type: 'danger' },
  'working': { text: '工作中', type: 'primary' },
  'completed': { text: '已完成', type: 'success' },
  'cancelled': { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const formatSalary = (job) => {
  if (!job) return ''
  const unitMap = {
    'hourly': '/小时',
    'daily': '/天',
    'monthly': '/月'
  }
  const unit = unitMap[job.salary_type] || ''
  return `${job.salary_min}-${job.salary_max} ${job.salary_unit}${unit}`
}

const loadApplications = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      per_page: pagination.value.per_page
    }
    
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    
    const response = await api.application.getMyList(params)
    
    if (response.success) {
      applications.value = response.data.items || []
      pagination.value.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载申请列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleComplete = async (app) => {
  try {
    await ElMessageBox.confirm('确定已完成兼职工作吗？', '确认完工', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    updatingId.value = app.id
    const response = await api.application.updateStatus(app.id, 'completed')
    
    if (response.success) {
      ElMessage.success('已确认完工')
      loadApplications()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认完工失败:', error)
    }
  } finally {
    updatingId.value = null
  }
}

const showReviewDialog = (app) => {
  currentApplication.value = app
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.is_anonymous = false
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  const valid = await reviewFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  submittingReview.value = true
  try {
    const response = await api.review.create({
      job_id: currentApplication.value.job_id,
      application_id: currentApplication.value.id,
      ...reviewForm
    })
    
    if (response.success) {
      ElMessage.success('评价提交成功')
      reviewDialogVisible.value = false
      loadApplications()
    } else {
      ElMessage.error(response.message || '提交失败')
    }
  } catch (error) {
    console.error('提交评价失败:', error)
  } finally {
    submittingReview.value = false
  }
}

onMounted(() => {
  loadApplications()
})
</script>

<style scoped>
.my-applications-page {
  min-height: calc(100vh - 60px - 200px);
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 16px;
  }
}

.application-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.application-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  
  .job-info {
    cursor: pointer;
    
    .job-title {
      font-size: 18px;
      font-weight: bold;
      margin-bottom: 8px;
      color: #303133;
      
      &:hover {
        color: #409eff;
      }
    }
    
    .job-meta {
      display: flex;
      gap: 16px;
      color: #909399;
      font-size: 14px;
      
      .meta-item {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

.divider {
  margin: 0;
}

.application-content {
  padding: 16px;
  background-color: #fafafa;
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 12px;
    margin-bottom: 16px;
    
    .info-item {
      display: flex;
      align-items: center;
      
      .info-label {
        color: #909399;
        font-size: 14px;
        margin-right: 8px;
      }
      
      .info-value {
        font-size: 14px;
        color: #303133;
        
        &.price-text {
          font-weight: bold;
          color: #f56c6c;
        }
      }
    }
  }
  
  .action-btns {
    display: flex;
    gap: 8px;
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
