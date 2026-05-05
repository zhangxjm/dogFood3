<template>
  <div class="exam-list">
    <el-card shadow="never" class="header-card">
      <h2 class="page-title">考试列表</h2>
    </el-card>

    <div v-loading="loading" class="exam-container">
      <el-card v-for="paper in paperList" :key="paper.id" shadow="hover" class="exam-card">
        <div class="exam-content">
          <div class="exam-main">
            <h3 class="exam-name" @click="goToExam(paper.id)">{{ paper.paperName }}</h3>
            <p class="exam-desc">{{ paper.description || '暂无描述' }}</p>
            <div class="exam-meta">
              <div class="meta-item">
                <span class="meta-label">总分：</span>
                <span class="meta-value highlight">{{ paper.totalScore }}分</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">及格分：</span>
                <span class="meta-value">{{ paper.passScore }}分</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">时长：</span>
                <span class="meta-value">{{ paper.duration }}分钟</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">题目数：</span>
                <span class="meta-value">{{ paper.questionCount }}道</span>
              </div>
            </div>
          </div>
          <div class="exam-action">
            <el-tag :type="getStatusType(paper.status)" size="large">
              {{ getStatusText(paper.status) }}
            </el-tag>
            <el-button 
              v-if="paper.status === 1"
              type="primary" 
              size="large"
              @click="handleStartExam(paper.id)"
            >
              <el-icon><Document /></el-icon>
              开始考试
            </el-button>
          </div>
        </div>
      </el-card>

      <el-empty v-if="!loading && paperList.length === 0" description="暂无考试试卷" />

      <el-pagination
        v-if="total > 0"
        class="pagination"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 30, 50]"
        :page-size="queryParams.pageSize"
        :current-page="queryParams.pageNum"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { getExamPaperListPublic, startExam } from '@/api/exam'

const router = useRouter()
const loading = ref(false)
const paperList = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: 1
})

const getPaperList = async () => {
  loading.value = true
  try {
    const res = await getExamPaperListPublic(queryParams)
    paperList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取试卷列表失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  switch (status) {
    case 1: return 'success'
    case 2: return 'info'
    default: return 'warning'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '草稿'
    case 1: return '已发布'
    case 2: return '已归档'
    default: return '未知'
  }
}

const goToExam = (id) => {
  // 点击试卷名称也可以触发开始考试
}

const handleStartExam = async (paperId) => {
  try {
    await ElMessageBox.confirm(
      '确定开始考试吗？考试开始后计时将自动启动，请确保您已准备好。',
      '开始考试确认',
      {
        confirmButtonText: '开始考试',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await startExam(paperId)
    ElMessage.success('考试已开始')
    router.push(`/exam/${res.data?.id || res.data}`)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('开始考试失败')
    }
  }
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  getPaperList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  getPaperList()
}

onMounted(() => {
  getPaperList()
})
</script>

<style scoped lang="scss">
.exam-list {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;

  .page-title {
    margin: 0;
    font-size: 20px;
    color: #303133;
  }
}

.exam-container {
  min-height: 400px;

  .exam-card {
    margin-bottom: 16px;
    cursor: pointer;
    transition: transform 0.3s, box-shadow 0.3s;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    :deep(.el-card__body) {
      padding: 0;
    }
  }

  .exam-content {
    padding: 20px;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 20px;
  }

  .exam-main {
    flex: 1;

    .exam-name {
      font-size: 18px;
      font-weight: bold;
      margin: 0 0 10px 0;
      color: #303133;
      transition: color 0.2s;

      &:hover {
        color: #409eff;
      }
    }

    .exam-desc {
      font-size: 14px;
      color: #606266;
      margin: 0 0 16px 0;
      line-height: 1.6;
    }

    .exam-meta {
      display: flex;
      flex-wrap: wrap;
      gap: 24px;

      .meta-item {
        font-size: 14px;

        .meta-label {
          color: #909399;
        }

        .meta-value {
          color: #606266;

          &.highlight {
            color: #409eff;
            font-weight: bold;
          }
        }
      }
    }
  }

  .exam-action {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 12px;
  }
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
