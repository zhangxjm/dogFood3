<template>
  <div>
    <div class="flex flex-between mb-20">
      <h2 style="margin: 0;">评价管理</h2>
    </div>
    
    <div class="search-bar">
      <el-select v-model="rating" placeholder="评分筛选" clearable @change="search" style="width: 150px;">
        <el-option :value="1" label="1星" />
        <el-option :value="2" label="2星" />
        <el-option :value="3" label="3星" />
        <el-option :value="4" label="4星" />
        <el-option :value="5" label="5星" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    
    <el-table :data="reviews" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="用户" width="150">
        <template #default="{ row }">
          <div class="user-info">
            <el-avatar :size="32" :src="row.user_avatar">
              {{ row.user_name?.charAt(0)?.toUpperCase() }}
            </el-avatar>
            <span class="username">{{ row.user_name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="campsite_id" label="营地ID" width="100" />
      <el-table-column prop="rating" label="评分" width="150">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled size="small" />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" min-width="250">
        <template #default="{ row }">
          <div v-if="row.content" class="review-content">
            {{ row.content }}
          </div>
          <span v-else style="color: #999;">暂无文字评价</span>
        </template>
      </el-table-column>
      <el-table-column prop="images" label="图片" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.images && row.images.length > 0"
            :src="row.images[0]"
            :preview-src-list="row.images"
            :initial-index="0"
            fit="cover"
            style="width: 60px; height: 60px; border-radius: 4px;"
          />
          <span v-else style="color: #999;">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="created_at" label="创建时间" width="180">
        <template #default="{ row }">
          {{ row.created_at }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="perPage"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchReviews"
        @current-change="fetchReviews"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const reviews = ref([])
const rating = ref(null)
const page = ref(1)
const perPage = ref(10)
const total = ref(0)
const loading = ref(false)

const fetchReviews = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (rating.value) params.rating = rating.value
    
    const res = await api.reviews.getList(params)
    if (res.success) {
      reviews.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchReviews()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该评价？删除后无法恢复。', '删除确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.reviews.delete(row.id)
    if (res.success) {
      ElMessage.success('删除成功')
      fetchReviews()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

onMounted(() => {
  fetchReviews()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}
.username {
  font-size: 14px;
}
.review-content {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
