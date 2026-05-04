<template>
  <div class="job-list-page container">
    <div class="page-header">
      <h1 class="page-title">兼职岗位列表</h1>
    </div>
    
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" size="large">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索岗位名称、地点..."
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="分类">
          <el-select
            v-model="searchForm.category_id"
            placeholder="请选择分类"
            clearable
            style="width: 160px"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="地点">
          <el-input
            v-model="searchForm.location"
            placeholder="工作地点"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="薪资类型">
          <el-select
            v-model="searchForm.salary_type"
            placeholder="请选择"
            clearable
            style="width: 120px"
          >
            <el-option label="时薪" value="hourly" />
            <el-option label="日薪" value="daily" />
            <el-option label="月薪" value="monthly" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="job-list" v-loading="loading">
      <div
        v-for="job in jobList"
        :key="job.id"
        class="job-card"
        @click="handleJobClick(job)"
      >
        <div class="job-title">
          <span class="text-ellipsis" style="max-width: 400px;">
            <el-tag v-if="job.is_hot" type="danger" effect="dark" size="small" class="mr-10">热门</el-tag>
            <el-tag v-if="job.is_recommended" type="primary" effect="dark" size="small" class="mr-10">推荐</el-tag>
            {{ job.title }}
          </span>
          <span class="job-salary">{{ formatSalary(job) }}</span>
        </div>
        
        <div class="job-meta">
          <span class="meta-item">
            <el-icon><Location /></el-icon>
            {{ job.location }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ job.work_time }}
          </span>
          <span class="meta-item" v-if="job.category?.name">
            <el-icon><Collection /></el-icon>
            {{ job.category.name }}
          </span>
        </div>
        
        <div class="job-footer">
          <div class="company-info">
            <div class="company-avatar">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="company-name">{{ job.company?.company_name || '未知企业' }}</div>
          </div>
          <div style="color: #909399; font-size: 12px;">
            浏览 {{ job.view_count }} | 申请 {{ job.application_count }}
          </div>
        </div>
      </div>
    </div>
    
    <el-empty v-if="jobList.length === 0 && !loading" description="暂无岗位" />
    
    <div class="pagination-wrapper" v-if="pagination.total > 0">
      <el-pagination
        v-model:current-page="pagination.current_page"
        v-model:page-size="pagination.per_page"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadJobs"
        @current-change="loadJobs"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/api'
import {
  Search,
  Location,
  Clock,
  Collection,
  OfficeBuilding
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const categories = ref([])
const jobList = ref([])

const searchForm = reactive({
  keyword: '',
  category_id: null,
  location: '',
  salary_type: null
})

const pagination = reactive({
  current_page: 1,
  per_page: 10,
  total: 0
})

const formatSalary = (job) => {
  const unitMap = {
    'hourly': '/小时',
    'daily': '/天',
    'monthly': '/月'
  }
  const unit = unitMap[job.salary_type] || ''
  return `${job.salary_min}-${job.salary_max} ${job.salary_unit}${unit}`
}

const handleJobClick = (job) => {
  router.push(`/jobs/${job.id}`)
}

const handleSearch = () => {
  pagination.current_page = 1
  loadJobs()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.category_id = null
  searchForm.location = ''
  searchForm.salary_type = null
  pagination.current_page = 1
  loadJobs()
}

const loadCategories = async () => {
  try {
    const response = await api.category.getAll({ all: true })
    if (response.success) {
      categories.value = response.data.items || response.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadJobs = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.current_page,
      per_page: pagination.per_page,
      ...searchForm
    }
    
    if (!params.keyword) delete params.keyword
    if (!params.category_id) delete params.category_id
    if (!params.location) delete params.location
    if (!params.salary_type) delete params.salary_type
    
    const response = await api.job.getList(params)
    if (response.success) {
      jobList.value = response.data.items || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCategories()
  
  if (route.query.keyword) {
    searchForm.keyword = route.query.keyword
  }
  if (route.query.category_id) {
    searchForm.category_id = Number(route.query.category_id)
  }
  
  loadJobs()
})

watch(
  () => route.query,
  (query) => {
    if (query.keyword) {
      searchForm.keyword = query.keyword
    }
    if (query.category_id) {
      searchForm.category_id = Number(query.category_id)
    }
    pagination.current_page = 1
    loadJobs()
  },
  { immediate: false }
)
</script>

<style scoped>
.job-list-page {
  min-height: calc(100vh - 60px - 200px);
}
</style>
