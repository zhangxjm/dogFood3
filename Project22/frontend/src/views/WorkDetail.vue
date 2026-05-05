<template>
  <div class="work-detail">
    <el-row :gutter="20">
      <el-col :span="18">
        <el-card shadow="hover">
          <template #header>
            <div>
              <h2 style="margin: 0 0 15px 0; font-size: 24px;">{{ work.title }}</h2>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <div style="display: flex; align-items: center; gap: 15px;">
                  <el-avatar :size="40">{{ work.author_id }}</el-avatar>
                  <div>
                    <div style="font-size: 16px; font-weight: bold;">作者 ID: {{ work.author_id }}</div>
                    <div style="font-size: 12px; color: #909399;">{{ formatDate(work.created_at) }}</div>
                  </div>
                  <el-button v-if="currentUser && currentUser.id !== work.author_id" type="primary" size="small" @click="handleFollow">
                    <el-icon><Plus /></el-icon>
                    关注作者
                  </el-button>
                </div>
                <div style="display: flex; gap: 20px; font-size: 14px; color: #909399;">
                  <span><el-icon><View /></el-icon> {{ work.views }} 浏览</span>
                  <span><el-icon><ChatDotRound /></el-icon> {{ work.comments_count }} 评论</span>
                  <span><el-icon><Star /></el-icon> {{ work.likes_count }} 点赞</span>
                </div>
              </div>
            </div>
          </template>
          
          <!-- 作品封面/预览 -->
          <div style="margin-bottom: 20px; text-align: center;">
            <div style="width: 100%; max-height: 500px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px;"></div>
          </div>
          
          <!-- 作品描述 -->
          <div style="margin-bottom: 20px;">
            <h4 style="margin: 0 0 10px 0; font-size: 16px;">作品简介</h4>
            <p style="margin: 0; font-size: 14px; line-height: 1.8; color: #606266;">{{ work.description }}</p>
          </div>
          
          <!-- 作品内容 -->
          <div v-if="work.type === 'novel'" style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #ebeef5;">
            <h4 style="margin: 0 0 15px 0; font-size: 16px;">正文内容</h4>
            <div class="content" style="font-size: 15px; line-height: 2; color: #303133;">
              {{ work.content }}
            </div>
          </div>
          
          <!-- 互动按钮 -->
          <div style="margin-top: 30px; padding-top: 20px; border-top: 1px solid #ebeef5; display: flex; gap: 15px;">
            <el-button :type="liked ? 'danger' : 'default'" @click="handleLike">
              <el-icon><Star /></el-icon>
              {{ liked ? '已点赞' : '点赞' }}
            </el-button>
            <el-button :type="favorited ? 'warning' : 'default'" @click="handleFavorite">
              <el-icon><Collection /></el-icon>
              {{ favorited ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </el-card>
        
        <!-- 评论区 -->
        <el-card shadow="hover" style="margin-top: 20px;">
          <template #header>
            <h3 style="margin: 0;">评论区 ({{ comments.length }})</h3>
          </template>
          
          <!-- 发表评论 -->
          <div v-if="currentUser" style="margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid #ebeef5;">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="3"
              placeholder="发表你的评论..."
              maxlength="500"
              show-word-limit
            />
            <div style="text-align: right; margin-top: 10px;">
              <el-button type="primary" @click="submitComment" :disabled="!commentContent.trim()">
                发表评论
              </el-button>
            </div>
          </div>
          <div v-else style="text-align: center; padding: 20px; margin-bottom: 20px; background: #f5f7fa; border-radius: 8px;">
            <el-button type="primary" @click="$emit('showLogin')">登录后发表评论</el-button>
          </div>
          
          <!-- 评论列表 -->
          <div v-for="comment in comments" :key="comment.id" style="margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid #f0f0f0;">
            <div style="display: flex; align-items: flex-start;">
              <el-avatar :size="36">{{ comment.user_id }}</el-avatar>
              <div style="margin-left: 12px; flex: 1;">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                  <div style="display: flex; align-items: center; gap: 10px;">
                    <span style="font-weight: bold;">用户{{ comment.user_id }}</span>
                    <span style="font-size: 12px; color: #909399;">{{ formatDate(comment.created_at) }}</span>
                  </div>
                </div>
                <div style="font-size: 14px; line-height: 1.6; color: #303133;">{{ comment.content }}</div>
              </div>
            </div>
          </div>
          
          <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发吧！" />
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <h3 style="margin: 0;">相关推荐</h3>
          </template>
          <div v-for="related in relatedWorks" :key="related.id" @click="$router.push(`/work/${related.id}`)" style="cursor: pointer; margin-bottom: 15px; padding-bottom: 15px; border-bottom: 1px solid #f0f0f0;">
            <div style="display: flex; align-items: center;">
              <div style="width: 60px; height: 60px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 4px; flex-shrink: 0;"></div>
              <div style="margin-left: 10px;">
                <div style="font-size: 14px; font-weight: bold; margin-bottom: 5px;">{{ related.title }}</div>
                <div style="font-size: 12px; color: #909399;">
                  <el-icon><View /></el-icon> {{ related.views }}
                  <span style="margin-left: 10px;"><el-icon><Star /></el-icon> {{ related.likes_count }}</span>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-if="relatedWorks.length === 0" description="暂无推荐" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

export default {
  name: 'WorkDetail',
  emits: ['showLogin'],
  setup(props, { emit }) {
    const route = useRoute()
    const work = ref({})
    const comments = ref([])
    const relatedWorks = ref([])
    const commentContent = ref('')
    const liked = ref(false)
    const favorited = ref(false)
    
    const currentUser = ref(null)
    
    const formatDate = (date) => {
      return new Date(date).toLocaleString()
    }
    
    const handleLike = async () => {
      if (!currentUser.value) {
        emit('showLogin')
        return
      }
      try {
        const res = await axios.post(`/api/works/${work.value.id}/like?user_id=${currentUser.value.id}`)
        liked.value = res.data.liked
        if (liked.value) {
          work.value.likes_count++
        } else {
          work.value.likes_count--
        }
      } catch (err) {
        console.error('点赞失败:', err)
      }
    }
    
    const handleFavorite = async () => {
      if (!currentUser.value) {
        emit('showLogin')
        return
      }
      try {
        const res = await axios.post(`/api/works/${work.value.id}/favorite?user_id=${currentUser.value.id}`)
        favorited.value = res.data.favorited
      } catch (err) {
        console.error('收藏失败:', err)
      }
    }
    
    const handleFollow = async () => {
      if (!currentUser.value) {
        emit('showLogin')
        return
      }
      try {
        await axios.post(`/api/users/${work.value.author_id}/follow?user_id=${currentUser.value.id}`)
      } catch (err) {
        console.error('关注失败:', err)
      }
    }
    
    const submitComment = async () => {
      if (!currentUser.value || !commentContent.value.trim()) return
      
      try {
        const res = await axios.post('/api/comments', {
          content: commentContent.value,
          work_id: work.value.id
        }, {
          params: { user_id: currentUser.value.id }
        })
        comments.value.unshift(res.data)
        commentContent.value = ''
        work.value.comments_count++
      } catch (err) {
        console.error('发表评论失败:', err)
      }
    }
    
    onMounted(async () => {
      const user = localStorage.getItem('currentUser')
      if (user) {
        currentUser.value = JSON.parse(user)
      }
      
      try {
        const [workRes, commentsRes, worksRes] = await Promise.all([
          axios.get(`/api/works/${route.params.id}`),
          axios.get(`/api/works/${route.params.id}/comments`),
          axios.get('/api/works')
        ])
        work.value = workRes.data
        comments.value = commentsRes.data
        relatedWorks.value = worksRes.data.filter(w => w.id !== work.value.id).slice(0, 5)
      } catch (err) {
        console.error('加载数据失败:', err)
      }
    })
    
    return {
      work,
      comments,
      relatedWorks,
      commentContent,
      liked,
      favorited,
      currentUser,
      formatDate,
      handleLike,
      handleFavorite,
      handleFollow,
      submitComment
    }
  }
}
</script>

<style scoped>
.content {
  white-space: pre-wrap;
  text-indent: 2em;
}
</style>
