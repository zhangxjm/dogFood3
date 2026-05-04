<template>
  <div class="script-detail" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <div class="card-header" style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">剧本详情</span>
          <el-button type="primary" @click="$router.back()">返回列表</el-button>
        </div>
      </template>
      
      <el-skeleton :loading="loading" animated>
        <template #default>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="script-cover" style="width: 100%; border-radius: 8px; background: #f5f5f5; display: flex; align-items: center; justify-content: center; padding: 40px 0">
                <el-icon size="80" style="color: #c0c4cc"><Picture /></el-icon>
              </div>
            </el-col>
            <el-col :span="16">
              <h2 style="font-size: 24px; margin-bottom: 20px">{{ script.title }}</h2>
              
              <el-descriptions :column="3" border>
                <el-descriptions-item label="分类">{{ script.category?.name || '-' }}</el-descriptions-item>
                <el-descriptions-item label="难度">
                  <el-tag :type="getDifficultyType(script.difficulty)">
                    {{ getDifficultyText(script.difficulty) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="价格">
                  <span style="color: #f56c6c; font-size: 18px; font-weight: bold">¥{{ script.price }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="人数">{{ script.min_players }}-{{ script.max_players }}人</el-descriptions-item>
                <el-descriptions-item label="时长">{{ script.duration }}分钟</el-descriptions-item>
                <el-descriptions-item label="评分">
                  <el-rate v-model="script.average_rating" disabled show-text />
                </el-descriptions-item>
              </el-descriptions>
              
              <div style="margin-top: 20px">
                <h4 style="margin-bottom: 10px">标签</h4>
                <el-tag v-for="tag in script.tags" :key="tag.id" :color="tag.color" style="margin-right: 10px">
                  {{ tag.name }}
                </el-tag>
              </div>
              
              <div style="margin-top: 20px">
                <h4 style="margin-bottom: 10px">剧本简介</h4>
                <p style="color: #666; line-height: 1.8">{{ script.description }}</p>
              </div>
              
              <div style="margin-top: 20px">
                <el-button type="primary" size="large" @click="goToSessions">
                  <el-icon><Calendar /></el-icon>
                  查看可约场次
                </el-button>
              </div>
            </el-col>
          </el-row>
        </template>
      </el-skeleton>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <template #header>
        <span style="font-weight: bold">相关数据</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-statistic title="浏览次数" :value="script.view_count || 0" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="游玩次数" :value="script.play_count || 0" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="评价数量" :value="script.review_count || 0" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="是否热门">
            <template #default>
              <el-tag v-if="script.is_hot" type="danger">热门</el-tag>
              <span v-else style="color: #909399">否</span>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getScriptDetail } from '@/api/scripts'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const script = ref({
  title: '',
  category: null,
  tags: [],
  difficulty: 'medium',
  min_players: 0,
  max_players: 0,
  duration: 0,
  price: 0,
  description: '',
  view_count: 0,
  play_count: 0,
  average_rating: 0,
  review_count: 0,
  is_hot: false,
  is_recommended: false
})

const getDifficultyType = (difficulty) => {
  const types = { easy: 'success', medium: 'warning', hard: 'danger', extreme: 'danger' }
  return types[difficulty] || 'info'
}

const getDifficultyText = (difficulty) => {
  const texts = { easy: '简单', medium: '中等', hard: '困难', extreme: '烧脑' }
  return texts[difficulty] || '未知'
}

const goToSessions = () => {
  router.push({ path: '/sessions', query: { script: route.params.id } })
}

const fetchScriptDetail = async () => {
  loading.value = true
  try {
    const res = await getScriptDetail(route.params.id)
    if (res) {
      script.value = res
    }
  } catch (error) {
    ElMessage.error('获取剧本详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchScriptDetail()
})
</script>
