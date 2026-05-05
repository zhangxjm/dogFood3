<template>
  <div class="recipe-detail-page">
    <div class="container" v-loading="loading">
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/recipes' }">菜谱列表</el-breadcrumb-item>
        <el-breadcrumb-item>{{ recipe?.title }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div v-if="recipe" class="recipe-detail">
        <div class="recipe-header">
          <div class="recipe-image">
            <el-image
              :src="recipe.cover_image || 'https://picsum.photos/600/400'"
              :preview-src-list="[recipe.cover_image || 'https://picsum.photos/600/400']"
              fit="cover"
            />
          </div>
          <div class="recipe-info">
            <h1>{{ recipe.title }}</h1>
            <div class="recipe-meta">
              <span class="author">
                <el-avatar :size="32" :src="recipe.author_avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span>{{ recipe.author_name }}</span>
              </span>
              <span class="category" v-if="recipe.category_name">
                <el-tag type="primary">{{ recipe.category_name }}</el-tag>
              </span>
              <span class="cuisine" v-if="recipe.cuisine_name">
                <el-tag type="success">{{ recipe.cuisine_name }}</el-tag>
              </span>
              <span class="difficulty" :class="recipe.difficulty">
                {{ getDifficultyText(recipe.difficulty) }}
              </span>
            </div>
            <p class="recipe-desc">{{ recipe.description }}</p>
            <div class="recipe-stats">
              <div class="stat-item">
                <el-icon><Timer /></el-icon>
                <span>{{ recipe.cook_time }}分钟</span>
              </div>
              <div class="stat-item">
                <el-icon><UserFilled /></el-icon>
                <span>{{ recipe.servings }}人份</span>
              </div>
              <div class="stat-item">
                <el-icon><View /></el-icon>
                <span>{{ recipe.view_count }}浏览</span>
              </div>
              <div class="stat-item">
                <el-icon><Heart /></el-icon>
                <span>{{ recipe.like_count }}点赞</span>
              </div>
              <div class="stat-item">
                <el-icon><Star /></el-icon>
                <span>{{ recipe.favorite_count }}收藏</span>
              </div>
            </div>
            <div class="action-buttons" v-if="userStore.isLoggedIn">
              <el-button
                :type="isLiked ? 'primary' : 'default'"
                :icon="isLiked ? 'HeartFilled' : 'Heart'"
                @click="toggleLike"
              >
                {{ isLiked ? '已点赞' : '点赞' }}
              </el-button>
              <el-button
                :type="isFavorited ? 'primary' : 'default'"
                :icon="isFavorited ? 'StarFilled' : 'Star'"
                @click="toggleFavorite"
              >
                {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
              <el-button :icon="Share">分享</el-button>
            </div>
          </div>
        </div>

        <div class="recipe-section" v-if="recipe.ingredients?.length">
          <h2><el-icon><Document /></el-icon> 食材用料</h2>
          <div class="ingredients-list">
            <div
              class="ingredient-item"
              v-for="ingredient in recipe.ingredients"
              :key="ingredient.id"
            >
              <span class="ingredient-name">{{ ingredient.name }}</span>
              <span class="ingredient-quantity">{{ ingredient.quantity }}{{ ingredient.unit || '' }}</span>
            </div>
          </div>
        </div>

        <div class="recipe-section" v-if="recipe.steps?.length">
          <h2><el-icon><List /></el-icon> 做法步骤</h2>
          <div class="steps-list">
            <div class="step-item" v-for="step in recipe.steps" :key="step.id">
              <div class="step-number">{{ step.step_number }}</div>
              <div class="step-content">
                <p class="step-desc">{{ step.description }}</p>
                <el-image
                  v-if="step.image"
                  :src="step.image"
                  :preview-src-list="[step.image]"
                  class="step-image"
                  fit="cover"
                />
              </div>
            </div>
          </div>
        </div>

        <div class="recipe-section">
          <h2><el-icon><ChatDotRound /></el-icon> 评论 ({{ recipe.comment_count }})</h2>
          
          <div class="comment-form" v-if="userStore.isLoggedIn">
            <el-avatar :size="36" :src="userStore.user?.avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="form-content">
              <el-input
                v-model="commentContent"
                type="textarea"
                :rows="2"
                placeholder="写下你的评论..."
                maxlength="500"
                show-word-limit
              />
              <div class="form-actions">
                <el-checkbox v-model="isAnonymous">匿名评论</el-checkbox>
                <el-button type="primary" :loading="commenting" @click="submitComment">
                  发表评论
                </el-button>
              </div>
            </div>
          </div>
          <div v-else class="login-tip">
            <el-button type="text" @click="$router.push('/login')">登录后发表评论</el-button>
          </div>

          <div class="comments-list" v-loading="commentsLoading">
            <div class="comment-item" v-for="comment in comments" :key="comment.id">
              <el-avatar :size="40" :src="comment.user_avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">
                    {{ comment.is_anonymous ? '匿名用户' : comment.user_name }}
                  </span>
                  <span class="comment-time">{{ formatTime(comment.created_at) }}</span>
                </div>
                <p class="comment-text">{{ comment.content }}</p>
                <div class="comment-actions">
                  <el-button
                    :type="comment.is_liked ? 'primary' : 'text'"
                    size="small"
                    @click="toggleCommentLike(comment)"
                  >
                    <el-icon><Heart /></el-icon>
                    {{ comment.like_count }}
                  </el-button>
                  <el-button
                    v-if="userStore.isLoggedIn"
                    type="text"
                    size="small"
                    @click="showReplyForm(comment)"
                  >
                    回复
                  </el-button>
                </div>
                <div class="reply-form" v-if="replyingTo === comment.id">
                  <el-input
                    v-model="replyContent"
                    type="textarea"
                    :rows="2"
                    placeholder="回复评论..."
                  />
                  <div class="reply-actions">
                    <el-button size="small" @click="cancelReply">取消</el-button>
                    <el-button type="primary" size="small" :loading="replying" @click="submitReply(comment)">
                      回复
                    </el-button>
                  </div>
                </div>
                <div class="replies" v-if="comment.replies?.length">
                  <div class="reply-item" v-for="reply in comment.replies" :key="reply.id">
                    <el-avatar :size="28" :src="reply.user_avatar">
                      <el-icon><User /></el-icon>
                    </el-avatar>
                    <div class="reply-content">
                      <span class="reply-author">
                        {{ reply.is_anonymous ? '匿名用户' : reply.user_name }}
                      </span>
                      <span class="reply-text">{{ reply.content }}</span>
                      <span class="reply-time">{{ formatTime(reply.created_at) }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-if="comments.length === 0 && !commentsLoading" description="暂无评论" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const recipe = ref(null)
const comments = ref([])
const commentsLoading = ref(false)
const commentContent = ref('')
const isAnonymous = ref(false)
const commenting = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')
const replying = ref(false)
const isLiked = ref(false)
const isFavorited = ref(false)

const difficultyMap = {
  easy: '简单',
  medium: '中等',
  hard: '困难',
}

const getDifficultyText = (difficulty) => difficultyMap[difficulty] || '中等'

const formatTime = (time) => {
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const fetchRecipe = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const response = await api.get(`/api/recipes/${id}/`)
    recipe.value = response.data
    
    if (userStore.isLoggedIn) {
      checkLikeStatus()
      checkFavoriteStatus()
    }
  } catch (error) {
    console.error('Failed to fetch recipe:', error)
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  commentsLoading.value = true
  try {
    const response = await api.get(`/api/comments/`, {
      params: { recipe: route.params.id },
    })
    comments.value = response.data.results || response.data
  } catch (error) {
    console.error('Failed to fetch comments:', error)
  } finally {
    commentsLoading.value = false
  }
}

const checkLikeStatus = async () => {
  try {
    const response = await api.get('/api/likes/', {
      params: { recipe: route.params.id },
    })
    isLiked.value = (response.data.results || response.data).length > 0
  } catch (error) {
    console.error('Failed to check like status:', error)
  }
}

const checkFavoriteStatus = async () => {
  try {
    const response = await api.get('/api/favorites/', {
      params: { recipe: route.params.id },
    })
    isFavorited.value = (response.data.results || response.data).length > 0
  } catch (error) {
    console.error('Failed to check favorite status:', error)
  }
}

const toggleLike = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await api.post('/api/likes/', { recipe: route.params.id })
    isLiked.value = !isLiked.value
    if (isLiked.value) {
      recipe.value.like_count++
      ElMessage.success('点赞成功')
    } else {
      recipe.value.like_count--
      ElMessage.success('已取消点赞')
    }
  } catch (error) {
    console.error('Failed to toggle like:', error)
  }
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await api.post('/api/favorites/', { recipe: route.params.id })
    isFavorited.value = !isFavorited.value
    if (isFavorited.value) {
      recipe.value.favorite_count++
      ElMessage.success('收藏成功')
    } else {
      recipe.value.favorite_count--
      ElMessage.success('已取消收藏')
    }
  } catch (error) {
    console.error('Failed to toggle favorite:', error)
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commenting.value = true
  try {
    await api.post('/api/comments/', {
      recipe: route.params.id,
      content: commentContent.value,
      is_anonymous: isAnonymous.value,
    })
    commentContent.value = ''
    isAnonymous.value = false
    ElMessage.success('评论成功')
    fetchComments()
  } catch (error) {
    console.error('Failed to submit comment:', error)
  } finally {
    commenting.value = false
  }
}

const showReplyForm = (comment) => {
  replyingTo.value = comment.id
  replyContent.value = ''
}

const cancelReply = () => {
  replyingTo.value = null
  replyContent.value = ''
}

const submitReply = async (comment) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  try {
    await api.post('/api/comments/', {
      recipe: route.params.id,
      parent: comment.id,
      content: replyContent.value,
    })
    cancelReply()
    ElMessage.success('回复成功')
    fetchComments()
  } catch (error) {
    console.error('Failed to submit reply:', error)
  } finally {
    replying.value = false
  }
}

