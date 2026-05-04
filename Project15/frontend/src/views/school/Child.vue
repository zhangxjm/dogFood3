<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>幼儿档案</h2>
        <el-button
          v-if="userStore.role !== 2"
          type="primary"
          @click="openDialog"
        >
          <el-icon><Plus /></el-icon>
          新增幼儿
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="幼儿姓名">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入幼儿姓名"
            clearable
          />
        </el-form-item>
        <el-form-item label="所属班级">
          <el-select
            v-model="searchForm.classId"
            placeholder="请选择班级"
            clearable
            style="width: 150px"
          >
            <el-option :value="1" label="小一班" />
            <el-option :value="2" label="小二班" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="childList" stripe style="width: 100%">
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :size="40" class="child-avatar">
              {{ row.name?.charAt(0) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            <el-tag
              :type="row.gender === 0 ? 'primary' : 'danger'"
              size="small"
            >
              {{ row.gender === 0 ? "男" : "女" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="birthday" label="出生日期" width="120" />
        <el-table-column prop="className" label="所属班级" width="100" />
        <el-table-column prop="parentName" label="家长" width="100" />
        <el-table-column prop="healthStatus" label="健康状况" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? "在读" : "退学" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small">查看</el-button>
            <el-button
              v-if="userStore.role !== 2"
              type="primary"
              link
              size="small"
              >编辑</el-button
            >
            <el-button
              v-if="userStore.role !== 2"
              type="danger"
              link
              size="small"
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
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="childForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="幼儿姓名">
              <el-input v-model="childForm.name" placeholder="请输入幼儿姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="childForm.gender">
                <el-radio :value="0">男</el-radio>
                <el-radio :value="1">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker
                v-model="childForm.birthday"
                type="date"
                placeholder="选择日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属班级">
              <el-select
                v-model="childForm.classId"
                placeholder="请选择班级"
                style="width: 100%"
              >
                <el-option :value="1" label="小一班" />
                <el-option :value="2" label="小二班" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="健康状况">
              <el-input
                v-model="childForm.healthStatus"
                placeholder="请输入健康状况"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过敏史">
              <el-input
                v-model="childForm.allergies"
                placeholder="请输入过敏史"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急联系人">
              <el-input
                v-model="childForm.emergencyContact"
                placeholder="请输入紧急联系人"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input
                v-model="childForm.emergencyPhone"
                placeholder="请输入联系电话"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="家庭住址">
              <el-input
                v-model="childForm.address"
                placeholder="请输入家庭住址"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                v-model="childForm.remark"
                type="textarea"
                :rows="2"
                placeholder="请输入备注"
              />
            </el-form-item>
          </el-col>
        </el-row>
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
import { ElMessage } from "element-plus";
import { Plus } from "@element-plus/icons-vue";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();

const dialogVisible = ref(false);
const isEdit = ref(false);

const dialogTitle = computed(() => (isEdit.value ? "编辑幼儿" : "新增幼儿"));

const searchForm = reactive({
  name: "",
  classId: undefined as number | undefined,
});

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 2,
});

const childList = ref([
  {
    id: 1,
    name: "小明",
    gender: 0,
    birthday: "2021-03-15",
    classId: 1,
    className: "小一班",
    parentId: 4,
    parentName: "王爸爸",
    healthStatus: "健康",
    allergies: "无",
    emergencyContact: "王爸爸",
    emergencyPhone: "13800138003",
    address: "北京市朝阳区",
    remark: "",
    status: 1,
  },
  {
    id: 2,
    name: "小红",
    gender: 1,
    birthday: "2021-05-20",
    classId: 1,
    className: "小一班",
    parentId: 5,
    parentName: "刘妈妈",
    healthStatus: "健康",
    allergies: "花粉过敏",
    emergencyContact: "刘妈妈",
    emergencyPhone: "13800138004",
    address: "北京市海淀区",
    remark: "花粉过敏，请注意",
    status: 1,
  },
]);

const childForm = reactive({
  id: undefined as number | undefined,
  name: "",
  gender: 0,
  birthday: "",
  classId: undefined as number | undefined,
  healthStatus: "",
  allergies: "",
  emergencyContact: "",
  emergencyPhone: "",
  address: "",
  remark: "",
  status: 1,
});

const openDialog = () => {
  isEdit.value = false;
  dialogVisible.value = true;
};

const handleSearch = () => {
  ElMessage.info("搜索功能演示");
};

const handleReset = () => {
  searchForm.name = "";
  searchForm.classId = undefined;
};

const submitForm = () => {
  ElMessage.success(isEdit.value ? "修改成功" : "新增成功");
  dialogVisible.value = false;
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

.child-avatar {
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  font-weight: 600;
}
</style>
