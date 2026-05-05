<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">我的评价</h1>
      </div>
      
      <div v-if="reviews.length === 0 && !loading" class="empty-state">
        <el-icon :size="60"><ChatLineSquare /></el-icon>
        <p>暂无评价</p>
      </div>
      
      <div v-else>
        <el-card v-for="review in reviews" :key="review.id" class="mb-20">
          <div class="flex gap-15">
            <el-avatar :size="50">
              <img v-if="review.user_avatar" :src="review.user_avatar" />
              <el-icon v-else :size="28"><User /></el-icon>
            </el-avatar>
            <div style="flex: 1;">
              <div class="flex flex-between mb-10">
                <div>
                  <span style="font-weight: 600; font-size: 16px;">{{ review.user_name }}</span>
                  <span class="ml-15" style="color: #909399;">{{ review.created_at }}</span>
                </div>
                <el-rate v-model="review.rating" disabled size="small" />
              </div>
              <p style="color: #606266; line-height: 1.6;">{{ review.content || '暂无评价内容' }}</p>
              <div v-if="review.images && review.images.length > 0" class="flex gap-10 mt-10">
                <el-image
                  v-for="(img, index) in review.images"
                  :key="index"
                  :src="img"
                  :preview-src-list="review.images"
                  fit="cover"
                  style="width: 100px; height: 100px; border-radius: 4px;"
                />
              </div>
            </div>
          </div>
        </el-card>
      </div>
      
      <div class="pagination-container" v-if="total > 0">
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'
import Header from '@/components/Header.vue'
import { ChatLineSquare, User } from '@element-plus/icons-vue'

const reviews = ref([])
const page = ref(1)
const perPage = ref(10)
const total = ref(0)
const loading = ref(false)

const fetchReviews = async () => {
  loading.value = true
  try {
    const res = await api.reviews.getList({
      page: page.value,
      per_page: perPage.value
    })
    if (res.success) {
      reviews.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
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
.mb-10 {
  margin-bottom: 10px;
}
.ml-15 {
  margin-left: 15px;
}
.mt-10 {
  margin-top: 10px;
}
</style>
