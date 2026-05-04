<template>
  <div class="convenience-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入关键词"
            clearable
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.infoType"
            placeholder="全部类型"
            clearable
          >
            <el-option label="生活服务" value="life" />
            <el-option label="政策法规" value="policy" />
            <el-option label="健康养生" value="health" />
            <el-option label="安全知识" value="safety" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <el-empty v-if="loading && total === 0" description="暂无资讯" />
      <div v-else class="info-list">
        <div
          v-for="item in list"
          :key="item.id"
          class="info-item"
          @click="viewDetail(item.id)"
        >
          <div class="info-cover" v-if="item.coverImage">
            <el-image :src="item.coverImage" fit="cover" />
          </div>
          <div class="info-content">
            <h3 class="info-title">{{ item.title }}</h3>
            <p class="info-desc">{{ item.content?.substring(0, 100) }}...</p>
            <div class="info-meta">
              <span>来源: {{ item.source || "社区" }}</span>
              <span
                >发布时间:
                {{ formatDate(item.publishTime || item.createTime) }}</span
              >
              <span>浏览: {{ item.viewCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>
      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="searchForm.current"
        :page-size="searchForm.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getConveniencePage } from "@/api/convenience";

const router = useRouter();

const loading = ref(false);
const list = ref([]);
const total = ref(0);

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: "",
  infoType: "",
});

const formatDate = (date) => {
  if (!date) return "";
  return date.substring(0, 10);
};

const fetchData = async () => {
  loading.value = true;
  try {
    const params = {
      current: searchForm.current,
      size: searchForm.size,
      status: 1,
    };
    if (searchForm.keyword) params.keyword = searchForm.keyword;
    if (searchForm.infoType) params.infoType = searchForm.infoType;
    const res = await getConveniencePage(params);
    list.value = res.data?.records || [];
    total.value = res.data?.total || 0;
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  searchForm.current = 1;
  fetchData();
};
const handleReset = () => {
  searchForm.keyword = "";
  searchForm.infoType = "";
  fetchData();
};
const handleSizeChange = (size) => {
  searchForm.size = size;
  fetchData();
};
const handleCurrentChange = (current) => {
  searchForm.current = current;
  fetchData();
};
const viewDetail = (id) => {
  router.push(`/convenience/${id}`);
};

onMounted(fetchData);
</script>

<style lang="scss" scoped>
.convenience-container {
  .search-card {
    margin-bottom: 20px;
  }
  .list-card {
    .info-list {
      .info-item {
        display: flex;
        padding: 20px;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;
        transition: background 0.3s;
        &:hover {
          background: #f9f9f9;
        }
        &:last-child {
          border: none;
        }
        .info-cover {
          width: 180px;
          height: 120px;
          margin-right: 20px;
          flex-shrink: 0;
          :deep(.el-image) {
            width: 100%;
            height: 100%;
          }
        }
        .info-content {
          flex: 1;
          .info-title {
            margin: 0 0 10px;
            font-size: 18px;
            color: #333;
          }
          .info-desc {
            margin: 0 0 15px;
            color: #666;
            font-size: 14px;
            line-height: 1.8;
          }
          .info-meta {
            display: flex;
            gap: 20px;
            font-size: 13px;
            color: #999;
          }
        }
      }
    }
    .pagination {
      margin-top: 20px;
      text-align: right;
    }
  }
}
</style>
