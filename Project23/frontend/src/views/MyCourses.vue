<template>
  <div class="my-courses">
    <el-card shadow="never" class="header-card">
      <div class="page-header">
        <h2 class="page-title">我的课程</h2>
        <div class="page-stats">
          <el-statistic title="已学习" :value="stats.completed" value-style="color: #67c23a;">
            <template #suffix>门</template>
          </el-statistic>
          <el-statistic title="学习中" :value="stats.inProgress" value-style="color: #409eff;">
            <template #suffix>门</template>
          </el-statistic>
        </div>
      </div>
    </el-card>

    <div v-loading="loading" class="courses-container">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部课程" name="all">
          <render-course-list :list="courseList" :total="total" @update="getMyCourses" />
        </el-tab-pane>
        <el-tab-pane label="学习中" name="inProgress">
          <render-course-list :list="inProgressList" :total="inProgressTotal" @update="getMyCourses" />
        </el-tab-pane>
        <el-tab-pane label="已完成" name="completed">
          <render-course-list :list="completedList" :total="completedTotal" @update="getMyCourses" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, defineComponent, h } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElTag, ElButton, ElProgress, ElCard, ElEmpty } from 'element-plus'
import { VideoPlay, ArrowRight, Document } from '@element-plus/icons-vue'
import { getMyCourses } from '@/api/course'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('all')
const courseList = ref([])
const total = ref(0)

const stats = ref({
  completed: 0,
  inProgress: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const inProgressList = computed(() => {
  return courseList.value.filter(item => !item.isCompleted)
})

const completedList = computed(() => {
  return courseList.value.filter(item => item.isCompleted)
})

const inProgressTotal = computed(() => inProgressList.value.length)
const completedTotal = computed(() => completedList.value.length)

const getMyCourses = async () => {
  loading.value = true
  try {
    const res = await getMyCourses({ pageNum: 1, pageSize: 100 })
    courseList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || courseList.value.length
    
    stats.value.completed = courseList.value.filter(item => item.isCompleted).length
    stats.value.inProgress = courseList.value.filter(item => !item.isCompleted).length
  } catch (error) {
    ElMessage.error('获取我的课程失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
}

const goToDetail = (courseId) => {
  router.push(`/courses/${courseId}`)
}

const goToCourseList = () => {
  router.push('/courses')
}

const defaultCover = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20course%20cover%20with%20book%20and%20computer&image_size=square'

const RenderCourseList = defineComponent({
  props: {
    list: { type: Array, default: () => [] },
    total: { type: Number, default: 0 }
  },
  emits: ['update'],
  setup(props, { emit }) {
    if (props.list.length === 0) {
      return () => h(ElEmpty, { description: '暂无课程数据' }, {
        default: () => h(ElButton, { 
          type: 'primary', 
          onClick: () => router.push('/courses') 
        }, '去浏览课程')
      })
    }

    return () => h('div', { class: 'course-list' }, [
      ...props.list.map(item => h(ElCard, {
        key: item.id,
        class: 'course-item-card',
        shadow: 'hover'
      }, {
        default: () => h('div', { class: 'course-item' }, [
          h('div', { class: 'course-thumb' }, [
            h('img', { 
              src: item.coverImage || defaultCover,
              alt: item.courseName,
              style: 'width: 120px; height: 80px; object-fit: cover; border-radius: 4px;'
            })
          ]),
          h('div', { class: 'course-info' }, [
            h('div', { class: 'course-title-row' }, [
              h('h3', { 
                class: 'course-name',
                onClick: () => goToDetail(item.courseId)
              }, item.courseName),
              item.isCompleted 
                ? h(ElTag, { type: 'success' }, '已完成')
                : h(ElTag, { type: 'primary' }, '学习中')
            ]),
            h('div', { class: 'progress-section' }, [
              h('div', { class: 'progress-info' }, [
                h('span', {}, `学习进度：${item.progress || 0}%`),
                h('span', {}, `已学习 ${item.learnDuration || 0} 分钟`)
              ]),
              h(ElProgress, { 
                percentage: item.progress || 0,
                status: item.isCompleted ? 'success' : '',
                style: 'margin-top: 8px;'
              })
            ]),
            h('div', { class: 'course-actions' }, [
              h(ElButton, {
                type: 'primary',
                size: 'small',
                onClick: () => goToDetail(item.courseId)
              }, {
                default: () => [h(VideoPlay), ' 继续学习']
              })
            ])
          ])
        ])
      }))
    ])
  }
})

onMounted(() => {
  getMyCourses()
})
</script>

<style scoped lang="scss">
.my-courses {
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

.courses-container {
  min-height: 400px;

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
}

.course-list {
  .course-item-card {
    margin-bottom: 16px;

    :deep(.el-card__body) {
      padding: 16px;
    }
  }

  .course-item {
    display: flex;
    gap: 20px;
  }

  .course-thumb {
    flex-shrink: 0;
  }

  .course-info {
    flex: 1;
    display: flex;
    flex-direction: column;

    .course-title-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;

      .course-name {
        font-size: 16px;
        font-weight: bold;
        margin: 0;
        cursor: pointer;
        color: #303133;
        transition: color 0.2s;

        &:hover {
          color: #409eff;
        }
      }
    }

    .progress-section {
      flex: 1;

      .progress-info {
        display: flex;
        justify-content: space-between;
        font-size: 13px;
        color: #606266;
      }
    }

    .course-actions {
      margin-top: 12px;
    }
  }
}
</style>
