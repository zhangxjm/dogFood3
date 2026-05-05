<template>
  <div class="my-recipes-page">
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="profile-card">
            <div class="avatar-section">
              <el-avatar :size="100" :src="userStore.user?.avatar">
                <el-icon size="50"><User /></el-icon>
              </el-avatar>
            </div>
            <div class="user-info">
              <h2>{{ userStore.user?.nickname || userStore.user?.username }}</h2>
              <p class="username">@{{ userStore.user?.username }}</p>
            </div>
            <el-menu
              :default-active="activeMenu"
              class="profile-menu"
              router
            >
              <el-menu-item index="/profile">
                <el-icon><User /></el-icon>
                基本信息
              </el-menu-item>
              <el-menu-item index="/my-recipes">
                <el-icon><Collection /></el-icon>
                我的菜谱
              </el-menu-item>
              <el-menu-item index="/favorites">
                <el-icon><Star /></el-icon>
                我的收藏
              </el-menu-item>
            </el-menu>
          </el-card>
        </el-col>
        
        <el-col :span="16">
          <el-card class="content-card">
            <template #header>
              <div class="flex-between">
                <span><el-icon><Collection /></el-icon> 我的菜谱</span>
                <el-button type="primary" @click="$router.push('/publish')">
                  <el-icon><Plus /></el-icon> 发布菜谱
                </el-button>
              </div>
            </template>
            
            <el-tabs v-model="activeTab" @tab-change="handleTabChange">
              <el-tab-pane label="全部" name="all">
                <div class="recipe-list" v-loading="loading">
                  <div
                    class="recipe-item"
                    v-for="recipe in recipes"
                    :key="recipe.id"
                  >
                    <div class="recipe-cover" @click="goToDetail(recipe.id)">
                      <img :src="recipe.cover_image || 'https://picsum.photos/160/120'" />
                    </div>
                    <div class="recipe-info">
                      <h3 class="recipe-title" @click="goToDetail(recipe.id)">
                        {{ recipe.title }}
                      </h3>
                      <p class="recipe-desc ellipsis-1">{{ recipe.description }}</p>
                      <div class="recipe-meta">
                        <el-tag :type="getStatusType(recipe.status)" size="small">
                          {{ getStatusText(recipe.status) }}
                        </el-tag>
                        <span class="meta-item">
                          <el-icon><View /></el-icon>
                          {{ recipe.view_count }}
                        </span>
                        <span class="meta-item">
                          <el-icon><Heart /></el-icon>
                          {{ recipe.like_count }}
                        </span>
                        <span class="meta-time">
                          {{ formatTime(recipe.created_at) }}
                        </span>
                      </div>
                      <div class="recipe-actions">
                        <el-button type="primary" link @click="editRecipe(recipe.id)" v-if="recipe.status === 'draft'">
                          <el-icon><Edit /></el-icon> 编辑
                        </el-button>
                        <el-button type="primary" link @click="submitReview(recipe)" v-if="recipe.status === 'draft'">
                          <el-icon><Upload /></el-icon> 提交审核
                        </el-button>
                        <el-button type="primary" link @click="editRecipe(recipe.id)" v-if="recipe.status === 'rejected'">
                          <el-icon><Edit /></el-icon> 重新编辑
                        </el-button>
                        <el-button link @click="viewRecipe(recipe.id)">
                          <el-icon><View /></el-icon> 查看
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <el-empty v-if="recipes.length === 0 && !loading" description="暂无菜谱" />
                </div>
                <div class="pagination" v-if="total > 0">
                  <el-pagination
                    v-model:current-page="currentPage"
                    v-model:page-size="pageSize"
                    :page-sizes="[10, 20, 50]"
                    :total="total"
                    layout="total, sizes, prev, pager, next, jumper"
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                  />
                </div>
              </el-tab-pane>
              
              <el-tab-pane label="草稿" name="draft">
                <div class="recipe-list" v-loading="loading">
                  <div
                    class="recipe-item"
                    v-for="recipe in recipes"
                    :key="recipe.id"
                  >
                    <div class="recipe-cover" @click="goToDetail(recipe.id)">
                      <img :src="recipe.cover_image || 'https://picsum.photos/160/120'" />
                    </div>
                    <div class="recipe-info">
                      <h3 class="recipe-title" @click="goToDetail(recipe.id)">
                        {{ recipe.title }}
                      </h3>
                      <p class="recipe-desc ellipsis-1">{{ recipe.description }}</p>
                      <div class="recipe-meta">
                        <el-tag type="info" size="small">草稿</el-tag>
                        <span class="meta-time">
                          {{ formatTime(recipe.created_at) }}
                        </span>
                      </div>
                      <div class="recipe-actions">
                        <el-button type="primary" link @click="editRecipe(recipe.id)">
                          <el-icon><Edit /></el-icon> 编辑
                        </el-button>
                        <el-button type="primary" link @click="submitReview(recipe)">
                          <el-icon><Upload /></el-icon> 提交审核
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <el-empty v-if="recipes.length === 0 && !loading" description="暂无草稿" />
                </div>
              </el-tab-pane>
              
              <el-tab-pane label="待审核" name="pending">
                <div class="recipe-list" v-loading="loading">
                  <div
                    class="recipe-item"
                    v-for="recipe in recipes"
                    :key="recipe.id"
                  >
                    <div class="recipe-cover" @click="goToDetail(recipe.id)">
                      <img :src="recipe.cover_image || 'https://picsum.photos/160/120'" />
                    </div>
                    <div class="recipe-info">
                      <h3 class="recipe-title" @click="goToDetail(recipe.id)">
                        {{ recipe.title }}
                      </h3>
                      <p class="recipe-desc ellipsis-1">{{ recipe.description }}</p>
                      <div class="recipe-meta">
                        <el-tag type="warning" size="small">待审核</el-tag>
                        <span class="meta-time">
                          {{ formatTime(recipe.created_at) }}
                        </span>
                      </div>
                      <div class="recipe-actions">
                        <el-button link @click="viewRecipe(recipe.id)">
                          <el-icon><View /></el-icon> 查看
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <el-empty v-if="recipes.length === 0 && !loading" description="暂无待审核菜谱" />
                </div>
              </el-tab-pane>
              
              <el-tab-pane label="已通过" name="approved">
                <div class="recipe-list" v-loading="loading">
                  <div
                    class="recipe-item"
                    v-for="recipe in recipes"
                    :key="recipe.id"
                  >
                    <div class="recipe-cover" @click="goToDetail(recipe.id)">
                      <img :src="recipe.cover_image || 'https://picsum.photos/160/120'" />
                    </div>
                    <div class="recipe-info">
                      <h3 class="recipe-title" @click="goToDetail(recipe.id)">
                        {{ recipe.title }}
                      </h3>
                      <p class="recipe-desc ellipsis-1">{{ recipe.description }}</p>
                      <div class="recipe-meta">
                        <el-tag type="success" size="small">已通过</el-tag>
                        <span class="meta-item">
                          <el-icon><View /></el-icon>
                          {{ recipe.view_count }}
                        </span>
                        <span class="meta-item">
                          <el-icon><Heart /></el-icon>
                          {{ recipe.like_count }}
                        </span>
                        <span class="meta-time">
                          {{ formatTime(recipe.created_at) }}
                        </span>
                      </div>
                      <div class="recipe-actions">
                        <el-button link @click="viewRecipe(recipe.id)">
                          <el-icon><View /></el-icon> 查看
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <el-empty v-if="recipes.length === 0 && !loading" description="暂无已通过菜谱" />
                </div>
              </el-tab-pane>
              
              <el-tab-pane label="已拒绝" name="rejected">
                <div class="recipe-list" v-loading="loading">
                  <div
                    class="recipe-item"
                    v-for="recipe in recipes"
                    :key="recipe.id"
                  >
                    <div class="recipe-cover" @click="goToDetail(recipe.id)">
                      <img :src="recipe.cover_image || 'https://picsum.photos/160/120'" />
                    </div>
                    <div class="recipe-info">
                      <h3 class="recipe-title" @click="goToDetail(recipe.id)">
                        {{ recipe.title }}
                      </h3>
                      <p class="recipe-desc ellipsis-1">{{ recipe.description }}</p>
                      <div class="recipe-meta">
                        <el-tag type="danger" size="small">已拒绝</el-tag>
                        <span class="meta-time">
                          {{ formatTime(recipe.created_at) }}
                        </span>
                      </div>
                      <div v-if="recipe.review_comment" class="review-comment">
                        <strong>审核意见：</strong>{{ recipe.review_comment }}
                      </div>
                      <div class="recipe-actions">
                        <el-button type="primary" link @click="editRecipe(recipe.id)">
                          <el-icon><Edit /></el-icon> 重新编辑
                        </el-button>
                        <el-button link @click="viewRecipe(recipe.id)">
                          <el-icon><View /></el-icon> 查看
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <el-empty v-if="recipes.length === 0 && !loading" description="暂无已拒绝菜谱" />
                </div>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('all')
