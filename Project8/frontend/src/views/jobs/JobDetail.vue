<template>
  <div class="detail-page container">
    <el-page-header @back="$router.back()" content="返回列表" />
    
    <div class="detail-content mt-20" v-loading="loading">
      <div class="detail-main">
        <div class="detail-card">
          <div class="job-header">
            <div class="job-title-row">
              <div>
                <el-tag v-if="job.is_hot" type="danger" effect="dark" size="small" class="mr-10">热门</el-tag>
                <el-tag v-if="job.is_recommended" type="primary" effect="dark" size="small" class="mr-10">推荐</el-tag>
                <h1 class="job-title">{{ job.title }}</h1>
              </div>
              <div class="job-salary">{{ formatSalary(job) }}</div>
            </div>
            
            <div class="job-meta-row">
              <span class="meta-item">
                <el-icon><Location /></el-icon>
                {{ job.location }}{{ job.location_detail ? ` - ${job.location_detail}` : '' }}
              </span>
              <span class="meta-item">
                <el-icon><Clock /></el-icon>
                {{ job.work_time }}
              </span>
              <span class="meta-item" v-if="job.category?.name">
                <el-icon><Collection /></el-icon>
                {{ job.category.name }}
              </span>
              <span class="meta-item">
                <el-icon><View /></el-icon>
                {{ job.view_count }} 次浏览
              </span>
            </div>
          </div>
          
          <div class="job-content">
            <h3 class="section-title">岗位描述</h3>
            <div class="section-content">{{ job.description || '暂无描述' }}</div>
          </div>
          
          <div class="job-requirements" v-if="job.requirements">
            <h3 class="section-title">岗位要求</h3>
            <div class="section-content">{{ job.requirements }}</div>
          </div>
          
          <div class="job-benefits" v-if="job.benefits">
            <h3 class="section-title">福利待遇</h3>
            <div class="section-content">{{ job.benefits }}</div>
          </div>
          
          <div class="job-work-info">
            <h3 class="section-title">工作信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="工作时间">{{ job.work_time }}</el-descriptions-item>
              <el-descriptions-item label="工作天数">{{ job.work_days || '面议' }}</el-descriptions-item>
              <el-descriptions-item label="开始日期">
                {{ job.start_date ? formatDate(job.start_date) : '立即' }}
              </el-descriptions-item>
              <el-descriptions-item label="结束日期">
                {{ job.end_date ? formatDate(job.end_date) : '长期' }}
              </el-descriptions-item>
              <el-descriptions-item label="联系人">{{ job.contact_person || '面议' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ job.contact_phone || '面议' }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
        
        <div class="detail-card" v-if="reviews.length > 0">
          <h3 class="section-title">用户评价 ({{ reviewStats.total }})</h3>
          <div class="review-stats" v-if="reviewStats.total > 0">
            <div class="avg-rating">
              <span class="rating-value">{{ reviewStats.avg_rating }}</span>
              <el-rate v-model="reviewStats.avg_rating" disabled text-color="#ff9900" />
            </div>
            <div class="rating-distribution">
              <div v-for="(count, rating) in reviewStats.rating_distribution" :key="rating">
                <span>{{ rating }}星</span>
                <el-progress :percentage="reviewStats.total > 0 ? (count / reviewStats.total) * 100 : 0" :show-text="false" />
                <span>{{ count }}</span>
              </div>
            </div>
          </div>
          
          <div class="review-list">
            <div v-for="review in reviews" :key="review.id" class="review-item">
              <div class="review-header">
                <el-avatar :size="40">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <div class="review-user-info">
                  <div class="username">{{ review.is_anonymous ? '匿名用户' : (review.student?.username || '用户') }}</div>
                  <div class="review-meta">
                    <el-rate v-model="review.rating" disabled size="small" />
                    <span class="ml-10">{{ formatDate(review.created_at) }}</span>
                  </div>
                </div>
              </div>
              <div class="review-content">{{ review.content }}</div>
              <div class="review-reply" v-if="review.reply">
                <div class="reply-label">企业回复:</div>
                <div class="reply-content">{{ review.reply }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="detail-sidebar">
        <div class="sidebar-card">
          <div class="action-btns" v-if="userStore.userRole === 'student'">
            <el-button
              type="primary"
              size="large"
              class="apply-btn"
              :loading="applying"
              @click="handleApply"
            >
              <el-icon class="mr-5"><EditPen /></el-icon>
              立即申请
            </el-button>
            <el-button
              :type="isFavorite ? 'danger' : 'default'"
              size="large"
              class="favorite-btn"
              @click="handleToggleFavorite"
            >
              <el-icon><Star :fill="isFavorite ? '#f56c6c' : '#c0c4cc'" /></el-icon>
              {{ isFavorite ? '已收藏' : '收藏岗位' }}
            </el-button>
          </div>
          
          <div class="action-btns" v-else-if="!userStore.isLoggedIn">
            <el-button
              type="primary"
              size="large"
              class="apply-btn"
              @click="$router.push('/login')"
            >
              登录后申请
            </el-button>
          </div>
        </div>
        
        <div class="sidebar-card">
          <div class="company-info">
            <div class="company-avatar">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="company-detail">
              <div class="company-name">{{ job.company?.company_name || '未知企业' }}</div>
              <div class="company-desc text-ellipsis">{{ job.company?.company_desc || '暂无简介' }}</div>
            </div>
          </div>
          
          <el-divider />
          
          <div class="stats-info">
            <div class="stat-item">
              <div class="stat-value">{{ job.view_count }}</div>
              <div class="stat-label">浏览次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ job.application_count }}</div>
              <div class="stat-label">申请人数</div>
            </div>
          </div>
        </div>
        
        <div class="sidebar-card" v-if="similarJobs.length > 0">
          <h4 class="sidebar-title">相似岗位</h4>
          <div class="similar-jobs">
            <div
              v-for="similarJob in similarJobs"
              :key="similarJob.id"
              class="similar-job-item"
              @click="$router.push(`/jobs/${similarJob.id}`)"
            >
              <div class="similar-job-title text-ellipsis">{{ similarJob.title }}</div>
              <div class="similar-job-info">
                <span class="price-text">{{ formatSalary(similarJob) }}</span>
                <span class="ml-10">{{ similarJob.location }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="applyDialogVisible" title="申请兼职" width="500px">
      <el-form :model="applyForm" :rules="applyRules" label-width="80px" ref="applyFormRef">
        <el-form-item label="姓名" prop="real_name">
          <el-input v-model="applyForm.real_name" placeholder="请输入您的真实姓名" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="applyForm.email" placeholder="请输入电子邮箱" />
        </el-form-item>
        <el-form-item label="留言">
          <el-input
            v-model="applyForm.message"
            type="textarea"
            :rows="3"
            placeholder="可以写一些自我介绍或求职意向（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="applying" @click="submitApplication">确认申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import api from '@/api'
import { useUserStore } from '@/stores/user'
import {
  Location,
  Clock,
  Collection,
  View,
  UserFilled,
  Star,
  EditPen,
  OfficeBuilding
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const applying = ref(false)
const job = ref({})
const isFavorite = ref(false)
const applyDialogVisible = ref(false)
const applyFormRef = ref(null)
const reviews = ref([])
const similarJobs = ref([])
const reviewStats = ref({
  total: 0,
  avg_rating: 0,
  rating_distribution: {}
})

const applyForm = reactive({
  real_name: '',
  phone: '',
  email: '',
  message: ''
})

const applyRules = {
  real_name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const formatSalary = (jobItem) => {
  if (!jobItem) return ''
  const unitMap = {
    'hourly': '/小时',
    'daily': '/天',
    'monthly': '/月'
  }
  const unit = unitMap[jobItem.salary_type] || ''
  return `${jobItem.salary_min}-${jobItem.salary_max} ${jobItem.salary_unit}${unit}`
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

const loadJob = async () => {
  loading.value = true
  try {
    const response = await api.job.getDetail(route.params.id)
    if (response.success) {
      job.value = response.data
      
      if (response.data.company) {
        applyForm.real_name = userStore.user?.real_name || ''
        applyForm.phone = userStore.user?.phone || ''
        applyForm.email = userStore.user?.email || ''
      }
    }
  } catch (error) {
    console.error('加载岗位详情失败:', error)
  } finally {
    loading.value = false
  }
}

const checkFavorite = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const response = await api.favorite.check(route.params.id)
    if (response.success) {
      isFavorite.value = response.data.is_favorite
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

const loadReviews = async () => {
  try {
    const [statsRes, reviewsRes] = await Promise.all([
      api.review.getStats(route.params.id),
      api.review.getList({ job_id: route.params.id, page: 1, per_page: 5 })
    ])
    
    if (statsRes.success) {
      reviewStats.value = statsRes.data
    }
    
    if (reviewsRes.success) {
      reviews.value = reviewsRes.data.items || []
    }
  } catch (error) {
    console.error('加载评价失败:', error)
  }
}

const loadSimilarJobs = async () => {
  try {
    const params = {
      page: 1,
      per_page: 5
    }
    if (job.value.category_id) {
      params.category_id = job.value.category_id
    }
    
    const response = await api.job.getList(params)
    if (response.success) {
      similarJobs.value = (response.data.items || []).filter(
        item => item.id !== Number(route.params.id)
      ).slice(0, 4)
    }
  } catch (error) {
    console.error('加载相似岗位失败:', error)
  }
}

const handleApply = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  
  if (userStore.userRole !== 'student') {
    ElMessage.warning('只有学生用户可以申请岗位')
    return
  }
  
  applyDialogVisible.value = true
}

const submitApplication = async () => {
  const valid = await applyFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  applying.value = true
  try {
    const response = await api.application.create({
      job_id: route.params.id,
      ...applyForm
    })
    
    if (response.success) {
      ElMessage.success('申请成功')
      applyDialogVisible.value = false
      job.value.application_count += 1
    } else {
      ElMessage.error(response.message || '申请失败')
    }
  } catch (error) {
    console.error('申请失败:', error)
  } finally {
    applying.value = false
  }
}

const handleToggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  
  try {
    const response = await api.favorite.toggle(route.params.id)
    if (response.success) {
      isFavorite.value = response.data.is_favorite
      ElMessage.success(isFavorite.value ? '已收藏' : '已取消收藏')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
  }
}

onMounted(() => {
  loadJob().then(() => {
    loadSimilarJobs()
  })
  checkFavorite()
  loadReviews()
})
</script>

<style scoped>
.review-stats {
  display: flex;
  gap: 40px;
  margin-bottom: 20px;
  
  .avg-rating {
    text-align: center;
    
    .rating-value {
      font-size: 36px;
      font-weight: bold;
      color: #ff9900;
      margin-right: 10px;
    }
  }
  
  .rating-distribution {
    flex: 1;
    
    > div {
      display: flex;
      align-items: center;
      margin-bottom: 8px;
      
      > span:first-child {
        width: 40px;
        font-size: 12px;
      }
      
      > span:last-child {
        width: 30px;
        text-align: right;
        font-size: 12px;
      }
      
      .el-progress {
        flex: 1;
        margin: 0 10px;
      }
    }
  }
}

.review-item {
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
  
  &:last-child {
    border-bottom: none;
  }
  
  .review-header {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
    
    .review-user-info {
      margin-left: 12px;
      
      .username {
        font-weight: bold;
        margin-bottom: 4px;
      }
      
      .review-meta {
        display: flex;
        align-items: center;
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  .review-content {
    color: #606266;
    line-height: 1.8;
  }
  
  .review-reply {
    margin-top: 12px;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;
    
    .reply-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 4px;
    }
    
    .reply-content {
      color: #606266;
      line-height: 1.6;
    }
  }
}

.sidebar-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.similar-jobs {
  .similar-job-item {
    padding: 10px 0;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    
    &:last-child {
      border-bottom: none;
    }
    
    &:hover {
      .similar-job-title {
        color: #409eff;
      }
    }
    
    .similar-job-title {
      font-size: 14px;
      margin-bottom: 5px;
      transition: color 0.3s;
    }
    
    .similar-job-info {
      font-size: 12px;
      color: #909399;
    }
  }
}
</style>
