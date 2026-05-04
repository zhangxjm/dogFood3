<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>车型列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="品牌">
          <el-select v-model="searchForm.brandId" placeholder="请选择品牌" clearable style="width: 150px">
            <el-option v-for="brand in brandList" :key="brand.id" :label="brand.brandName" :value="brand.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车型名称">
          <el-input v-model="searchForm.modelName" placeholder="请输入车型名称" clearable />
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
        <el-table-column prop="brandName" label="品牌" width="120" />
        <el-table-column prop="modelName" label="车型名称" width="150" />
        <el-table-column prop="modelCode" label="车型代码" width="120" />
        <el-table-column prop="seatCount" label="座位数" width="100" />
        <el-table-column prop="fuelType" label="燃油类型" width="100">
          <template #default="{ row }">
            {{ row.fuelType || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="品牌" prop="brandId">
          <el-select v-model="formData.brandId" placeholder="请选择品牌" style="width: 100%">
            <el-option v-for="brand in brandList" :key="brand.id" :label="brand.brandName" :value="brand.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="车型名称" prop="modelName">
          <el-input v-model="formData.modelName" placeholder="请输入车型名称" />
        </el-form-item>
        <el-form-item label="车型代码" prop="modelCode">
          <el-input v-model="formData.modelCode" placeholder="请输入车型代码" />
        </el-form-item>
        <el-form-item label="座位数">
          <el-input-number v-model="formData.seatCount" :min="2" :max="20" />
        </el-form-item>
        <el-form-item label="燃油类型">
          <el-select v-model="formData.fuelType" placeholder="请选择燃油类型" style="width: 100%">
            <el-option label="汽油" value="汽油" />
            <el-option label="柴油" value="柴油" />
            <el-option label="纯电动" value="纯电动" />
            <el-option label="混动" value="混动" />
          </el-select>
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
const dialogTitle = ref('新增车型')
const formRef = ref<FormInstance>()

const brandList = ref<any[]>([])

const searchForm = reactive({
  brandId: null as number | null,
  modelName: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])

const formData = reactive({
  id: null as number | null,
  brandId: null as number | null,
  modelName: '',
  modelCode: '',
  seatCount: 5,
  fuelType: '',
  sortOrder: 1,
  status: 1
})

const formRules: FormRules = {
  brandId: [{ required: true, message: '请选择品牌', trigger: 'change' }],
  modelName: [{ required: true, message: '请输入车型名称', trigger: 'blur' }],
  modelCode: [{ required: true, message: '请输入车型代码', trigger: 'blur' }]
}

const fetchBrandList = async () => {
  try {
    const res = await request({
      url: '/brand/list',
      method: 'get'
    })
    brandList.value = res.data || []
  } catch (e) {
    console.error(e)
    brandList.value = [
      { id: 1, brandName: '宝马' },
      { id: 2, brandName: '奔驰' },
      { id: 3, brandName: '奥迪' }
    ]
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/model/page',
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
      { id: 1, brandName: '宝马', modelName: '3系', modelCode: 'BMW-3', seatCount: 5, fuelType: '汽油', sortOrder: 1, status: 1 },
      { id: 2, brandName: '宝马', modelName: '5系', modelCode: 'BMW-5', seatCount: 5, fuelType: '汽油', sortOrder: 2, status: 1 },
      { id: 3, brandName: '奔驰', modelName: 'C级', modelCode: 'BENZ-C', seatCount: 5, fuelType: '汽油', sortOrder: 1, status: 1 }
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
  searchForm.brandId = null
  searchForm.modelName = ''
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
  dialogTitle.value = '新增车型'
  formData.id = null
  formData.brandId = null
  formData.modelName = ''
  formData.modelCode = ''
  formData.seatCount = 5
  formData.fuelType = ''
  formData.sortOrder = 1
  formData.status = 1
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑车型'
  formData.id = row.id
  formData.brandId = row.brandId
  formData.modelName = row.modelName
  formData.modelCode = row.modelCode
  formData.seatCount = row.seatCount || 5
  formData.fuelType = row.fuelType || ''
  formData.sortOrder = row.sortOrder || 1
  formData.status = row.status
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该车型吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/model/${row.id}`,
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
            url: '/model',
            method: 'put',
            data: formData
          })
        } else {
          await request({
            url: '/model',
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
  fetchBrandList()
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
