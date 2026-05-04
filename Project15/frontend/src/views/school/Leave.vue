<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>请假管理</h2>
        <el-button v-if="userStore.role === 2" type="primary" @click="openDialog">
          <el-icon><Plus /></el-icon>
          申请请假
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <el-table :data="leaveList" stripe style="width: 100%">
        <el-table-column prop="childName" label="幼儿姓名" width="100" />
        <el-table-column prop="parentName" label="申请人" width="100" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="days" label="请假天数" width="100">
          <template #default="{ row }">
            {{ row.days }} 天
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="请假原因" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approverName" label="审批人" width="100">
          <template #default="{ row }">
            {{ row.approverName || '待审批' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link size="small">查看</el-button>
            <el-button
              v-if="userStore.role !== 2 && row.status === 0"
              type="success"
              link
              size="small"
              @click="approveLeave(row, true)"
            >通过</el-button>
            <el-button
              v-if="userStore.role !== 2 && row.status === 0"
              type="danger"
              link
              size="small"
              @click="approveLeave(row, false)"
            >拒绝</el-button>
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

    <el-dialog v-model="dialogVisible" title="申请请假" width="500px">
      <el-form :model="leaveForm" :rules="formRules" ref="leaveFormRef" label-width="100px">
        <el-form-item label="幼儿" prop="childId">
          <el-select v-model="leaveForm.childId" placeholder="请选择幼儿" style="width: 100%">
            <el-option :value="1" label="小明" />
            <el-option :value="2" label="小红" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="leaveForm.startDate"
            type="date"
            placeholder="选择开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="leaveForm.endDate"
            type="date"
            placeholder="选择结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input
            v-model="leaveForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入请假原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const dialogVisible = ref(false)
const leaveFormRef = ref<FormInstance>()

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 3
})

const leaveList = ref([
  {
    id: 1,
    childId: 1,
    childName: '小明',
    parentId: 4,
    parentName: '王爸爸',
    classId: 1,
    startDate: '2024-08-22',
    endDate: '2024-08-23',
    days: 2,
    reason: '孩子身体不适，需要在家休息两天',
    status: 0,
    approverId: null,
    approverName: null,
    approveRemark: null
  },
  {
    id: 2,
    childId: 2,
    childName: '小红',
    parentId: 5,
    parentName: '刘妈妈',
    classId: 1,
    startDate: '2024-08-20',
    endDate: '2024-08-20',
    days: 1,
    reason: '家庭有事，需要请假一天',
    status: 1,
    approverId: 2,
    approverName: '张老师',
    approveRemark: '同意'
  },
  {
    id: 3,
    childId: 1,
    childName: '小明',
    parentId: 4,
    parentName: '王爸爸',
    classId: 1,
    startDate: '2024-08-15',
    endDate: '2024-08-17',
    days: 3,
    reason: '外出旅游',
    status: 2,
    approverId: 2,
    approverName: '张老师',
    approveRemark: '请按时返回'
  }
])

const leaveForm = reactive({
  childId: undefined as number | undefined,
  startDate: '',
  endDate: '',
  reason: ''
})

const formRules: FormRules = {
  childId: [{ required: true, message: '请选择幼儿', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const getStatusName = (status: number) => {
  switch (status) {
    case 0:
      return '待审批'
    case 1:
      return '已通过'
    case 2:
      return '已拒绝'
    default:
      return '未知'
  }
}

const getStatusTagType = (status: number) => {
  switch (status) {
    case 0:
      return 'warning'
    case 1:
      return 'success'
    case 2:
      return 'danger'
    default:
      return 'info'
  }
}

const openDialog = () => {
  dialogVisible.value = true
}

const approveLeave = (row: any, approved: boolean) => {
  const action = approved ? '通过' : '拒绝'
  ElMessageBox.confirm(`确定要${action}该请假申请吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      ElMessage.success(`已${action}`)
    })
    .catch(() => {})
}

const submitForm = async () => {
  if (!leaveFormRef.value) return
  await leaveFormRef.value.validate((valid) => {
    if (valid) {
      ElMessage.success('请假申请提交成功')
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