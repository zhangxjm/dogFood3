<template>
  <div class="favorites-page container">
    <div class="page-header">
      <h1 class="page-title">我的收藏</h1>
    </div>
    
    <div class="card" v-loading="loading">
      <el-empty v-if="favorites.length === 0 && !loading" description="暂无收藏的岗位">
        <template #action>
          <el-button type="primary" @click="$router.push('/jobs')">去看看</el-button>
        </template>
      </el-empty>
      
      <div v-else class="job-list">
        <div
          v-for="(favorite, index) in favorites"
          :key="favorite.id"
          class="job-card"
        >
          <div class="job-card-header" @click="$router.push(`/jobs/${favorite.job.id}`)">
            <div class="job-left">
              <div class="job-title-row">
                <el-tag v-if="favorite.job.is_hot" type="danger" effect="dark" size="small" class="mr-10">热门</el-tag>
                <el-tag v-if="favorite.job.is_recommended" type="primary" effect="dark" size="small" class="mr-10">推荐</el-tag>
                <span class="job-title">{{ favorite.job.title }}</span>
              </div>
              <div class="job-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ favorite.job.location }}
                </span>
                <span class="meta-item" v-if="favorite.job.category?.name">
                  <el-icon><Collection /></el-icon>
                  {{ favorite.job.category.name }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ favorite.job.work_time }}
                </span>
              </div>
            </div>
            <div class="job-right">
              <div class="price-text">{{ formatSalary(favorite.job) }}</div>
              <div class="view-count">{{ favorite.job.view_count }} 次浏览</div>
            </div>
          </div>
          
          <div class="job-card-footer">
            <span class="company-name" v-if="favorite.job.company?.company_name">
              <el-icon><OfficeBuilding /></el-icon>
              {{ favorite.job.company.company_name }}
            </span>
            <div class="action-btns">
              <el-button size="small" type="primary" @click="$router.push(`/jobs/${favorite.job.id}`)">
                查看详情
              </el-button>
              <el-button size="small" type="danger" :loading="deletingId === favorite.id" @click="handleRemove(favorite)">
                取消收藏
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
          @size-change="loadFavorites"
          @current-change="loadFavorites"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'
import {
  Location,
  Collection,
  Clock,
  OfficeBuilding
} from '@element-plus/icons-vue'

const loading = ref(false)
const deletingId = ref(null)
const favorites = ref([])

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

const loadFavorites = async () => {
  loading.value = true
  try {
    const response = await api.favorite.getList({
      page: pagination.value.page,
      per_page: pagination.value.per_page
    })
    
    if (response.success) {
      favorites.value = response.data.items || []
      pagination.value.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleRemove = async (favorite) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏该岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    deletingId.value = favorite.id
    const response = await api.favorite.delete(favorite.job_id)
    
    if (response.success) {
      ElMessage.success('已取消收藏')
      loadFavorites()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
    }
  } finally {
    deletingId.value = null
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorites-page {
  min-height: calc(100vh - 60px - 200px);
}

.job-card {
  margin-bottom: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  transition: box-shadow 0.3s;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
}

.job-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  cursor: pointer;
  
  .job-left {
    flex: 1;
    
    .job-title-row {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      
      .job-title {
        font-size: 18px;
        font-weight: bold;
        color: #303133;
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
  
  .job-right {
    text-align: right;
    
    .price-text {
      font-size: 20px;
      font-weight: bold;
      color: #f56c6c;
      margin-bottom: 4px;
    }
    
    .view-count {
      font-size: 12px;
      color: #909399;
    }
  }
}

.job-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background-color: #fafafa;
  border-top: 1px solid #ebeef5;
  
  .company-name {
    display: flex;
    align-items: center;
    gap: 4px;
    color: #606266;
    font-size: 14px;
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
