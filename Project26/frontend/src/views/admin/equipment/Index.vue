<template>
  <div>
    <div class="flex flex-between mb-20">
      <h2 style="margin: 0;">装备管理</h2>
      <el-button type="primary" @click="handleAdd">新增装备</el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索装备名称" clearable @keyup.enter="search" style="width: 250px;" />
      <el-select v-model="category" placeholder="分类筛选" clearable @change="search" style="width: 150px;">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="status" placeholder="状态筛选" clearable @change="search">
        <el-option label="可用" value="available" />
        <el-option label="不可用" value="unavailable" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    
    <el-table :data="equipmentList" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="装备名称" min-width="150" />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column prop="price_per_day" label="日租金" width="100">
        <template #default="{ row }">
          ¥{{ row.price_per_day }}/天
        </template>
      </el-table-column>
      <el-table-column label="库存" width="200">
        <template #default="{ row }">
          <el-progress 
            :percentage="(row.available_quantity / row.stock) * 100" 
            :format="() => `${row.available_quantity}/${row.stock}`"
            :stroke-width="20"
          />
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'available' ? 'success' : 'danger'">
            {{ row.status === 'available' ? '可用' : '不可用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="perPage"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchEquipment"
        @current-change="fetchEquipment"
      />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="装备名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入装备名称" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择或输入分类" allow-create style="width: 100%;">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="日租金" prop="price_per_day">
          <el-input-number v-model="form.price_per_day" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="可用数量" prop="available_quantity">
          <el-input-number v-model="form.available_quantity" :min="0" :max="form.stock" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%;">
            <el-option label="可用" value="available" />
            <el-option label="不可用" value="unavailable" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

const equipmentList = ref([])
const categories = ref([])
const keyword = ref('')
const category = ref('')
const status = ref('')
const page = ref(1)
const perPage = ref(20)
const total = ref(0)
const loading = ref(false)
const submitting = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  category: '',
  description: '',
  price_per_day: 0,
  stock: 0,
  available_quantity: 0,
  status: 'available'
})

const rules = {
  name: [{ required: true, message: '请输入装备名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price_per_day: [{ required: true, message: '请输入日租金', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑装备' : '新增装备')

const fetchCategories = async () => {
  try {
    const res = await api.equipment.getCategories()
    if (res.success) {
      categories.value = res.data || []
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchEquipment = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (category.value) params.category = category.value
    if (status.value) params.status = status.value
    
    const res = await api.equipment.getList(params)
    if (res.success) {
      equipmentList.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchEquipment()
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.category = ''
  form.description = ''
  form.price_per_day = 0
  form.stock = 0
  form.available_quantity = 0
  form.status = 'available'
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.id = row.id
  form.name = row.name
  form.category = row.category
  form.description = row.description || ''
  form.price_per_day = row.price_per_day
  form.stock = row.stock
  form.available_quantity = row.available_quantity
  form.status = row.status
  isEdit.value = true
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该装备？', '删除确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.equipment.delete(row.id)
    if (res.success) {
      ElMessage.success('删除成功')
      fetchEquipment()
      fetchCategories()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        let res
        if (isEdit.value) {
          res = await api.equipment.update(form.id, form)
        } else {
          res = await api.equipment.create(form)
        }
        
        if (res.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchEquipment()
          fetchCategories()
        }
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchCategories()
  fetchEquipment()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
</style>
