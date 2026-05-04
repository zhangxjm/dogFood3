<template>
  <el-container class="detail-container">
    <AppHeader />
    <el-main class="detail-main">
      <div class="page-container" v-loading="loading">
        <el-card v-if="poetry" class="detail-card">
          <div class="detail-header">
            <h1 class="title">{{ poetry.title }}</h1>
            <div class="meta">
              <span v-if="poetry.dynasty">
                【{{ poetry.dynasty.name }}】
              </span>
              <span class="author" v-if="poetry.poet">
                {{ poetry.poet.name }}
              </span>
              <span class="author" v-else-if="poetry.author_user">
                网友原创 · {{ poetry.author_user.nickname || poetry.author_user.username }}
              </span>
              <el-tag size="small" v-if="poetry.poetry_type !== '诗'">
                {{ poetry.poetry_type }}
              </el-tag>
              <el-tag size="small" v-if="poetry.metrical_pattern" type="info">
                {{ poetry.metrical_pattern }}
              </el-tag>
            </div>
          </div>

          <div class="detail-content">
            {{ poetry.content }}
          </div>

          <div class="detail-section" v-if="poetry.annotation">
            <div class="section-title">注释</div>
            <div class="section-content">{{ poetry.annotation }}</div>
          </div>

          <div class="detail-section" v-if="poetry.translation">
            <div class="section-title">译文</div>
            <div class="section-content">{{ poetry.translation }}</div>
          </div>

          <div class="detail-section" v-if="poetry.appreciation">
            <div class="section-title">赏析</div>
            <div class="section-content">{{ poetry.appreciation }}</div>
          </div>

          <div class="action-bar">
            <el-button
              :type="isLiked ? 'primary' : 'default'"
              :icon="isLiked ? 'Star' : 'Star'"
              @click="handleLike"
            >
              {{ isLiked ? '已点赞' : '点赞' }} ({{ poetry.like_count }})
            </el-button>
            <el-button
              :type="isFavorited ? 'primary' : 'default'"
              :icon="isFavorited ? 'Collection' : 'Collection'"
              @click="handleFavorite"
            >
              {{ isFavorited ? '已收藏' : '收藏' }} ({{ poetry.favorite_count }})
            </el-button>
            <el-button icon="Share">
              分享
            </el-button>
          </div>

          <div class="comment-section" v-if="userStore.isLoggedIn">
            <h3>发表评论</h3>
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="3"
              placeholder="写下您的评论..."
              maxlength="500"
              show-word-limit
            />
            <div class="comment-actions">
              <el-button type="primary" @click="submitComment" :loading="submitting">
                发表评论
              </el-button>
            </div>
          </div>
          <div v-else class="login-prompt">
            <el-text type="info">
              登录后可以发表评论和互动
              <el-button type="primary" link @click="router.push('/login')">立即登录</el-button>
            </el-text>
          </div>

          <div class="comment-section">
            <h3>评论列表 ({{ commentTotal }})</h3>
            <div v-loading="loadingComments">
              <div v-if="comments.length === 0" class="empty-comments">
                <el-empty description="暂无评论，快来抢沙发吧" :image-size="80" />
              </div>
              <div v-else class="comment-list">
                <div
                  v-for="comment in comments"
                  :key="comment.id"
                  class="comment-item"
                >
                  <div class="comment-header">
                    <div class="comment-user">
                      <el-avatar :size="32" icon="User" />
                      <span class="username">
                        {{ comment.user?.nickname || comment.user?.username }}
                      </span>
                    </div>
                    <span class="comment-time">
                      {{ formatTime(comment.created_at) }}
                    </span>
                  </div>
                  <div class="comment-content">{{ comment.content }}</div>
                </div>
              </div>
            </div>
            
            <div v-if="comments.length > 0" class="pagination-wrapper">
              <el-pagination
                v-model:current-page="commentPage"
                :page-size="10"
                :total="commentTotal"
                layout="prev, pager, next"
                @current-change="fetchComments"
              />
            </div>
          </div>
        </el-card>
      </div>
    </el-main>
    <AppFooter />
  </el-container>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { poetryApi, interactionApi } from '@/api'
import { useUserStore } from '@/store/user'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const loadingComments = ref(false)
const submitting = ref(false)
const poetry = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentPage = ref(1)
const commentTotal = ref(0)
const isLiked = ref(false)
const isFavorited = ref(false)

const poetryId = computed(() => parseInt(route.params.id))

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const fetchPoetry = async () => {
  loading.value = true
  try {
    poetry.value = await poetryApi.getById(poetryId.value)
  } catch (error) {
    console.error('获取诗词详情失败:', error)
    ElMessage.error('获取诗词详情失败')
  } finally {
    loading.value = false
  }
}

const checkInteractionStatus = async () => {
  if (!userStore.isLoggedIn) return
  
  try {
    const [likeRes, favoriteRes] = await Promise.all([
      interactionApi.checkLike(poetryId.value),
      interactionApi.checkFavorite(poetryId.value)
    ])
    isLiked.value = likeRes.liked
    isFavorited.value = favoriteRes.favorited
  } catch (error) {
    console.error('检查互动状态失败:', error)
  }
}

const fetchComments = async () => {
  loadingComments.value = true
  try {
    const data = await interactionApi.getPoetryComments(poetryId.value, {
      page: commentPage.value,
      size: 10
    })
    comments.value = data.items
    commentTotal.value = data.total
  } catch (error) {
    console.error('获取评论列表失败:', error)
  } finally {
    loadingComments.value = false
  }
}

const handleLike = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const result = await interactionApi.toggleLike(poetryId.value)
    isLiked.value = result.liked
    poetry.value.like_count = result.like_count
    ElMessage.success(result.message)
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const handleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const result = await interactionApi.toggleFavorite(poetryId.value)
    isFavorited.value = result.favorited
    poetry.value.favorite_count = result.favorite_count
    ElMessage.success(result.message)
  } catch (error) {
    console.error('收藏失败:', error)
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  submitting.value = true
  try {
    await interactionApi.createComment({
      poetry_id: poetryId.value,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论发表成功')
    commentContent.value = ''
    commentPage.value = 1
    fetchComments()
    poetry.value.comment_count += 1
  } catch (error) {
    console.error('发表评论失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchPoetry()
  fetchComments()
  checkInteractionStatus()
})
</script>

<style lang="scss" scoped>
.detail-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.detail-main {
  flex: 1;
}

.detail-card {
  max-width: 800px;
  margin: 0 auto;
}

.empty-comments {
  padding: 20px 0;
}

.login-prompt {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
}
</style>
