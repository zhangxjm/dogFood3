<template>
  <div class="exam-record-manage">
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryParams" size="default">
        <el-form-item label="试卷名称">
          <el-input v-model="queryParams.paperName" placeholder="请输入试卷名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="已提交" value="SUBMITTED" />
            <el-option label="已批改" value="GRADED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="header-title">考试记录列表</span>
          <div class="header-stats">
            <el-tag type="success">已批改：{{ stats.graded }}</el-tag>
            <el-tag type="warning" style="margin-left: 10px;">待批改：{{ stats.submitted }}</el-tag>
            <el-tag type="info" style="margin-left: 10px;">进行中：{{ stats.inProgress }}</el-tag>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="table-container">
        <el-table :data="recordList" border stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="paperName" label="试卷名称" min-width="200" show-overflow-tooltip />
          <el-table-column prop="username" label="参考员工" width="120" />
          <el-table-column prop="realName" label="真实姓名" width="100" />
          <el-table-column prop="totalScore" label="得分" width="100">
            <template #default="{ row }">
              <span :class="['score-value', row.isPassed === 1 ? 'passed' : 'failed']">
                {{ row.totalScore || 0 }}分
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="passScore" label="及格分" width="100" />
          <el-table-column prop="isPassed" label="是否通过" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status !== 'GRADED'" type="info">待批改</el-tag>
              <el-tag v-else :type="row.isPassed === 1 ? 'success' : 'danger'">
                {{ row.isPassed === 1 ? '通过' : '未通过' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="duration" label="用时" width="100">
            <template #default="{ row }">
              {{ row.duration || 0 }}分钟
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="submitTime" label="提交时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.submitTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleViewDetail(row)">
                详情
              </el-button>
              <el-button 
                v-if="row.status === 'SUBMITTED'" 
                type="success" 
                link 
                size="small" 
                @click="handleGrade(row)"
              >
                批改
              </el-button>
              <el-button 
                v-if="row.status === 'IN_PROGRESS'" 
                type="warning" 
                link 
                size="small" 
                @click="handleViewExam(row)"
              >
                查看考试
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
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
    </el-card>

    <el-dialog title="考试记录详情" v-model="detailDialogVisible" width="800px">
      <div v-if="detailData">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="试卷名称">{{ detailData.paperName }}</el-descriptions-item>
          <el-descriptions-item label="参考员工">
            {{ detailData.realName }} ({{ detailData.username }})
          </el-descriptions-item>
          <el-descriptions-item label="得分">
            <span :class="['score-value', detailData.isPassed === 1 ? 'passed' : 'failed']">
              {{ detailData.totalScore || 0 }}分
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="及格分">{{ detailData.passScore }}分</el-descriptions-item>
          <el-descriptions-item label="是否通过">
            <el-tag :type="detailData.isPassed === 1 ? 'success' : 'danger'">
              {{ detailData.isPassed === 1 ? '通过' : '未通过' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用时">{{ detailData.duration || 0 }}分钟</el-descriptions-item>
          <el-descriptions-item label="开始时间" :span="2">
            {{ formatTime(detailData.startTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间" :span="2">
            {{ formatTime(detailData.submitTime) }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">答题详情</el-divider>

        <div v-if="detailData.userAnswers && detailData.userAnswers.length > 0" class="answer-list">
          <div
            v-for="(item, index) in detailData.userAnswers"
            :key="item.id || index"
            class="answer-item"
            :class="item.isCorrect === 1 ? 'correct' : 'wrong'"
          >
            <div class="answer-header">
              <span class="question-index">{{ index + 1 }}.</span>
              <el-tag :type="item.isCorrect === 1 ? 'success' : 'danger'" size="small">
                {{ item.isCorrect === 1 ? '答对' : '答错' }}
              </el-tag>
              <span class="question-score">
                得分：<span :class="item.isCorrect === 1 ? 'passed' : ''">{{ item.score }}</span> / {{ item.fullScore }}分
              </span>
            </div>
            <div class="answer-content">
              <p><strong>题目：</strong>{{ item.content }}</p>
              <p v-if="item.optionA"><strong>A：</strong>{{ item.optionA }}</p>
              <p v-if="item.optionB"><strong>B：</strong>{{ item.optionB }}</p>
              <p v-if="item.optionC"><strong>C：</strong>{{ item.optionC }}</p>
              <p v-if="item.optionD"><strong>D：</strong>{{ item.optionD }}</p>
              <p>
                <strong>您的答案：</strong>
                <span :class="item.isCorrect !== 1 ? 'wrong-answer' : ''">
                  {{ item.userAnswer || '未作答' }}
                </span>
              </p>
              <p>
                <strong>正确答案：</strong>
                <span class="correct-answer">{{ item.correctAnswer }}</span>
              </p>
              <p v-if="item.analysis">
                <strong>解析：</strong>{{ item.analysis }}
              </p>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无答题详情" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getAllExamRecords, getExamRecordDetail, gradeExam } from '@/api/exam'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const recordList = ref([])
const total = ref(0)
const detailDialogVisible = ref(false)
const detailData = ref(null)

const stats = computed(() => {
  const list = recordList.value
  return {
    graded: list.filter(item => item.status === 'GRADED').length,
    submitted: list.filter(item => item.status === 'SUBMITTED').length,
    inProgress: list.filter(item => item.status === 'IN_PROGRESS').length
  }
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  paperName: '',
  status: undefined
})

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

const getStatusType = (status) => {
  switch (status) {
    case 'GRADED': return 'success'
    case 'SUBMITTED': return 'warning'
    case 'IN_PROGRESS': return 'primary'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'GRADED': return '已批改'
    case 'SUBMITTED': return '已提交'
    case 'IN_PROGRESS': return '进行中'
    default: return status
  }
}

const getRecordList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.paperName) delete params.paperName
    if (!params.status) delete params.status

    const res = await getAllExamRecords(params)
    recordList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取考试记录失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getRecordList()
}

const handleReset = () => {
  queryParams.paperName = ''
  queryParams.status = undefined
  handleSearch()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  getRecordList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  getRecordList()
}

const handleViewDetail = async (row) => {
  try {
    const res = await getExamRecordDetail(row.id)
    detailData.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

const handleGrade = async (row) => {
  try {
    await ElMessageBox.confirm('确定要批改该考试记录吗？系统将自动判分。', '批改确认', {
      type: 'warning'
    })
    await gradeExam(row.id)
    ElMessage.success('批改成功')
    getRecordList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批改失败')
    }
  }
}

const handleViewExam = (row) => {
  router.push(`/exam/${row.id}`)
}

onMounted(() => {
  getRecordList()
})
</script>

<style scoped lang="scss">
.exam-record-manage {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .header-title {
    font-weight: bold;
    font-size: 16px;
  }
}

.table-container {
  min-height: 400px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.score-value {
  font-weight: bold;

  &.passed {
    color: #67c23a;
  }

  &.failed {
    color: #f56c6c;
  }
}

.answer-list {
  max-height: 500px;
  overflow-y: auto;

  .answer-item {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    margin-bottom: 12px;
    padding: 12px;

    &.correct {
      border-left: 3px solid #67c23a;
    }

    &.wrong {
      border-left: 3px solid #f56c6c;
    }

    .answer-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 10px;

      .question-index {
        font-weight: bold;
        color: #303133;
      }

      .question-score {
        margin-left: auto;
        font-size: 13px;
        color: #606266;

        .passed {
          color: #67c23a;
          font-weight: bold;
        }
      }
    }

    .answer-content {
      font-size: 13px;
      line-height: 1.8;
      padding-left: 24px;

      p {
        margin: 6px 0;
      }

      .wrong-answer {
        color: #f56c6c;
        font-weight: bold;
        text-decoration: line-through;
      }

      .correct-answer {
        color: #67c23a;
        font-weight: bold;
      }
    }
  }
}
</style>
