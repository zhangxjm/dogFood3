<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>亲子活动</h2>
        <el-button v-if="userStore.role !== 2" type="primary" @click="openDialog">
          <el-icon><Plus /></el-icon>
          发布活动
        </el-button>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :sm="12" :md="8" v-for="activity in activityList" :key="activity.id">
        <el-card class="activity-card" shadow="hover">
          <div
            class="activity-cover" :style="{ background: `linear-gradient(135deg, #${getRandomColor()}, #${getRandomColor()})` }">
            <el-icon :size="48"><Party /></el-icon>
          </div>
          <div class="activity-info">
            <h3>{{ activity.title }}</h3>
            <div class="activity-detail">
              <el-icon><Location /></el-icon>
              <span>{{ activity.location }}</span>
            </div>
            <div class="activity-detail">
              <el-icon><Clock /></el-icon>
              <span>{{ activity.startTime }}</span>
            </div>
            <div class="activity-detail">
              <el-icon><User /></el-icon>
              <span>已报名: {{ activity.registeredCount }} / {{ activity.maxParticipants }}</span>
            </div>
            <el-progress
              :percentage="Math.round((activity.registeredCount / activity.maxParticipants) * 100)"
              :stroke-width="8"
              style="margin: 12px 0"
            />
            <div class="activity-actions">
              <el-button type="primary" link size="small">查看详情</el-button>
              <el-button
                v-if="userStore.role === 2"
                type="success"
                link
                size="small"
                @click="registerActivity(activity)"
              >立即报名</el-button>
              <el-button
                v-if="userStore.role !== 2"
                type="primary"
                link
                size="small"
              >编辑</el-button>
              <el-button
                v-if="userStore.role !== 2"
                type="danger"
                link
                size="small"
              >删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" title="发布亲子活动" width="600px">
      <el-form :model="activityForm" :rules="formRules" ref="activityFormRef" label-width="100px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="activityForm.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="activityForm.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="activityForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="activityForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="参与班级" prop="classId">
          <el-select v-model="activityForm.classId" placeholder="请选择班级" style="width: 100%">
            <el-option :value="1" label="小一班" />
            <el-option :value="2" label="小二班" />
            <el-option :value="null" label="全园" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大人数" prop="maxParticipants">
          <el-input-number v-model="activityForm.maxParticipants" :min="1" :max="200" />
        </el-form-item>
        <el-form-item label="活动内容" prop="content">
          <el-input
            v-model="activityForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入活动内容"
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
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Party, Location, Clock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const dialogVisible = ref(false)
const activityFormRef = ref<FormInstance>()

const activityList = ref([
  {
    id: 1,
    title: '亲子运动会',
    content: '为了增进亲子关系，特举办亲子运动会，请家长们积极参与。',
    location: '幼儿园操场',
    startTime: '2024-08-25 09:00:00',
    endTime: '2024-08-25 12:00:00',
    classId: 1,
    className: '小一班',
    creatorId: 2,
    creatorName: '张老师',
    maxParticipants: 30,
    registeredCount: 18,
    status: 1
  },
  {
    id: 2,
    title: '手工制作活动',
    content: '一起动手制作手工艺品，培养孩子的动手能力和创造力。',
    location: '幼儿园活动室',
    startTime: '2024-08-28 14:00:00',
    endTime: '2024-08-28 16:00:00',
    classId: 1,
    className: '小一班',
    creatorId: 2,
    creatorName: '张老师',
    maxParticipants: 25,
    registeredCount: 22,
    status: 1
  },
  {
    id: 3,
    title: '户外郊游',
    content: '带孩子们去公园郊游，感受大自然的美好。',
    location: '城市公园',
    startTime: '2024-09-01 08:00:00',
    endTime: '2024-09-01 16:00:00',
    classId: null,
    className: '全园',
    creatorId: 1,
    creatorName: '管理员',
    maxParticipants: 100,
    registeredCount: 45,
    status: 1
  }
])

const activityForm = reactive({
  title: '',
  location: '',
  startTime: '',
  endTime: '',
  classId: undefined as number | null | undefined,
  maxParticipants: 30,
  content: ''
})

const formRules: FormRules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  content: [{ required: true, message: '请输入活动内容', trigger: 'blur' }]
}

const getRandomColor = () => {
  const colors = ['6c5ce7', 'a29bfe', '74b9ff', '0984e3', '55efc4', '00b894', 'ffeaa7', 'fdcb6e']
  return colors[Math.floor(Math.random() * colors.length)]
}

const openDialog = () => {
  dialogVisible.value = true
}

const registerActivity = (activity: any) => {
  ElMessageBox.confirm(`确定要报名参加"${activity.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  })
    .then(() => {
      ElMessage.success('报名成功')
    })
    .catch(() => {})
}

const submitForm = async () => {
  if (!activityFormRef.value) return
  await activityFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('活动发布成功')
      dialogVisible.value = false
    }
  })
}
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

.activity-card {
  border-radius: 16px;
  border: none;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.activity-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
}

.activity-cover {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin: -20px -20px 20px -20px;
}

.activity-info h3 {
  margin: 0 0 12px 0;
  color: #2d3436;
  font-size: 18px;
}

.activity-detail {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 8px 0;
  color: #636e72;
  font-size: 14px;
}

.activity-actions {
  display: flex;
  justify-content: flex-start;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}
</style>