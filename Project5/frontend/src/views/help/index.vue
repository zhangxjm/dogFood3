<template>
  <div class="help-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.helpType" placeholder="全部类型" clearable>
            <el-option label="日常代劳" value="daily" />
            <el-option label="陪护照顾" value="care" />
            <el-option label="学习辅导" value="study" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="已发布" value="published" />
            <el-option label="帮助中" value="helping" />
            <el-option label="已完成" value="completed" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="action-bar">
      <el-button type="primary" @click="goPublish">
        <el-icon><Plus /></el-icon> 发布求助
      </el-button>
    </div>

    <el-card class="list-card">
      <el-empty v-if="loading && total === 0" description="暂无求助信息" />
      <div v-else class="help-list">
        <div v-for="item in list" :key="item.id" class="help-item" @click="viewDetail(item.id)">
          <div class="help-header">
            <h3 class="help-title">{{ item.title }}</h3>
            <el-tag :type="getStatusType(item.status)">{{ getStatusText(item.status) }}</el-tag>
          </div>
          <p class="help-content">{{ item.content?.substring(0, 150) }}...</p>
          <div class="help-footer">
            <span><el-icon><User /></el-icon> {{ item.userName }}</span>
            <span><el-icon><Phone /></el-icon> {{ item.phone }}</span>
            <span v-if="item.reward"><el-icon><Money /></el-icon> {{ item.reward }}</span>
            <span><el-icon><Clock /></el-icon> {{ formatDate(item.createTime) }}</span>
          </div>
          <div v-if="item.helperName" class="helper-info">
            <el-tag type="success">正在被 {{ item.helperName }} 帮助中</el-tag>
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
import { getHelpPage } from '@/api/help'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: '',
  helpType: '',
  status: ''
})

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

const fetchData = async () => {
  loading.value = true
  try {
    const params = { current: searchForm.current, size: searchForm.size }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.helpType) params.helpType = searchForm.helpType
    if (searchForm.status) params.status = searchForm.status
    
    const res = await getHelpPage(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { searchForm.current = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.helpType = ''; searchForm.status = ''; fetchData() }
const handleSizeChange = (size) => { searchForm.size = size; fetchData() }
const handleCurrentChange = (current) => { searchForm.current = current; fetchData() }
const viewDetail = (id) => { router.push(`/help/${id}`) }
const goPublish = () => { router.push('/help/publish') }

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.help-container {
  .search-card { margin-bottom: 20px; }
  .action-bar { margin-bottom: 20px; }
  
  .list-card {
    .help-list {
      .help-item {
        padding: 20px;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;
        transition: background 0.3s;
        &:hover { background: #f9f9f9; }
        &:last-child { border: none; }
        
        .help-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 10px;
          
          .help-title {
            margin: 0;
            font-size: 18px;
            color: #333;
          }
        }
        
        .help-content {
          margin: 0 0 15px;
          color: #666;
          font-size: 14px;
          line-height: 1.6;
        }
        
        .help-footer {
          display: flex;
          gap: 20px;
          font-size: 13px;
          color: #999;
          
          span {
            display: flex;
            align-items: center;
            gap: 5px;
          }
        }
        
        .helper-info {
          margin-top: 10px;
        }
      }
    }
    .pagination { margin-top: 20px; text-align: right; }
  }
}
</style>