const loading = ref(false)
const recipes = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const activeMenu = computed(() => route.path)

const statusMap = {
  draft: '草稿',
  pending: '待审核',
  approved: '已通过',
  rejected: '已拒绝',
}

const statusTypeMap = {
  draft: 'info',
  pending: 'warning',
  approved: 'success',
  rejected: 'danger',
}

const getStatusText = (status) => statusMap[status] || status
const getStatusType = (status) => statusTypeMap[status] || 'info'

const formatTime = (time) => {
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

const fetchRecipes = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
    }
    if (activeTab.value !== 'all') {
      params.status = activeTab.value
    }
    
    const response = await api.get('/api/recipes/my/', { params })
    recipes.value = response.data.results || response.data
    total.value = response.data.count || recipes.value.length
  } catch (error) {
    console.error('Failed to fetch recipes:', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  currentPage.value = 1
  fetchRecipes()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchRecipes()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchRecipes()
}

const goToDetail = (id) => {
  router.push(`/recipes/${id}`)
}

const editRecipe = (id) => {
  router.push(`/edit/${id}`)
}

const viewRecipe = (id) => {
  router.push(`/recipes/${id}`)
}

const submitReview = async (recipe) => {
  try {
    await ElMessageBox.confirm('确认提交审核吗？提交后将无法修改，等待管理员审核。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    await api.post(`/api/recipes/${recipe.id}/submit_for_review/`)
    ElMessage.success('提交成功')
    fetchRecipes()
  } catch (error) {
    console.error('Failed to submit review:', error)
  }
}

onMounted(() => {
  fetchRecipes()
})
</script>

<style scoped>
.my-recipes-page {
  background: #f5f5f5;
  min-height: calc(100vh - 140px);
  padding: 20px 0;
}

.profile-card {
  text-align: center;
}

.avatar-section {
  margin-bottom: 20px;
}

.user-info h2 {
  font-size: 20px;
  margin-bottom: 4px;
  color: #333;
}

.user-info .username {
  color: #909399;
  font-size: 14px;
  margin-bottom: 20px;
}

.profile-menu {
  border-right: none;
}

.profile-menu .el-menu-item {
  justify-content: flex-start;
}

.content-card {
  height: 100%;
}

.recipe-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.recipe-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.recipe-cover {
  width: 160px;
  height: 120px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.recipe-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recipe-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.recipe-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
  cursor: pointer;
}

.recipe-title:hover {
  color: #409EFF;
}

.recipe-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
}

.recipe-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: auto;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.meta-time {
  font-size: 12px;
  color: #909399;
}

.review-comment {
  padding: 8px 12px;
  background: #fef0f0;
  border-radius: 4px;
  font-size: 13px;
  color: #f56c6c;
  margin-bottom: 8px;
}

.recipe-actions {
  display: flex;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
