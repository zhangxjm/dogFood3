<template>
  <div class="favorites">
    <el-card shadow="hover">
      <template #header>
        <h3 style="margin: 0;">我的收藏</h3>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="6" v-for="work in favorites" :key="work.id" @click="$router.push(`/work/${work.id}`)" style="cursor: pointer; margin-bottom: 20px;">
          <el-card shadow="hover" style="height: 100%;">
            <div style="position: relative; margin-bottom: 15px;">
              <div style="width: 100%; height: 180px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px;"></div>
              <div style="position: absolute; top: 10px; right: 10px;">
                <el-tag type="warning" size="small" effect="dark">
                  <el-icon><Star /></el-icon> 已收藏
                </el-tag>
              </div>
            </div>
            <h4 style="margin: 0 0 10px 0; font-size: 16px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">{{ work.title }}</h4>
            <p style="margin: 0 0 15px 0; font-size: 13px; color: #606266; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">{{ work.description }}</p>
            <div style="display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #909399;">
              <div style="display: flex; align-items: center;">
                <el-avatar :size="24">{{ work.author_id }}</el-avatar>
                <span style="margin-left: 5px;">作者{{ work.author_id }}</span>
              </div>
              <div style="display: flex; gap: 10px;">
                <span><el-icon><ChatDotRound /></el-icon> {{ work.comments_count }}</span>
                <span><el-icon><Star /></el-icon> {{ work.likes_count }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="favorites.length === 0" description="暂无收藏作品，快去发现喜欢的作品吧！" />
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import axios from 'axios'

export default {
  name: 'Favorites',
  setup() {
    const favorites = ref([])
    const currentUser = ref(null)
    
    onMounted(async () => {
      const user = localStorage.getItem('currentUser')
      if (user) {
        currentUser.value = JSON.parse(user)
        try {
          const res = await axios.get(`/api/users/${currentUser.value.id}/favorites`)
          favorites.value = res.data
        } catch (err) {
          console.error('加载收藏失败:', err)
        }
      }
    })
    
    return {
      favorites
    }
  }
}
</script>

<style scoped>
</style>
