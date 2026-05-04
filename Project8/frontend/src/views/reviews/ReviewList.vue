<template>
  <div class="reviews-page container">
    <div class="page-header">
      <h1 class="page-title">评价管理</h1>
    </div>

    <div class="card" v-loading="loading">
      <el-empty
        v-if="reviews.length === 0 && !loading"
        description="暂无评价记录"
      />

      <div v-else class="review-list">
        <div v-for="review in reviews" :key="review.id" class="review-card">
          <div class="review-header">
            <div class="user-info">
              <el-avatar :size="40">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <div class="user-detail">
                <div class="username">
                  {{
                    review.is_anonymous
                      ? "匿名用户"
                      : review.student?.username || "用户"
                  }}
                </div>
                <div class="review-meta">
                  <el-rate v-model="review.rating" disabled size="small" />
                  <span class="ml-10">{{ formatDate(review.created_at) }}</span>
                </div>
              </div>
            </div>
            <div
              class="job-info"
              @click="$router.push(`/jobs/${review.job_id}`)"
            >
              <el-tag size="small">{{ review.job?.title || "岗位" }}</el-tag>
            </div>
          </div>

          <div class="review-content">
            {{ review.content }}
          </div>

          <div
            class="review-reply-section"
            v-if="userStore.userRole === 'company'"
          >
            <el-divider />
            <div v-if="review.reply" class="has-reply">
              <div class="reply-label">您的回复:</div>
              <div class="reply-content">{{ review.reply }}</div>
            </div>
            <div v-else class="reply-form">
              <el-input
                v-model="replyContent[review.id] || ''"
                type="textarea"
                :rows="2"
                placeholder="回复这条评价..."
              />
              <div class="reply-actions">
                <el-button
                  type="primary"
                  size="small"
                  :loading="replyingId === review.id"
                  @click="handleReply(review)"
                >
                  回复
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.per_page"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadReviews"
          @current-change="loadReviews"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";
import { useUserStore } from "@/stores/user";
import api from "@/api";
import { UserFilled } from "@element-plus/icons-vue";

const userStore = useUserStore();

const loading = ref(false);
const replyingId = ref(null);
const reviews = ref([]);
const replyContent = reactive({});

const pagination = ref({
  page: 1,
  per_page: 10,
  total: 0,
});

const formatDate = (date) => {
  if (!date) return "";
  return dayjs(date).format("YYYY-MM-DD HH:mm");
};

const loadReviews = async () => {
  loading.value = true;
  try {
    const response = await api.review.getList({
      page: pagination.value.page,
      per_page: pagination.value.per_page,
    });

    if (response.success) {
      reviews.value = response.data.items || [];
      pagination.value.total = response.data.total || 0;
    }
  } catch (error) {
    console.error("加载评价列表失败:", error);
  } finally {
    loading.value = false;
  }
};

const handleReply = async (review) => {
  const content = replyContent[review.id]?.trim();
  if (!content) {
    ElMessage.warning("请输入回复内容");
    return;
  }

  replyingId.value = review.id;
  try {
    const response = await api.review.reply(review.id, {
      reply: content,
    });

    if (response.success) {
      ElMessage.success("回复成功");
      review.reply = content;
      replyContent[review.id] = "";
    } else {
      ElMessage.error(response.message || "回复失败");
    }
  } catch (error) {
    console.error("回复失败:", error);
  } finally {
    replyingId.value = null;
  }
};

onMounted(() => {
  loadReviews();
});
</script>

<style scoped>
.reviews-page {
  min-height: calc(100vh - 60px - 200px);
}

.review-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;

  &:last-child {
    margin-bottom: 0;
  }
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;

  .user-info {
    display: flex;
    align-items: flex-start;

    .user-detail {
      margin-left: 12px;

      .username {
        font-weight: bold;
        margin-bottom: 4px;
      }

      .review-meta {
        display: flex;
        align-items: center;
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .job-info {
    cursor: pointer;
  }
}

.review-content {
  line-height: 1.8;
  color: #606266;
}

.has-reply {
  .reply-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
  }

  .reply-content {
    padding: 10px 12px;
    background: #f5f7fa;
    border-radius: 4px;
    color: #606266;
  }
}

.reply-form {
  .reply-actions {
    margin-top: 10px;
    text-align: right;
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
