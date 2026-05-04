<template>
  <el-container class="list-container">
    <AppHeader />
    <el-main class="list-main">
      <div class="page-container">
        <el-card class="search-card">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="关键词">
              <el-input
                v-model="searchForm.keyword"
                placeholder="搜索标题、内容、作者"
                clearable
                @clear="fetchPoetries"
                @keyup.enter="fetchPoetries"
              />
            </el-form-item>
            <el-form-item label="朝代">
              <el-select
                v-model="searchForm.dynasty_id"
                placeholder="全部朝代"
                clearable
                @change="fetchPoetries"
              >
                <el-option
                  v-for="dynasty in dynasties"
                  :key="dynasty.id"
                  :label="dynasty.name"
                  :value="dynasty.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="作者">
              <el-select
                v-model="searchForm.author_id"
                placeholder="全部作者"
                clearable
                :remote-method="searchAuthors"
                filterable
                remote
                @change="fetchPoetries"
              >
                <el-option
                  v-for="author in authors"
                  :key="author.id"
                  :label="author.name"
                  :value="author.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="类型">
              <el-select
                v-model="searchForm.poetry_type"
                placeholder="全部类型"
                clearable
                @change="fetchPoetries"
              >
                <el-option label="诗" value="诗" />
                <el-option label="词" value="词" />
                <el-option label="曲" value="曲" />
                <el-option label="赋" value="赋" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchPoetries">
                <el-icon><Search /></el-icon> 搜索
              </el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="list-card" v-loading="loading">
          <template #header>
            <span>诗词列表 (共 {{ total }} 首)</span>
          </template>
          
          <div v-if="poetries.length === 0" class="empty-state">
            <el-empty description="暂无诗词" />
          </div>
          
          <div v-else class="poetry-list">
            <div
              v-for="poetry in poetries"
              :key="poetry.id"
              class="poetry-item"
              @click="goToDetail(poetry.id)"
            >
              <div class="poetry-left">
                <div class="poetry-title">{{ poetry.title }}</div>
                <div class="poetry-meta">
                  <el-tag size="small" type="info" v-if="poetry.dynasty">
                    {{ poetry.dynasty.name }}
                  </el-tag>
                  <span class="author" v-if="poetry.poet">
                    {{ poetry.poet.name }}
                  </span>
                  <span class="author" v-else-if="poetry.author_user">
                    网友: {{ poetry.author_user.nickname || poetry.author_user.username }}
                  </span>
                  <el-tag size="small" v-if="poetry.poetry_type !== '诗'">
                    {{ poetry.poetry_type }}
                  </el-tag>
                </div>
                <div class="poetry-content">{{ poetry.content.substring(0, 80) }}...</div>
              </div>
              <div class="poetry-right">
                <div class="stat-item">
                  <el-icon><View /></el-icon>
                  <span>{{ poetry.view_count }}</span>
                </div>
                <div class="stat-item">
                  <el-icon><Star /></el-icon>
                  <span>{{ poetry.like_count }}</span>
                </div>
                <div class="stat-item">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ poetry.comment_count }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="page"
              v-model:page-size="size"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchPoetries"
              @current-change="fetchPoetries"
            />
          </div>
        </el-card>
      </div>
    </el-main>
    <AppFooter />
  </el-container>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { poetryApi, adminApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const poetries = ref([])
const dynasties = ref([])
const authors = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

const searchForm = reactive({
  keyword: '',
  dynasty_id: null,
  author_id: null,
  poetry_type: null
})

const goToDetail = (id) => {
  router.push(`/poetries/${id}`)
}

const fetchDynasties = async () => {
  try {
    const data = await adminApi.getDynasties()
    dynasties.value = data
  } catch (error) {
    console.error('获取朝代列表失败:', error)
  }
}

const searchAuthors = async (query) => {
  if (!query) {
    authors.value = []
    return
  }
  try {
    const data = await adminApi.getAuthors({ keyword: query, size: 20 })
    authors.value = data.items
  } catch (error) {
    console.error('搜索作者失败:', error)
  }
}

const fetchPoetries = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value,
      ...searchForm
    }
    // 清除空值
    Object.keys(params).forEach(key => {
      if (params[key] === null || params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })
    
    const data = await poetryApi.list(params)
    poetries.value = data.items
    total.value = data.total
  } catch (error) {
    console.error('获取诗词列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.dynasty_id = null
  searchForm.author_id = null
  searchForm.poetry_type = null
  page.value = 1
  fetchPoetries()
}

onMounted(() => {
  fetchDynasties()
  
  if (route.query.keyword) {
    searchForm.keyword = route.query.keyword
  }
  
  fetchPoetries()
})

watch(() => route.query.keyword, (newVal) => {
  if (newVal) {
    searchForm.keyword = newVal
    page.value = 1
    fetchPoetries()
  }
})
</script>

<style lang="scss" scoped>
.list-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.list-main {
  flex: 1;
}

.search-card {
  margin-bottom: 20px;
  
  .search-form {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
}

.list-card {
  .poetry-list {
    .poetry-item {
      display: flex;
      justify-content: space-between;
      padding: 20px;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;
      transition: background 0.3s;
      
      &:hover {
        background: #f9fafc;
      }
      
      &:last-child {
        border-bottom: none;
      }
      
      .poetry-left {
        flex: 1;
        
        .poetry-title {
          font-size: 18px;
          font-weight: bold;
          color: #409eff;
          margin-bottom: 10px;
        }
        
        .poetry-meta {
          display: flex;
          align-items: center;
          gap: 10px;
          margin-bottom: 10px;
          
          .author {
            font-size: 14px;
            color: #606266;
          }
        }
        
        .poetry-content {
          font-size: 14px;
          color: #606266;
          line-height: 1.6;
        }
      }
      
      .poetry-right {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        justify-content: center;
        gap: 8px;
        
        .stat-item {
          display: flex;
          align-items: center;
          gap: 5px;
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
}

.empty-state {
  padding: 40px;
}
</style>
