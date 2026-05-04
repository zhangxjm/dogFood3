<template>
  <div class="detail-container">
    <el-card>
      <template #header>
        <el-button type="text" @click="goBack"
          ><el-icon><ArrowLeft /></el-icon> 返回</el-button
        >
      </template>
      <h1 class="title">{{ info.title }}</h1>
      <div class="meta">
        <span>来源: {{ info.source || "社区" }}</span>
        <span
          >发布时间: {{ formatDate(info.publishTime || info.createTime) }}</span
        >
        <span>浏览: {{ info.viewCount || 0 }}</span>
      </div>
      <el-divider />
      <div class="content" v-html="info.content"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getConvenienceById } from "@/api/convenience";

const route = useRoute();
const router = useRouter();
const info = ref({});

const formatDate = (date) =>
  date ? date.substring(0, 19).replace("T", " ") : "";
const goBack = () => router.go(-1);

onMounted(async () => {
  try {
    const res = await getConvenienceById(route.params.id);
    info.value = res.data || {};
  } catch (e) {
    console.error(e);
  }
});
</script>

<style lang="scss" scoped>
.detail-container {
  .title {
    text-align: center;
    margin-bottom: 20px;
    font-size: 24px;
  }
  .meta {
    text-align: center;
    color: #999;
    font-size: 14px;
    gap: 20px;
    display: flex;
    justify-content: center;
  }
  .content {
    font-size: 16px;
    line-height: 2;
    color: #333;
  }
}
</style>
