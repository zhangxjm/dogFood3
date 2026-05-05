<template>
  <div class="exam-paper-manage">
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryParams" size="default">
        <el-form-item label="试卷名称">
          <el-input v-model="queryParams.paperName" placeholder="请输入试卷名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已归档" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增试卷
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span class="header-title">试卷列表</span>
      </template>

      <div v-loading="loading" class="table-container">
        <el-table :data="paperList" border stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="paperName" label="试卷名称" min-width="200" show-overflow-tooltip />
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column prop="totalScore" label="总分" width="100" />
          <el-table-column prop="passScore" label="及格分" width="100" />
          <el-table-column prop="duration" label="时长" width="100">
            <template #default="{ row }">
              {{ row.duration || 0 }}分钟
            </template>
          </el-table-column>
          <el-table-column prop="questionCount" label="题目数" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="320" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEditPaper(row)">
                组卷
              </el-button>
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                编辑
              </el-button>
              <template v-if="row.status === 0">
                <el-button type="success" link size="small" @click="handlePublish(row)">
                  发布
                </el-button>
              </template>
              <template v-if="row.status === 1">
                <el-button type="warning" link size="small" @click="handleArchive(row)">
                  归档
                </el-button>
              </template>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          class="pagination"
          background
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="queryParams.pageSize"
          :current-page="queryParams.pageNum"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="试卷名称" prop="paperName">
          <el-input v-model="form.paperName" placeholder="请输入试卷名称" />
        </el-form-item>
        <el-form-item label="试卷描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入试卷描述" 
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="总分" prop="totalScore">
              <el-input-number v-model="form.totalScore" :min="0" :max="1000" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="及格分" prop="passScore">
              <el-input-number v-model="form.passScore" :min="0" :max="1000" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="时长" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="9999" />
              <span style="margin-left: 8px; color: #909399;">分钟</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getExamPaperList, getExamPaperById, createExamPaper, updateExamPaper, deleteExamPaper, publishExamPaper, archiveExamPaper } from '@/api/exam'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增试卷')
const paperList = ref([])
const total = ref(0)
const formRef = ref<FormInstance>()

const isEdit = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  paperName: '',
  status: undefined
})

const form = reactive({
  id: undefined,
  paperName: '',
  description: '',
  totalScore: 100,
  passScore: 60,
  duration: 60,
  status: 0
})

const rules: FormRules = {
  paperName: [
    { required: true, message: '请输入试卷名称', trigger: 'blur' }
  ],
  totalScore: [
    { required: true, message: '请输入总分', trigger: 'blur' }
  ],
  passScore: [
    { required: true, message: '请输入及格分', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请输入时长', trigger: 'blur' }
  ]
}

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'info'
    default: return ''
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '草稿'
    case 1: return '已发布'
    case 2: return '已归档'
    default: return '未知'
  }
}

const getPaperList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.paperName) delete params.paperName
    if (params.status === undefined) delete params.status

    const res = await getExamPaperList(params)
    paperList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取试卷列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = undefined
  form.paperName = ''
  form.description = ''
  form.totalScore = 100
  form.passScore = 60
  form.duration = 60
  form.status = 0
  isEdit.value = false
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getPaperList()
}

const handleReset = () => {
  queryParams.paperName = ''
  queryParams.status = undefined
  handleSearch()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  getPaperList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  getPaperList()
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增试卷'
  dialogVisible.value = true
}

const handleEditPaper = (row) => {
  router.push(`/admin/exam-papers/${row.id}/edit`)
}

const handleEdit = async (row) => {
  resetForm()
  try {
    const res = await getExamPaperById(row.id)
    const data = res.data || {}
    form.id = data.id
    form.paperName = data.paperName
    form.description = data.description
    form.totalScore = data.totalScore
    form.passScore = data.passScore
    form.duration = data.duration
    form.status = data.status
    isEdit.value = true
    dialogTitle.value = '编辑试卷'
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取试卷详情失败')
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布该试卷吗？发布后员工可以参加考试。', '发布确认', {
      type: 'warning'
    })
    await publishExamPaper(row.id)
    ElMessage.success('发布成功')
    getPaperList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发布失败')
    }
  }
}

const handleArchive = async (row) => {
  try {
    await ElMessageBox.confirm('确定要归档该试卷吗？归档后员工将无法参加考试。', '归档确认', {
      type: 'warning'
    })
    await archiveExamPaper(row.id)
    ElMessage.success('归档成功')
    getPaperList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('归档失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该试卷吗？', '删除确认', {
      type: 'warning'
    })
    await deleteExamPaper(row.id)
    ElMessage.success('删除成功')
    getPaperList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const data = { ...form }
        if (isEdit.value) {
          await updateExamPaper(data.id, data)
          ElMessage.success('更新成功')
        } else {
          await createExamPaper(data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        getPaperList()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  getPaperList()
})
</script>

<style scoped lang="scss">
.exam-paper-manage {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.header-title {
  font-weight: bold;
  font-size: 16px;
}

.table-container {
  min-height: 400px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
