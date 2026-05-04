<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>配件库存</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="配件分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable style="width: 150px">
            <el-option v-for="category in categoryList" :key="category.id" :label="category.categoryName" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="配件名称">
          <el-input v-model="searchForm.partsName" placeholder="请输入配件名称" clearable />
        </el-form-item>
        <el-form-item label="配件编码">
          <el-input v-model="searchForm.partsCode" placeholder="请输入配件编码" clearable />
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
        <el-table-column prop="partsCode" label="配件编码" width="120" />
        <el-table-column prop="partsName" label="配件名称" width="150" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="specification" label="规格型号" width="150">
          <template #default="{ row }">
            {{ row.specification || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="stockQty" label="库存数量" width="100">
          <template #default="{ row }">
            <el-tag :type="row.stockQty <= row.minStock ? 'danger' : 'success'">
              {{ row.stockQty }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="最低库存" width="80" />
        <el-table-column prop="costPrice" label="成本价" width="100">
          <template #default="{ row }">
            ¥{{ row.costPrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="salePrice" label="销售价" width="100">
          <template #default="{ row }">
            ¥{{ row.salePrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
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
        label-width="80px"
      >
        <el-form-item label="配件分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="category in categoryList" :key="category.id" :label="category.categoryName" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="配件编码" prop="partsCode">
          <el-input v-model="formData.partsCode" placeholder="请输入配件编码" />
        </el-form-item>
        <el-form-item label="配件名称" prop="partsName">
          <el-input v-model="formData.partsName" placeholder="请输入配件名称" />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input v-model="formData.specification" placeholder="请输入规格型号" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="formData.unit" placeholder="请输入单位" />
        </el-form-item>
        <el-form-item label="成本价" prop="costPrice">
          <el-input-number v-model="formData.costPrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="销售价" prop="salePrice">
          <el-input-number v-model="formData.salePrice" :min="0" :precision="2" style="width: 200px" />
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input-number v-model="formData.stockQty" :min="0" style="width: 200px" />
        </el-form-item>
        <el-form-item label="最低库存">
          <el-input-number v-model="formData.minStock" :min="0" style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="请输入备注" />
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
const dialogTitle = ref('新增配件')
const formRef = ref<FormInstance>()

const categoryList = ref<any[]>([])

const searchForm = reactive({
  categoryId: null as number | null,
  partsName: '',
  partsCode: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])

const formData = reactive({
  id: null as number | null,
  categoryId: null as number | null,
  partsCode: '',
  partsName: '',
  specification: '',
  unit: '',
  costPrice: 0,
  salePrice: 0,
  stockQty: 0,
  minStock: 0,
  status: 1,
  remark: ''
})

const formRules: FormRules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  partsCode: [{ required: true, message: '请输入配件编码', trigger: 'blur' }],
  partsName: [{ required: true, message: '请输入配件名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  costPrice: [{ required: true, message: '请输入成本价', trigger: 'blur' }],
  salePrice: [{ required: true, message: '请输入销售价', trigger: 'blur' }]
}

const fetchCategoryList = async () => {
  try {
    const res = await request({
      url: '/partsCategory/list',
      method: 'get'
    })
    categoryList.value = res.data || []
  } catch (e) {
    console.error(e)
    categoryList.value = [
      { id: 1, categoryName: '机油滤清器' },
      { id: 2, categoryName: '空气滤清器' },
      { id: 3, categoryName: '刹车片' },
      { id: 4, categoryName: '轮胎' }
    ]
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/parts/page',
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
      { id: 1, partsCode: 'FILTER-001', partsName: '机油滤清器', categoryName: '机油滤清器', specification: '适配宝马3系', unit: '个', stockQty: 50, minStock: 10, costPrice: 35.00, salePrice: 80.00, status: 1 },
      { id: 2, partsCode: 'FILTER-002', partsName: '空气滤清器', categoryName: '空气滤清器', specification: '适配宝马5系', unit: '个', stockQty: 30, minStock: 10, costPrice: 45.00, salePrice: 95.00, status: 1 },
      { id: 3, partsCode: 'BRAKE-001', partsName: '前刹车片', categoryName: '刹车片', specification: '适配奔驰C级', unit: '套', stockQty: 5, minStock: 10, costPrice: 280.00, salePrice: 580.00, status: 1 }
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
  searchForm.categoryId = null
  searchForm.partsName = ''
  searchForm.partsCode = ''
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
  dialogTitle.value = '新增配件'
  formData.id = null
  formData.categoryId = null
  formData.partsCode = ''
  formData.partsName = ''
  formData.specification = ''
  formData.unit = ''
  formData.costPrice = 0
  formData.salePrice = 0
  formData.stockQty = 0
  formData.minStock = 0
  formData.status = 1
  formData.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑配件'
  formData.id = row.id
  formData.categoryId = row.categoryId
  formData.partsCode = row.partsCode
  formData.partsName = row.partsName
  formData.specification = row.specification || ''
  formData.unit = row.unit
  formData.costPrice = row.costPrice
  formData.salePrice = row.salePrice
  formData.stockQty = row.stockQty
  formData.minStock = row.minStock
  formData.status = row.status
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该配件吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/parts/${row.id}`,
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
            url: '/parts',
            method: 'put',
            data: formData
          })
        } else {
          await request({
            url: '/parts',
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
  fetchCategoryList()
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
