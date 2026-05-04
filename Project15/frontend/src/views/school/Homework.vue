<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>作业管理</h2>
        <el-button v-if="userStore.role !== 2" type="primary" @click="openDialog">
          <el-icon><Plus /></el-icon>
          布置作业
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <el-table :data="homeworkList" stripe style="width: 100%">
        <el-table-column prop="title" label="作业标题" min-width="200" />
        <el-table-column prop="className" label="所属班级" width="100" />
        <el-table-column prop="teacherName" label="发布老师" width="100" />
        <el-table-column prop="deadline" label="截止时间" width="180" />
        <el-table-column label="提交进度" width="150">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.round((row.submittedCount / row.totalCount) * 100)"
              :format="() => `${row.submittedCount}/${row.totalCount}`"
            />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small">查看</el-button>
            <el-button v-if="userStore.role !== 2" type="primary" link size="small">编辑</el-button>
            <el-button v-if="userStore.role !== 2" type="danger" link size="small">删除</el-button>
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

    <el-dialog v-model="dialogVisible" title="布置作业" width="600px">
      <el-form :model="homeworkForm" :rules="formRules" ref="homeworkFormRef" label-width="100px">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="homeworkForm.title" placeholder="请输入作业标题" />
        </el-form-item>
        <el-form-item label="所属班级" prop="classId">
          <el-select v-model="homeworkForm.classId" placeholder="请选择班级" style="width: 100%">
            <el-option :value="1" label="小一班" />
            <el-option :value="2" label="小二班" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="homeworkForm.deadline"
            type="datetime"
            placeholder="选择截止时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="作业内容" prop="content">
          <el-input
            v-model="homeworkForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入作业内容"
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
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const dialogVisible = ref(false)
const homeworkFormRef = ref<FormInstance>()

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 2
})

const homeworkList = ref([
  {
    id: 1,
    title: '周末亲子作业 - 我的家',
    classId: 1,
    className: '小一班',
    teacherId: 2,
    teacherName: '张老师',
    content: '请家长和孩子一起完成一幅画，主题是"我的家"，下周一上交。',
    deadline: '2024-08-26 18:00:00',
    totalCount: 25,
    submittedCount: 18,
    status: 1
  },
  {
    id: 2,
    title: '手工制作 - 纸飞机',
    classId: 1,
    className: '小一班',
    teacherId: 2,
    teacherName: '张老师',
    content: '请家长帮助孩子完成纸飞机的制作，明天带到幼儿园。',
    deadline: '2024-08-22 18:00:00',
    totalCount: 25,
    submittedCount: 25,
    status: 1
  }
])

const homeworkForm = reactive({
  title: '',
  classId: undefined as number | undefined,
  deadline: '',
  content: ''
})

const formRules: FormRules = {
  title: [{ required: true, message: '请输入作业标题', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  content: [{ required: true, message: '请输入作业内容', trigger: 'blur' }]
}

const openDialog = () => {
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!homeworkFormRef.value) return
  await homeworkFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('作业发布成功')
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

.content-card {
  border-radius: 12px;
  border: none;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>