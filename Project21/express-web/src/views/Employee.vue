<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>员工管理</span>
        <el-button type="primary" @click="openDialog()">新增员工</el-button>
      </div>
    </template>
    
    <el-form :inline="true" :model="searchForm" style="margin-bottom: 20px">
      <el-form-item label="搜索">
        <el-input v-model="searchForm.keyword" placeholder="用户名/姓名/电话" clearable @keyup.enter="loadData" style="width: 250px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="phone" label="电话" width="150" />
      <el-table-column prop="role" label="角色" width="120">
        <template #default="{ row }">
          <el-tag :type="row.role === 1 ? 'danger' : 'primary'">
            {{ row.role === 1 ? '管理员' : '员工' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ row.createTime ? new Date(row.createTime).toLocaleString('zh-CN') : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
          <el-button type="warning" link @click="openResetDialog(row)">重置密码</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="searchForm.pageNum"
      v-model:page-size="searchForm.pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="loadData"
      @current-change="loadData"
      style="margin-top: 20px; justify-content: flex-end"
    />
  </el-card>

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑员工' : '新增员工'" width="500px">
    <el-form :model="employeeForm" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="employeeForm.username" placeholder="请输入用户名" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="密码" prop="password" v-if="!isEdit">
        <el-input v-model="employeeForm.password" type="password" placeholder="请输入密码" show-password />
      </el-form-item>
      <el-form-item label="姓名" prop="name">
        <el-input v-model="employeeForm.name" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="电话" prop="phone">
        <el-input v-model="employeeForm.phone" placeholder="请输入电话" />
      </el-form-item>
      <el-form-item label="角色" prop="role">
        <el-select v-model="employeeForm.role" placeholder="请选择角色" style="width: 100%">
          <el-option label="管理员" :value="1" />
          <el-option label="员工" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status" v-if="isEdit">
        <el-radio-group v-model="employeeForm.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="submitForm">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="resetDialogVisible" title="重置密码" width="400px">
    <el-form :model="resetForm" :rules="resetRules" ref="resetFormRef" label-width="100px">
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="resetDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="resetLoading" @click="confirmReset">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeePage, createEmployee, updateEmployee, deleteEmployee, resetPassword } from '../api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const resetDialogVisible = ref(false)
const resetLoading = ref(false)
const formRef = ref(null)
const resetFormRef = ref(null)
const currentEmployeeId = ref(null)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const employeeForm = reactive({
  username: '',
  password: '',
  name: '',
  phone: '',
  role: 2,
  status: 1
})

const resetForm = reactive({
  newPassword: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const resetRules = {
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getEmployeePage(searchForm.pageNum, searchForm.pageSize, searchForm.keyword)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.pageNum = 1
  searchForm.keyword = ''
  loadData()
}

const openDialog = (row = null) => {
  isEdit.value = !!row
  if (row) {
    currentEmployeeId.value = row.id
    employeeForm.username = row.username
    employeeForm.password = ''
    employeeForm.name = row.name
    employeeForm.phone = row.phone
    employeeForm.role = row.role
    employeeForm.status = row.status
  } else {
    employeeForm.username = ''
    employeeForm.password = ''
    employeeForm.name = ''
    employeeForm.phone = ''
    employeeForm.role = 2
    employeeForm.status = 1
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateEmployee(currentEmployeeId.value, employeeForm)
      ElMessage.success('更新成功')
    } else {
      await createEmployee(employeeForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

const openResetDialog = (row) => {
  currentEmployeeId.value = row.id
  resetForm.newPassword = ''
  resetDialogVisible.value = true
}

const confirmReset = async () => {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  resetLoading.value = true
  try {
    await resetPassword(currentEmployeeId.value, resetForm.newPassword)
    ElMessage.success('重置成功')
    resetDialogVisible.value = false
  } catch (error) {
    console.error(error)
  } finally {
    resetLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该员工吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteEmployee(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>
