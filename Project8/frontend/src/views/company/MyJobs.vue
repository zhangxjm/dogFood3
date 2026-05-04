<template>
  <div class="my-jobs-page container">
    <div class="page-header">
      <h1 class="page-title">我的岗位</h1>
      <el-button type="primary" @click="$router.push('/job-publish')">
        <el-icon class="mr-5"><Plus /></el-icon>
        发布新岗位
      </el-button>
    </div>
    
    <div class="card" v-loading="loading">
      <el-empty v-if="jobs.length === 0 && !loading" description="暂无发布的岗位">
        <template #action>
          <el-button type="primary" @click="$router.push('/job-publish')">去发布</el-button>
        </template>
      </el-empty>
      
      <div v-else class="job-list">
        <div
          v-for="job in jobs"
          :key="job.id"
          class="job-card"
        >
          <div class="job-header">
            <div class="job-main" @click="$router.push(`/jobs/${job.id}`)">
              <div class="job-title-row">
                <el-tag v-if="job.is_hot" type="danger" effect="dark" size="small" class="mr-10">热门</el-tag>
                <el-tag v-if="job.is_recommended" type="primary" effect="dark" size="small" class="mr-10">推荐</el-tag>
                <span class="job-title">{{ job.title }}</span>
              </div>
              <div class="job-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ job.location }}
                </span>
                <span class="meta-item" v-if="job.category?.name">
                  <el-icon><Collection /></el-icon>
                  {{ job.category.name }}
                </span>
                <span class="meta-item">
                  <el-icon><View /></el-icon>
                  {{ job.view_count }} 次浏览
                </span>
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ job.application_count }} 人申请
                </span>
              </div>
            </div>
            <div class="job-price">
              <div class="price-text">{{ formatSalary(job) }}</div>
            </div>
          </div>
          
          <el-divider class="divider" />
          
          <div class="job-footer">
            <div class="job-status">
              <el-tag :type="job.status === 'active' ? 'success' : 'info'">
                {{ job.status === 'active' ? '招聘中' : '已下架' }}
              </el-tag>
              <span class="create-time">发布于 {{ formatDate(job.created_at) }}</span>
            </div>
            <div class="action-btns">
              <el-button size="small" @click="$router.push(`/applications?job_id=${job.id}`)">
                查看申请
              </el-button>
              <el-button size="small" type="primary" @click="$router.push(`/job-edit/${job.id}`)">
                编辑
              </el-button>
              <el-button
                v-if="job.status === 'active'"
                size="small"
                :loading="updatingId === job.id"
                @click="handleToggleStatus(job)"
              >
                下架
              </el-button>
              <el-button
                v-else
                size="small"
                type="success"
                :loading="updatingId === job.id"
                @click="handleToggleStatus(job)"
              >
                上架
              </el-button>
              <el-button size="small" type="danger" @click="handleDelete(job)">
                删除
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
          @size-change="loadJobs"
          @current-change="loadJobs"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import api from '@/api'
import {
  Location,
  Collection,
  View,
  User,
  Plus,
  Briefcase
} from '@element-plus/icons-vue'

const loading = ref(false)
const updatingId = ref(null)
const jobs = ref([])

const pagination = ref({
  page: 1,
  per_page: 10,
  total: 0
})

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

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

const loadJobs = async () => {
  loading.value = true
  try {
    const response = await api.job.getMyList({
      page: pagination.value.page,
      per_page: pagination.value.per_page
    })
    
    if (response.success) {
      jobs.value = response.data.items || []
      pagination.value.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleToggleStatus = async (job) => {
  const newStatus = job.status === 'active' ? 'inactive' : 'active'
  const actionText = job.status === 'active' ? '下架' : '上架'
  
  try {
    updatingId.value = job.id
    const response = await api.job.update(job.id, { status: newStatus })
    
    if (response.success) {
      ElMessage.success(`已${actionText}`)
      loadJobs()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    updatingId.value = null
  }
}

const handleDelete = async (job) => {
  try {
    await ElMessageBox.confirm('确定要删除该岗位吗？此操作不可恢复。', '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await api.job.delete(job.id)
    if (response.success) {
      ElMessage.success('删除成功')
      loadJobs()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  loadJobs()
})
</script>

<style scoped>
.my-jobs-page {
  min-height: calc(100vh - 60px - 200px);
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }
}

.job-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: box-shadow 0.3s;
  
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
  
  &:last-child {
    margin-bottom: 0;
  }
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  
  .job-main {
    flex: 1;
    cursor: pointer;
    
    .job-title-row {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      
      .job-title {
        font-size: 18px;
        font-weight: bold;
        color: #303133;
        
        &:hover {
          color: #409eff;
        }
      }
    }
    
    .job-meta {
      display: flex;
      flex-wrap: wrap;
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
  
  .job-price {
    .price-text {
      font-size: 20px;
      font-weight: bold;
      color: #f56c6c;
    }
  }
}

.divider {
  margin: 0;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background-color: #fafafa;
  
  .job-status {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .create-time {
      font-size: 12px;
      color: #909399;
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
