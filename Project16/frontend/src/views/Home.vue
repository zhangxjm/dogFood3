<template>
  <el-container class="home-container">
    <AppHeader />
    <el-main class="home-main">
      <div class="page-container">
        <div class="banner-section">
          <el-carousel height="300px" :autoplay="true" :interval="4000">
            <el-carousel-item>
              <div class="carousel-item bg-1">
                <div class="carousel-content">
                  <h2>诗词赏析</h2>
                  <p>探索千年诗词之美，感受中华文化的博大精深</p>
                </div>
              </div>
            </el-carousel-item>
            <el-carousel-item>
              <div class="carousel-item bg-2">
                <div class="carousel-content">
                  <h2>原创投稿</h2>
                  <p>分享您的原创诗词，与同好交流切磋</p>
                </div>
              </div>
            </el-carousel-item>
            <el-carousel-item>
              <div class="carousel-item bg-3">
                <div class="carousel-content">
                  <h2>互动交流</h2>
                  <p>点赞、收藏、评论，与诗友互动交流</p>
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>
        </div>

        <div class="search-section">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索诗词、作者..."
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>

        <div class="content-section">
          <el-row :gutter="20">
            <el-col :span="16">
              <div class="section-card">
                <div class="section-header">
                  <h3>热门诗词</h3>
                  <el-button type="primary" link @click="router.push('/poetries')">
                    更多 <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
                <div v-loading="loadingHot" class="poetry-list">
                  <div
                    v-for="poetry in hotPoetries"
                    :key="poetry.id"
                    class="poetry-item"
                    @click="goToDetail(poetry.id)"
                  >
                    <div class="poetry-title">{{ poetry.title }}</div>
                    <div class="poetry-meta">
                      {{ poetry.dynasty?.name }} · {{ poetry.poet?.name }}
                    </div>
                    <div class="poetry-preview">
                      {{ poetry.content.substring(0, 50) }}...
                    </div>
                    <div class="poetry-stats">
                      <span><el-icon><View /></el-icon> {{ poetry.view_count }}</span>
                      <span><el-icon><Star /></el-icon> {{ poetry.like_count }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-col>

            <el-col :span="8">
              <div class="section-card">
                <div class="section-header">
                  <h3>最新发布</h3>
                </div>
                <div v-loading="loadingLatest" class="latest-list">
                  <div
                    v-for="poetry in latestPoetries"
                    :key="poetry.id"
                    class="latest-item"
                    @click="goToDetail(poetry.id)"
                  >
                    <div class="latest-title">{{ poetry.title }}</div>
                    <div class="latest-meta">
                      {{ poetry.dynasty?.name }} · {{ poetry.poet?.name }}
                    </div>
                  </div>
                </div>
              </div>

              <div class="section-card mt-20">
                <div class="section-header">
                  <h3>快捷入口</h3>
                </div>
                <div class="quick-actions">
                  <router-link to="/poetries" class="action-item">
                    <el-icon><Reading /></el-icon>
                    <span>诗词库</span>
                  </router-link>
                  <router-link v-if="userStore.isLoggedIn" to="/submit" class="action-item">
                    <el-icon><EditPen /></el-icon>
                    <span>我要投稿</span>
                  </router-link>
                  <router-link v-if="userStore.isLoggedIn" to="/user/favorites" class="action-item">
                    <el-icon><Collection /></el-icon>
                    <span>我的收藏</span>
                  </router-link>
                  <router-link v-if="userStore.isAdmin" to="/admin/submissions" class="action-item">
                    <el-icon><Management /></el-icon>
                    <span>管理后台</span>
                  </router-link>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>
    </el-main>
    <AppFooter />
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { poetryApi } from '@/api'
import { useUserStore } from '@/store/user'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const loadingHot = ref(false)
const loadingLatest = ref(false)
const hotPoetries = ref([])
const latestPoetries = ref([])

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push(`/poetries?keyword=${encodeURIComponent(searchKeyword.value.trim())}`)
  }
}

const goToDetail = (id) => {
  router.push(`/poetries/${id}`)
}

const fetchHotPoetries = async () => {
  loadingHot.value = true
  try {
    const data = await poetryApi.getHot(6)
    hotPoetries.value = data
  } catch (error) {
    console.error('获取热门诗词失败:', error)
  } finally {
    loadingHot.value = false
  }
}

const fetchLatestPoetries = async () => {
  loadingLatest.value = true
  try {
    const data = await poetryApi.getLatest(5)
    latestPoetries.value = data
  } catch (error) {
    console.error('获取最新诗词失败:', error)
  } finally {
    loadingLatest.value = false
  }
}

onMounted(() => {
  fetchHotPoetries()
  fetchLatestPoetries()
})
</script>

<style lang="scss" scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.home-main {
  flex: 1;
  padding: 0;
}

.banner-section {
  margin-bottom: 30px;
  
  .carousel-item {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    position: relative;
    
    &.bg-1 {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    &.bg-2 {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    &.bg-3 {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    
    .carousel-content {
      text-align: center;
      
      h2 {
        font-size: 36px;
        margin-bottom: 15px;
      }
      
      p {
        font-size: 18px;
        opacity: 0.9;
      }
    }
  }
}

.search-section {
  max-width: 600px;
  margin: 0 auto 40px;
  padding: 0 20px;
}

.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;
    
    h3 {
      font-size: 18px;
      color: #303133;
      margin: 0;
    }
  }
}

.poetry-list {
  .poetry-item {
    padding: 15px;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: background 0.3s;
    
    &:hover {
      background: #f9fafc;
    }
    
    &:last-child {
      border-bottom: none;
    }
    
    .poetry-title {
      font-size: 16px;
      font-weight: bold;
      color: #409eff;
      margin-bottom: 8px;
    }
    
    .poetry-meta {
      font-size: 13px;
      color: #909399;
      margin-bottom: 10px;
    }
    
    .poetry-preview {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      margin-bottom: 10px;
    }
    
    .poetry-stats {
      font-size: 12px;
      color: #c0c4cc;
      
      span {
        margin-right: 15px;
        display: inline-flex;
        align-items: center;
        gap: 3px;
      }
    }
  }
}

.latest-list {
  .latest-item {
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: background 0.3s;
    
    &:hover {
      background: #f9fafc;
    }
    
    &:last-child {
      border-bottom: none;
    }
    
    .latest-title {
      font-size: 15px;
      color: #303133;
      margin-bottom: 5px;
    }
    
    .latest-meta {
      font-size: 12px;
      color: #909399;
    }
  }
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  
  .action-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    text-decoration: none;
    color: #606266;
    transition: all 0.3s;
    
    &:hover {
      background: #ecf5ff;
      color: #409eff;
    }
    
    .el-icon {
      font-size: 24px;
      margin-bottom: 8px;
    }
    
    span {
      font-size: 14px;
    }
  }
}

.mt-20 {
  margin-top: 20px;
}
</style>
