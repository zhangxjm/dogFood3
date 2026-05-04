<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>用户管理</h2>
        <el-button type="primary" @click="openDialog">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select
            v-model="searchForm.role"
            placeholder="请选择角色"
            clearable
          >
            <el-option :value="0" label="管理员" />
            <el-option :value="1" label="老师" />
            <el-option :value="2" label="家长" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="userList" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)" size="small">
              {{ getRoleName(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : 'danger'"
              size="small"
            >
              {{ row.status === 1 ? "启用" : "禁用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="editUser(row)"
              >编辑</el-button
            >
            <el-button type="warning" link size="small" v-if="row.status === 1"
              >禁用</el-button
            >
            <el-button type="success" link size="small" v-else>启用</el-button>
            <el-button type="danger" link size="small" @click="deleteUser(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form
        :model="userForm"
        :rules="formRules"
        ref="userFormRef"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="userForm.username"
            placeholder="请输入用户名"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select
            v-model="userForm.role"
            placeholder="请选择角色"
            style="width: 100%"
          >
            <el-option :value="0" label="管理员" />
            <el-option :value="1" label="老师" />
            <el-option :value="2" label="家长" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from "vue";
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
} from "element-plus";
import { Plus } from "@element-plus/icons-vue";

const dialogVisible = ref(false);
const isEdit = ref(false);
const userFormRef = ref<FormInstance>();

const dialogTitle = computed(() => (isEdit.value ? "编辑用户" : "新增用户"));

const searchForm = reactive({
  username: "",
  role: undefined as number | undefined,
});

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 5,
});

const userList = ref([
  {
    id: 1,
    username: "admin",
    realName: "管理员",
    phone: "13800138000",
    role: 0,
    status: 1,
    createTime: "2024-01-01 00:00:00",
  },
  {
    id: 2,
    username: "teacher1",
    realName: "张老师",
    phone: "13800138001",
    role: 1,
    status: 1,
    createTime: "2024-01-02 00:00:00",
  },
  {
    id: 3,
    username: "teacher2",
    realName: "李老师",
    phone: "13800138002",
    role: 1,
    status: 1,
    createTime: "2024-01-03 00:00:00",
  },
  {
    id: 4,
    username: "parent1",
    realName: "王爸爸",
    phone: "13800138003",
    role: 2,
    status: 1,
    createTime: "2024-01-04 00:00:00",
  },
  {
    id: 5,
    username: "parent2",
    realName: "刘妈妈",
    phone: "13800138004",
    role: 2,
    status: 1,
    createTime: "2024-01-05 00:00:00",
  },
]);

const userForm = reactive({
  id: undefined as number | undefined,
  username: "",
  password: "",
  realName: "",
  phone: "",
  role: 2,
  status: 1,
});

const formRules: FormRules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于6位", trigger: "blur" },
  ],
  realName: [{ required: true, message: "请输入真实姓名", trigger: "blur" }],
  role: [{ required: true, message: "请选择角色", trigger: "change" }],
};

const getRoleName = (role: number) => {
  switch (role) {
    case 0:
      return "管理员";
    case 1:
      return "老师";
    case 2:
      return "家长";
    default:
      return "未知";
  }
};

const getRoleTagType = (role: number) => {
  switch (role) {
    case 0:
      return "danger";
    case 1:
      return "primary";
    case 2:
      return "success";
    default:
      return "info";
  }
};

const openDialog = () => {
  isEdit.value = false;
  userForm.id = undefined;
  userForm.username = "";
  userForm.password = "";
  userForm.realName = "";
  userForm.phone = "";
  userForm.role = 2;
  userForm.status = 1;
  dialogVisible.value = true;
};

const editUser = (row: any) => {
  isEdit.value = true;
  userForm.id = row.id;
  userForm.username = row.username;
  userForm.realName = row.realName;
  userForm.phone = row.phone;
  userForm.role = row.role;
  userForm.status = row.status;
  dialogVisible.value = true;
};

const deleteUser = (row: any) => {
  ElMessageBox.confirm(`确定要删除用户 "${row.realName}" 吗？`, "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      ElMessage.success("删除成功");
    })
    .catch(() => {});
};

const handleSearch = () => {
  ElMessage.info("搜索功能演示");
};

const handleReset = () => {
  searchForm.username = "";
  searchForm.role = undefined;
};

const handleSizeChange = (size: number) => {
  pagination.pageSize = size;
};

const handleCurrentChange = (page: number) => {
  pagination.currentPage = page;
};

const submitForm = async () => {
  if (!userFormRef.value) return;
  await userFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success(isEdit.value ? "修改成功" : "新增成功");
      dialogVisible.value = false;
    }
  });
};
</script>

<style scoped>
.page-container {
  min-height: 100%;
}

.page-header-card {
  border-radius: 12px;
  border: none;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0;
  color: #2d3436;
  font-size: 20px;
}

.content-card {
  border-radius: 12px;
  border: none;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
