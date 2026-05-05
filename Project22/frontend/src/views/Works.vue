<template>
  <div class="works">
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0;">{{ pageTitle }}</h3>
          <el-radio-group v-model="selectedCategory" @change="filterWorks">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button v-for="cat in categories" :key="cat.id" :value="String(cat.id)">{{ cat.name }}</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="6" v-for="work in filteredWorks" :key="work.id" @click="$router.push(`/work/${work.id}`)" style="cursor: pointer; margin-bottom: 20px;">
          <el-card shadow="hover" style="height: 100%;">
            <div style="position: relative; margin-bottom: 15px;">
              <div style="width: 100%; height: 200px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px;"></div>
              <div style="position: absolute; top: 10px; right: 10px; display: flex; flex-direction: column; gap: 5px;">
                <el-tag type="danger" size="small" effect="dark">
                  <el-icon><View /></el-icon> {{ work.views }}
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
      
      <el-empty v-if="filteredWorks.length === 0" description="暂无作品数据" />
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

export default {
  name: 'Works',
  setup() {
    const route = useRoute()
    const selectedCategory = ref('all')
    const worksList = ref([])
    const categories = ref([])
    
    const workType = computed(() => route.params.type)
    
    const pageTitle = computed(() => {
      return workType.value === 'illustration' ? '插画作品' : '小说作品'
    })
    
    const filteredWorks = computed(() => {
      let works = worksList.value
      if (selectedCategory.value !== 'all') {
        works = works.filter(w => w.category_id === parseInt(selectedCategory.value))
      }
      return works
    })
    
    const filterWorks = () => {
      // 触发 computed 更新
    }
    
    onMounted(async () => {
      try {
        const [worksRes, catRes] = await Promise.all([
          axios.get(`/api/works?type=${workType.value}`),
          axios.get(`/api/categories?type=${workType.value === 'illustration' ? 'illustration' : 'novel'}`)
        ])
        worksList.value = worksRes.data
        categories.value = catRes.data
      } catch (err) {
        console.error('加载数据失败:', err)
      }
    })
    
    return {
      selectedCategory,
      worksList,
      categories,
      workType,
      pageTitle,
      filteredWorks,
      filterWorks
    }
  }
}
</script>

<style scoped>
.works :deep(.el-card__body) {
  padding: 20px;
}
</style>
