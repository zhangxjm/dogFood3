<template>
  <div class="notice-detail-container">
    <el-card class="detail-card">
      <template #header>
        <div class="header-info">
          <el-button type="text" @click="goBack">
            <el-icon><ArrowLeft /></el-icon> 返回列表
          </el-button>
        </div>
      </template>

      <el-empty v-if="loading" description="加载中..." />

      <div v-else class="detail-content">
        <h1 class="notice-title">{{ notice.title }}</h1>
        <div class="notice-meta">
          <el-tag v-if="notice.noticeType === 'important'" type="warning"
            >重要通知</el-tag
          >
          <el-tag v-else-if="notice.noticeType === 'emergency'" type="danger"
            >紧急通知</el-tag
          >
          <el-tag v-else type="info">普通公告</el-tag>
          <span>发布者: {{ notice.publisherName || "管理员" }}</span>
          <span
            >发布时间:
            {{ formatDate(notice.publishTime || notice.createTime) }}</span
          >
          <span>浏览量: {{ notice.viewCount || 0 }}</span>
        </div>

        <el-divider />

        <div v-if="notice.coverImage" class="cover-image">
          <el-image
            :src="notice.coverImage"
            :preview-src-list="[notice.coverImage]"
            fit="cover"
          />
        </div>

        <div class="notice-body" v-html="formatContent(notice.content)"></div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getNoticeById } from "@/api/notice";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const notice = ref({});

const formatDate = (date) => {
  if (!date) return "";
  return date.substring(0, 19).replace("T", " ");
};

const formatContent = (content) => {
  if (!content) return "";
  return content.replace(/\n/g, "<br/>");
};

const goBack = () => {
  router.go(-1);
};

const fetchData = async () => {
  loading.value = true;
  try {
    const res = await getNoticeById(route.params.id);
    notice.value = res.data || {};
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchData();
});
</script>

<style lang="scss" scoped>
.notice-detail-container {
  .detail-card {
    .header-info {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .detail-content {
      .notice-title {
        text-align: center;
        margin-bottom: 20px;
        font-size: 24px;
        color: #333;
      }

      .notice-meta {
        display: flex;
        justify-content: center;
        gap: 20px;
        flex-wrap: wrap;
        font-size: 14px;
        color: #666;

        .el-tag {
          margin-right: 0;
        }
      }

      .cover-image {
        text-align: center;
        margin-bottom: 20px;

        :deep(.el-image) {
          max-width: 80%;
        }
      }

      .notice-body {
        font-size: 16px;
        line-height: 2;
        color: #333;
        white-space: pre-wrap;
      }
    }
  }
}
</style>
