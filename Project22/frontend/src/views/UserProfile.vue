<template>
  <div class="user-profile">
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <div style="display: flex; align-items: center; padding: 20px;">
        <el-avatar :size="120" style="margin-right: 30px;">{{ user.username ? user.username[0] : '?' }}</el-avatar>
        <div>
          <h2 style="margin: 0 0 15px 0; font-size: 28px;">{{ user.username }}</h2>
          <p style="margin: 0 0 15px 0; font-size: 14px; color: #606266;">{{ user.bio || '这个人很懒，什么都没写...' }}</p>
          <div style="display: flex; gap: 30px; font-size: 14px;">
            <div>
              <span style="font-size: 24px; font-weight: bold; color: #409eff;">{{ stats.works }}</span>
              <span style="margin-left: 5px; color: #909399;">作品</span>
            </div>
            <div>
              <span style="font-size: 24px; font-weight: bold; color: #67c23a;">{{ stats.followers }}</span>
              <span style="margin-left: 5px; color: #909399;">粉丝</span>
            </div>
            <div>
              <span style="font-size: 24px; font-weight: bold; color: #e6a23c;">{{ stats.following }}</span>
              <span style="margin-left: 5px; color: #909399;">关注</span>
            </div>
          </div>
        </div>
        <div style="margin-left: auto;">
          <el-button v-if="currentUser && currentUser.id !== user.id" type="primary" @click="handleFollow">
            <el-icon><Plus /></el-icon>
            关注
          </el-button>
        </div>
      </div>
    </el-card>
    
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0;">TA的作品</h3>
          <el-button type="primary" text @click="$router.push(`/works/illustration?user=${user.id}`)">查看全部</el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="6" v-for="work in works" :key="work.id" @click="$router.push(`/work/${work.id}`)" style="cursor: pointer; margin-bottom: 20px;">
          <el-card shadow="hover" style="height: 100%;">
            <div style="width: 100%; height: 150px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px; margin-bottom: 10px;"></div>
            <h4 style="margin: 0 0 8px 0; font-size: 14px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">{{ work.title }}</h4>
            <div style="display: flex; gap: 10px; font-size: 12px; color: #909399;">
              <span><el-icon><View /></el-icon> {{ work.views }}</span>
              <span><el-icon><Star /></el-icon> {{ work.likes_count }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="works.length === 0" description="暂无作品" />
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

export default {
  name: 'UserProfile',
  setup() {
    const route = useRoute()
    const user = ref({})
    const works = ref([])
    const currentUser = ref(null)
    
    const stats = reactive({
      works: 0,
      followers: 0,
      following: 0
    })
    
    const handleFollow = async () => {
      if (!currentUser.value) return
      try {
        await axios.post(`/api/users/${user.value.id}/follow?user_id=${currentUser.value.id}`)
      } catch (err) {
        console.error('关注失败:', err)
      }
    }
    
    onMounted(async () => {
      const u = localStorage.getItem('currentUser')
      if (u) {
        currentUser.value = JSON.parse(u)
      }
      
      try {
        const [userRes, worksRes] = await Promise.all([
          axios.get(`/api/users/${route.params.id}`),
          axios.get(`/api/works?user_id=${route.params.id}`)
        ])
        user.value = userRes.data
        works.value = worksRes.data
        stats.works = worksRes.data.length
      } catch (err) {
        console.error('加载数据失败:', err)
      }
    })
    
    return {
      user,
      works,
      currentUser,
      stats,
      handleFollow
    }
  }
}
</script>

<style scoped>
</style>
