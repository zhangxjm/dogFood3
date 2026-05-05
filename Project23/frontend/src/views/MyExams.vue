<template>
  <div class="my-exams">
    <el-card shadow="never" class="header-card">
      <div class="page-header">
        <h2 class="page-title">我的考试</h2>
        <div class="page-stats">
          <el-statistic title="已参加" :value="stats.total" value-style="color: #409eff;">
            <template #suffix>次</template>
          </el-statistic>
          <el-statistic title="已通过" :value="stats.passed" value-style="color: #67c23a;">
            <template #suffix>次</template>
          </el-statistic>
          <el-statistic title="未通过" :value="stats.failed" value-style="color: #f56c6c;">
            <template #suffix>次</template>
          </el-statistic>
        </div>
      </div>
    </el-card>

    <div v-loading="loading" class="exam-container">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部记录" name="all">
          <render-exam-list :list="examList" :total="total" @load-data="getExamList" />
        </el-tab-pane>
        <el-tab-pane label="已通过" name="passed">
          <render-exam-list :list="passedList" :total="passedTotal" @load-data="getExamList" />
        </el-tab-pane>
        <el-tab-pane label="未通过" name="failed">
          <render-exam-list :list="failedList" :total="failedTotal" @load-data="getExamList" />
        </el-tab-pane>
        <el-tab-pane label="进行中" name="inProgress">
          <render-exam-list :list="inProgressList" :total="inProgressTotal" @load-data="getExamList" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, defineComponent, h } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElTag, ElButton, ElCard, ElEmpty, ElProgress, ElTag as Tag } from 'element-plus'
import { Document, ArrowRight, View } from '@element-plus/icons-vue'
import { getMyExamRecords } from '@/api/exam'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('all')
const examList = ref([])
const total = ref(0)

const stats = ref({
  total: 0,
  passed: 0,
  failed: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const passedList = computed(() => examList.value.filter(item => item.isPassed === 1))
const failedList = computed(() => examList.value.filter(item => item.isPassed === 0 && item.status === 'GRADED'))
const inProgressList = computed(() => examList.value.filter(item => item.status === 'IN_PROGRESS' || item.status === 'SUBMITTED'))

const passedTotal = computed(() => passedList.value.length)
const failedTotal = computed(() => failedList.value.length)
const inProgressTotal = computed(() => inProgressList.value.length)

const getExamList = async () => {
  loading.value = true
  try {
    const res = await getMyExamRecords({ pageNum: 1, pageSize: 100 })
    examList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || examList.value.length

    stats.value.total = examList.value.length
    stats.value.passed = examList.value.filter(item => item.isPassed === 1).length
    stats.value.failed = examList.value.filter(item => item.isPassed === 0 && item.status === 'GRADED').length
  } catch (error) {
    ElMessage.error('获取考试记录失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
}

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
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

const goToExam = (recordId) => {
  router.push(`/exam/${recordId}`)
}

const goToResult = (recordId) => {
  router.push(`/exam-result/${recordId}`)
}

const RenderExamList = defineComponent({
  props: {
    list: { type: Array, default: () => [] },
    total: { type: Number, default: 0 }
  },
  emits: ['load-data'],
  setup(props) {
    if (props.list.length === 0) {
      return () => h(ElEmpty, { description: '暂无考试记录' })
    }

    return () => h('div', { class: 'exam-list' }, [
      ...props.list.map(item => h(ElCard, {
        key: item.id,
        class: 'exam-item-card',
        shadow: 'hover'
      }, {
        default: () => h('div', { class: 'exam-item' }, [
          h('div', { class: 'exam-main' }, [
            h('h3', { class: 'exam-name' }, item.paperName),
            h('div', { class: 'exam-meta' }, [
              h('span', { class: 'meta-item' }, `提交时间：${formatTime(item.submitTime || item.createTime)}`),
              h('span', { class: 'meta-item' }, `用时：${item.duration || 0}分钟`)
            ]),
            h('div', { class: 'exam-result' }, [
              h('div', { class: 'result-score' }, [
                h('span', { class: 'score-label' }, '得分：'),
                h('span', { 
                  class: ['score-value', item.isPassed === 1 ? 'passed' : 'failed'] 
                }, `${item.totalScore || 0}分`),
                h('span', { class: 'score-divider' }, ' / '),
                h('span', { class: 'score-total' }, `${item.passScore * 1.67 || 100}分`)
              ]),
              h('div', { class: 'result-tags' }, [
                h(ElTag, { type: getStatusType(item.status), size: 'small' }, getStatusText(item.status)),
                item.status === 'GRADED' ? h(ElTag, { 
                  type: item.isPassed === 1 ? 'success' : 'danger',
                  size: 'small',
                  style: 'margin-left: 8px;'
                }, item.isPassed === 1 ? '已通过' : '未通过') : null
              ])
            ])
          ]),
          h('div', { class: 'exam-actions' }, [
            item.status === 'IN_PROGRESS'
              ? h(ElButton, {
                  type: 'primary',
                  onClick: () => goToExam(item.id)
                }, { default: () => [h(Document), ' 继续考试'] })
              : item.status === 'GRADED'
              ? h(ElButton, {
                  type: 'primary',
                  onClick: () => goToResult(item.id)
                }, { default: () => [h(View), ' 查看结果'] })
              : h(ElButton, {
                  type: 'info',
                  disabled: true
                }, '等待批改')
          ])
        ])
      }))
    ])
  }
})

onMounted(() => {
  getExamList()
})
</script>

<style scoped lang="scss">
.my-exams {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .page-title {
      margin: 0;
      font-size: 20px;
      color: #303133;
    }

    .page-stats {
      display: flex;
      gap: 40px;

      :deep(.el-statistic) {
        flex-direction: column;
        align-items: flex-end;
      }
    }
  }
}

.exam-container {
  min-height: 400px;

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
}

.exam-list {
  .exam-item-card {
    margin-bottom: 16px;

    :deep(.el-card__body) {
      padding: 16px;
    }
  }

  .exam-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
  }

  .exam-main {
    flex: 1;

    .exam-name {
      font-size: 16px;
      font-weight: bold;
      margin: 0 0 8px 0;
      color: #303133;
    }

    .exam-meta {
      margin-bottom: 12px;

      .meta-item {
        font-size: 13px;
        color: #909399;
        margin-right: 20px;
      }
    }

    .exam-result {
      display: flex;
      align-items: center;
      gap: 16px;

      .result-score {
        display: flex;
        align-items: baseline;

        .score-label {
          font-size: 14px;
          color: #606266;
        }

        .score-value {
          font-size: 20px;
          font-weight: bold;
          margin: 0 4px;

          &.passed {
            color: #67c23a;
          }

          &.failed {
            color: #f56c6c;
          }
        }

        .score-divider {
          color: #dcdfe6;
          margin: 0 4px;
        }

        .score-total {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
}
</style>
