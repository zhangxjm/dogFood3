<template>
  <div class="repair-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.repairType" placeholder="全部类型" clearable>
            <el-option label="水电维修" value="water" />
            <el-option label="管道维修" value="plumbing" />
            <el-option label="电器维修" value="electrical" />
            <el-option label="公共设施" value="facility" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待处理" value="pending" />
            <el-option label="已派单" value="assigned" />
            <el-option label="处理中" value="processing" />
            <el-option label="已完成" value="completed" />
            <el-option label="已关闭" value="closed" />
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
          <span>报修列表</span>
          <el-button type="primary" @click="goAdd">
            <el-icon><Plus /></el-icon> 提交报修
          </el-button>
        </div>
      </template>
      
      <el-empty v-if="loading && total === 0" description="暂无报修记录" />
      <el-table v-else :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="报修标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="repairType" label="类型" width="100">
          <template #default="{ row }">
            {{ getTypeText(row.repairType) }}
          </template>
        </el-table-column>
        <el-table-column prop="roomNo" label="房间号" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="urgencyLevel" label="紧急程度" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.urgencyLevel === 'emergency'" type="danger">紧急</el-tag>
            <el-tag v-else-if="row.urgencyLevel === 'low'" type="info">不急</el-tag>
            <span v-else>一般</span>
          </template>
        </el-table-column>
        <el-table-column prop="handlerName" label="处理人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewDetail(row.id)">查看</el-button>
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
import { useRouter } from 'vue-router'
import { getRepairPage } from '@/api/repair'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: '',
  repairType: '',
  status: ''
})

const formatDate = (date) => {
  if (!date) return ''
  return date.substring(0, 16).replace('T', ' ')
}

const getTypeText = (type) => {
  const texts = {
    'water': '水电维修',
    'plumbing': '管道维修',
    'electrical': '电器维修',
    'facility': '公共设施'
  }
  return texts[type] || type
}

const getStatusType = (status) => {
  const types = {
    'pending': 'warning',
    'assigned': 'primary',
    'processing': 'danger',
    'completed': 'success',
    'closed': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'pending': '待处理',
    'assigned': '已派单',
    'processing': '处理中',
    'completed': '已完成',
    'closed': '已关闭'
  }
  return texts[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { current: searchForm.current, size: searchForm.size }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.repairType) params.repairType = searchForm.repairType
    if (searchForm.status) params.status = searchForm.status
    
    const res = await getRepairPage(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { searchForm.current = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.repairType = ''; searchForm.status = ''; fetchData() }
const handleSizeChange = (size) => { searchForm.size = size; fetchData() }
const handleCurrentChange = (current) => { searchForm.current = current; fetchData() }
const viewDetail = (id) => { router.push(`/repair/${id}`) }
const goAdd = () => {
  // 简化版本，实际应该跳转到报修提交页面
  router.push('/repair')
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.repair-container {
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
