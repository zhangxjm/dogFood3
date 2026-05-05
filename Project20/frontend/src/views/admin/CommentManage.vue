<template>
  <div class="comment-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
          <el-select
            v-model="filters.status"
            placeholder="状态筛选"
            clearable
            @change="fetchComments"
          >
            <el-option label="全部" value="" />
            <el-option label="正常" value="active" />
            <el-option label="已删除" value="deleted" />
          </el-select>
        </div>
      </template>

      <el-table
        :data="comments"
        v-loading="loading"
        row-key="id"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column
          prop="content"
          label="评论内容"
          min-width="250"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <div class="comment-content">
              <p>{{ row.content }}</p>
              <el-tag v-if="row.parent" type="info" size="small">回复</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="user_name" label="评论用户" width="120">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="32" :src="row.user_avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span>{{ row.is_anonymous ? "匿名用户" : row.user_name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="recipe_title" label="所属菜谱" min-width="150">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="viewRecipe(row.recipe)"
            >
              {{ row.recipe_title || "查看" }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="like_count" label="点赞数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === "active" ? "正常" : "已删除" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'active'"
              type="danger"
              link
              size="small"
              @click="deleteComment(row)"
            >
              删除
            </el-button>
            <el-button
              v-else
              type="success"
              link
              size="small"
              @click="restoreComment(row)"
            >
              恢复
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchComments"
        @current-change="fetchComments"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import api from "@/utils/api";
import { ElMessage, ElMessageBox } from "element-plus";

const loading = ref(false);
const comments = ref([]);

const filters = reactive({
  status: "",
});

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
});

const formatTime = (time) => {
  if (!time) return "";
  const date = new Date(time);
  return date.toLocaleString("zh-CN");
};

const fetchComments = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.pageSize,
      ordering: "-created_at",
    };
    if (filters.status) {
      params.status = filters.status;
    }
    const response = await api.get("/api/comments/", { params });
    comments.value = response.data.results || response.data || [];
    pagination.total = response.data.count || comments.value.length;
  } catch (error) {
    console.error("Failed to fetch comments:", error);
    ElMessage.error("获取评论列表失败");
  } finally {
    loading.value = false;
  }
};

const viewRecipe = (recipeId) => {
  if (recipeId) {
    window.open(`/recipes/${recipeId}`, "_blank");
  }
};

const deleteComment = (row) => {
  ElMessageBox.confirm("确定要删除该评论吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      try {
        await api.delete(`/api/comments/${row.id}/`);
        row.status = "deleted";
        ElMessage.success("已删除");
      } catch (error) {
        console.error("Failed to delete:", error);
        ElMessage.error("删除失败");
      }
    })
    .catch(() => {});
};

const restoreComment = (row) => {
  ElMessageBox.confirm("确定要恢复该评论吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      try {
        await api.patch(`/api/comments/${row.id}/`, {
          status: "active",
        });
        row.status = "active";
        ElMessage.success("已恢复");
      } catch (error) {
        console.error("Failed to restore:", error);
        ElMessage.error("恢复失败");
      }
    })
    .catch(() => {});
};

onMounted(() => {
  fetchComments();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.comment-content p {
  margin: 0;
  color: #333;
  line-height: 1.5;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
