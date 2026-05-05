<template>
  <div class="home">
    <!-- 轮播图区域 -->
    <el-carousel height="300px" style="margin-bottom: 20px; border-radius: 8px; overflow: hidden;">
      <el-carousel-item v-for="item in banners" :key="item.id">
        <div :style="{ background: item.bg, display: 'flex', flexDirection: 'column', justifyContent: 'center', alignItems: 'center', height: '100%', color: 'white' }">
          <h2 style="font-size: 32px; margin-bottom: 10px;">{{ item.title }}</h2>
          <p style="font-size: 18px; opacity: 0.9;">{{ item.subtitle }}</p>
        </div>
      </el-carousel-item>
    </el-carousel>
    
    <!-- 动漫资讯区域 -->
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0; display: flex; align-items: center;">
            <el-icon><Document /></el-icon>
            <span style="margin-left: 8px;">最新动漫资讯</span>
          </h3>
          <el-button type="primary" text @click="$router.push('/news')">查看更多 →</el-button>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="news in latestNews" :key="news.id" @click="$router.push(`/news/${news.id}`)" style="cursor: pointer;">
          <div style="position: relative; margin-bottom: 10px; border-radius: 8px; overflow: hidden; height: 150px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <div style="position: absolute; bottom: 0; left: 0; right: 0; padding: 10px; background: linear-gradient(transparent, rgba(0,0,0,0.5)); color: white;">
              <div style="font-size: 12px; opacity: 0.8;">{{ new Date(news.created_at).toLocaleDateString() }}</div>
            </div>
          </div>
          <h4 style="margin: 0; font-size: 14px; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">{{ news.title }}</h4>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 热门插画作品 -->
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0; display: flex; align-items: center;">
            <el-icon><Picture /></el-icon>
            <span style="margin-left: 8px;">热门插画作品</span>
          </h3>
          <el-button type="primary" text @click="$router.push('/works/illustration')">查看更多 →</el-button>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="4" v-for="work in popularIllustrations" :key="work.id" @click="$router.push(`/work/${work.id}`)" style="cursor: pointer;">
          <div style="position: relative; margin-bottom: 10px; border-radius: 8px; overflow: hidden; height: 180px; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <div style="position: absolute; top: 10px; right: 10px; display: flex; gap: 8px;">
              <el-tag type="danger" size="small" effect="dark">
                <el-icon><View /></el-icon> {{ work.views }}
              </el-tag>
            </div>
          </div>
          <h4 style="margin: 0 0 5px 0; font-size: 14px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">{{ work.title }}</h4>
          <div style="display: flex; align-items: center; font-size: 12px; color: #909399;">
            <el-icon><User /></el-icon>
            <span style="margin-left: 4px;">作者ID: {{ work.author_id }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 热门小说作品 -->
    <el-card shadow="hover">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0; display: flex; align-items: center;">
            <el-icon><Reading /></el-icon>
            <span style="margin-left: 8px;">热门小说作品</span>
          </h3>
          <el-button type="primary" text @click="$router.push('/works/novel')">查看更多 →</el-button>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="novel in popularNovels" :key="novel.id" @click="$router.push(`/work/${novel.id}`)" style="cursor: pointer;">
          <div style="display: flex; padding: 15px; background: #f5f7fa; border-radius: 8px; transition: all 0.3s;">
            <div style="width: 80px; height: 100px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); border-radius: 4px; flex-shrink: 0;"></div>
            <div style="margin-left: 15px; flex: 1;">
              <h4 style="margin: 0 0 10px 0; font-size: 16px;">{{ novel.title }}</h4>
              <p style="margin: 0 0 10px 0; font-size: 13px; color: #606266; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;">{{ novel.description }}</p>
              <div style="display: flex; gap: 15px; font-size: 12px; color: #909399;">
                <span><el-icon><View /></el-icon> {{ novel.views }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ novel.comments_count }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import axios from 'axios'

export default {
  name: 'Home',
  setup() {
    const banners = ref([
      { id: 1, title: '欢迎来到动漫资讯社区', subtitle: '分享你热爱的动漫世界', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { id: 2, title: '热门新番推荐', subtitle: '本季度最值得看的动画作品', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { id: 3, title: '同人作品投稿', subtitle: '展示你的创作才华', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' }
    ])
    
    const latestNews = ref([])
    const popularIllustrations = ref([])
    const popularNovels = ref([])
    
    onMounted(async () => {
      try {
        const [newsRes, worksRes] = await Promise.all([
          axios.get('/api/news'),
          axios.get('/api/works')
        ])
        
        latestNews.value = newsRes.data.slice(0, 4)
        popularIllustrations.value = worksRes.data.filter(w => w.type === 'illustration').slice(0, 6)
        popularNovels.value = worksRes.data.filter(w => w.type === 'novel').slice(0, 4)
      } catch (err) {
        console.error('加载数据失败:', err)
      }
    })
    
    return {
      banners,
      latestNews,
      popularIllustrations,
      popularNovels
    }
  }
}
</script>

<style scoped>
.home :deep(.el-carousel__item:hover) {
  transform: none;
}
</style>
