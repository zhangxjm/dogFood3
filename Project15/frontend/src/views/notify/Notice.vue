<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>校园通知</h2>
        <el-button
          v-if="userStore.role !== 2"
          type="primary"
          @click="openDialog"
        >
          <el-icon><Plus /></el-icon>
          发布通知
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <el-table :data="notices" stripe style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.type === 0 ? 'danger' : 'primary'" size="small">
              {{ row.type === 0 ? "全园通知" : "班级通知" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="发布人" width="100" />
        <el-table-column prop="readCount" label="阅读数" width="80" />
        <el-table-column prop="top" label="置顶" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.top === 1" type="warning" size="small"
              >置顶</el-tag
            >
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default>
            <el-button type="primary" link size="small">查看</el-button>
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
    </el-card>

    <el-dialog v-model="dialogVisible" title="发布通知" width="600px">
      <el-form :model="noticeForm" label-width="100px">
        <el-form-item label="通知标题">
          <el-input v-model="noticeForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知类型">
          <el-select v-model="noticeForm.type" placeholder="请选择通知类型">
            <el-option :value="0" label="全园通知" />
            <el-option :value="1" label="班级通知" />
          </el-select>
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入通知内容"
          />
        </el-form-item>
        <el-form-item label="是否置顶">
          <el-switch v-model="noticeForm.top" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitNotice">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { ElMessage } from "element-plus";
import { Plus } from "@element-plus/icons-vue";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();

const dialogVisible = ref(false);

const notices = ref([
  {
    id: 1,
    title: "新学期开学通知",
    type: 0,
    authorName: "管理员",
    readCount: 100,
    top: 1,
    createTime: "2024-08-20 10:00:00",
  },
  {
    id: 2,
    title: "小一班家长会通知",
    type: 1,
    authorName: "张老师",
    readCount: 25,
    top: 0,
    createTime: "2024-08-19 14:30:00",
  },
]);

const noticeForm = reactive({
  title: "",
  type: 0,
  content: "",
  top: false,
});

const openDialog = () => {
  dialogVisible.value = true;
};

const submitNotice = () => {
  ElMessage.success("通知发布成功");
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
</style>
