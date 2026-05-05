<template>
  <div class="course-list">
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryParams" size="default">
        <el-form-item label="课程名称">
          <el-input v-model="queryParams.courseName" placeholder="请输入课程名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="课程分类">
          <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable>
            <el-option v-for="item in categories" :key="item.id" :label="item.categoryName" :value="item.id" />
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

    <div v-loading="loading" class="course-grid">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="6" v-for="course in courseList" :key="course.id">
          <el-card class="course-card" shadow="hover" @click="goToDetail(course.id)">
            <div class="course-cover">
              <img :src="course.coverImage || defaultCover" alt="课程封面" />
              <div class="course-duration">
                <el-icon><Timer /></el-icon>
                {{ course.duration }}分钟
              </div>
            </div>
            <div class="course-info">
              <h3 class="course-title" :title="course.courseName">{{ course.courseName }}</h3>
              <p class="course-desc" :title="course.description">{{ course.description || '暂无描述' }}</p>
              <div class="course-stats">
                <span class="view-count">
                  <el-icon><View /></el-icon>
                  {{ course.viewCount || 0 }}次学习
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="!loading && courseList.length === 0" description="暂无课程数据" />
    </div>

    <el-pagination
      v-if="total > 0"
      class="pagination"
      background
      layout="total, sizes, prev, pager, next, jumper"
      :page-sizes="[8, 16, 24, 48]"
      :page-size="queryParams.pageSize"
      :current-page="queryParams.pageNum"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Timer, View } from '@element-plus/icons-vue'
import { getCourseList, getCourseCategoryTree } from '@/api/course'

const router = useRouter()
const loading = ref(false)
const categories = ref([])
const courseList = ref([])
const total = ref(0)

const defaultCover = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20course%20cover%20with%20book%20and%20computer&image_size=square'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 8,
  courseName: '',
  categoryId: undefined
})

const getCategories = async () => {
  try {
    const res = await getCourseCategoryTree()
    const flattenCategories = (list) => {
      let result = []
      list.forEach(item => {
        result.push({ id: item.id, categoryName: item.categoryName })
        if (item.children && item.children.length > 0) {
          result = result.concat(flattenCategories(item.children))
        }
      })
      return result
    }
    categories.value = flattenCategories(res.data || [])
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const getCourseListData = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.categoryId) delete params.categoryId
    const res = await getCourseList(params)
    courseList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getCourseListData()
}

const handleReset = () => {
  queryParams.courseName = ''
  queryParams.categoryId = undefined
  handleSearch()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  getCourseListData()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  getCourseListData()
}

const goToDetail = (id) => {
  router.push(`/courses/${id}`)
}

onMounted(() => {
  getCategories()
  getCourseListData()
})
</script>

<style scoped lang="scss">
.course-list {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.course-grid {
  min-height: 300px;
}

.course-card {
  cursor: pointer;
  margin-bottom: 20px;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }

  :deep(.el-card__body) {
    padding: 0;
  }
}

.course-cover {
  position: relative;
  width: 100%;
  height: 150px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .course-duration {
    position: absolute;
    bottom: 10px;
    right: 10px;
    background: rgba(0, 0, 0, 0.6);
    color: #fff;
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.course-info {
  padding: 15px;

  .course-title {
    font-size: 14px;
    font-weight: bold;
    margin: 0 0 8px 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .course-desc {
    font-size: 12px;
    color: #909399;
    margin: 0 0 10px 0;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    min-height: 36px;
  }

  .course-stats {
    .view-count {
      font-size: 12px;
      color: #606266;
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
