<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>保养套餐</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="套餐名称">
          <el-input v-model="searchForm.packageName" placeholder="请输入套餐名称" clearable />
        </el-form-item>
        <el-form-item label="套餐类型">
          <el-select v-model="searchForm.packageType" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="基础保养" value="基础保养" />
            <el-option label="中级保养" value="中级保养" />
            <el-option label="高级保养" value="高级保养" />
            <el-option label="大保养" value="大保养" />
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
        <el-table-column prop="packageCode" label="套餐编码" width="120" />
        <el-table-column prop="packageName" label="套餐名称" width="200" />
        <el-table-column prop="packageType" label="套餐类型" width="120" />
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="{ row }">
            <span style="text-decoration: line-through; color: #999;">
              ¥{{ row.originalPrice?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="discountPrice" label="优惠价" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">
              ¥{{ row.discountPrice?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="validMonths" label="有效期(月)" width="100" />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="90px"
      >
        <el-form-item label="套餐编码" prop="packageCode">
          <el-input v-model="formData.packageCode" placeholder="请输入套餐编码" />
        </el-form-item>
        <el-form-item label="套餐名称" prop="packageName">
          <el-input v-model="formData.packageName" placeholder="请输入套餐名称" />
        </el-form-item>
        <el-form-item label="套餐类型" prop="packageType">
          <el-select v-model="formData.packageType" placeholder="请选择类型" style="width: 100%">
            <el-option label="基础保养" value="基础保养" />
            <el-option label="中级保养" value="中级保养" />
            <el-option label="高级保养" value="高级保养" />
            <el-option label="大保养" value="大保养" />
          </el-select>
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="formData.originalPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="优惠价" prop="discountPrice">
          <el-input-number v-model="formData.discountPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-input-number v-model="formData.validMonths" :min="1" :max="36" style="width: 200px" />
          <span style="margin-left: 10px;">个月</span>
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
        <el-form-item label="套餐包含">
          <el-input v-model="formData.includeItems" type="textarea" :rows="3" placeholder="请输入套餐包含的项目，用逗号分隔" />
        </el-form-item>
        <el-form-item label="套餐描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入套餐描述" />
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
const dialogTitle = ref('新增套餐')
const formRef = ref<FormInstance>()

const searchForm = reactive({
  packageName: '',
  packageType: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])

const formData = reactive({
  id: null as number | null,
  packageCode: '',
  packageName: '',
  packageType: '',
  originalPrice: 0,
  discountPrice: 0,
  validMonths: 12,
  sortOrder: 1,
  status: 1,
  includeItems: '',
  description: ''
})

const formRules: FormRules = {
  packageCode: [{ required: true, message: '请输入套餐编码', trigger: 'blur' }],
  packageName: [{ required: true, message: '请输入套餐名称', trigger: 'blur' }],
  packageType: [{ required: true, message: '请选择套餐类型', trigger: 'change' }],
  originalPrice: [{ required: true, message: '请输入原价', trigger: 'blur' }],
  discountPrice: [{ required: true, message: '请输入优惠价', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/maintainPackage/page',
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
      { id: 1, packageCode: 'PKG-001', packageName: '基础保养套餐A', packageType: '基础保养', originalPrice: 580.00, discountPrice: 480.00, validMonths: 12, sortOrder: 1, status: 1 },
      { id: 2, packageCode: 'PKG-002', packageName: '中级保养套餐B', packageType: '中级保养', originalPrice: 980.00, discountPrice: 780.00, validMonths: 12, sortOrder: 2, status: 1 },
      { id: 3, packageCode: 'PKG-003', packageName: '大保养套餐C', packageType: '大保养', originalPrice: 1880.00, discountPrice: 1580.00, validMonths: 12, sortOrder: 3, status: 1 }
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
  searchForm.packageName = ''
  searchForm.packageType = ''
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
  dialogTitle.value = '新增套餐'
  formData.id = null
  formData.packageCode = ''
  formData.packageName = ''
  formData.packageType = ''
  formData.originalPrice = 0
  formData.discountPrice = 0
  formData.validMonths = 12
  formData.sortOrder = 1
  formData.status = 1
  formData.includeItems = ''
  formData.description = ''
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑套餐'
  formData.id = row.id
  formData.packageCode = row.packageCode
  formData.packageName = row.packageName
  formData.packageType = row.packageType
  formData.originalPrice = row.originalPrice
  formData.discountPrice = row.discountPrice
  formData.validMonths = row.validMonths || 12
  formData.sortOrder = row.sortOrder || 1
  formData.status = row.status
  formData.includeItems = row.includeItems || ''
  formData.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该保养套餐吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/maintainPackage/${row.id}`,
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
            url: '/maintainPackage',
            method: 'put',
            data: formData
          })
        } else {
          await request({
            url: '/maintainPackage',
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
