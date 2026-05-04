<template>
  <div class="admin-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.activityType" placeholder="全部类型" clearable>
            <el-option label="文体活动" value="culture" />
            <el-option label="公益活动" value="public" />
            <el-option label="学习培训" value="education" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="报名中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结束" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>活动管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增活动
          </el-button>
        </div>
      </template>
      
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="activityName" label="活动名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="activityType" label="类型" width="100">
          <template #default="{ row }">
            {{ getTypeText(row.activityType) }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="活动地点" min-width="120" show-overflow-tooltip />
        <el-table-column prop="maxParticipants" label="最大人数" width="100" />
        <el-table-column prop="currentParticipants" label="已报名" width="90" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small">编辑</el-button>
            <el-button type="danger" link size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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

const loading = ref(false)
const list = ref([])
const total = ref(0)

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: '',
  activityType: '',
  status: undefined
})

const formatDate = (date) => {
  if (!date) return ''
  return date.substring(0, 16).replace('T', ' ')
}

const getTypeText = (type) => {
  const texts = {
    'culture': '文体活动',
    'public': '公益活动',
    'education': '学习培训',
    'other': '其他'
  }
  return texts[type] || type
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '报名中', 2: '进行中', 3: '已结束', 4: '已取消' }
  return texts[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { searchForm.current = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.activityType = ''; searchForm.status = undefined; fetchData() }
const handleSizeChange = (size) => { searchForm.size = size; fetchData() }
const handleCurrentChange = (current) => { searchForm.current = current; fetchData() }
const handleAdd = () => {}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.admin-page {
  .search-card { margin-bottom: 20px; }
  
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .pagination { margin-top: 20px; text-align: right; }
  }
}
</style>
