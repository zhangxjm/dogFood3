<template>
  <div class="admin-page">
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
            <el-option label="已取消" value="cancelled" />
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
        <span>求助管理</span>
      </template>
      
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="求助标题" min-width="150" show-overflow-tooltip />
        <el-table-column prop="helpType" label="类型" width="100">
          <template #default="{ row }">
            {{ getTypeText(row.helpType) }}
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="发布人" width="100" />
        <el-table-column prop="location" label="地点" min-width="100" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small">查看</el-button>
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
  helpType: '',
  status: ''
})

const formatDate = (date) => {
  if (!date) return ''
  return date.substring(0, 16).replace('T', ' ')
}

const getTypeText = (type) => {
  const texts = { 'daily': '日常代劳', 'care': '陪护照顾', 'study': '学习辅导', 'other': '其他' }
  return texts[type] || type
}

const getStatusType = (status) => {
  const types = { 'published': 'primary', 'helping': 'warning', 'completed': 'success', 'cancelled': 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 'published': '已发布', 'helping': '帮助中', 'completed': '已完成', 'cancelled': '已取消' }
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
const handleReset = () => { searchForm.keyword = ''; searchForm.helpType = ''; searchForm.status = ''; fetchData() }
const handleSizeChange = (size) => { searchForm.size = size; fetchData() }
const handleCurrentChange = (current) => { searchForm.current = current; fetchData() }

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.admin-page {
  .search-card { margin-bottom: 20px; }
  .list-card { .pagination { margin-top: 20px; text-align: right; } }
}
</style>
