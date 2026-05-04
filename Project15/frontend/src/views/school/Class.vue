<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>班级管理</h2>
        <el-button
          v-if="userStore.role === 0"
          type="primary"
          @click="openDialog"
        >
          <el-icon><Plus /></el-icon>
          新增班级
        </el-button>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
        v-for="classItem in classList"
        :key="classItem.id"
      >
        <el-card class="class-card" shadow="hover">
          <div class="class-header">
            <div class="class-icon">
              <el-icon :size="24"><OfficeBuilding /></el-icon>
            </div>
            <el-tag
              :type="classItem.status === 1 ? 'success' : 'danger'"
              size="small"
            >
              {{ classItem.status === 1 ? "正常" : "停用" }}
            </el-tag>
          </div>
          <div class="class-info">
            <h3>{{ classItem.className }}</h3>
            <p>班级编码: {{ classItem.classCode }}</p>
            <p>班主任: {{ classItem.teacherName || "未分配" }}</p>
            <p>
              学生人数: {{ classItem.studentCount }} / {{ classItem.maxCount }}
            </p>
          </div>
          <el-progress
            :percentage="getProgress(classItem)"
            :color="getProgressColor(classItem)"
          />
          <div class="class-actions">
            <el-button type="primary" link size="small">查看</el-button>
            <el-button
              v-if="userStore.role === 0"
              type="primary"
              link
              size="small"
              >编辑</el-button
            >
            <el-button
              v-if="userStore.role === 0"
              type="danger"
              link
              size="small"
              >删除</el-button
            >
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form
        :model="classForm"
        :rules="formRules"
        ref="classFormRef"
        label-width="100px"
      >
        <el-form-item label="班级名称" prop="className">
          <el-input
            v-model="classForm.className"
            placeholder="请输入班级名称"
          />
        </el-form-item>
        <el-form-item label="班级编码" prop="classCode">
          <el-input
            v-model="classForm.classCode"
            placeholder="请输入班级编码"
          />
        </el-form-item>
        <el-form-item label="班主任">
          <el-select
            v-model="classForm.teacherId"
            placeholder="请选择班主任"
            style="width: 100%"
          >
            <el-option :value="2" label="张老师" />
            <el-option :value="3" label="李老师" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大人数">
          <el-input-number v-model="classForm.maxCount" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="班级描述">
          <el-input
            v-model="classForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入班级描述"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="classForm.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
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
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { Plus, OfficeBuilding } from "@element-plus/icons-vue";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();

const dialogVisible = ref(false);
const isEdit = ref(false);
const classFormRef = ref<FormInstance>();

const dialogTitle = computed(() => (isEdit.value ? "编辑班级" : "新增班级"));

const classList = ref([
  {
    id: 1,
    className: "小一班",
    classCode: "XIAOYI",
    teacherId: 2,
    teacherName: "张老师",
    studentCount: 25,
    maxCount: 30,
    description: "小班一班，欢迎小朋友们！",
    status: 1,
  },
  {
    id: 2,
    className: "小二班",
    classCode: "XIAOER",
    teacherId: 3,
    teacherName: "李老师",
    studentCount: 28,
    maxCount: 30,
    description: "小班二班",
    status: 1,
  },
  {
    id: 3,
    className: "中一班",
    classCode: "ZHONGYI",
    teacherId: null,
    teacherName: null,
    studentCount: 0,
    maxCount: 30,
    description: "中班一班",
    status: 1,
  },
]);

const classForm = reactive({
  id: undefined as number | undefined,
  className: "",
  classCode: "",
  teacherId: undefined as number | undefined,
  maxCount: 30,
  description: "",
  status: 1,
});

const formRules: FormRules = {
  className: [{ required: true, message: "请输入班级名称", trigger: "blur" }],
  classCode: [{ required: true, message: "请输入班级编码", trigger: "blur" }],
};

const getProgress = (item: any) => {
  return Math.round((item.studentCount / item.maxCount) * 100);
};

const getProgressColor = (item: any) => {
  const percentage = getProgress(item);
  if (percentage >= 90) {
    return "#e74c3c";
  } else if (percentage >= 70) {
    return "#f39c12";
  }
  return "#27ae60";
};

const openDialog = () => {
  isEdit.value = false;
  classForm.id = undefined;
  classForm.className = "";
  classForm.classCode = "";
  classForm.teacherId = undefined;
  classForm.maxCount = 30;
  classForm.description = "";
  classForm.status = 1;
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!classFormRef.value) return;
  await classFormRef.value.validate((valid) => {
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

.class-card {
  border-radius: 16px;
  border: none;
  transition:
    transform 0.3s,
    box-shadow 0.3s;
}

.class-card:hover {
  transform: translateY(-5px);
}

.class-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.class-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.class-info h3 {
  margin: 0 0 12px 0;
  color: #2d3436;
  font-size: 18px;
}

.class-info p {
  margin: 6px 0;
  color: #636e72;
  font-size: 14px;
}

.class-actions {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-start;
}
</style>
