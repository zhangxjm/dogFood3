<template>
  <div class="admin-ticket">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>门票类型列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加门票
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="景点">
          <el-select
            v-model="searchForm.attractionId"
            placeholder="全部景点"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="item in attractions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tickets" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="typeName" label="门票类型" width="150" />
        <el-table-column prop="price" label="售价" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold"
              >¥{{ row.price }}</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="{ row }">
            <span
              :style="{
                textDecoration: row.originalPrice ? 'line-through' : 'none',
              }"
            >
              ¥{{ row.originalPrice || "-" }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="200" />
        <el-table-column prop="validDays" label="有效期" width="100">
          <template #default="{ row }"> {{ row.validDays }} 天 </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? "上架" : "下架" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)"
              >编辑</el-button
            >
            <el-button type="danger" link @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属景点" prop="attractionId">
          <el-select
            v-model="form.attractionId"
            placeholder="请选择景点"
            style="width: 100%"
          >
            <el-option
              v-for="item in attractions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="门票类型" prop="typeName">
          <el-input v-model="form.typeName" placeholder="请输入门票类型名称" />
        </el-form-item>
        <el-form-item label="售价" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number
            v-model="form.originalPrice"
            :min="0"
            :precision="2"
            :clearable="true"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input v-model="form.description" placeholder="请输入门票说明" />
        </el-form-item>
        <el-form-item label="有效期" prop="validDays">
          <el-input-number v-model="form.validDays" :min="1" :max="365" />
          <span style="margin-left: 10px">天</span>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading"
          >确定</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  getTicketTypePage,
  createTicketType,
  updateTicketType,
  deleteTicketType,
} from "@/api/ticketType";
import { getAttractionList } from "@/api/attraction";

const tickets = ref([]);
const attractions = ref([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const searchForm = reactive({
  attractionId: null,
});

const dialogVisible = ref(false);
const isEdit = ref(false);
const submitLoading = ref(false);
const formRef = ref();

const dialogTitle = computed(() => (isEdit.value ? "编辑门票" : "添加门票"));

const form = reactive({
  id: null,
  attractionId: null,
  typeName: "",
  price: 0,
  originalPrice: null,
  description: "",
  validDays: 1,
  sort: 0,
  status: 1,
});

const rules = {
  attractionId: [{ required: true, message: "请选择景点", trigger: "change" }],
  typeName: [
    { required: true, message: "请输入门票类型名称", trigger: "blur" },
  ],
  price: [{ required: true, message: "请输入售价", trigger: "blur" }],
};

const loadAttractions = async () => {
  try {
    const res = await getAttractionList();
    attractions.value = res.data;
  } catch (error) {
    console.error(error);
  }
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getTicketTypePage({
      current: currentPage.value,
      size: pageSize.value,
      attractionId: searchForm.attractionId,
    });
    tickets.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const search = () => {
  currentPage.value = 1;
  loadData();
};

const resetSearch = () => {
  searchForm.attractionId = null;
  search();
};

const handleAdd = () => {
  isEdit.value = false;
  Object.assign(form, {
    id: null,
    attractionId: attractions.value[0]?.id || null,
    typeName: "",
    price: 0,
    originalPrice: null,
    description: "",
    validDays: 1,
    sort: 0,
    status: 1,
  });
  dialogVisible.value = true;
};

const handleEdit = (row) => {
  isEdit.value = true;
  Object.assign(form, { ...row });
  dialogVisible.value = true;
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm("确定要删除该门票类型吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await deleteTicketType(row.id);
    ElMessage.success("删除成功");
    loadData();
  } catch (error) {
    if (error !== "cancel") {
      console.error(error);
    }
  }
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        if (isEdit.value) {
          await updateTicketType(form);
          ElMessage.success("更新成功");
        } else {
          await createTicketType(form);
          ElMessage.success("添加成功");
        }
        dialogVisible.value = false;
        loadData();
      } catch (error) {
        console.error(error);
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

onMounted(() => {
  loadAttractions();
  loadData();
});
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
