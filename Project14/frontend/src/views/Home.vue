<template>
  <div class="home-page">
    <section class="hero-section" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 80px 0; text-align: center; color: #fff">
      <div class="container">
        <h1 style="font-size: 42px; margin-bottom: 20px">沉浸式剧本杀体验</h1>
        <p style="font-size: 18px; margin-bottom: 40px; opacity: 0.9">
          海量剧本、精美包间、专业DM，为您打造极致推理体验
        </p>
        <div class="flex-center" style="gap: 20px">
          <el-button type="primary" size="large" @click="goScripts">
            <el-icon><Search /></el-icon>
            浏览剧本
          </el-button>
          <el-button size="large" @click="goSessions" style="background: rgba(255,255,255,0.2); color: #fff; border: none">
            <el-icon><Calendar /></el-icon>
            查看场次
          </el-button>
        </div>
      </div>
    </section>

    <section class="features-section" style="padding: 60px 0; background: #fff">
      <div class="container">
        <h2 class="text-center" style="font-size: 28px; margin-bottom: 40px">为什么选择我们</h2>
        <div class="flex flex-wrap" style="gap: 30px">
          <div class="card-shadow" style="flex: 1; min-width: 250px; padding: 30px; text-align: center">
            <el-icon :size="48" color="#409eff"><Document /></el-icon>
            <h3 style="margin: 20px 0; font-size: 18px">海量剧本</h3>
            <p style="color: #666">100+精选剧本，涵盖推理、情感、恐怖等多种题材</p>
          </div>
          <div class="card-shadow" style="flex: 1; min-width: 250px; padding: 30px; text-align: center">
            <el-icon :size="48" color="#67c23a"><OfficeBuilding /></el-icon>
            <h3 style="margin: 20px 0; font-size: 18px">精美包间</h3>
            <p style="color: #666">多主题包间，沉浸式场景，还原真实体验</p>
          </div>
          <div class="card-shadow" style="flex: 1; min-width: 250px; padding: 30px; text-align: center">
            <el-icon :size="48" color="#e6a23c"><User /></el-icon>
            <h3 style="margin: 20px 0; font-size: 18px">专业DM</h3>
            <p style="color: #666">资深主持人带队，带您进入精彩的推理世界</p>
          </div>
          <div class="card-shadow" style="flex: 1; min-width: 250px; padding: 30px; text-align: center">
            <el-icon :size="48" color="#f56c6c"><ChatDotRound /></el-icon>
            <h3 style="margin: 20px 0; font-size: 18px">在线拼车</h3>
            <p style="color: #666">一人也能玩，在线拼车系统让您不再孤单</p>
          </div>
        </div>
      </div>
    </section>

    <section class="hot-scripts-section" style="padding: 60px 0">
      <div class="container">
        <div class="flex-between" style="margin-bottom: 30px">
          <h2 style="font-size: 28px">热门剧本</h2>
          <el-button type="primary" text @click="goScripts">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div v-if="hotScripts.length > 0" class="flex flex-wrap" style="gap: 20px">
          <div
            v-for="script in hotScripts"
            :key="script.id"
            class="script-card"
            style="width: calc(25% - 15px); min-width: 250px; cursor: pointer"
            @click="goScriptDetail(script.id)"
          >
            <div class="script-card-image">
              <el-icon v-if="!script.cover_image" :size="60" color="#999"><Picture /></el-icon>
            </div>
            <div class="script-card-content">
              <h3 class="script-card-title ellipsis">{{ script.title }}</h3>
              <div class="script-card-tags">
                <span class="script-card-tag">{{ script.category_name || '未分类' }}</span>
                <span :class="'badge-difficulty-' + script.difficulty">
                  {{ getDifficultyText(script.difficulty) }}
                </span>
              </div>
              <div class="script-card-footer">
                <div class="script-card-price">
                  ¥{{ script.price }}<span>/人</span>
                </div>
                <div class="script-card-info">
                  {{ script.player_range }} | {{ script.duration }}分钟
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无热门剧本" />
      </div>
    </section>

    <section class="recommended-section" style="padding: 60px 0; background: #fff">
      <div class="container">
        <div class="flex-between" style="margin-bottom: 30px">
          <h2 style="font-size: 28px">推荐剧本</h2>
          <el-button type="primary" text @click="goScripts">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div v-if="recommendedScripts.length > 0" class="flex flex-wrap" style="gap: 20px">
          <div
            v-for="script in recommendedScripts"
            :key="script.id"
            class="script-card"
            style="width: calc(25% - 15px); min-width: 250px; cursor: pointer"
            @click="goScriptDetail(script.id)"
          >
            <div class="script-card-image">
              <el-icon v-if="!script.cover_image" :size="60" color="#999"><Picture /></el-icon>
            </div>
            <div class="script-card-content">
              <h3 class="script-card-title ellipsis">{{ script.title }}</h3>
              <div class="script-card-tags">
                <span class="script-card-tag">{{ script.category_name || '未分类' }}</span>
              </div>
              <div class="script-card-footer">
                <div class="script-card-price">
                  ¥{{ script.price }}<span>/人</span>
                </div>
                <div class="script-card-info">
                  <el-rate :model-value="script.average_rating" disabled size="small" />
                  ({{ script.review_count }}条评价)
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无推荐剧本" />
      </div>
    </section>

    <section class="new-scripts-section" style="padding: 60px 0">
      <div class="container">
        <div class="flex-between" style="margin-bottom: 30px">
          <h2 style="font-size: 28px">新上架剧本</h2>
          <el-button type="primary" text @click="goScripts">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div v-if="newScripts.length > 0" class="flex flex-wrap" style="gap: 20px">
          <div
            v-for="script in newScripts"
            :key="script.id"
            class="script-card"
            style="width: calc(25% - 15px); min-width: 250px; cursor: pointer"
            @click="goScriptDetail(script.id)"
          >
            <div class="script-card-image">
              <el-icon v-if="!script.cover_image" :size="60" color="#999"><Picture /></el-icon>
            </div>
            <div class="script-card-content">
              <h3 class="script-card-title ellipsis">{{ script.title }}</h3>
              <div class="script-card-tags">
                <span class="script-card-tag">新上架</span>
                <span class="script-card-tag">{{ script.category_name || '未分类' }}</span>
              </div>
              <div class="script-card-footer">
                <div class="script-card-price">
                  ¥{{ script.price }}<span>/人</span>
                </div>
                <div class="script-card-info">
                  {{ script.player_range }}
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无新剧本" />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHotScripts, getRecommendedScripts, getNewScripts } from '@/api/scripts'

const router = useRouter()

const hotScripts = ref([])
const recommendedScripts = ref([])
const newScripts = ref([])

const getDifficultyText = (difficulty) => {
  const map = {
    easy: '简单',
    medium: '中等',
    hard: '困难',
    extreme: '烧脑'
  }
  return map[difficulty] || '中等'
}

const goScripts = () => {
  router.push('/scripts')
}

const goSessions = () => {
  router.push('/sessions')
}

const goScriptDetail = (id) => {
  router.push(`/scripts/${id}`)
}

const loadData = async () => {
  try {
    const [hot, recommended, new_] = await Promise.all([
      getHotScripts().catch(() => []),
      getRecommendedScripts().catch(() => []),
      getNewScripts().catch(() => [])
    ])
    hotScripts.value = hot
    recommendedScripts.value = recommended
    newScripts.value = new_
  } catch (error) {
    console.error('Load home data failed:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>
