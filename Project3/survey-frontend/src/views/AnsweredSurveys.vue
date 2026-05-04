<template>
  <div class="answered-surveys-container">
    <el-card>
      <template #header>
        <span>我已填的问卷</span>
      </template>

      <el-table :data="surveyList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="问卷标题" min-width="200">
          <template #default="{ row }">
            <span class="survey-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="创建者" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answerCount" label="总回答数" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="info"
              link
              size="small"
              @click="goStatistics(row)"
              v-if="row.status !== 'draft'"
            >
              <el-icon><DataAnalysis /></el-icon> 查看统计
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

      <el-empty v-if="!loading && surveyList.length === 0" description="暂无已填问卷" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { DataAnalysis } from '@element-plus/icons-vue'
import { getAnsweredSurveys } from '@/api/survey'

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

const goStatistics = (row) => {
  router.push(`/statistics/${row.id}`)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAnsweredSurveys({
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

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.answered-surveys-container {
  max-width: 1000px;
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
