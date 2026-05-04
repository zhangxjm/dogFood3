<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>成长动态</h2>
        <el-button
          v-if="userStore.role !== 2"
          type="primary"
          @click="openDialog"
        >
          <el-icon><Plus /></el-icon>
          发布动态
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <div class="growth-list">
        <div class="growth-item" v-for="item in growthList" :key="item.id">
          <div class="growth-header">
            <el-avatar :size="40" class="teacher-avatar">
              {{ item.teacherName?.charAt(0) }}
            </el-avatar>
            <div class="growth-info">
              <div class="teacher-name">{{ item.teacherName }}</div>
              <div class="growth-time">{{ item.createTime }}</div>
            </div>
            <el-tag :type="getTypeTagType(item.type)" size="small">
              {{ getTypeName(item.type) }}
            </el-tag>
          </div>
          <div class="growth-content">
            <h4>{{ item.title }}</h4>
            <p>{{ item.content }}</p>
            <div
              class="growth-images"
              v-if="item.images && item.images.length > 0"
            >
              <div
                v-for="(img, index) in item.images.slice(0, 4)"
                :key="index"
                class="image-item"
                :style="{
                  background: `linear-gradient(135deg, #${getRandomColor()}, #${getRandomColor()})`,
                }"
              >
                <el-icon><Picture /></el-icon>
              </div>
            </div>
          </div>
          <div class="growth-footer">
            <div class="growth-stats">
              <span
                ><el-icon><Star /></el-icon> {{ item.likeCount }} 点赞</span
              >
              <span
                ><el-icon><ChatDotRound /></el-icon>
                {{ item.commentCount }} 评论</span
              >
            </div>
            <div class="growth-actions">
              <el-button type="primary" link size="small">查看详情</el-button>
              <el-button
                v-if="userStore.role !== 2"
                type="danger"
                link
                size="small"
                >删除</el-button
              >
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="发布成长动态" width="600px">
      <el-form :model="growthForm" label-width="100px">
        <el-form-item label="幼儿">
          <el-select
            v-model="growthForm.childId"
            placeholder="请选择幼儿"
            style="width: 100%"
          >
            <el-option :value="1" label="小明" />
            <el-option :value="2" label="小红" />
          </el-select>
        </el-form-item>
        <el-form-item label="动态类型">
          <el-select
            v-model="growthForm.type"
            placeholder="请选择类型"
            style="width: 100%"
          >
            <el-option :value="0" label="日常" />
            <el-option :value="1" label="活动" />
            <el-option :value="2" label="成绩" />
          </el-select>
        </el-form-item>
        <el-form-item label="动态标题">
          <el-input v-model="growthForm.title" placeholder="请输入动态标题" />
        </el-form-item>
        <el-form-item label="动态内容">
          <el-input
            v-model="growthForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入动态内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { ElMessage } from "element-plus";
import { Plus, Picture, Star, ChatDotRound } from "@element-plus/icons-vue";
import { useUserStore } from "@/stores/user";

const userStore = useUserStore();

const dialogVisible = ref(false);

const growthList = ref([
  {
    id: 1,
    childId: 1,
    childName: "小明",
    teacherId: 2,
    teacherName: "张老师",
    title: "今天的手工课",
    content:
      "今天小明在手工课上表现非常出色，独立完成了一个漂亮的纸飞机模型。动手能力很强，继续加油！",
    type: 0,
    images: ["img1", "img2"],
    likeCount: 15,
    commentCount: 5,
    createTime: "2024-08-20 15:30:00",
  },
  {
    id: 2,
    childId: 2,
    childName: "小红",
    teacherId: 2,
    teacherName: "张老师",
    title: "运动会表现",
    content:
      "在今天的幼儿园运动会上，小红参加了跑步比赛，获得了第二名的好成绩！表现非常勇敢，值得表扬！",
    type: 1,
    images: ["img1", "img2", "img3"],
    likeCount: 20,
    commentCount: 8,
    createTime: "2024-08-19 16:00:00",
  },
]);

const growthForm = reactive({
  childId: undefined as number | undefined,
  type: 0,
  title: "",
  content: "",
});

const getTypeName = (type: number) => {
  switch (type) {
    case 0:
      return "日常";
    case 1:
      return "活动";
    case 2:
      return "成绩";
    default:
      return "未知";
  }
};

const getTypeTagType = (type: number) => {
  switch (type) {
    case 0:
      return "primary";
    case 1:
      return "success";
    case 2:
      return "warning";
    default:
      return "info";
  }
};

const getRandomColor = () => {
  const colors = ["6c5ce7", "a29bfe", "74b9ff", "0984e3", "55efc4", "00b894"];
  return colors[Math.floor(Math.random() * colors.length)];
};

const openDialog = () => {
  dialogVisible.value = true;
};

const submitForm = () => {
  ElMessage.success("动态发布成功");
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

.growth-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.growth-item {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  transition: box-shadow 0.3s;
}

.growth-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.growth-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}

.teacher-avatar {
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  color: #fff;
  font-weight: 600;
}

.growth-info {
  margin-left: 12px;
  flex: 1;
}

.teacher-name {
  font-weight: 600;
  color: #2d3436;
}

.growth-time {
  font-size: 12px;
  color: #636e72;
  margin-top: 2px;
}

.growth-content h4 {
  margin: 0 0 10px 0;
  color: #2d3436;
  font-size: 16px;
}

.growth-content p {
  margin: 0 0 16px 0;
  color: #636e72;
  line-height: 1.6;
}

.growth-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.image-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.growth-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e9ecef;
}

.growth-stats {
  display: flex;
  gap: 20px;
  color: #636e72;
  font-size: 14px;
}

.growth-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
