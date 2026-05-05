<template>
  <el-card class="recipe-card card-hover" @click="goToDetail">
    <div class="recipe-image">
      <img :src="recipe.cover_image || 'https://picsum.photos/300/200'" :alt="recipe.title" />
      <div class="recipe-meta">
        <span class="difficulty" :class="recipe.difficulty">{{ getDifficultyText(recipe.difficulty) }}</span>
        <span class="cook-time">
          <el-icon><Timer /></el-icon>
          {{ recipe.cook_time }}分钟
        </span>
      </div>
    </div>
    <div class="recipe-content">
      <h3 class="recipe-title ellipsis-1">{{ recipe.title }}</h3>
      <p class="recipe-desc ellipsis-2">{{ recipe.description }}</p>
      <div class="recipe-footer">
        <div class="author">
          <el-avatar :size="24" :src="recipe.author_avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <span>{{ recipe.author_name }}</span>
        </div>
        <div class="stats">
          <span v-if="recipe.view_count">
            <el-icon><View /></el-icon>
            {{ recipe.view_count }}
          </span>
          <span v-if="recipe.like_count">
            <el-icon><Heart /></el-icon>
            {{ recipe.like_count }}
          </span>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  recipe: {
    type: Object,
    required: true,
  },
})

const router = useRouter()

const difficultyMap = {
  easy: '简单',
  medium: '中等',
  hard: '困难',
}

const getDifficultyText = (difficulty) => difficultyMap[difficulty] || '中等'

const goToDetail = () => {
  router.push(`/recipes/${props.recipe.id}`)
}
</script>

<style scoped>
.recipe-card {
  width: 100%;
  padding: 0;
  overflow: hidden;
}

.recipe-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.recipe-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.recipe-card:hover .recipe-image img {
  transform: scale(1.05);
}

.recipe-meta {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  gap: 8px;
}

.difficulty {
  padding: 2px 8px;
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

.cook-time {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
}

.recipe-content {
  padding: 16px;
}

.recipe-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

.recipe-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
  height: 42px;
}

.recipe-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.author {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #999;
}

.stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
