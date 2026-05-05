<template>
  <div class="home-page">
    <div class="banner">
      <div class="banner-content">
        <h1>发现美食的乐趣</h1>
        <p>分享你的美食故事，探索世界各地的美味佳肴</p>
        <el-button type="primary" size="large" @click="$router.push('/recipes')">
          浏览菜谱
        </el-button>
        <el-button size="large" v-if="!userStore.isLoggedIn" @click="$router.push('/register')">
          立即加入
        </el-button>
      </div>
    </div>

    <div class="container">
      <div class="section">
        <div class="section-header">
          <h2>热门菜谱</h2>
          <el-button type="text" @click="$router.push('/recipes?is_hot=true')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="recipe in hotRecipes" :key="recipe.id">
            <RecipeCard :recipe="recipe" />
          </el-col>
        </el-row>
        <el-empty v-if="hotRecipes.length === 0" description="暂无热门菜谱" />
      </div>

      <div class="section">
        <div class="section-header">
          <h2>推荐菜谱</h2>
          <el-button type="text" @click="$router.push('/recipes?is_recommended=true')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="recipe in recommendedRecipes" :key="recipe.id">
            <RecipeCard :recipe="recipe" />
          </el-col>
        </el-row>
        <el-empty v-if="recommendedRecipes.length === 0" description="暂无推荐菜谱" />
      </div>

      <div class="section categories-section">
        <h2 class="section-title">按分类浏览</h2>
        <el-row :gutter="20">
          <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="category in categories" :key="category.id">
            <div class="category-card card-hover" @click="goToCategory(category.id)">
              <div class="category-icon">
                <el-icon v-if="category.icon" :size="32"><Picture /></el-icon>
                <el-icon v-else :size="32"><Food /></el-icon>
              </div>
              <div class="category-name">{{ category.name }}</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <div class="section cuisines-section">
        <h2 class="section-title">按菜系浏览</h2>
        <el-row :gutter="20">
          <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="cuisine in cuisines" :key="cuisine.id">
            <div class="cuisine-card card-hover" @click="goToCuisine(cuisine.id)">
              <div class="cuisine-icon">
                <el-icon v-if="cuisine.icon" :size="32"><Picture /></el-icon>
                <el-icon v-else :size="32"><Location /></el-icon>
              </div>
              <div class="cuisine-name">{{ cuisine.name }}</div>
              <div class="cuisine-region" v-if="cuisine.region">{{ cuisine.region }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'
import RecipeCard from '@/components/RecipeCard.vue'

const router = useRouter()
const userStore = useUserStore()

const hotRecipes = ref([])
const recommendedRecipes = ref([])
const categories = ref([])
const cuisines = ref([])

const fetchData = async () => {
  try {
    const [hotRes, recommendedRes, categoriesRes, cuisinesRes] = await Promise.all([
      api.get('/api/recipes/hot/'),
      api.get('/api/recipes/recommended/'),
      api.get('/api/categories/'),
      api.get('/api/cuisines/'),
    ])
    hotRecipes.value = hotRes.data.results || hotRes.data
    recommendedRecipes.value = recommendedRes.data.results || recommendedRes.data
    categories.value = categoriesRes.data.results || categoriesRes.data
    cuisines.value = cuisinesRes.data.results || cuisinesRes.data
  } catch (error) {
    console.error('Failed to fetch data:', error)
  }
}

const goToCategory = (categoryId) => {
  router.push(`/recipes?category=${categoryId}`)
}

const goToCuisine = (cuisineId) => {
  router.push(`/recipes?cuisine=${cuisineId}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.home-page {
  background: #f5f5f5;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 80px 0;
  text-align: center;
  color: #fff;
}

.banner h1 {
  font-size: 48px;
  margin-bottom: 20px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.banner p {
  font-size: 18px;
  margin-bottom: 30px;
  opacity: 0.9;
}

.banner .el-button {
  margin: 0 10px;
}

.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 24px;
  color: #333;
}

.section-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 20px;
}

.category-card,
.cuisine-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px 20px;
  text-align: center;
  margin-bottom: 20px;
}

.category-icon,
.cuisine-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 16px;
  color: #fff;
}

.cuisine-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.category-name,
.cuisine-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.cuisine-region {
  font-size: 12px;
  color: #999;
}
</style>
