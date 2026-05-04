<template>
  <el-card class="admin-card">
    <template #header>
      <div class="card-header">
        <span>评论管理</span>
      </div>
    </template>
    
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="关键词">
        <el-input
          v-model="searchForm.keyword"
          placeholder="评论内容/用户名"
          clearable
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </el-form-item>
    </el-form>
    
    <div v-loading="loading" class="comments-list">
      <el-empty v-if="comments.length === 0" description="暂无评论数据" />
      
      <div v-else class="comment-items">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <el-avatar :size="40" icon="User" />
            <div class="user-info">
              <span class="username">{{ comment.user_username }}</span>
              <span class="time">{{ formatTime(comment.created_at) }}</span>
            </div>
            <div class="poetry-info">
              <span>评论诗词: </span>
              <span class="poetry-title" @click="handleViewPoetry(comment.poetry_id)">
                {{ comment.poetry_title }}
              </span>
            </div>
          </div>
          <div class="comment-content">
            {{ comment.content }}
          </div>
          <div class="comment-footer">
            <el-button type="danger" link size="small" @click="handleDelete(comment)">
              <el-icon><Delete /></el-icon>
              删除评论
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <div v-if="comments.length > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchComments"
        @current-change="fetchComments"
      />
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { adminApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const comments = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const searchForm = reactive({
  keyword: ''
})

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const fetchComments = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const data = await adminApi.getComments(params)
    comments.value = data.items || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取评论列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchComments()
}

const handleViewPoetry = (poetryId) => {
  router.push(`/poetries/${poetryId}`)
}

const handleDelete = (comment) => {
  ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.deleteComment(comment.id)
      ElMessage.success('删除成功')
      fetchComments()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchComments()
})
</script>

<style lang="scss" scoped>
.admin-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
  
  .comment-items {
    .comment-item {
      padding: 15px;
      border: 1px solid #ebeef5;
      border-radius: 4px;
      margin-bottom: 15px;
      
      .comment-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .user-info {
          display: flex;
          flex-direction: column;
          
          .username {
            font-weight: bold;
            color: #303133;
          }
          
          .time {
            font-size: 12px;
            color: #909399;
          }
        }
        
        .poetry-info {
          margin-left: auto;
          font-size: 13px;
          color: #606266;
          
          .poetry-title {
            color: #409eff;
            cursor: pointer;
            
            &:hover {
              text-decoration: underline;
            }
          }
        }
      }
      
      .comment-content {
        font-size: 14px;
        color: #303133;
        line-height: 1.8;
        margin-bottom: 10px;
        padding: 10px;
        background-color: #f5f7fa;
        border-radius: 4px;
      }
      
      .comment-footer {
        display: flex;
        justify-content: flex-end;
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