const toggleCommentLike = async (comment) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await api.post(`/api/comments/${comment.id}/like/`)
    comment.is_liked = !comment.is_liked
    if (comment.is_liked) {
      comment.like_count++
    } else {
      comment.like_count--
    }
  } catch (error) {
    console.error('Failed to toggle comment like:', error)
  }
}

onMounted(() => {
  fetchRecipe()
  fetchComments()
})
</script>

<style scoped>
.recipe-detail-page {
  background: #f5f5f5;
  min-height: calc(100vh - 140px);
  padding: 20px 0;
}

.breadcrumb {
  margin-bottom: 20px;
}

.recipe-detail {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
}

.recipe-header {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
}

.recipe-image {
  width: 400px;
  flex-shrink: 0;
}

.recipe-image .el-image {
  width: 100%;
  height: 300px;
  border-radius: 12px;
  overflow: hidden;
}

.recipe-info {
  flex: 1;
}

.recipe-info h1 {
  font-size: 28px;
  margin-bottom: 16px;
  color: #333;
}

.recipe-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.author {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
}

.difficulty {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
}

.difficulty.easy {
  background: #67c23a;
}

.difficulty.medium {
  background: #e6a23c;
}

.difficulty.hard {
  background: #f56c6c;
}

.recipe-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 20px;
}

