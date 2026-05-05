<template>
  <div class="user-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-input
            v-model="filters.keyword"
            placeholder="搜索用户名/昵称"
            clearable
            @keyup.enter="fetchUsers"
            @clear="fetchUsers"
            style="width: 250px"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </template>

      <el-table
        :data="users"
        v-loading="loading"
        row-key="id"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="avatar" label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="is_admin" label="管理员" width="100">
          <template #default="{ row }">
            <el-tag
              v-if="row.is_admin || row.is_staff"
              type="danger"
              effect="dark"
            >
              管理员
            </el-tag>
            <el-tag v-else type="info">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="is_active" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_active ? 'success' : 'danger'">
              {{ row.is_active ? "正常" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date_joined" label="注册时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.date_joined) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="viewUserDetail(row)"
            >
              详情
            </el-button>
            <el-button
              v-if="!row.is_staff"
              :type="row.is_active ? 'warning' : 'success'"
              link
              size="small"
              @click="toggleUserStatus(row)"
            >
              {{ row.is_active ? "禁用" : "启用" }}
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
        @size-change="fetchUsers"
        @current-change="fetchUsers"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="detailDialogVisible" title="用户详情" width="500px">
      <el-descriptions :column="2" border v-if="currentUser">
        <el-descriptions-item label="ID">{{
          currentUser.id
        }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{
          currentUser.username
        }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{
          currentUser.nickname || "-"
        }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{
          currentUser.email || "-"
        }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{
          currentUser.phone || "-"
        }}</el-descriptions-item>
        <el-descriptions-item label="管理员">
          <el-tag
            :type="
              currentUser.is_admin || currentUser.is_staff ? 'danger' : 'info'
            "
          >
            {{ currentUser.is_admin || currentUser.is_staff ? "是" : "否" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.is_active ? 'success' : 'danger'">
            {{ currentUser.is_active ? "正常" : "禁用" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{
          formatTime(currentUser.date_joined)
        }}</el-descriptions-item>
        <el-descriptions-item label="个人简介" :span="2">
          {{ currentUser.bio || "暂无简介" }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import api from "@/utils/api";
import { ElMessage, ElMessageBox } from "element-plus";

const loading = ref(false);
const users = ref([]);
const detailDialogVisible = ref(false);
const currentUser = ref(null);

const filters = reactive({
  keyword: "",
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

const fetchUsers = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.pageSize,
    };
    if (filters.keyword) {
      params.search = filters.keyword;
    }
    const response = await api.get("/api/users/", { params });
    users.value = response.data.results || response.data || [];
    pagination.total = response.data.count || users.value.length;
  } catch (error) {
    console.error("Failed to fetch users:", error);
    ElMessage.error("获取用户列表失败");
  } finally {
    loading.value = false;
  }
};

const viewUserDetail = (row) => {
  currentUser.value = row;
  detailDialogVisible.value = true;
};

const toggleUserStatus = (row) => {
  const action = row.is_active ? "禁用" : "启用";
  ElMessageBox.confirm(`确定要${action}该用户吗？`, "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      try {
        await api.patch(`/api/users/${row.id}/`, {
          is_active: !row.is_active,
        });
        row.is_active = !row.is_active;
        ElMessage.success(`已${action}`);
      } catch (error) {
        console.error("Failed to toggle status:", error);
        ElMessage.error("操作失败");
      }
    })
    .catch(() => {});
};

onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
