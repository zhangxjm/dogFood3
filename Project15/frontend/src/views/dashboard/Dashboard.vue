<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card stat-blue">
          <div class="stat-icon">
            <el-icon :size="40"><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.classCount }}</div>
            <div class="stat-label">班级数量</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card stat-green">
          <div class="stat-icon">
            <el-icon :size="40"><Avatar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.childCount }}</div>
            <div class="stat-label">幼儿数量</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card stat-orange">
          <div class="stat-icon">
            <el-icon :size="40"><Bell /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.noticeCount }}</div>
            <div class="stat-label">通知数量</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="stat-card stat-purple">
          <div class="stat-icon">
            <el-icon :size="40"><EditPen /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.leaveCount }}</div>
            <div class="stat-label">待审批请假</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="dashboard-card">
          <template #header>
            <div class="card-header">
              <span>最新通知</span>
              <el-button type="primary" link @click="$router.push('/notice')">
                查看全部
              </el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="notice in notices"
              :key="notice.id"
              :timestamp="notice.createTime"
              placement="top"
            >
              <el-card shadow="hover" class="notice-card">
                <div class="notice-title">
                  <el-tag :type="notice.type === 0 ? 'danger' : 'primary'" size="small">
                    {{ notice.type === 0 ? '全园通知' : '班级通知' }}
                  </el-tag>
                  <span>{{ notice.title }}</span>
                </div>
                <div class="notice-content">{{ notice.content }}</div>
                <div class="notice-footer">
                  <span>发布人：{{ notice.authorName }}</span>
                  <span>阅读：{{ notice.readCount }}</span>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card class="dashboard-card">
          <template #header>
            <span>今日食谱</span>
          </template>
          <div class="recipe-container" v-if="todayRecipe">
            <div class="recipe-item">
              <div class="recipe-time">
                <el-icon><Sunrise /></el-icon>
                <span>早餐</span>
              </div>
              <div class="recipe-food">{{ todayRecipe.breakfast || '暂无' }}</div>
            </div>
            <div class="recipe-item">
              <div class="recipe-time">
                <el-icon><Sunny /></el-icon>
                <span>午餐</span>
              </div>
              <div class="recipe-food">{{ todayRecipe.lunch || '暂无' }}</div>
            </div>
            <div class="recipe-item">
              <div class="recipe-time">
                <el-icon><Sunset /></el-icon>
                <span>晚餐</span>
              </div>
              <div class="recipe-food">{{ todayRecipe.dinner || '暂无' }}</div>
            </div>
            <div class="recipe-item">
              <div class="recipe-time">
                <el-icon><Cake /></el-icon>
                <span>点心</span>
              </div>
              <div class="recipe-food">{{ todayRecipe.snack || '暂无' }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无今日食谱" />
        </el-card>

        <el-card class="dashboard-card" style="margin-top: 20px">
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <div class="quick-action" @click="$router.push('/notice')">
              <el-icon :size="28" color="#6c5ce7"><Bell /></el-icon>
              <span>查看通知</span>
            </div>
            <div class="quick-action" @click="$router.push('/leave')">
              <el-icon :size="28" color="#00b894"><EditPen /></el-icon>
              <span>请假申请</span>
            </div>
            <div class="quick-action" @click="$router.push('/recipe')">
              <el-icon :size="28" color="#e17055"><Cake /></el-icon>
              <span>查看食谱</span>
            </div>
            <div class="quick-action" @click="$router.push('/activity')">
              <el-icon :size="28" color="#0984e3"><Calendar /></el-icon>
              <span>活动报名</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  UserFilled,
  Avatar,
  Bell,
  EditPen,
  Sunrise,
  Sunny,
  Sunset,
  Cake,
  Calendar
} from '@element-plus/icons-vue'

const stats = reactive({
  classCount: 2,
  childCount: 15,
  noticeCount: 5,
  leaveCount: 3
})

const notices = ref([
  {
    id: 1,
    title: '新学期开学通知',
    content: '亲爱的家长朋友们：新学期即将开始，请于9月1日正式开学...',
    type: 0,
    authorName: '管理员',
    readCount: 100,
    createTime: '2024-08-20 10:00'
  },
  {
    id: 2,
    title: '小一班家长会通知',
    content: '为了更好地了解孩子们在园情况，定于本周五下午3点召开家长会...',
    type: 1,
    authorName: '张老师',
    readCount: 25,
    createTime: '2024-08-19 14:30'
  }
])

const todayRecipe = ref({
  breakfast: '牛奶、鸡蛋、面包',
  lunch: '红烧肉、清炒西兰花、米饭、番茄蛋汤',
  dinner: '虾仁粥、小包子',
  snack: '苹果、香蕉'
})
</script>

<style scoped>
.dashboard-container {
  min-height: 100%;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  height: 120px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  color: #fff;
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.stat-blue {
  background: linear-gradient(135deg, #74b9ff, #0984e3);
}

.stat-green {
  background: linear-gradient(135deg, #55efc4, #00b894);
}

.stat-orange {
  background: linear-gradient(135deg, #ffeaa7, #fdcb6e);
  color: #2d3436;
}

.stat-purple {
  background: linear-gradient(135deg, #a29bfe, #6c5ce7);
}

.stat-icon {
  opacity: 0.9;
}

.stat-info {
  margin-left: 20px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}

.dashboard-card {
  border-radius: 16px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-card {
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.notice-card:hover {
  background: #f8f9fa;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2d3436;
}

.notice-content {
  color: #636e72;
  font-size: 14px;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 12px;
  color: #b2bec3;
}

.recipe-container {
  padding: 10px 0;
}

.recipe-item {
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.recipe-item:last-child {
  border-bottom: none;
}

.recipe-time {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #636e72;
  font-size: 14px;
  margin-bottom: 8px;
}

.recipe-time .el-icon {
  color: #6c5ce7;
}

.recipe-food {
  color: #2d3436;
  font-weight: 500;
  padding-left: 26px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.quick-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.quick-action:hover {
  background: #e8f4fd;
  transform: scale(1.02);
}

.quick-action span {
  margin-top: 8px;
  font-size: 14px;
  color: #2d3436;
}
</style>