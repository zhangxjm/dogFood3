<template>
  <div class="course-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增课程
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="课程名称">
          <el-input v-model="searchForm.name" placeholder="请输入课程名称" clearable />
        </el-form-item>
        <el-form-item label="课程类型">
          <el-select v-model="searchForm.courseType" placeholder="请选择课程类型" clearable>
            <el-option label="硬笔" :value="1" />
            <el-option label="软笔" :value="2" />
            <el-option label="综合" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="课程名称" width="180" />
        <el-table-column prop="courseType" label="课程类型" width="100">
          <template #default="{ row }">
            <span>{{ row.courseType === 1 ? '硬笔' : row.courseType === 2 ? '软笔' : '综合' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="课程级别" width="100">
          <template #default="{ row }">
            <span>{{ row.level === 1 ? '初级' : row.level === 2 ? '中级' : '高级' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalHours" label="总课时" width="100" />
        <el-table-column prop="pricePerHour" label="单价/课时" width="120">
          <template #default="{ row }">
            <span>¥{{ row.pricePerHour }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="总价" width="120">
          <template #default="{ row }">
            <span>¥{{ row.totalPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程类型" prop="courseType">
          <el-select v-model="form.courseType" placeholder="请选择课程类型" style="width: 100%;">
            <el-option label="硬笔" :value="1" />
            <el-option label="软笔" :value="2" />
            <el-option label="综合" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程级别" prop="level">
          <el-select v-model="form.level" placeholder="请选择课程级别" style="width: 100%;">
            <el-option label="初级" :value="1" />
            <el-option label="中级" :value="2" />
            <el-option label="高级" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="总课时" prop="totalHours">
          <el-input-number v-model="form.totalHours" :min="1" />
        </el-form-item>
        <el-form-item label="单价/课时" prop="pricePerHour">
          <el-input-number v-model="form.pricePerHour" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入课程描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增课程')
const formRef = ref(null)

const searchForm = reactive({
  name: '',
  courseType: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])

const form = reactive({
  id: null,
  name: '',
  courseType: 1,
  level: 1,
  totalHours: 10,
  pricePerHour: 100,
  totalPrice: 1000,
  description: '',
  status: 1
})

const rules = reactive({
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  courseType: [{ required: true, message: '请选择课程类型', trigger: 'change' }],
  totalHours: [{ required: true, message: '请输入总课时', trigger: 'blur' }],
  pricePerHour: [{ required: true, message: '请输入单价', trigger: 'blur' }]
})

watch([() => form.totalHours, () => form.pricePerHour], () => {
  form.totalPrice = form.totalHours * form.pricePerHour
})

const handleSearch = () => {
  pagination.current = 1
  getList()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.courseType = null
  searchForm.status = null
  handleSearch()
}

const getList = () => {
  loading.value = true
  setTimeout(() => {
    tableData.value = [
      { id: 1, name: '硬笔书法基础班', courseType: 1, level: 1, totalHours: 20, pricePerHour: 100, totalPrice: 2000, status: 1 },
      { id: 2, name: '软笔书法进阶班', courseType: 2, level: 2, totalHours: 30, pricePerHour: 150, totalPrice: 4500, status: 1 }
    ]
    pagination.total = 2
    loading.value = false
  }, 500)
}

const handleSizeChange = (val) => {
  pagination.size = val
  getList()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  getList()
}

const handleAdd = () => {
  dialogTitle.value = '新增课程'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑课程'
  resetForm()
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该课程吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.courseType = 1
  form.level = 1
  form.totalHours = 10
  form.pricePerHour = 100
  form.totalPrice = 1000
  form.description = ''
  form.status = 1
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await new Promise(resolve => setTimeout(resolve, 500))
        ElMessage.success(form.id ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

getList()
</script>

<style lang="scss" scoped>
.course-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>