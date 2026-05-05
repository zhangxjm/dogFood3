<template>
  <div class="dashboard-page">
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.key">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="24"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>待审核菜谱</span>
            <el-button
              type="primary"
              link
              size="small"
              @click="$router.push('/admin/recipes?status=pending')"
            >
              查看全部
            </el-button>
          </template>
          <el-table
            :data="pendingRecipes"
            v-loading="loading"
            style="width: 100%"
          >
            <el-table-column prop="title" label="菜谱名称" min-width="200" />
            <el-table-column prop="author_name" label="作者" width="120" />
            <el-table-column prop="category_name" label="分类" width="100" />
            <el-table-column prop="difficulty" label="难度" width="80">
              <template #default="{ row }">
                <el-tag :type="getDifficultyTag(row.difficulty)">
                  {{ getDifficultyText(row.difficulty) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="提交时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.created_at) }}
              </template>
            </el-table-column>
          </el-table>
          <el-empty
            v-if="pendingRecipes.length === 0 && !loading"
            description="暂无待审核菜谱"
          />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>最新评论</span>
          </template>
          <div class="comments-list">
            <div
              class="comment-item"
              v-for="comment in latestComments"
              :key="comment.id"
            >
              <el-avatar :size="32" :src="comment.user_avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.user_name }}</span>
                  <span class="comment-time">{{
                    formatTime(comment.created_at)
                  }}</span>
                </div>
                <p class="comment-text">{{ comment.content }}</p>
              </div>
            </div>
            <el-empty
              v-if="latestComments.length === 0"
              description="暂无评论"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import api from "@/utils/api";

const loading = ref(false);
const stats = reactive([
  {
    key: "recipes",
    label: "菜谱总数",
    value: 0,
    icon: "Document",
    color: "#409EFF",
  },
  { key: "users", label: "用户总数", value: 0, icon: "User", color: "#67C23A" },
  {
    key: "pending",
    label: "待审核",
    value: 0,
    icon: "Clock",
    color: "#E6A23C",
  },
  {
    key: "comments",
    label: "评论总数",
    value: 0,
    icon: "ChatDotRound",
    color: "#F56C6C",
  },
]);
const pendingRecipes = ref([]);
const latestComments = ref([]);

const difficultyMap = {
  easy: { text: "简单", tag: "success" },
  medium: { text: "中等", tag: "warning" },
  hard: { text: "困难", tag: "danger" },
};

const getDifficultyText = (difficulty) =>
  difficultyMap[difficulty]?.text || "中等";
const getDifficultyTag = (difficulty) =>
  difficultyMap[difficulty]?.tag || "warning";

const formatTime = (time) => {
  if (!time) return "";
  const date = new Date(time);
  return date.toLocaleString("zh-CN");
};

const fetchStats = async () => {
  try {
    const [recipesRes, usersRes, pendingRes, commentsRes] = await Promise.all([
      api.get("/api/recipes/", { params: { page_size: 1 } }),
      api.get("/api/users/", { params: { page_size: 1 } }),
      api.get("/api/recipes/", { params: { status: "pending", page_size: 1 } }),
      api.get("/api/comments/", { params: { page_size: 1 } }),
    ]);
    stats[0].value = recipesRes.data.count || 0;
    stats[1].value = usersRes.data.count || 0;
    stats[2].value = pendingRes.data.count || 0;
    stats[3].value = commentsRes.data.count || 0;
  } catch (error) {
    console.error("Failed to fetch stats:", error);
  }
};

const fetchPendingRecipes = async () => {
  loading.value = true;
  try {
    const response = await api.get("/api/recipes/", {
      params: { status: "pending", page_size: 5 },
    });
    pendingRecipes.value = response.data.results || response.data || [];
  } catch (error) {
    console.error("Failed to fetch pending recipes:", error);
  } finally {
    loading.value = false;
  }
};

const fetchLatestComments = async () => {
  try {
    const response = await api.get("/api/comments/", {
      params: { page_size: 5, ordering: "-created_at" },
    });
    latestComments.value = response.data.results || response.data || [];
  } catch (error) {
    console.error("Failed to fetch latest comments:", error);
  }
};

onMounted(() => {
  fetchStats();
  fetchPendingRecipes();
  fetchLatestComments();
});
</script>

<style scoped>
.dashboard-page {
  padding: 0;
}

.stat-card {
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.comment-author {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-text {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
</style>
