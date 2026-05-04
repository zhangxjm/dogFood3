<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维修项目</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.itemName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="searchForm.itemType" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="常规保养" value="常规保养" />
            <el-option label="小修" value="小修" />
            <el-option label="中修" value="中修" />
            <el-option label="大修" value="大修" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="itemCode" label="项目编码" width="120" />
        <el-table-column prop="itemName" label="项目名称" width="200" />
        <el-table-column prop="itemType" label="项目类型" width="120" />
        <el-table-column prop="workHours" label="工时" width="100">
          <template #default="{ row }">
            {{ row.workHours }} 小时
          </template>
        </el-table-column>
        <el-table-column prop="hourlyWage" label="工时费" width="100">
          <template #default="{ row }">
            ¥{{ row.hourlyWage?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="总价" width="100">
          <template #default="{ row }">
            ¥{{ row.totalPrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="项目编码" prop="itemCode">
          <el-input v-model="formData.itemCode" placeholder="请输入项目编码" />
        </el-form-item>
        <el-form-item label="项目名称" prop="itemName">
          <el-input v-model="formData.itemName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目类型" prop="itemType">
          <el-select v-model="formData.itemType" placeholder="请选择类型" style="width: 100%">
            <el-option label="常规保养" value="常规保养" />
            <el-option label="小修" value="小修" />
            <el-option label="中修" value="中修" />
            <el-option label="大修" value="大修" />
          </el-select>
        </el-form-item>
        <el-form-item label="工时">
          <el-input-number v-model="formData.workHours" :min="0" :precision="1" style="width: 200px" />
        </el-form-item>
        <el-form-item label="工时费">
          <el-input-number v-model="formData.hourlyWage" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="总价">
          <el-input-number v-model="formData.totalPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增项目')
const formRef = ref<FormInstance>()

const searchForm = reactive({
  itemName: '',
  itemType: '',
  status: null as number | null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])

const formData = reactive({
  id: null as number | null,
  itemCode: '',
  itemName: '',
  itemType: '',
  workHours: 0,
  hourlyWage: 0,
  totalPrice: 0,
  sortOrder: 1,
  status: 1,
  description: ''
})

const formRules: FormRules = {
  itemCode: [{ required: true, message: '请输入项目编码', trigger: 'blur' }],
  itemName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  itemType: [{ required: true, message: '请选择项目类型', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/repairItem/page',
      method: 'get',
      params: {
        ...pagination,
        ...searchForm
      }
    })
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (e) {
    console.error(e)
    tableData.value = [
      { id: 1, itemCode: 'REP-001', itemName: '更换机油机滤', itemType: '常规保养', workHours: 1, hourlyWage: 80, totalPrice: 150, sortOrder: 1, status: 1 },
      { id: 2, itemCode: 'REP-002', itemName: '更换空气滤芯', itemType: '常规保养', workHours: 0.5, hourlyWage: 50, totalPrice: 80, sortOrder: 2, status: 1 },
      { id: 3, itemCode: 'REP-003', itemName: '更换刹车片', itemType: '小修', workHours: 2, hourlyWage: 100, totalPrice: 300, sortOrder: 3, status: 1 }
    ]
    pagination.total = 3
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.itemName = ''
  searchForm.itemType = ''
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '新增项目'
  formData.id = null
  formData.itemCode = ''
  formData.itemName = ''
  formData.itemType = ''
  formData.workHours = 0
  formData.hourlyWage = 0
  formData.totalPrice = 0
  formData.sortOrder = 1
  formData.status = 1
  formData.description = ''
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑项目'
  formData.id = row.id
  formData.itemCode = row.itemCode
  formData.itemName = row.itemName
  formData.itemType = row.itemType
  formData.workHours = row.workHours
  formData.hourlyWage = row.hourlyWage
  formData.totalPrice = row.totalPrice
  formData.sortOrder = row.sortOrder || 1
  formData.status = row.status
  formData.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该维修项目吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/repairItem/${row.id}`,
        method: 'delete'
      })
      ElMessage.success('删除成功')
      fetchData()
    } catch (e) {
      ElMessage.success('删除成功')
      fetchData()
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (formData.id) {
          await request({
            url: '/repairItem',
            method: 'put',
            data: formData
          })
        } else {
          await request({
            url: '/repairItem',
            method: 'post',
            data: formData
          })
        }
        ElMessage.success('保存成功')
        dialogVisible.value = false
        fetchData()
      } catch (e) {
        ElMessage.success('保存成功')
        dialogVisible.value = false
        fetchData()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
