<template>
  <div class="cuisine-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜系管理</span>
          <el-button type="primary" :icon="Plus" @click="openDialog()">
            新增菜系
          </el-button>
        </div>
      </template>

      <el-table
        :data="cuisines"
        v-loading="loading"
        row-key="id"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.icon"
              :src="row.icon"
              fit="cover"
              style="width: 50px; height: 50px; border-radius: 8px"
            />
            <el-icon v-else :size="40" color="#ccc"><Collection /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜系名称" min-width="150" />
        <el-table-column prop="region" label="所属地区" width="120" />
        <el-table-column
          prop="description"
          label="描述"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column prop="sort_order" label="排序" width="100" />
        <el-table-column prop="is_active" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_active ? 'success' : 'info'">
              {{ row.is_active ? "启用" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="openDialog(row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="deleteCuisine(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchCuisines"
        @current-change="fetchCuisines"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editMode ? '编辑菜系' : '新增菜系'"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="菜系名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜系名称" />
        </el-form-item>
        <el-form-item label="所属地区">
          <el-input v-model="form.region" placeholder="请输入所属地区" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入菜系描述"
          />
        </el-form-item>
        <el-form-item label="图标">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <el-image
              v-if="form.icon"
              :src="form.icon"
              class="avatar"
              fit="cover"
            />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort_order" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.is_active">
            <el-radio :value="true">启用</el-radio>
            <el-radio :value="false">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from "vue";
import { useUserStore } from "@/stores/user";
import api from "@/utils/api";
import { ElMessage, ElMessageBox } from "element-plus";

const userStore = useUserStore();
const loading = ref(false);
const submitting = ref(false);
const cuisines = ref([]);
const dialogVisible = ref(false);
const editMode = ref(false);
const formRef = ref(null);

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
});

const form = reactive({
  id: null,
  name: "",
  region: "",
  description: "",
  icon: "",
  sort_order: 0,
  is_active: true,
});

const rules = {
  name: [{ required: true, message: "请输入菜系名称", trigger: "blur" }],
};

const uploadUrl = computed(() => "/api/cuisines/");
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`,
}));

const formatTime = (time) => {
  if (!time) return "";
  const date = new Date(time);
  return date.toLocaleString("zh-CN");
};

const fetchCuisines = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.pageSize,
    };
    const response = await api.get("/api/cuisines/", { params });
    cuisines.value = response.data.results || response.data || [];
    pagination.total = response.data.count || cuisines.value.length;
  } catch (error) {
    console.error("Failed to fetch cuisines:", error);
    ElMessage.error("获取菜系列表失败");
  } finally {
    loading.value = false;
  }
};

const openDialog = (row = null) => {
  editMode.value = !!row;
  if (row) {
    form.id = row.id;
    form.name = row.name;
    form.region = row.region || "";
    form.description = row.description || "";
    form.icon = row.icon || "";
    form.sort_order = row.sort_order || 0;
    form.is_active = row.is_active;
  } else {
    form.id = null;
    form.name = "";
    form.region = "";
    form.description = "";
    form.icon = "";
    form.sort_order = 0;
    form.is_active = true;
  }
  dialogVisible.value = true;
};

const beforeUpload = (file) => {
  const isImage = file.type.startsWith("image/");
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error("只能上传图片文件!");
    return false;
  }
  if (!isLt2M) {
    ElMessage.error("图片大小不能超过 2MB!");
    return false;
  }
  return true;
};

const handleUploadSuccess = (response) => {
  form.icon = response.icon || response.url;
  ElMessage.success("上传成功");
};

const submitForm = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    submitting.value = true;
    try {
      if (editMode.value) {
        await api.patch(`/api/cuisines/${form.id}/`, {
          name: form.name,
          region: form.region,
          description: form.description,
          icon: form.icon,
          sort_order: form.sort_order,
          is_active: form.is_active,
        });
        ElMessage.success("更新成功");
      } else {
        await api.post("/api/cuisines/", {
          name: form.name,
          region: form.region,
          description: form.description,
          icon: form.icon,
          sort_order: form.sort_order,
          is_active: form.is_active,
        });
        ElMessage.success("创建成功");
      }
      dialogVisible.value = false;
      fetchCuisines();
    } catch (error) {
      console.error("Failed to submit:", error);
      ElMessage.error("操作失败");
    } finally {
      submitting.value = false;
    }
  });
};

const deleteCuisine = (row) => {
  ElMessageBox.confirm("确定要删除该菜系吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      try {
        await api.delete(`/api/cuisines/${row.id}/`);
        ElMessage.success("删除成功");
        fetchCuisines();
      } catch (error) {
        console.error("Failed to delete:", error);
        ElMessage.error("删除失败");
      }
    })
    .catch(() => {});
};

onMounted(() => {
  fetchCuisines();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader {
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  display: block;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: 0.3s;
}

.avatar-uploader-icon:hover {
  border-color: #409eff;
  color: #409eff;
}
</style>
