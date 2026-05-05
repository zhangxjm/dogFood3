<template>
  <div class="recipe-list-page">
    <div class="container">
      <div class="page-header">
        <h1>菜谱列表</h1>
        <div class="filters">
          <el-select
            v-model="filters.category"
            placeholder="选择分类"
            clearable
            @change="fetchRecipes"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
          <el-select
            v-model="filters.cuisine"
            placeholder="选择菜系"
            clearable
            @change="fetchRecipes"
          >
            <el-option
              v-for="cuisine in cuisines"
              :key="cuisine.id"
              :label="cuisine.name"
              :value="cuisine.id"
            />
          </el-select>
          <el-select
            v-model="filters.difficulty"
            placeholder="选择难度"
            clearable
            @change="fetchRecipes"
          >
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
          </el-select>
          <el-select
            v-model="filters.ordering"
            placeholder="排序方式"
            @change="fetchRecipes"
          >
            <el-option label="最新发布" value="-created_at" />
            <el-option label="最多浏览" value="-view_count" />
            <el-option label="最多点赞" value="-like_count" />
            <el-option label="最多收藏" value="-favorite_count" />
          </el-select>
        </div>
      </div>

      <div v-loading="loading" class="recipe-grid">
        <el-row :gutter="20">
          <el-col
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
            v-for="recipe in recipes"
            :key="recipe.id"
            class="recipe-item"
          >
            <RecipeCard :recipe="recipe" />
          </el-col>
        </el-row>
        <el-empty v-if="recipes.length === 0 && !loading" description="暂无菜谱" />
      </div>

      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/utils/api'
import RecipeCard from '@/components/RecipeCard.vue'

const route = useRoute()

const recipes = ref([])
const categories = ref([])
const cuisines = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

const filters = reactive({
  category: '',
  cuisine: '',
  difficulty: '',
  is_hot: '',
  is_recommended: '',
  search: '',
  ordering: '-created_at',
})

const fetchCategories = async () => {
  try {
    const response = await api.get('/api/categories/')
    categories.value = response.data.results || response.data
  } catch (error) {
    console.error('Failed to fetch categories:', error)
  }
}

const fetchCuisines = async () => {
  try {
    const response = await api.get('/api/cuisines/')
    cuisines.value = response.data.results || response.data
  } catch (error) {
    console.error('Failed to fetch cuisines:', error)
  }
}

const fetchRecipes = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ordering: filters.ordering,
    }
    if (filters.category) params.category = filters.category
    if (filters.cuisine) params.cuisine = filters.cuisine
    if (filters.difficulty) params.difficulty = filters.difficulty
    if (filters.is_hot) params.is_hot = filters.is_hot
    if (filters.is_recommended) params.is_recommended = filters.is_recommended
    if (filters.search) params.search = filters.search

    const response = await api.get('/api/recipes/', { params })
    recipes.value = response.data.results || response.data
    total.value = response.data.count || recipes.value.length
  } catch (error) {
    console.error('Failed to fetch recipes:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchRecipes()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchRecipes()
}

onMounted(() => {
  fetchCategories()
  fetchCuisines()
})

watch(
  () => route.query,
  (query) => {
    if (query.category) filters.category = query.category
    if (query.cuisine) filters.cuisine = query.cuisine
    if (query.search) filters.search = query.search
    if (query.is_hot) filters.is_hot = query.is_hot
    if (query.is_recommended) filters.is_recommended = query.is_recommended
    currentPage.value = 1
    fetchRecipes()
  },
  { immediate: true }
)
</script>

<style scoped>
.recipe-list-page {
  background: #f5f5f5;
  min-height: calc(100vh - 140px);
  padding: 20px 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 28px;
  margin-bottom: 16px;
  color: #333;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.filters .el-select {
  width: 150px;
}

.recipe-grid {
  min-height: 400px;
}

.recipe-item {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
