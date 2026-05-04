<template>
  <div class="my-reviews" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">我的评价</span>
      </template>
      
      <el-table :data="reviews" v-loading="loading" style="width: 100%">
        <el-table-column label="剧本" width="200">
          <template #default="scope">
            {{ scope.row.script?.title || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="评分" width="150">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled show-text />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" />
        <el-table-column label="是否匿名" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.is_anonymous" type="info">匿名</el-tag>
            <span v-else>否</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="点赞数" width="80">
          <template #default="scope">
            <el-icon><GoodFilled /></el-icon>
            <span style="margin-left: 5px">{{ scope.row.like_count }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope.row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="fetchReviews"
        @current-change="fetchReviews"
      />
      
      <el-empty v-if="reviews.length === 0 && !loading" description="暂无评价记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getReviewList } from '@/api/reviews'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const reviews = ref([])

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const types = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  return texts[status] || '未知'
}

const viewDetail = (id) => {
  router.push({ path: '/my-reviews', query: { id } })
}

const fetchReviews = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      page_size: pagination.value.pageSize
    }
    const res = await getReviewList(params)
    if (res) {
      reviews.value = res.results || []
      pagination.value.total = res.count || 0
    }
  } catch (error) {
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchReviews()
})
</script>
