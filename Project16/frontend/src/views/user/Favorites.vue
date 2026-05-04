<template>
  <el-card class="favorites-card">
    <template #header>
      <div class="card-header">
        <span>我的收藏</span>
        <el-tag size="small" type="info">{{ total }} 首诗词</el-tag>
      </div>
    </template>
    
    <div v-loading="loading" class="favorites-list">
      <el-empty v-if="favorites.length === 0" description="暂无收藏的诗词" />
      
      <el-row v-else :gutter="20">
        <el-col :span="12" v-for="item in favorites" :key="item.poetry.id">
          <el-card class="poetry-item" shadow="hover" @click="handleViewDetail(item.poetry)">
            <div class="poetry-title">
              <span>{{ item.poetry.title }}</span>
              <el-icon class="remove-icon" @click.stop="handleRemoveFavorite(item)">
                <Delete />
              </el-icon>
            </div>
            <div class="poetry-author">
              <el-tag size="small" type="info">{{ item.poetry.dynasty_name || '' }}</el-tag>
              <span>{{ item.poetry.author_name || '佚名' }}</span>
            </div>
            <div class="poetry-content">
              {{ item.poetry.content.substring(0, 60) }}...
            </div>
            <div class="poetry-meta">
              <span class="meta-item">
                <el-icon><View /></el-icon> {{ item.poetry.view_count || 0 }}
              </span>
              <span class="meta-item">
                <el-icon><ChatDotRound /></el-icon> {{ item.poetry.comment_count || 0 }}
              </span>
              <span class="meta-item">
                <el-icon><Star /></el-icon> {{ item.poetry.like_count || 0 }}
              </span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div v-if="favorites.length > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchFavorites"
        @current-change="fetchFavorites"
      />
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { poetryApi, interactionApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const favorites = ref([])
const page = ref(1)
const size = ref(12)
const total = ref(0)

const fetchFavorites = async () => {
  loading.value = true
  try {
    const data = await poetryApi.getMyFavorites({
      page: page.value,
      size: size.value
    })
    favorites.value = data.items
    total.value = data.total
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleViewDetail = (poetry) => {
  router.push(`/poetries/${poetry.id}`)
}

const handleRemoveFavorite = (item) => {
  ElMessageBox.confirm('确定要取消收藏这首诗词吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await interactionApi.toggleFavorite(item.poetry.id)
      ElMessage.success('已取消收藏')
      fetchFavorites()
    } catch (error) {
      console.error('取消收藏失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style lang="scss" scoped>
.favorites-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  .poetry-item {
    margin-bottom: 20px;
    cursor: pointer;
    
    .poetry-title {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 16px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 10px;
      
      .remove-icon {
        color: #c0c4cc;
        font-size: 16px;
        padding: 5px;
        
        &:hover {
          color: #f56c6c;
        }
      }
    }
    
    .poetry-author {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;
      font-size: 14px;
      color: #606266;
    }
    
    .poetry-content {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      margin-bottom: 12px;
    }
    
    .poetry-meta {
      display: flex;
      gap: 20px;
      font-size: 12px;
      color: #909399;
      
      .meta-item {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
  
  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
