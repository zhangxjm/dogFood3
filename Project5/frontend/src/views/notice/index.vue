<template>
  <div class="notice-container">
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
            v-model="searchForm.noticeType"
            placeholder="全部类型"
            clearable
          >
            <el-option label="普通公告" value="notice" />
            <el-option label="重要通知" value="important" />
            <el-option label="紧急通知" value="emergency" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <template #header>
        <span>公告列表</span>
      </template>

      <el-empty v-if="loading && total === 0" description="暂无公告" />

      <div v-else class="notice-list">
        <div
          v-for="item in list"
          :key="item.id"
          class="notice-item"
          @click="viewDetail(item.id)"
        >
          <div class="notice-header">
            <el-tag v-if="item.noticeType === 'important'" type="warning"
              >重要</el-tag
            >
            <el-tag v-else-if="item.noticeType === 'emergency'" type="danger"
              >紧急</el-tag
            >
            <el-tag v-else type="info">普通</el-tag>
            <span class="notice-title">{{ item.title }}</span>
            <el-tag v-if="item.isTop === 1" type="danger" effect="dark"
              >置顶</el-tag
            >
          </div>
          <div class="notice-footer">
            <span>发布者: {{ item.publisherName || "管理员" }}</span>
            <span
              >发布时间:
              {{ formatDate(item.publishTime || item.createTime) }}</span
            >
            <span>浏览量: {{ item.viewCount || 0 }}</span>
          </div>
        </div>
      </div>

      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="searchForm.current"
        :page-size="searchForm.size"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getNoticePage } from "@/api/notice";

const router = useRouter();

const loading = ref(false);
const list = ref([]);
const total = ref(0);

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: "",
  noticeType: "",
});

const formatDate = (date) => {
  if (!date) return "";
  return date.substring(0, 19).replace("T", " ");
};

const fetchData = async () => {
  loading.value = true;
  try {
    const params = {
      current: searchForm.current,
      size: searchForm.size,
    };
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword;
    }
    if (searchForm.noticeType) {
      params.noticeType = searchForm.noticeType;
    }
    params.status = 1;

    const res = await getNoticePage(params);
    list.value = res.data?.records || [];
    total.value = res.data?.total || 0;
  } catch (e) {
    console.error(e);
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
  searchForm.noticeType = "";
  searchForm.current = 1;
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
  router.push(`/notice/${id}`);
};

onMounted(() => {
  fetchData();
});
</script>

<style lang="scss" scoped>
.notice-container {
  .search-card {
    margin-bottom: 20px;
  }

  .list-card {
    .notice-list {
      .notice-item {
        padding: 20px;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;
        transition: background-color 0.3s;

        &:hover {
          background-color: #f9f9f9;
        }

        &:last-child {
          border-bottom: none;
        }

        .notice-header {
          display: flex;
          align-items: center;
          margin-bottom: 10px;

          .el-tag {
            margin-right: 10px;
          }

          .notice-title {
            flex: 1;
            font-size: 16px;
            font-weight: bold;
            color: #333;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .notice-footer {
          display: flex;
          gap: 20px;
          font-size: 14px;
          color: #999;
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
