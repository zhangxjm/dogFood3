<template>
  <div class="favorites-page">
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
              <span><el-icon><Star /></el-icon> 我的收藏夹</span>
            </template>
            
            <div class="folder-section" v-if="folders.length > 0">
              <h3>收藏夹</h3>
              <div class="folder-list">
                <div
                  class="folder-item card-hover"
                  :class="{ active: activeFolder === null }"
                  @click="selectFolder(null)"
                >
                  <div class="folder-icon">
                    <el-icon :size="32"><FolderOpened /></el-icon>
                  </div>
                  <div class="folder-info">
                    <h4 class="folder-name">全部收藏</h4>
                    <span class="folder-count">{{ totalFavorites }} 个菜谱</span>
                  </div>
                </div>
                <div
                  class="folder-item card-hover"
                  :class="{ active: activeFolder === folder.id }"
                  v-for="folder in folders"
                  :key="folder.id"
                  @click="selectFolder(folder.id)"
                >
                  <div class="folder-icon">
                    <el-icon :size="32"><Folder /></el-icon>
                  </div>
                  <div class="folder-info">
                    <h4 class="folder-name">{{ folder.name }}</h4>
                    <span class="folder-count">{{ folder.recipe_count }} 个菜谱</span>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="recipes-section">
              <div class="section-header flex-between">
                <h3>收藏的菜谱</h3>
                <el-button type="primary" @click="showCreateFolder = true">
                  <el-icon><Plus /></el-icon> 新建收藏夹
                </el-button>
              </div>
              
              <div class="recipe-grid" v-loading="loading">
                <el-row :gutter="20">
                  <el-col
                    :xs="24"
                    :sm="12"
                    :md="8"
                    v-for="favorite in favorites"
                    :key="favorite.id"
                    class="recipe-item"
                  >
                    <el-card class="recipe-card card-hover">
                      <div class="recipe-cover" @click="goToDetail(favorite.recipe)">
                        <img :src="favorite.recipe_cover || 'https://picsum.photos/200/150'" />
                        <div class="recipe-actions-overlay">
                          <el-button
                            type="danger"
                            circle
                            size="small"
                            @click.stop="removeFavorite(favorite)"
                          >
                            <el-icon><Delete /></el-icon>
                          </el-button>
                        </div>
                      </div>
                      <div class="recipe-content">
                        <h4 class="recipe-title ellipsis-1" @click="goToDetail(favorite.recipe)">
                          {{ favorite.recipe_title }}
                        </h4>
                        <p class="recipe-author">
                          <span>{{ favorite.recipe_author }}</span>
                        </p>
                        <div class="recipe-meta">
                          <span class="meta-item">
                            <el-icon><View /></el-icon>
                            {{ favorite.recipe?.view_count || 0 }}
                          </span>
                          <span class="meta-item">
                            <el-icon><Heart /></el-icon>
                            {{ favorite.recipe?.like_count || 0 }}
                          </span>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
                <el-empty v-if="favorites.length === 0 && !loading" description="暂无收藏的菜谱" />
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
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <el-dialog
      v-model="showCreateFolder"
      title="新建收藏夹"
      width="400px"
    >
      <el-form
        ref="folderFormRef"
        :model="folderForm"
        :rules="folderRules"
        label-width="80px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="folderForm.name" placeholder="请输入收藏夹名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="folderForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入收藏夹描述（选填）"
          />
        </el-form-item>
        <el-form-item label="是否公开">
          <el-switch v-model="folderForm.is_active" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateFolder = false">取消</el-button>
        <el-button type="primary" :loading="creatingFolder" @click="createFolder">
          创建
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const loading = ref(false)
const favorites = ref([])
const folders = ref([])
const total = ref(0)
const totalFavorites = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const activeFolder = ref(null)

const showCreateFolder = ref(false)
const creatingFolder = ref(false)
const folderFormRef = ref(null)

const folderForm = reactive({
  name: '',
  description: '',
  is_active: false,
})

const folderRules = {
  name: [{ required: true, message: '请输入收藏夹名称', trigger: 'blur' }],
}

const fetchFolders = async () => {
  try {
    const response = await api.get('/api/favorite-folders/')
    folders.value = response.data.results || response.data
  } catch (error) {
    console.error('Failed to fetch folders:', error)
  }
}

const fetchFavorites = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
    }
    if (activeFolder.value) {
      params.folder = activeFolder.value
    }
    
    const response = await api.get('/api/favorites/my_favorites/', { params })
    favorites.value = response.data.results || response.data
    total.value = response.data.count || favorites.value.length
  } catch (error) {
    console.error('Failed to fetch favorites:', error)
  } finally {
    loading.value = false
  }
}

const fetchTotalFavorites = async () => {
  try {
    const response = await api.get('/api/favorites/my_favorites/', { params: { page_size: 1 } })
    totalFavorites.value = response.data.count || 0
  } catch (error) {
    console.error('Failed to fetch total favorites:', error)
  }
}

const selectFolder = (folderId) => {
  activeFolder.value = folderId
  currentPage.value = 1
  fetchFavorites()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  fetchFavorites()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchFavorites()
}

const goToDetail = (recipe) => {
  if (!recipe) return
  const id = recipe.id || recipe
  router.push(`/recipes/${id}`)
}

const removeFavorite = async (favorite) => {
  try {
    await ElMessageBox.confirm('确认取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    await api.post('/api/favorites/', { recipe: favorite.recipe })
    ElMessage.success('已取消收藏')
    fetchFavorites()
    fetchTotalFavorites()
  } catch (error) {
    console.error('Failed to remove favorite:', error)
  }
}

const createFolder = async () => {
  if (!folderFormRef.value) return
  
  try {
    await folderFormRef.value.validate()
    creatingFolder.value = true
    
    await api.post('/api/favorite-folders/', folderForm)
    ElMessage.success('创建成功')
    showCreateFolder.value = false
    folderForm.name = ''
    folderForm.description = ''
    folderForm.is_active = false
    fetchFolders()
  } catch (error) {
    console.error('Failed to create folder:', error)
  } finally {
    creatingFolder.value = false
  }
}

onMounted(() => {
  fetchFolders()
  fetchFavorites()
  fetchTotalFavorites()
})
</script>

<style scoped>
.favorites-page {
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

.folder-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.folder-section h3,
.section-header h3 {
  font-size: 16px;
  margin-bottom: 16px;
  color: #333;
}

.section-header {
  margin-bottom: 20px;
}

.folder-list {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.folder-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 8px;
  cursor: pointer;
  border: 2px solid transparent;
}

.folder-item.active {
  border-color: #409EFF;
  background: #ecf5ff;
}

.folder-icon {
  color: #409EFF;
}

.folder-info {
  display: flex;
  flex-direction: column;
}

.folder-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.folder-count {
  font-size: 12px;
  color: #909399;
}

.recipe-grid {
  min-height: 200px;
}

.recipe-item {
  margin-bottom: 20px;
}

.recipe-card {
  padding: 0;
  overflow: hidden;
}

.recipe-cover {
  position: relative;
  height: 150px;
  overflow: hidden;
  cursor: pointer;
}

.recipe-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recipe-actions-overlay {
  position: absolute;
  top: 8px;
  right: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.recipe-card:hover .recipe-actions-overlay {
  opacity: 1;
}

.recipe-content {
  padding: 16px;
}

.recipe-title {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
  cursor: pointer;
}

.recipe-title:hover {
  color: #409EFF;
}

.recipe-author {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.recipe-meta {
  display: flex;
  gap: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
