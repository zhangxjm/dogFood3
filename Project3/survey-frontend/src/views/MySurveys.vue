<template>
  <div class="my-surveys-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的问卷</span>
          <router-link to="/create">
            <el-button type="primary" :icon="Plus">创建问卷</el-button>
          </router-link>
        </div>
      </template>

      <el-table :data="surveyList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="问卷标题" min-width="200">
          <template #default="{ row }">
            <span class="survey-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="visitCount" label="访问数" width="80" />
        <el-table-column prop="answerCount" label="回答数" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="copyLink(row)">
              <el-icon><Link /></el-icon> 分享链接
            </el-button>
            <el-button
              type="primary"
              link
              size="small"
              @click="goEdit(row)"
              v-if="row.status === 'draft'"
            >
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button
              type="success"
              link
              size="small"
              @click="handlePublish(row)"
              v-if="row.status === 'draft'"
            >
              <el-icon><Promotion /></el-icon> 发布
            </el-button>
            <el-button
              type="warning"
              link
              size="small"
              @click="handleClose(row)"
              v-if="row.status === 'published'"
            >
              <el-icon><Close /></el-icon> 关闭
            </el-button>
            <el-button
              type="info"
              link
              size="small"
              @click="goStatistics(row)"
              v-if="row.status !== 'draft'"
            >
              <el-icon><DataAnalysis /></el-icon> 统计
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Link, Edit, Promotion, Close, DataAnalysis, Delete 
} from '@element-plus/icons-vue'
import { 
  getMySurveys, publishSurvey, closeSurvey, deleteSurvey 
} from '@/api/survey'

const router = useRouter()

const loading = ref(false)
const surveyList = ref([])
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const getStatusType = (status) => {
  switch (status) {
    case 'draft': return 'info'
    case 'published': return 'success'
    case 'closed': return 'warning'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'draft': return '草稿'
    case 'published': return '已发布'
    case 'closed': return '已关闭'
    default: return '未知'
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMySurveys({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    surveyList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const copyLink = (row) => {
  const link = `${window.location.origin}/survey/${row.id}`
  navigator.clipboard.writeText(link).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.warning('复制失败，请手动复制: ' + link)
  })
}

const goEdit = (row) => {
  router.push(`/edit/${row.id}`)
}

const goStatistics = (row) => {
  router.push(`/statistics/${row.id}`)
}

const handlePublish = (row) => {
  ElMessageBox.confirm('确定要发布此问卷吗？发布后无法再编辑。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await publishSurvey(row.id)
      ElMessage.success('发布成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleClose = (row) => {
  ElMessageBox.confirm('确定要关闭此问卷吗？关闭后将无法再被填写。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await closeSurvey(row.id)
      ElMessage.success('关闭成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除此问卷吗？此操作不可恢复。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteSurvey(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.my-surveys-container {
  max-width: 1200px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.survey-title {
  font-weight: 500;
  color: #303133;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
