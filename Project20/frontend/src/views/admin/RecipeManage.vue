<template>
  <div class="recipe-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜谱管理</span>
          <div class="filter-actions">
            <el-select
              v-model="filters.status"
              placeholder="状态筛选"
              clearable
              @change="fetchRecipes"
            >
              <el-option label="全部" value="" />
              <el-option label="草稿" value="draft" />
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
            <el-input
              v-model="filters.keyword"
              placeholder="搜索菜谱名称"
              clearable
              @keyup.enter="fetchRecipes"
              @clear="fetchRecipes"
              style="width: 200px"
            >
              <template #append>
                <el-button :icon="Search" @click="fetchRecipes" />
              </template>
            </el-input>
          </div>
        </div>
      </template>

      <el-table
        :data="recipes"
        v-loading="loading"
        row-key="id"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="cover_image" label="封面" width="100">
          <template #default="{ row }">
            <el-image
              :src="row.cover_image || 'https://picsum.photos/80/80'"
              fit="cover"
              style="width: 60px; height: 40px; border-radius: 4px"
            />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="菜谱名称" min-width="180">
          <template #default="{ row }">
            <div class="recipe-title">
              <span>{{ row.title }}</span>
              <el-tag v-if="row.is_hot" type="danger" size="small" effect="dark"
                >热门</el-tag
              >
              <el-tag
                v-if="row.is_recommended"
                type="success"
                size="small"
                effect="dark"
                >推荐</el-tag
              >
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="author_name" label="作者" width="100" />
        <el-table-column prop="category_name" label="分类" width="100" />
        <el-table-column prop="cuisine_name" label="菜系" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="view_count" label="浏览" width="80" />
        <el-table-column prop="like_count" label="点赞" width="80" />
        <el-table-column prop="created_at" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="viewDetail(row)"
            >
              查看
            </el-button>
            <template v-if="row.status === 'pending'">
              <el-button
                type="success"
                link
                size="small"
                @click="approveRecipe(row)"
              >
                通过
              </el-button>
              <el-button
                type="danger"
                link
                size="small"
                @click="rejectRecipe(row)"
              >
                拒绝
              </el-button>
            </template>
            <template v-else-if="row.status === 'approved'">
              <el-button
                :type="row.is_hot ? 'warning' : 'default'"
                link
                size="small"
                @click="toggleHot(row)"
              >
                {{ row.is_hot ? "取消热门" : "设为热门" }}
              </el-button>
              <el-button
                :type="row.is_recommended ? 'success' : 'default'"
                link
                size="small"
                @click="toggleRecommend(row)"
              >
                {{ row.is_recommended ? "取消推荐" : "设为推荐" }}
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchRecipes"
        @current-change="fetchRecipes"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="reviewDialogVisible" title="审核菜谱" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="菜谱名称">
          <el-input :value="currentRecipe?.title" disabled />
        </el-form-item>
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.action">
            <el-radio value="approve">通过</el-radio>
            <el-radio value="reject">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" v-if="reviewForm.action === 'reject'">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReview">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from "vue";
import { useRoute } from "vue-router";
import api from "@/utils/api";
import { ElMessage, ElMessageBox } from "element-plus";

const route = useRoute();
const loading = ref(false);
const submitting = ref(false);
const recipes = ref([]);
const reviewDialogVisible = ref(false);
const currentRecipe = ref(null);

const filters = reactive({
  status: "",
  keyword: "",
});

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
});

const reviewForm = reactive({
  action: "approve",
  comment: "",
});

const statusMap = {
  draft: { text: "草稿", tag: "info" },
  pending: { text: "待审核", tag: "warning" },
  approved: { text: "已通过", tag: "success" },
  rejected: { text: "已拒绝", tag: "danger" },
};

const getStatusText = (status) => statusMap[status]?.text || status;
const getStatusTag = (status) => statusMap[status]?.tag || "info";

const formatTime = (time) => {
  if (!time) return "";
  const date = new Date(time);
  return date.toLocaleString("zh-CN");
};

const fetchRecipes = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.pageSize,
    };
    if (filters.status) {
      params.status = filters.status;
    }
    if (filters.keyword) {
      params.search = filters.keyword;
    }
    const response = await api.get("/api/recipes/", { params });
    recipes.value = response.data.results || response.data || [];
    pagination.total = response.data.count || recipes.value.length;
  } catch (error) {
    console.error("Failed to fetch recipes:", error);
    ElMessage.error("获取菜谱列表失败");
  } finally {
    loading.value = false;
  }
};

const viewDetail = (row) => {
  window.open(`/recipes/${row.id}`, "_blank");
};

const approveRecipe = (row) => {
  currentRecipe.value = row;
  reviewForm.action = "approve";
  reviewForm.comment = "";
  reviewDialogVisible.value = true;
};

const rejectRecipe = (row) => {
  currentRecipe.value = row;
  reviewForm.action = "reject";
  reviewForm.comment = "";
  reviewDialogVisible.value = true;
};

const submitReview = async () => {
  if (!currentRecipe.value) return;

  if (reviewForm.action === "reject" && !reviewForm.comment.trim()) {
    ElMessage.warning("请输入拒绝原因");
    return;
  }

  submitting.value = true;
  try {
    const status = reviewForm.action === "approve" ? "approved" : "rejected";
    await api.patch(`/api/recipes/${currentRecipe.value.id}/`, {
      status,
      review_comment: reviewForm.comment || null,
    });
    ElMessage.success(reviewForm.action === "approve" ? "审核通过" : "已拒绝");
    reviewDialogVisible.value = false;
    fetchRecipes();
  } catch (error) {
    console.error("Failed to review:", error);
    ElMessage.error("操作失败");
  } finally {
    submitting.value = false;
  }
};

const toggleHot = async (row) => {
  try {
    await api.patch(`/api/recipes/${row.id}/`, {
      is_hot: !row.is_hot,
    });
    row.is_hot = !row.is_hot;
    ElMessage.success(row.is_hot ? "已设为热门" : "已取消热门");
  } catch (error) {
    console.error("Failed to toggle hot:", error);
    ElMessage.error("操作失败");
  }
};

const toggleRecommend = async (row) => {
  try {
    await api.patch(`/api/recipes/${row.id}/`, {
      is_recommended: !row.is_recommended,
    });
    row.is_recommended = !row.is_recommended;
    ElMessage.success(row.is_recommended ? "已设为推荐" : "已取消推荐");
  } catch (error) {
    console.error("Failed to toggle recommend:", error);
    ElMessage.error("操作失败");
  }
};

onMounted(() => {
  if (route.query.status) {
    filters.status = route.query.status;
  }
  fetchRecipes();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-actions {
  display: flex;
  gap: 12px;
}

.recipe-title {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
