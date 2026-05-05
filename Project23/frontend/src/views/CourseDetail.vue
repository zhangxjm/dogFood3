<template>
  <div class="course-detail">
    <div v-loading="loading" class="detail-container">
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card shadow="never" class="main-card">
            <div class="course-header">
              <div class="cover-wrapper">
                <img :src="course.coverImage || defaultCover" alt="课程封面" class="course-cover" />
              </div>
              <div class="course-info">
                <h1 class="course-title">{{ course.courseName }}</h1>
                <p class="course-desc">{{ course.description || '暂无课程描述' }}</p>
                <div class="course-meta">
                  <span class="meta-item">
                    <el-icon><Timer /></el-icon>
                    课程时长：{{ course.duration }}分钟
                  </span>
                  <span class="meta-item">
                    <el-icon><View /></el-icon>
                    学习次数：{{ course.viewCount || 0 }}次
                  </span>
                </div>
                <div class="course-actions">
                  <el-button type="primary" size="large" @click="startLearn">
                    <el-icon><VideoPlay /></el-icon>
                    开始学习
                  </el-button>
                  <el-button size="large" @click="goBack">
                    <el-icon><ArrowLeft /></el-icon>
                    返回列表
                  </el-button>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="course-content">
              <h3 class="section-title">课程详情</h3>
              <div class="content-text">
                <p>{{ course.description || '该课程暂无详细介绍。' }}</p>
              </div>
            </div>

            <div v-if="myCourse" class="progress-section">
              <h3 class="section-title">我的学习进度</h3>
              <el-progress 
                :percentage="myCourse.progress || 0" 
                :status="myCourse.progress >= 100 ? 'success' : ''"
              />
              <div class="progress-info">
                <span>已学习：{{ myCourse.learnDuration || 0 }}分钟</span>
                <span v-if="myCourse.isCompleted" class="completed-tag">
                  <el-icon><CircleCheckFilled /></el-icon>
                  已完成
                </span>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="never" class="side-card">
            <template #header>
              <span class="card-header-title">课程信息</span>
            </template>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="课程名称">
                {{ course.courseName }}
              </el-descriptions-item>
              <el-descriptions-item label="课程时长">
                {{ course.duration }}分钟
              </el-descriptions-item>
              <el-descriptions-item label="学习次数">
                {{ course.viewCount || 0 }}次
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="course.status === 1 ? 'success' : 'danger'">
                  {{ course.status === 1 ? '上架' : '下架' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>

          <el-card shadow="never" class="side-card" style="margin-top: 20px;">
            <template #header>
              <span class="card-header-title">相关考试</span>
            </template>
            <el-empty v-if="examPapers.length === 0" description="暂无相关考试" :image-size="60" />
            <div v-else class="exam-list">
              <div v-for="paper in examPapers" :key="paper.id" class="exam-item" @click="goToExam(paper.id)">
                <div class="exam-name">{{ paper.paperName }}</div>
                <div class="exam-info">
                  <span class="info-item">总分：{{ paper.totalScore }}分</span>
                  <span class="info-item">时长：{{ paper.duration }}分钟</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, View, VideoPlay, ArrowLeft, CircleCheckFilled } from '@element-plus/icons-vue'
import { getCourseById, startLearnCourse, getMyCourses } from '@/api/course'
import { getExamPaperListPublic } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const course = ref({})
const myCourse = ref(null)
const examPapers = ref([])

const defaultCover = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20course%20cover%20with%20book%20and%20computer&image_size=square'

const getCourseDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getCourseById(id)
    course.value = res.data || {}
  } catch (error) {
    ElMessage.error('获取课程详情失败')
  } finally {
    loading.value = false
  }
}

const getMyCourse = async () => {
  try {
    const res = await getMyCourses({ pageNum: 1, pageSize: 100 })
    const list = res.data?.list || res.data?.records || []
    myCourse.value = list.find(item => item.courseId === parseInt(route.params.id)) || null
  } catch (error) {
    console.error('获取我的课程失败:', error)
  }
}

const getExamPapers = async () => {
  try {
    const res = await getExamPaperListPublic({ pageNum: 1, pageSize: 10, status: 1 })
    examPapers.value = res.data?.list || res.data?.records || []
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  }
}

const startLearn = async () => {
  try {
    await ElMessageBox.confirm(
      '确定开始学习该课程吗？',
      '开始学习',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    const id = route.params.id
    await startLearnCourse(id)
    ElMessage.success('学习记录已创建')
    getMyCourse()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const goBack = () => {
  router.push('/courses')
}

const goToExam = (paperId) => {
  router.push(`/exams`)
}

onMounted(() => {
  getCourseDetail()
  getMyCourse()
  getExamPapers()
})
</script>

<style scoped lang="scss">
.course-detail {
  padding: 20px;
}

.detail-container {
  min-height: 500px;
}

.main-card {
  .course-header {
    display: flex;
    gap: 24px;

    .cover-wrapper {
      width: 280px;
      height: 180px;
      flex-shrink: 0;

      .course-cover {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border-radius: 8px;
      }
    }

    .course-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: space-between;

      .course-title {
        font-size: 20px;
        font-weight: bold;
        margin: 0 0 12px 0;
        color: #303133;
      }

      .course-desc {
        font-size: 14px;
        color: #606266;
        margin: 0 0 16px 0;
        line-height: 1.6;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .course-meta {
        margin-bottom: 20px;

        .meta-item {
          display: inline-flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: #606266;
          margin-right: 24px;
        }
      }

      .course-actions {
        display: flex;
        gap: 12px;
      }
    }
  }

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin: 0 0 16px 0;
    color: #303133;
  }

  .content-text {
    p {
      font-size: 14px;
      color: #606266;
      line-height: 1.8;
      margin: 0;
    }
  }

  .progress-section {
    margin-top: 24px;

    .progress-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 12px;
      font-size: 14px;
      color: #606266;

      .completed-tag {
        color: #67c23a;
        display: flex;
        align-items: center;
        gap: 4px;
        font-weight: bold;
      }
    }
  }
}

.side-card {
  .card-header-title {
    font-weight: bold;
    color: #303133;
  }

  .exam-list {
    .exam-item {
      padding: 12px;
      border-radius: 4px;
      cursor: pointer;
      transition: background-color 0.2s;

      &:hover {
        background-color: #f5f7fa;
      }

      &:not(:last-child) {
        border-bottom: 1px solid #ebeef5;
      }

      .exam-name {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 6px;
      }

      .exam-info {
        .info-item {
          font-size: 12px;
          color: #909399;
          margin-right: 12px;
        }
      }
    }
  }
}
</style>
