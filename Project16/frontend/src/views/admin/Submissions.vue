<template>
  <el-card class="admin-card">
    <template #header>
      <div class="card-header">
        <span>投稿审核</span>
        <div class="header-actions">
          <el-select v-model="filterStatus" placeholder="全部状态" @change="handleFilterChange" clearable>
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </div>
      </div>
    </template>
    
    <div v-loading="loading" class="submissions-list">
      <el-empty v-if="submissions.length === 0" description="暂无待审核投稿" />
      
      <el-table v-else :data="submissions" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span class="link-text" @click="handleViewDetail(scope.row)">{{ scope.row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="poetry_type" label="类型" width="80" />
        <el-table-column prop="user_username" label="投稿者" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitted_at" label="提交时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.submitted_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <template v-if="scope.row.status === 'pending'">
              <el-button type="success" link @click="handleApprove(scope.row)">
                通过
              </el-button>
              <el-button type="warning" link @click="handleReject(scope.row)">
                拒绝
              </el-button>
            </template>
            <el-button type="primary" link @click="handleViewDetail(scope.row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div v-if="submissions.length > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchSubmissions"
        @current-change="fetchSubmissions"
      />
    </div>
    
    <el-dialog
      v-model="detailDialogVisible"
      title="投稿详情"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="currentSubmission">
        <el-descriptions-item label="标题" :span="2">
          {{ currentSubmission.title }}
        </el-descriptions-item>
        <el-descriptions-item label="类型">{{ currentSubmission.poetry_type }}</el-descriptions-item>
        <el-descriptions-item label="词牌">
          {{ currentSubmission.metrical_pattern || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="投稿者">{{ currentSubmission.user_username }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getTagType(currentSubmission.status)">
            {{ getStatusText(currentSubmission.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(currentSubmission.submitted_at) }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">
          {{ currentSubmission.reviewed_at ? formatTime(currentSubmission.reviewed_at) : '-' }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">诗词内容</el-divider>
      <div class="poetry-content" v-if="currentSubmission">
        <pre>{{ currentSubmission.content }}</pre>
      </div>
      
      <el-divider content-position="left" v-if="currentSubmission?.annotation">注释</el-divider>
      <div class="poetry-content" v-if="currentSubmission?.annotation">
        {{ currentSubmission.annotation }}
      </div>
      
      <el-divider content-position="left" v-if="currentSubmission?.review_comment">审核意见</el-divider>
      <div class="poetry-content" v-if="currentSubmission?.review_comment">
        {{ currentSubmission.review_comment }}
      </div>
      
      <template #footer v-if="currentSubmission?.status === 'pending'">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="warning" @click="handleReject(currentSubmission)">拒绝</el-button>
        <el-button type="success" @click="handleApprove(currentSubmission)">通过</el-button>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝投稿"
      width="500px"
    >
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-input
            v-model="rejectForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因（选填）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitLoading" @click="submitReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { reviewApi } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const submissions = ref([])
const filterStatus = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

const detailDialogVisible = ref(false)
const currentSubmission = ref(null)

const rejectDialogVisible = ref(false)
const rejectForm = reactive({
  comment: ''
})

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getStatusText = (status) => {
  const map = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return map[status] || status
}

const getTagType = (status) => {
  const map = {
    pending: 'primary',
    approved: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

const fetchSubmissions = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    
    const data = await reviewApi.listSubmissions(params)
    submissions.value = data.items
    total.value = data.total
  } catch (error) {
    console.error('获取投稿列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  page.value = 1
  fetchSubmissions()
}

const handleViewDetail = async (row) => {
  try {
    const data = await reviewApi.getSubmission(row.id)
    currentSubmission.value = data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取投稿详情失败:', error)
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定要通过该投稿吗？通过后将发布到诗词库。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await reviewApi.approve({
        submission_id: row.id,
        approved: true,
        comment: '审核通过'
      })
      ElMessage.success('审核通过')
      fetchSubmissions()
      detailDialogVisible.value = false
    } catch (error) {
      console.error('审核失败:', error)
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  currentSubmission.value = row
  rejectForm.comment = ''
  rejectDialogVisible.value = true
}

const submitReject = async () => {
  submitLoading.value = true
  try {
    await reviewApi.approve({
      submission_id: currentSubmission.value.id,
      approved: false,
      comment: rejectForm.comment || '审核未通过'
    })
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    detailDialogVisible.value = false
    fetchSubmissions()
  } catch (error) {
    console.error('拒绝失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchSubmissions()
})
</script>

<style lang="scss" scoped>
.admin-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .link-text {
    color: #409eff;
    cursor: pointer;
    
    &:hover {
      text-decoration: underline;
    }
  }
  
  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
  
  .poetry-content {
    white-space: pre-wrap;
    font-size: 15px;
    line-height: 2;
    color: #303133;
    padding: 10px;
    background-color: #f5f7fa;
    border-radius: 4px;
    
    pre {
      margin: 0;
      white-space: pre-wrap;
    }
  }
}
</style>
