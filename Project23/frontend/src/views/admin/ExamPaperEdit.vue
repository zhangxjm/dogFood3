<template>
  <div class="exam-paper-edit">
    <el-card shadow="never" class="header-card">
      <div class="page-header">
        <div class="header-left">
          <el-button @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h2 class="page-title">试卷编辑：{{ paper?.paperName }}</h2>
        </div>
        <div class="header-right">
          <el-statistic title="题目数" :value="selectedQuestions.length">
            <template #suffix>道</template>
          </el-statistic>
          <el-statistic title="总分" :value="totalScore" style="margin-left: 30px;">
            <template #suffix>分</template>
          </el-statistic>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span class="header-title">已选题目</span>
              <el-tag type="warning">拖动调整顺序</el-tag>
            </div>
          </template>

          <div v-loading="paperLoading" class="selected-questions">
            <el-empty v-if="selectedQuestions.length === 0" description="暂无题目，请从右侧添加" />

            <draggable
              v-else
              v-model="selectedQuestions"
              animation="200"
              handle=".drag-handle"
              @change="handleDragEnd"
            >
              <div
                v-for="(item, index) in selectedQuestions"
                :key="item.id"
                class="selected-question-item"
              >
                <div class="question-header">
                  <div class="question-info">
                    <span class="drag-handle">
                      <el-icon><Rank /></el-icon>
                    </span>
                    <span class="question-index">{{ index + 1 }}.</span>
                    <el-tag :type="getQuestionTypeTag(item.questionType)" size="small">
                      {{ getQuestionTypeText(item.questionType) }}
                    </el-tag>
                    <span class="question-score">({{ item.score }}分)</span>
                  </div>
                  <div class="question-actions">
                    <el-popover
                      placement="top"
                      :width="400"
                      trigger="click"
                      title="题目详情"
                    >
                      <template #reference>
                        <el-button link type="primary" size="small">
                          查看
                        </el-button>
                      </template>
                      <div class="popover-content">
                        <p><strong>题目内容：</strong>{{ item.content }}</p>
                        <p v-if="item.optionA"><strong>A：</strong>{{ item.optionA }}</p>
                        <p v-if="item.optionB"><strong>B：</strong>{{ item.optionB }}</p>
                        <p v-if="item.optionC"><strong>C：</strong>{{ item.optionC }}</p>
                        <p v-if="item.optionD"><strong>D：</strong>{{ item.optionD }}</p>
                        <p><strong>正确答案：</strong>
                          <el-tag type="success" size="small">{{ item.correctAnswer }}</el-tag>
                        </p>
                      </div>
                    </el-popover>
                    <el-input-number
                      v-model="item.score"
                      size="small"
                      :min="0.5"
                      :max="100"
                      :step="0.5"
                      :precision="1"
                      style="width: 100px; margin-right: 10px;"
                      @change="handleScoreChange"
                    />
                    <el-button link type="danger" size="small" @click="handleRemoveQuestion(item)">
                      <el-icon><Delete /></el-icon>
                      移除
                    </el-button>
                  </div>
                </div>
                <div class="question-content">
                  {{ item.content }}
                </div>
              </div>
            </draggable>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span class="header-title">题库</span>
              <el-button type="primary" size="small" @click="handleAddSelected">
                <el-icon><Plus /></el-icon>
                添加选中
              </el-button>
            </div>
          </template>

          <el-form :inline="true" :model="questionQuery" size="small" class="filter-form">
            <el-form-item>
              <el-select v-model="questionQuery.questionType" placeholder="题目类型" clearable style="width: 100%;">
                <el-option label="单选" value="SINGLE" />
                <el-option label="多选" value="MULTIPLE" />
                <el-option label="判断" value="JUDGE" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-select v-model="questionQuery.difficulty" placeholder="难度" clearable style="width: 100%;">
                <el-option label="简单" value="EASY" />
                <el-option label="中等" value="MEDIUM" />
                <el-option label="困难" value="HARD" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchQuestions" size="small">
                搜索
              </el-button>
            </el-form-item>
          </el-form>

          <div v-loading="questionLoading" class="question-list">
            <el-checkbox-group v-model="tempSelectedIds">
              <div
                v-for="item in questionList"
                :key="item.id"
                class="question-item"
                :class="{ 'selected': selectedQuestionIds.includes(item.id) }"
              >
                <div class="item-header">
                  <el-checkbox :value="item.id" :disabled="selectedQuestionIds.includes(item.id)">
                    <el-tag :type="getQuestionTypeTag(item.questionType)" size="small">
                      {{ getQuestionTypeText(item.questionType) }}
                    </el-tag>
                    <span class="item-score">{{ item.score }}分</span>
                  </el-checkbox>
                  <el-tag v-if="selectedQuestionIds.includes(item.id)" type="success" size="small">
                    已添加
                  </el-tag>
                </div>
                <div class="item-content">
                  {{ item.content }}
                </div>
                <div class="item-answer">
                  正确答案：<el-tag type="success" size="small">{{ item.correctAnswer }}</el-tag>
                </div>
              </div>
            </el-checkbox-group>

            <el-pagination
              v-if="questionTotal > 0"
              class="pagination"
              small
              layout="prev, pager, next"
              :page-size="questionQuery.pageSize"
              :current-page="questionQuery.pageNum"
              :total="questionTotal"
              @current-change="handleQuestionPageChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Rank, Delete, Plus } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { getExamPaperById, addQuestionsToPaper, removeQuestionFromPaper, updateQuestionOrder } from '@/api/exam'
