<template>
  <div class="admin-categories-page">
    <div class="page-header">
      <h2>分类管理</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        添加分类
      </el-button>
    </div>

    <el-card shadow="hover">
      <el-table :data="categories" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="sort_order" label="排序" width="100" />
        <el-table-column prop="is_active" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_active ? 'success' : 'danger'" size="small">
              {{ row.is_active ? "启用" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200">
          <template #default="{ row }">
            {{ row.description || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="showEditDialog(row)"
              >编辑</el-button
            >
            <el-button
              type="warning"
              link
              size="small"
              @click="handleToggleActive(row)"
            >
              {{ row.is_active ? "禁用" : "启用" }}
            </el-button>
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
    </el-card>

    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort_order">
          <el-input-number v-model="form.sort_order" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入分类描述"
          />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch
            v-model="form.is_active"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submitLoading"
          @click="handleSubmit"
        >
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  getCategories,
  createCategory,
  updateCategory,
  deleteCategory,
} from "@/api/category";

const loading = ref(false);
const submitLoading = ref(false);
const dialogVisible = ref(false);
const isEdit = ref(false);
const editId = ref(null);
const formRef = ref(null);
const categories = ref([]);

const dialogTitle = ref("添加分类");

const form = reactive({
  name: "",
  sort_order: 0,
  description: "",
  is_active: true,
});

const rules = {
  name: [{ required: true, message: "请输入分类名称", trigger: "blur" }],
};

const fetchCategories = async () => {
  loading.value = true;
  try {
    const res = await getCategories();
    categories.value = res.data;
  } catch (error) {
    console.error("获取分类列表失败:", error);
  } finally {
    loading.value = false;
  }
};

const resetForm = () => {
  form.name = "";
  form.sort_order = 0;
  form.description = "";
  form.is_active = true;
  isEdit.value = false;
  editId.value = null;
};

const showAddDialog = () => {
  resetForm();
  dialogTitle.value = "添加分类";
  dialogVisible.value = true;
};

const showEditDialog = (category) => {
  isEdit.value = true;
  editId.value = category.id;
  dialogTitle.value = "编辑分类";
  form.name = category.name;
  form.sort_order = category.sort_order || 0;
  form.description = category.description || "";
  form.is_active = category.is_active;
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        if (isEdit.value) {
          await updateCategory(editId.value, form);
          ElMessage.success("修改成功");
        } else {
          await createCategory(form);
          ElMessage.success("添加成功");
        }
        dialogVisible.value = false;
        fetchCategories();
      } catch (error) {
        console.error("保存失败:", error);
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

const handleToggleActive = async (row) => {
  try {
    const statusText = row.is_active ? "禁用" : "启用";
    await ElMessageBox.confirm(`确定要${statusText}该分类吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await updateCategory(row.id, { is_active: !row.is_active });
    ElMessage.success(`${statusText}成功`);
    fetchCategories();
  } catch (error) {
    if (error !== "cancel") {
      console.error("操作失败:", error);
    }
  }
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm("确定要删除该分类吗？删除后无法恢复。", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await deleteCategory(row.id);
    ElMessage.success("删除成功");
    fetchCategories();
  } catch (error) {
    if (error !== "cancel") {
      console.error("删除失败:", error);
    }
  }
};

onMounted(() => {
  fetchCategories();
});
</script>

<style lang="scss" scoped>
.admin-categories-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }
}
</style>
