<template>
  <div class="error-detail-page">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header flex-between">
          <span>错题详情</span>
          <div class="header-actions">
            <el-button type="primary" link @click="goToPractice">
              <el-icon><Edit /></el-icon> 练习
            </el-button>
            <el-button type="primary" link @click="goToEdit">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="primary" link @click="goBack">
              <el-icon><ArrowLeft /></el-icon> 返回
            </el-button>
          </div>
        </div>
      </template>

      <div v-if="errorData" class="detail-content">
        <div class="detail-header mb-20">
          <div class="header-top flex-between">
            <h2 class="error-title">{{ errorData.title }}</h2>
            <div class="favorite-action" @click="handleToggleFavorite">
              <el-icon :size="24" :class="errorData.is_favorite ? 'active' : ''">
                <component :is="errorData.is_favorite ? 'StarFilled' : 'Star'" />
              </el-icon>
            </div>
          </div>
          <div class="header-meta mt-10">
            <el-tag :type="getDifficultyType(errorData.difficulty)" size="small">
              {{ getDifficultyText(errorData.difficulty) }}
            </el-tag>
            <el-tag v-if="errorData.subject_name" :color="errorData.subject_color || '#409eff'" size="small" effect="light">
              {{ errorData.subject_name }}
            </el-tag>
            <el-tag v-if="errorData.source" size="small" effect="light">
              来源: {{ getSourceText(errorData.source) }}
            </el-tag>
            <span class="create-time text-secondary">
              创建时间: {{ formatDate(errorData.created_at) }}
            </span>
          </div>
          <div class="header-tags mt-10" v-if="errorData.tags && errorData.tags.length">
            <el-tag
              v-for="tag in errorData.tags"
              :key="tag.id"
              :color="tag.color"
              size="small"
              effect="light"
              style="margin-right: 5px;"
            >
              {{ tag.name }}
            </el-tag>
          </div>
        </div>

        <el-divider content-position="left">掌握情况</el-divider>
        <div class="mastery-section mb-20">
          <el-row :gutter="30">
            <el-col :span="6">
              <div class="mastery-item">
                <div class="mastery-label">掌握度</div>
                <div class="mastery-value text-primary">
                  <el-rate
                    v-model="errorData.master_level"
                    :max="10"
                    disabled
                    show-score
                    text-color="#409eff"
                    score-template="{value}/10"
                  />
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="mastery-item">
                <div class="mastery-label">复习次数</div>
                <div class="mastery-value">{{ errorData.review_count || 0 }} 次</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="mastery-item">
                <div class="mastery-label">做对次数</div>
                <div class="mastery-value text-success">{{ errorData.correct_count || 0 }} 次</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="mastery-item">
                <div class="mastery-label">做错次数</div>
                <div class="mastery-value text-danger">{{ errorData.wrong_count || 0 }} 次</div>
              </div>
            </el-col>
          </el-row>
        </div>

        <el-divider content-position="left">题目信息</el-divider>
        <div class="question-section mb-20">
          <div class="section-content">
            <p class="content-text">{{ errorData.question_content }}</p>
          </div>
        </div>

        <el-divider content-position="left">我的错误答案</el-divider>
        <div class="wrong-answer-section mb-20" v-if="errorData.wrong_answer">
          <div class="section-content">
            <p class="content-text">{{ errorData.wrong_answer }}</p>
          </div>
        </div>
        <el-empty v-else description="未记录错误答案" :image-size="80" />

        <el-divider content-position="left">错误原因</el-divider>
        <div class="error-reason-section mb-20" v-if="errorData.error_reason">
          <div class="section-content">
            <p class="content-text">{{ errorData.error_reason }}</p>
          </div>
        </div>
        <el-empty v-else description="未分析错误原因" :image-size="80" />

        <el-divider content-position="left">正确答案</el-divider>
        <div class="answer-section mb-20">
          <div class="section-content answer-content">
            <p class="content-text">{{ errorData.answer_content }}</p>
          </div>
        </div>

        <el-divider content-position="left">答案解析</el-divider>
        <div class="analysis-section mb-20" v-if="errorData.analysis_content">
          <div class="section-content">
            <p class="content-text">{{ errorData.analysis_content }}</p>
          </div>
        </div>
        <el-empty v-else description="暂无解析" :image-size="80" />

        <el-divider content-position="left">复习记录</el-divider>
        <div class="review-section">
          <el-table :data="reviews" v-if="reviews.length > 0" stripe>
            <el-table-column prop="created_at" label="复习时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.created_at) }}
              </template>
            </el-table-column>
            <el-table-column prop="result" label="复习结果" width="100">
              <template #default="{ row }">
                <el-tag :type="row.result === 'correct' ? 'success' : 'danger'">
                  {{ row.result === 'correct' ? '答对' : '答错' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="user_answer" label="用户答案">
              <template #default="{ row }">
                {{ row.user_answer || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="review_notes" label="复习笔记">
              <template #default="{ row }">
                {{ row.review_notes || '-' }}
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无复习记录" :image-size="80" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { getErrorBookDetail, getReviews, toggleFavorite } from '@/api/error'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const errorData = ref(null)
const reviews = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const [detailRes, reviewsRes] = await Promise.all([
      getErrorBookDetail(route.params.id),
      getReviews(route.params.id, { page_size: 50 })
    ])
    
    if (detailRes.code === 200) {
      errorData.value = detailRes.data
    }
    
    if (reviewsRes.code === 200) {
      reviews.value = reviewsRes.data.results || []
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleToggleFavorite = async () => {
  try {
    const res = await toggleFavorite(route.params.id)
    if (res.code === 200) {
      errorData.value.is_favorite = res.data.is_favorite
      ElMessage.success(res.data.is_favorite ? '已收藏' : '已取消收藏')
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const getDifficultyType = (difficulty) => {
  const types = {
    easy: 'success',
    medium: 'warning',
    hard: 'danger'
  }
  return types[difficulty] || 'info'
}

const getDifficultyText = (difficulty) => {
  const texts = {
    easy: '简单',
    medium: '中等',
    hard: '困难'
  }
  return texts[difficulty] || '未知'
}

const getSourceText = (source) => {
  const texts = {
    homework: '作业',
    exam: '考试',
    exercise: '练习',
    textbook: '课本',
    other: '其他'
  }
  return texts[source] || '未知'
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const goToEdit = () => {
  router.push(`/error-books/edit/${route.params.id}`)
}

const goToPractice = () => {
  router.push(`/practice?id=${route.params.id}`)
}

const goBack = () => {
  router.push('/error-books')
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.error-detail-page {
  .card-header {
    font-weight: 600;
    font-size: 16px;

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .detail-content {
    .detail-header {
      .header-top {
        display: flex;
        align-items: center;
        justify-content: space-between;

        .error-title {
          font-size: 20px;
          color: #303133;
          margin: 0;
        }

        .favorite-action {
          cursor: pointer;

          .el-icon {
            color: #c0c4cc;
            transition: all 0.3s;

            &:hover {
              color: #409eff;
            }

            &.active {
              color: #f7ba2a;
            }
          }
        }
      }

      .header-meta {
        display: flex;
        align-items: center;
        gap: 10px;
        flex-wrap: wrap;

        .create-time {
          font-size: 13px;
        }
      }
    }

    .mastery-section {
      .mastery-item {
        text-align: center;
        padding: 15px;
        background: #f5f7fa;
        border-radius: 8px;

        .mastery-label {
          font-size: 13px;
          color: #909399;
          margin-bottom: 8px;
        }

        .mastery-value {
          font-size: 18px;
          font-weight: 600;
        }
      }
    }

    .section-content {
      padding: 15px;
      background: #fafafa;
      border-radius: 8px;
      border-left: 4px solid #409eff;

      &.answer-content {
        border-left-color: #67c23a;
      }

      .content-text {
        white-space: pre-wrap;
        line-height: 1.8;
        color: #303133;
        margin: 0;
      }
    }
  }

  .mt-10 {
    margin-top: 10px;
  }

  .mb-20 {
    margin-bottom: 20px;
  }
}
</style>
