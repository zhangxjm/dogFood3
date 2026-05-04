<template>
  <div class="shared-card-page">
    <div class="card-container" v-if="card">
      <div class="card-header">
        <h1>{{ card.title }}</h1>
        <p class="view-count">
          <el-icon><View /></el-icon> {{ card.view_count }} 人已查看
        </p>
      </div>

      <div class="card-preview" :style="cardPreviewStyle">
        <el-image
          v-if="card.background_image"
          :src="card.background_image"
          fit="cover"
          class="background-image"
        />
        <div class="card-content" :style="cardContentStyle">
          <h2 class="card-title">{{ card.title }}</h2>
          <p class="card-text">{{ card.custom_text }}</p>
        </div>
      </div>

      <div class="card-actions">
        <el-button type="primary" @click="goToMake">
          <el-icon><Edit /></el-icon> 我也想制作贺卡
        </el-button>
        <el-button @click="copyShareLink">
          <el-icon><CopyDocument /></el-icon> 复制分享链接
        </el-button>
      </div>
    </div>

    <div class="loading-state" v-else-if="loading">
      <el-icon size="48" class="loading-icon"><Refresh /></el-icon>
      <p>加载中...</p>
    </div>

    <div class="error-state" v-else>
      <el-icon size="64" color="#f56c6c"><WarningFilled /></el-icon>
      <h2>贺卡不存在或已被删除</h2>
      <p>该贺卡可能已被创建者删除，或者链接有误</p>
      <el-button type="primary" @click="goToHome"> 返回首页 </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  View,
  Edit,
  CopyDocument,
  Refresh,
  WarningFilled,
} from "@element-plus/icons-vue";
import api from "@/api";

const route = useRoute();
const router = useRouter();

const card = ref(null);
const loading = ref(true);

const cardPreviewStyle = computed(() => ({
  backgroundColor: card.value?.background_color || "#ffffff",
}));

const cardContentStyle = computed(() => ({
  fontFamily: card.value?.font || "Arial",
  fontSize: `${card.value?.font_size || 24}px`,
  color: card.value?.font_color || "#000000",
  textAlign: card.value?.text_align || "center",
}));

const fetchCard = async () => {
  const shareToken = route.params.shareToken;
  if (!shareToken) {
    loading.value = false;
    return;
  }

  try {
    const response = await api.get(`/cards/shared/${shareToken}`);
    card.value = response.data;
  } catch (error) {
    console.error("获取分享贺卡失败:", error);
  } finally {
    loading.value = false;
  }
};

const goToMake = () => {
  router.push("/templates");
};

const goToHome = () => {
  router.push("/");
};

const copyShareLink = async () => {
  const shareLink = window.location.href;
  try {
    await navigator.clipboard.writeText(shareLink);
    ElMessage.success("链接已复制到剪贴板");
  } catch {
    const input = document.createElement("textarea");
    input.value = shareLink;
    document.body.appendChild(input);
    input.select();
    document.execCommand("copy");
    document.body.removeChild(input);
    ElMessage.success("链接已复制到剪贴板");
  }
};

onMounted(() => {
  fetchCard();
});
</script>

<style scoped>
.shared-card-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-container {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  max-width: 600px;
  width: 100%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.card-header {
  text-align: center;
  margin-bottom: 30px;
}

.card-header h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.view-count {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #909399;
  font-size: 14px;
}

.card-preview {
  aspect-ratio: 3/4;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  margin-bottom: 30px;
}

.background-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.card-content {
  position: relative;
  z-index: 1;
  padding: 40px;
  width: 100%;
}

.card-title {
  margin-bottom: 20px;
  font-weight: 600;
}

.card-text {
  line-height: 1.8;
  white-space: pre-wrap;
}

.card-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.loading-state,
.error-state {
  text-align: center;
  background: #fff;
  padding: 60px 40px;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.loading-icon {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.loading-state p,
.error-state p {
  margin-top: 16px;
  color: #909399;
}

.error-state h2 {
  margin-top: 16px;
  margin-bottom: 10px;
  color: #303133;
  font-size: 20px;
}
</style>