import { getQuestionList } from '@/api/question'

const route = useRoute()
const router = useRouter()

const paperLoading = ref(false)
const questionLoading = ref(false)
const paper = ref(null)
const selectedQuestions = ref([])
const tempSelectedIds = ref([])
const questionList = ref([])
const questionTotal = ref(0)

const questionQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  questionType: undefined,
  difficulty: undefined,
  status: 1
})

const selectedQuestionIds = computed(() => {
  return selectedQuestions.value.map(item => item.id)
})

const totalScore = computed(() => {
  return selectedQuestions.value.reduce((sum, item) => sum + (item.score || 0), 0)
})

const getQuestionTypeTag = (type) => {
  switch (type) {
    case 'SINGLE': return ''
    case 'MULTIPLE': return 'warning'
    case 'JUDGE': return 'info'
    default: return ''
  }
}

const getQuestionTypeText = (type) => {
  switch (type) {
    case 'SINGLE': return '单选'
    case 'MULTIPLE': return '多选'
    case 'JUDGE': return '判断'
    default: return type
  }
}

const goBack = () => {
  router.push('/admin/exam-papers')
}

const getPaperDetail = async () => {
  paperLoading.value = true
  try {
    const id = route.params.id
    const res = await getExamPaperById(id)
    paper.value = res.data
    
    if (paper.value && paper.value.questions) {
      selectedQuestions.value = paper.value.questions.map((q, index) => ({
        ...q,
        sortOrder: index
      }))
    }
  } catch (error) {
    ElMessage.error('获取试卷详情失败')
  } finally {
    paperLoading.value = false
  }
}

const searchQuestions = async () => {
  questionLoading.value = true
  try {
    const params = { ...questionQuery }
    if (!params.questionType) delete params.questionType
    if (!params.difficulty) delete params.difficulty

    const res = await getQuestionList(params)
    const list = res.data?.list || res.data?.records || []
    
    questionList.value = list.filter(item => !selectedQuestionIds.value.includes(item.id))
    questionTotal.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取题目列表失败')
  } finally {
    questionLoading.value = false
  }
}

const handleQuestionPageChange = (page) => {
  questionQuery.pageNum = page
  searchQuestions()
}

const handleAddSelected = async () => {
  if (tempSelectedIds.value.length === 0) {
    ElMessage.warning('请先选择要添加的题目')
    return
  }

  try {
    const paperId = route.params.id
    await addQuestionsToPaper(paperId, tempSelectedIds.value)
    ElMessage.success(`成功添加 ${tempSelectedIds.value.length} 道题`)
    tempSelectedIds.value = []
    getPaperDetail()
    searchQuestions()
  } catch (error) {
    ElMessage.error('添加题目失败')
  }
}

const handleRemoveQuestion = async (item) => {
  try {
    await ElMessageBox.confirm('确定要移除该题目吗？', '移除确认', {
      type: 'warning'
    })
    
    const paperId = route.params.id
    await removeQuestionFromPaper(paperId, item.id)
    ElMessage.success('移除成功')
    getPaperDetail()
    searchQuestions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('移除失败')
    }
  }
}

const handleDragEnd = async (evt) => {
  try {
    const paperId = route.params.id
    const { oldIndex, newIndex, element } = evt
    if (oldIndex !== newIndex) {
      await updateQuestionOrder(paperId, element.id, newIndex)
      ElMessage.success('顺序已更新')
    }
  } catch (error) {
    ElMessage.error('更新顺序失败')
  }
}

const handleScoreChange = async () => {
}

onMounted(() => {
  getPaperDetail()
  searchQuestions()
})
</script>

<style scoped lang="scss">
.exam-paper-edit {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-left {
      display: flex;
      align-items: center;
      gap: 16px;

      .page-title {
        margin: 0;
        font-size: 18px;
        color: #303133;
      }
    }

    .header-right {
      display: flex;
      align-items: center;
    }
  }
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

.selected-questions {
  min-height: 400px;

  .selected-question-item {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    margin-bottom: 12px;
    padding: 12px;
    transition: box-shadow 0.2s;

    &:hover {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .question-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;

      .question-info {
        display: flex;
        align-items: center;
        gap: 8px;

        .drag-handle {
          cursor: move;
          color: #909399;

          &:hover {
            color: #409eff;
          }
        }

        .question-index {
          font-weight: bold;
          color: #303133;
        }

        .question-score {
          color: #f56c6c;
          font-size: 12px;
        }
      }

      .question-actions {
        display: flex;
        align-items: center;
      }
    }

    .question-content {
      font-size: 14px;
      color: #606266;
      padding-left: 26px;
    }
  }
}

.popover-content {
  max-height: 300px;
  overflow-y: auto;
  line-height: 1.8;
  font-size: 13px;

  p {
    margin: 8px 0;
  }
}

.filter-form {
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;

  :deep(.el-form-item) {
    margin-bottom: 10px;
  }
}

.question-list {
  min-height: 300px;

  .question-item {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    margin-bottom: 10px;
    padding: 10px;
    transition: all 0.2s;

    &:hover {
      border-color: #409eff;
    }

    &.selected {
      background: #f5f7fa;
      border-color: #67c23a;
    }

    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 6px;

      .item-score {
        font-size: 12px;
        color: #f56c6c;
        margin-left: 8px;
      }
    }

    .item-content {
      font-size: 13px;
      color: #606266;
      line-height: 1.5;
      margin-bottom: 6px;
      padding-left: 24px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .item-answer {
      font-size: 12px;
      color: #909399;
      padding-left: 24px;
    }
  }
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
