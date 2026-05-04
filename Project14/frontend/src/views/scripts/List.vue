<template>
  <div class="page-container container">
    <div class="search-form">
      <div class="search-form-row">
        <div class="search-form-item">
          <span class="search-form-label">关键词：</span>
          <el-input
            v-model="searchForm.search"
            placeholder="搜索剧本名称或描述"
            style="width: 250px"
            clearable
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="search-form-item">
          <span class="search-form-label">分类：</span>
          <el-select
            v-model="searchForm.category"
            placeholder="全部分类"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </div>
        <div class="search-form-item">
          <span class="search-form-label">难度：</span>
          <el-select
            v-model="searchForm.difficulty"
            placeholder="全部难度"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
            <el-option label="烧脑" value="extreme" />
          </el-select>
        </div>
        <div class="search-form-item">
          <span class="search-form-label">排序：</span>
          <el-select
            v-model="searchForm.ordering"
            placeholder="默认排序"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option label="最新上架" value="-created_at" />
            <el-option label="价格最低" value="price" />
            <el-option label="价格最高" value="-price" />
            <el-option label="最多浏览" value="-view_count" />
            <el-option label="评分最高" value="-average_rating" />
          </el-select>
        </div>
        <div class="search-form-actions">
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
      </div>
    </div>

    <div v-if="scripts.length > 0" class="flex flex-wrap" style="gap: 20px; margin-bottom: 30px">
      <div
        v-for="script in scripts"
        :key="script.id"
        class="script-card"
        style="width: calc(25% - 15px); min-width: 250px; cursor: pointer"
        @click="goDetail(script.id)"
      >
        <div class="script-card-image">
          <el-icon v-if="!script.cover_image" :size="60" color="#999"><Picture /></el-icon>
        </div>
        <div class="script-card-content">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px">
            <h3 class="script-card-title ellipsis" style="margin: 0; flex: 1">{{ script.title }}</h3>
            <div v-if="script.is_hot" class="badge-hot">热门</div>
            <div v-if="script.is_recommended" class="badge-recommended" style="margin-left: 5px">推荐</div>
          </div>
          <div class="script-card-tags">
            <span class="script-card-tag">{{ script.category_name || '未分类' }}</span>
            <span :class="'badge-difficulty-' + script.difficulty">
              {{ getDifficultyText(script.difficulty) }}
            </span>
            <span class="script-card-tag">{{ script.player_range }}</span>
          </div>
          <div class="script-card-footer" style="margin-top: 15px">
            <div class="script-card-price">
              ¥{{ script.price }}<span>/人</span>
            </div>
            <div class="script-card-info">
              <el-rate :model-value="script.average_rating" disabled size="small" />
              ({{ script.review_count }})
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-else description="暂无剧本数据" />

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="handleSearch"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getScriptList, getCategories } from '@/api/scripts'
import { ElMessage } from 'element-plus'

const router = useRouter()

const scripts = ref([])
const categories = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  search: '',
  category: '',
  difficulty: '',
  ordering: ''
})

const getDifficultyText = (difficulty) => {
  const map = {
    easy: '简单',
    medium: '中等',
    hard: '困难',
    extreme: '烧脑'
  }
  return map[difficulty] || '中等'
}

const goDetail = (id) => {
  router.push(`/scripts/${id}`)
}

const loadCategories = async () => {
  try {
    const res = await getCategories({ is_active: true })
    categories.value = res.results || res
  } catch (error) {
    console.error('Load categories failed:', error)
  }
}

const handleSearch = async () => {
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value
    }
    
    if (searchForm.search) {
      params.search = searchForm.search
    }
    if (searchForm.category) {
      params.category = searchForm.category
    }
    if (searchForm.difficulty) {
      params.difficulty = searchForm.difficulty
    }
    if (searchForm.ordering) {
      params.ordering = searchForm.ordering
    }
    
    const res = await getScriptList(params)
    if (res.results) {
      scripts.value = res.results
      total.value = res.count
    } else {
      scripts.value = res
      total.value = res.length
    }
  } catch (error) {
    ElMessage.error('加载剧本列表失败')
  }
}

const resetSearch = () => {
  searchForm.search = ''
  searchForm.category = ''
  searchForm.difficulty = ''
  searchForm.ordering = ''
  currentPage.value = 1
  handleSearch()
}

onMounted(() => {
  loadCategories()
  handleSearch()
})
</script>