.recipe-stats {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.recipe-section {
  margin-bottom: 30px;
}

.recipe-section h2 {
  font-size: 20px;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #409EFF;
  display: flex;
  align-items: center;
  gap: 8px;
}

.ingredients-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.ingredient-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.ingredient-name {
  color: #333;
  font-weight: 500;
}

.ingredient-quantity {
  color: #666;
}

.steps-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.step-item {
  display: flex;
  gap: 16px;
}

.step-number {
  width: 40px;
  height: 40px;
  background: #409EFF;
  border-radius: 50%;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  flex-shrink: 0;
}

.step-content {
  flex: 1;
}

.step-desc {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 12px;
  color: #333;
}

.step-image {
  width: 200px;
  height: 150px;
  border-radius: 8px;
}

.comment-form {
  display: flex;
  gap: 12px;
  margin-bottom: 30px;
}

.form-content {
  flex: 1;
}

.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.login-tip {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 500;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-text {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  margin-bottom: 8px;
}

.comment-actions {
  display: flex;
  gap: 12px;
}

.reply-form,
.reply-item {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
}

.reply-content {
  flex: 1;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.reply-author {
  font-weight: 500;
  color: #409EFF;
  margin-right: 8px;
}

.reply-text {
  color: #333;
}

.reply-time {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}
</style>
