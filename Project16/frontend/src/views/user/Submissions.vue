<template>
  <el-card class="submissions-card">
    <template #header>
      <div class="card-header">
        <span>我的投稿</span>
        <el-tag v-for="(count, status) in statusCounts" :key="status" size="small" :type="getTagType(status)">
          {{ getStatusText(status) }}: {{ count }}
        </el-tag>
      </div>
    </template>
    
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="">
        <template #label>
          全部 <el-tag size="small" type="info">{{ total }}</el-tag>
        </template>
      </el-tab-pane>
      <el-tab-pane label="待审核" name="pending">
        <template #label>
          待审核 <el-tag size="small" type="primary">{{ statusCounts.pending || 0 }}</el-tag>
        </template>
      </el-tab-pane>
      <el-tab-pane label="已通过" name="approved">
        <template #label>
          已通过 <el-tag size="small" type="success">{{ statusCounts.approved || 0 }}</el-tag>
        </template>
      </el-tab-pane>
      <el-tab-pane label="已拒绝" name="rejected">
        <template #label>
          已拒绝 <el-tag size="small" type="danger">{{ statusCounts.rejected || 0 }}</el-tag>
        </template>
      </el-tab-pane>
    </el-tabs>
    
    <div v-loading="loading" class="submissions-list">
      <el-empty v-if="submissions.length === 0" description="暂无投稿记录" />
      
      <el-timeline v-else>
        <el-timeline-item
          v-for="submission in submissions"
          :key="submission.id"
          :timestamp="formatTime(submission.created_at)"
          placement="top"
        >
          <el-card class="submission-item">
            <div class="submission-header">
              <div class="title" @click="handleViewDetail(submission)">
                {{ submission.title }}
              </div>
              <el-tag :type="getTagType(submission.status)">
                {{ getStatusText(submission.status) }}
              </el-tag>
            </div>
            
            <div class="submission-meta">
              <span>类型: {{ submission.poetry_type }}</span>
              <span v-if="submission.metrical_pattern">词牌: {{ submission.metrical_pattern }}</span>
              <span>提交时间: {{ formatTime(submission.submitted_at) }}</span>
              <span v-if="submission.reviewed_at">审核时间: {{ formatTime(submission.reviewed_at) }}</span>
            </div>
            
            <div class="submission-content">
              {{ submission.content.substring(0, 100) }}...
            </div>
            
            <div class="submission-actions">
              <el-button
                v-if="submission.status === 'pending'"
                type="primary"
                link
                @click="handleEdit(submission)"
              >
                编辑
              </el-button>
              <el-button
                v-if="submission.status === 'pending'"
                type="danger"
                link
                @click="handleDelete(submission)"
              >
                删除
              </el-button>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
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
      v-model="editDialogVisible"
      title="编辑投稿"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="submitRules"
        label-width="100px"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="editForm.title"
            placeholder="请输入诗词标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="诗词类型" prop="poetry_type">
          <el-select v-model="editForm.poetry_type" placeholder="请选择诗词类型">
            <el-option label="诗" value="诗" />
            <el-option label="词" value="词" />
            <el-option label="曲" value="曲" />
            <el-option label="赋" value="赋" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="词牌/格律" prop="metrical_pattern">
          <el-input
            v-model="editForm.metrical_pattern"
            placeholder="词牌名或格律（选填）"
            maxlength="100"
          />
        </el-form-item>
        
        <el-form-item label="诗词内容" prop="content">
          <el-input
            v-model="editForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入诗词内容"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="注释" prop="annotation">
          <el-input
            v-model="editForm.annotation"
            type="textarea"
            :rows="3"
            placeholder="诗词注释（选填）"
            maxlength="2000"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleSaveEdit">
          保存
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { submissionApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const editLoading = ref(false)
const submissions = ref([])
const activeTab = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const statusCounts = ref({})

const editDialogVisible = ref(false)
const editFormRef = ref(null)
const editingSubmission = ref(null)
const editForm = reactive({
  title: '',
  poetry_type: '诗',
  metrical_pattern: '',
  content: '',
  annotation: ''
})

const submitRules = {
  title: [
    { required: true, message: '请输入诗词标题', trigger: 'blur' },
    { max: 200, message: '标题长度不能超过 200 个字符', trigger: 'blur' }
  ],
  poetry_type: [
    { required: true, message: '请选择诗词类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入诗词内容', trigger: 'blur' },
    { max: 5000, message: '内容长度不能超过 5000 个字符', trigger: 'blur' }
  ]
}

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
    if (activeTab.value) {
      params.status = activeTab.value
    }
    
    const data = await submissionApi.list(params)
    submissions.value = data.items
    total.value = data.total
  } catch (error) {
    console.error('获取投稿列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  page.value = 1
  fetchSubmissions()
}

const handleViewDetail = (submission) => {
  if (submission.poetry_id) {
    router.push(`/poetries/${submission.poetry_id}`)
  } else {
    ElMessage.info('该投稿尚未审核通过')
  }
}

const handleEdit = (submission) => {
  editingSubmission.value = submission
  editForm.title = submission.title
  editForm.poetry_type = submission.poetry_type
  editForm.metrical_pattern = submission.metrical_pattern || ''
  editForm.content = submission.content
  editForm.annotation = submission.annotation || ''
  editDialogVisible.value = true
}

const handleSaveEdit = async () => {
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  editLoading.value = true
  try {
    await submissionApi.update(editingSubmission.value.id, editForm)
    ElMessage.success('修改成功')
    editDialogVisible.value = false
    fetchSubmissions()
  } catch (error) {
    console.error('修改投稿失败:', error)
  } finally {
    editLoading.value = false
  }
}

const handleDelete = (submission) => {
  ElMessageBox.confirm('确定要删除该投稿吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await submissionApi.delete(submission.id)
      ElMessage.success('删除成功')
      fetchSubmissions()
    } catch (error) {
      console.error('删除投稿失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchSubmissions()
})
</script>

<style lang="scss" scoped>
.submissions-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  .submission-item {
    .submission-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      
      .title {
        font-size: 16px;
        font-weight: bold;
        color: #409eff;
        cursor: pointer;
      }
    }
    
    .submission-meta {
      font-size: 13px;
      color: #909399;
      margin-bottom: 10px;
      
      span {
        margin-right: 15px;
      }
    }
    
    .submission-content {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      margin-bottom: 10px;
    }
    
    .submission-actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
