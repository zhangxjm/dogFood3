<template>
  <div class="admin-notice-container">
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
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
          >
            <el-option label="待审核" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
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
        <div class="card-header">
          <span>公告列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增公告
          </el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column
          prop="title"
          label="标题"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column prop="noticeType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.noticeType === 'important'" type="warning"
              >重要</el-tag
            >
            <el-tag v-else-if="row.noticeType === 'emergency'" type="danger"
              >紧急</el-tag
            >
            <el-tag v-else type="info">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isTop === 1" type="danger">置顶</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else type="info">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" width="100" />
        <el-table-column prop="viewCount" label="浏览量" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)"
              >编辑</el-button
            >
            <el-button
              v-if="row.status !== 1"
              type="success"
              link
              size="small"
              @click="handlePublish(row)"
              >发布</el-button
            >
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              size="small"
              @click="handleOffline(row)"
              >下架</el-button
            >
            <el-button
              type="primary"
              link
              size="small"
              @click="handleTop(row, row.isTop === 1 ? 0 : 1)"
              >{{ row.isTop === 1 ? "取消置顶" : "置顶" }}</el-button
            >
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告类型" prop="noticeType">
          <el-select
            v-model="form.noticeType"
            placeholder="请选择公告类型"
            style="width: 100%"
          >
            <el-option label="普通公告" value="notice" />
            <el-option label="重要通知" value="important" />
            <el-option label="紧急通知" value="emergency" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/single"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit"
          >确定</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getToken } from "@/utils/auth";
import {
  getNoticePage,
  createNotice,
  updateNotice,
  publishNotice,
  offlineNotice,
  updateNoticeTop,
  deleteNotice,
} from "@/api/notice";

const loading = ref(false);
const submitLoading = ref(false);
const dialogVisible = ref(false);
const isEdit = ref(false);
const formRef = ref(null);
const list = ref([]);
const total = ref(0);

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: "",
  noticeType: "",
  status: undefined,
});

const form = reactive({
  id: null,
  title: "",
  noticeType: "notice",
  coverImage: "",
  content: "",
});

const rules = {
  title: [{ required: true, message: "请输入公告标题", trigger: "blur" }],
  noticeType: [
    { required: true, message: "请选择公告类型", trigger: "change" },
  ],
  content: [{ required: true, message: "请输入公告内容", trigger: "blur" }],
};

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`,
}));

const dialogTitle = computed(() => (isEdit.value ? "编辑公告" : "新增公告"));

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
    if (searchForm.keyword) params.keyword = searchForm.keyword;
    if (searchForm.noticeType) params.noticeType = searchForm.noticeType;
    if (searchForm.status !== undefined) params.status = searchForm.status;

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
  searchForm.status = undefined;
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

const handleAdd = () => {
  isEdit.value = false;
  dialogVisible.value = true;
  Object.assign(form, {
    id: null,
    title: "",
    noticeType: "notice",
    coverImage: "",
    content: "",
  });
};

const handleEdit = (row) => {
  isEdit.value = true;
  dialogVisible.value = true;
  Object.assign(form, {
    id: row.id,
    title: row.title,
    noticeType: row.noticeType,
    coverImage: row.coverImage || "",
    content: row.content,
  });
};

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.coverImage = response.data;
  } else {
    ElMessage.error(response.message || "上传失败");
  }
};

const handleSubmit = async () => {
  await formRef.value.validate();
  submitLoading.value = true;
  try {
    if (isEdit.value) {
      await updateNotice(form.id, form);
      ElMessage.success("更新成功");
    } else {
      await createNotice(form);
      ElMessage.success("创建成功");
    }
    dialogVisible.value = false;
    fetchData();
  } catch (e) {
    console.error(e);
  } finally {
    submitLoading.value = false;
  }
};

const handlePublish = async (row) => {
  await ElMessageBox.confirm("确定发布该公告吗？", "提示", {
    type: "warning",
  });
  await publishNotice(row.id);
  ElMessage.success("发布成功");
  fetchData();
};

const handleOffline = async (row) => {
  await ElMessageBox.confirm("确定下架该公告吗？", "提示", {
    type: "warning",
  });
  await offlineNotice(row.id);
  ElMessage.success("下架成功");
  fetchData();
};

const handleTop = async (row, isTop) => {
  const action = isTop ? "置顶" : "取消置顶";
  await ElMessageBox.confirm(`确定${action}该公告吗？`, "提示", {
    type: "warning",
  });
  await updateNoticeTop(row.id, isTop);
  ElMessage.success(`${action}成功`);
  fetchData();
};

const handleDelete = async (row) => {
  await ElMessageBox.confirm("确定删除该公告吗？", "提示", {
    type: "warning",
  });
  await deleteNotice(row.id);
  ElMessage.success("删除成功");
  fetchData();
};

onMounted(() => {
  fetchData();
});
</script>

<style lang="scss" scoped>
.admin-notice-container {
  .search-card {
    margin-bottom: 20px;
  }

  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .pagination {
      margin-top: 20px;
      text-align: right;
    }
  }
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);

    &:hover {
      border-color: var(--el-color-primary);
    }
  }
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}
</style>
