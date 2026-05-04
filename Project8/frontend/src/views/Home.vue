<template>
  <div class="home-page">
    <div class="home-banner">
      <div class="container">
        <h1 class="banner-title">校园兼职招聘系统</h1>
        <p class="banner-subtitle">为大学生提供优质、可靠的兼职岗位</p>
        <div class="search-bar">
          <el-input 
            v-model="searchKeyword" 
            class="search-input" 
            placeholder="搜索岗位名称、地点..."
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
            搜索
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="container">
      <section class="home-section">
        <div class="section-header">
          <h2 class="section-title">热门分类</h2>
          <span class="section-more" @click="$router.push('/jobs')">查看更多 ></span>
        </div>
        
        <div class="category-list">
          <div 
            v-for="category in categories" 
            :key="category.id" 
            class="category-item"
            @click="handleCategoryClick(category)"
          >
            <div class="category-icon">{{ category.icon }}</div>
            <div class="category-name">{{ category.name }}</div>
            <div class="category-count">{{ category.job_count }} 个岗位</div>
          </div>
        </div>
      </section>
      
      <section class="home-section">
        <div class="section-header">
          <h2 class="section-title">热门推荐</h2>
          <span class="section-more" @click="$router.push('/hot-jobs')">查看更多 ></span>
        </div>
        
        <div class="job-list" v-loading="jobLoading">
          <div 
            v-for="job in hotJobs" 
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
        
        <el-empty v-if="hotJobs.length === 0 && !jobLoading" description="暂无热门岗位" />
      </section>
      
      <section class="home-section">
        <div class="section-header">
          <h2 class="section-title">最新兼职</h2>
          <span class="section-more" @click="$router.push('/jobs')">查看更多 ></span>
        </div>
        
        <div class="job-list" v-loading="latestLoading">
          <div 
            v-for="job in latestJobs" 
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
        
        <el-empty v-if="latestJobs.length === 0 && !latestLoading" description="暂无最新岗位" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import {
  Search,
  Location,
  Clock,
  Collection,
  OfficeBuilding
} from '@element-plus/icons-vue'

const router = useRouter()
const searchKeyword = ref('')
const categories = ref([])
const hotJobs = ref([])
const latestJobs = ref([])
const jobLoading = ref(false)
const latestLoading = ref(false)

const formatSalary = (job) => {
  const unitMap = {
    'hourly': '/小时',
    'daily': '/天',
    'monthly': '/月'
  }
  const unit = unitMap[job.salary_type] || ''
  return `${job.salary_min}-${job.salary_max} ${job.salary_unit}${unit}`
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/jobs', query: { keyword: searchKeyword.value } })
  }
}

const handleCategoryClick = (category) => {
  router.push({ path: '/jobs', query: { category_id: category.id } })
}

const handleJobClick = (job) => {
  router.push(`/jobs/${job.id}`)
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

const loadHotJobs = async () => {
  jobLoading.value = true
  try {
    const response = await api.job.getHot({ limit: 4 })
    if (response.success) {
      hotJobs.value = response.data.items || response.data || []
    }
  } catch (error) {
    console.error('加载热门岗位失败:', error)
  } finally {
    jobLoading.value = false
  }
}

const loadLatestJobs = async () => {
  latestLoading.value = true
  try {
    const response = await api.job.getList({ page: 1, per_page: 4 })
    if (response.success) {
      latestJobs.value = response.data.items || []
    }
  } catch (error) {
    console.error('加载最新岗位失败:', error)
  } finally {
    latestLoading.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadHotJobs()
  loadLatestJobs()
})
</script>

<style scoped>
.home-page {
  min-height: calc(100vh - 60px - 200px);
}
</style>
