<template>
  <div class="applications-manage-page container">
    <div class="page-header">
      <h1 class="page-title">申请管理</h1>
      
      <div class="filter-actions">
        <el-select
          v-model="filterJobId"
          placeholder="选择岗位筛选"
          style="width: 200px;"
          clearable
          @change="loadApplications"
        >
          <el-option
            v-for="job in myJobs"
            :key="job.id"
            :label="job.title"
            :value="job.id"
          />
        </el-select>
        
        <el-radio-group v-model="filterStatus" size="small" @change="loadApplications" class="ml-20">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="pending">待审核</el-radio-button>
          <el-radio-button label="reviewing">审核中</el-radio-button>
          <el-radio-button label="accepted">已录用</el-radio-button>
          <el-radio-button label="working">工作中</el-radio-button>
          <el-radio-button label="completed">已完成</el-radio-button>
          <el-radio-button label="rejected">已拒绝</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    
    <div class="card" v-loading="loading">
      <el-empty v-if="applications.length === 0 && !loading" description="暂无申请记录" />
      
      <el-table
        v-else
        :data="applications"
        style="width: 100%;"
        v-loading="loading"
      >
        <el-table-column prop="job.title" label="申请岗位" min-width="180">
          <template #default="{ row }">
            <span class="link-text" @click="$router.push(`/jobs/${row.job_id}`)">
              {{ row.job?.title || '岗位已删除' }}
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="real_name" label="申请人" min-width="100" />
        
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        
        <el-table-column prop="email" label="邮箱" min-width="150" />
        
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="申请时间" min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" fixed="right" min-width="220">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending' || row.status === 'reviewing'"
              type="success"
              size="small"
              :loading="updatingId === row.id"
              @click="handleAccept(row)"
            >
              录用
            </el-button>
            <el-button
              v-if="row.status === 'pending' || row.status === 'reviewing'"
              type="danger"
              size="small"
              :loading="updatingId === row.id"
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
            <el-button
              v-if="row.status === 'accepted'"
              type="primary"
              size="small"
              :loading="updatingId === row.id"
              @click="handleStartWork(row)"
            >
              开始工作
            </el-button>
            <el-button
              v-if="row.status === 'working'"
              type="success"
              size="small"
              :loading="updatingId === row.id"
              @click="handleComplete(row)"
            >
              确认完成
            </el-button>
            <el-button
              size="small"
              @click="showDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.per_page"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadApplications"
          @current-change="loadApplications"
        />
      </div>
    </div>
    
    <el-dialog v-model="detailDialogVisible" title="申请详情" width="600px">
      <el-descriptions :column="1" border v-if="currentApplication">
        <el-descriptions-item label="申请岗位">
          <span class="link-text" @click="$router.push(`/jobs/${currentApplication.job_id}`)">
            {{ currentApplication.job?.title }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">
          {{ currentApplication.real_name }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ currentApplication.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="电子邮箱">
          {{ currentApplication.email }}
        </el-descriptions-item>
        <el-descriptions-item label="申请状态">
          <el-tag :type="getStatusType(currentApplication.status)">
            {{ getStatusText(currentApplication.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">
          {{ formatDate(currentApplication.created_at) }}
        </el-descriptions-item>
        <el-descriptions-item label="留言" v-if="currentApplication.message">
          {{ currentApplication.message }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import api from '@/api'

const route = useRoute()

const loading = ref(false)
const updatingId = ref(null)
const applications = ref([])
const myJobs = ref([])
const detailDialogVisible = ref(false)
const currentApplication = ref(null)

const filterStatus = ref('')
const filterJobId = ref(null)

const pagination = ref({
  page: 1,
  per_page: 10,
  total: 0
})

const statusMap = {
  'pending': { text: '待审核', type: 'warning' },
  'reviewing': { text: '审核中', type: 'info' },
  'accepted': { text: '已录用', type: 'success' },
  'rejected': { text: '已拒绝', type: 'danger' },
  'working': { text: '工作中', type: 'primary' },
  'completed': { text: '已完成', type: 'success' },
  'cancelled': { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const loadMyJobs = async () => {
  try {
    const response = await api.job.getMyList({ page: 1, per_page: 100 })
    if (response.success) {
      myJobs.value = response.data.items || []
    }
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  }
}

const loadApplications = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      per_page: pagination.value.per_page
    }
    
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    
    if (filterJobId.value) {
      params.job_id = filterJobId.value
    }
    
    const response = await api.application.getList(params)
    
    if (response.success) {
      applications.value = response.data.items || []
      pagination.value.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载申请列表失败:', error)
  } finally {
    loading.value = false
  }
}

const updateStatus = async (app, newStatus, actionText) => {
  try {
    await ElMessageBox.confirm(`确定要${actionText}吗？`, '确认操作', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    updatingId.value = app.id
    const response = await api.application.updateStatus(app.id, newStatus)
    
    if (response.success) {
      ElMessage.success(`已${actionText}`)
      loadApplications()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  } finally {
    updatingId.value = null
  }
}

const handleAccept = (app) => updateStatus(app, 'accepted', '录用')
const handleReject = (app) => updateStatus(app, 'rejected', '拒绝')
const handleStartWork = (app) => updateStatus(app, 'working', '开始工作')
const handleComplete = (app) => updateStatus(app, 'completed', '确认完成')

const showDetail = (app) => {
  currentApplication.value = app
  detailDialogVisible.value = true
}

onMounted(() => {
  if (route.query.job_id) {
    filterJobId.value = Number(route.query.job_id)
  }
  loadMyJobs()
  loadApplications()
})
</script>

<style scoped>
.applications-manage-page {
  min-height: calc(100vh - 60px - 200px);
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 16px;
    
    .filter-actions {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      gap: 12px;
    }
  }
}

.link-text {
  color: #409eff;
  cursor: pointer;
  
  &:hover {
    text-decoration: underline;
  }
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0;
}
</style>
