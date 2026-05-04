<template>
  <div class="activity-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.activityType" placeholder="全部类型" clearable>
            <el-option label="文化娱乐" value="culture" />
            <el-option label="体育运动" value="sports" />
            <el-option label="志愿服务" value="volunteer" />
            <el-option label="节日活动" value="festival" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.activityStatus" placeholder="全部状态" clearable>
            <el-option label="已发布" value="published" />
            <el-option label="报名中" value="registration" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="finished" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <el-empty v-if="loading && total === 0" description="暂无活动" />
      <div v-else class="activity-list">
        <div v-for="item in list" :key="item.id" class="activity-item" @click="viewDetail(item.id)">
          <div class="activity-cover" v-if="item.coverImage">
            <el-image :src="item.coverImage" fit="cover" />
          </div>
          <div class="activity-content">
            <h3 class="activity-title">
              <el-tag v-if="item.isVolunteer === 1" type="success">志愿者活动</el-tag>
              {{ item.activityName }}
            </h3>
            <p class="activity-desc">{{ item.description?.substring(0, 100) }}...</p>
            <div class="activity-meta">
              <span><el-icon><Location /></el-icon> {{ item.activityLocation || '待定' }}</span>
              <span><el-icon><Calendar /></el-icon> {{ formatDate(item.startTime) }}</span>
              <span><el-icon><User /></el-icon> {{ item.currentParticipants || 0 }}/{{ item.maxParticipants || '不限' }}人</span>
            </div>
            <div class="activity-status">
              <el-tag :type="getStatusType(item.activityStatus)">{{ getStatusText(item.activityStatus) }}</el-tag>
            </div>
          </div>
        </div>
      </div>
      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="searchForm.current"
        :page-size="searchForm.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getActivityPage } from '@/api/activity'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: '',
  activityType: '',
  activityStatus: ''
})

const formatDate = (date) => {
  if (!date) return ''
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

const fetchData = async () => {
  loading.value = true
  try {
    const params = { current: searchForm.current, size: searchForm.size, status: 1 }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.activityType) params.activityType = searchForm.activityType
    if (searchForm.activityStatus) params.activityStatus = searchForm.activityStatus
    
    const res = await getActivityPage(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { searchForm.current = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.activityType = ''; searchForm.activityStatus = ''; fetchData() }
const handleSizeChange = (size) => { searchForm.size = size; fetchData() }
const handleCurrentChange = (current) => { searchForm.current = current; fetchData() }
const viewDetail = (id) => { router.push(`/activity/${id}`) }

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.activity-container {
  .search-card { margin-bottom: 20px; }
  .list-card {
    .activity-list {
      .activity-item {
        display: flex;
        padding: 20px;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;
        transition: background 0.3s;
        &:hover { background: #f9f9f9; }
        &:last-child { border: none; }
        
        .activity-cover {
          width: 200px;
          height: 150px;
          margin-right: 20px;
          flex-shrink: 0;
          border-radius: 8px;
          overflow: hidden;
          :deep(.el-image) { width: 100%; height: 100%; }
        }
        
        .activity-content {
          flex: 1;
          display: flex;
          flex-direction: column;
          
          .activity-title {
            margin: 0 0 10px;
            font-size: 18px;
            .el-tag { margin-right: 10px; }
          }
          
          .activity-desc {
            margin: 0 0 15px;
            color: #666;
            font-size: 14px;
            line-height: 1.6;
            flex: 1;
          }
          
          .activity-meta {
            display: flex;
            gap: 25px;
            font-size: 14px;
            color: #999;
            margin-bottom: 10px;
            
            span {
              display: flex;
              align-items: center;
              gap: 5px;
            }
          }
          
          .activity-status {
            .el-tag { font-size: 12px; }
          }
        }
      }
    }
    .pagination { margin-top: 20px; text-align: right; }
  }
}
</style>
