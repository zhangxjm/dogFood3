<template>
  <div>
    <div class="flex flex-between mb-20">
      <h2 style="margin: 0;">场次管理</h2>
      <el-button type="primary" @click="handleAdd">新增场次</el-button>
      <el-button type="success" @click="handleBatchAdd">批量创建</el-button>
    </div>
    
    <div class="search-bar">
      <el-select v-model="campsiteId" placeholder="选择营地" clearable @change="search" style="width: 200px;">
        <el-option v-for="c in campsites" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-date-picker v-model="date" type="date" placeholder="选择日期" clearable @change="search" />
      <el-select v-model="status" placeholder="状态筛选" clearable @change="search">
        <el-option label="可用" value="available" />
        <el-option label="已售罄" value="sold_out" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    
    <el-table :data="sessions" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="campsite_name" label="营地" min-width="150" />
      <el-table-column prop="date" label="日期" width="120" />
      <el-table-column prop="time_slot" label="时段" width="180" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">
          ¥{{ row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="available_slots" label="可用名额" width="100">
        <template #default="{ row }">
          {{ row.available_slots }} 名
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.available_slots > 0 ? 'success' : 'danger'">
            {{ row.available_slots > 0 ? '可用' : '已满' }}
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
        @size-change="fetchSessions"
        @current-change="fetchSessions"
      />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="营地" prop="campsite_id">
          <el-select v-model="form.campsite_id" placeholder="请选择营地" style="width: 100%;">
            <el-option v-for="c in campsites" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="时段" prop="time_slot">
          <el-select v-model="form.time_slot" placeholder="选择时段" style="width: 100%;">
            <el-option label="上午 09:00-12:00" value="上午 09:00-12:00" />
            <el-option label="下午 14:00-17:00" value="下午 14:00-17:00" />
            <el-option label="晚上 19:00-22:00" value="晚上 19:00-22:00" />
            <el-option label="全天 09:00-22:00" value="全天 09:00-22:00" />
          </el-select>
        </el-form-item>
        <el-form-item label="可用名额" prop="available_slots">
          <el-input-number v-model="form.available_slots" :min="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%;">
            <el-option label="可用" value="available" />
            <el-option label="已售罄" value="sold_out" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="batchDialogVisible" title="批量创建场次" width="500px">
      <el-form ref="batchFormRef" :model="batchForm" :rules="batchRules" label-width="100px">
        <el-form-item label="营地" prop="campsite_id">
          <el-select v-model="batchForm.campsite_id" placeholder="请选择营地" style="width: 100%;">
            <el-option v-for="c in campsites" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="start_date">
          <el-date-picker v-model="batchForm.start_date" type="date" placeholder="选择开始日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="结束日期" prop="end_date">
          <el-date-picker v-model="batchForm.end_date" type="date" placeholder="选择结束日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="时段">
          <el-select v-model="batchForm.time_slots" multiple placeholder="选择时段" style="width: 100%;">
            <el-option label="上午 09:00-12:00" value="上午 09:00-12:00" />
            <el-option label="下午 14:00-17:00" value="下午 14:00-17:00" />
            <el-option label="晚上 19:00-22:00" value="晚上 19:00-22:00" />
          </el-select>
        </el-form-item>
        <el-form-item label="可用名额">
          <el-input-number v-model="batchForm.available_slots" :min="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="batchForm.price" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchSubmitting" @click="handleBatchSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import api from '@/api'

const sessions = ref([])
const campsites = ref([])
const campsiteId = ref(null)
const date = ref(null)
const status = ref('')
const page = ref(1)
const perPage = ref(20)
const total = ref(0)
const loading = ref(false)
const submitting = ref(false)
const batchSubmitting = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  campsite_id: null,
  date: null,
  time_slot: '',
  available_slots: 10,
  price: 0,
  status: 'available'
})

const rules = {
  campsite_id: [{ required: true, message: '请选择营地', trigger: 'change' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  time_slot: [{ required: true, message: '请选择时段', trigger: 'change' }],
  available_slots: [{ required: true, message: '请输入可用名额', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const batchDialogVisible = ref(false)
const batchFormRef = ref(null)

const batchForm = reactive({
  campsite_id: null,
  start_date: null,
  end_date: null,
  time_slots: ['上午 09:00-12:00', '下午 14:00-17:00', '晚上 19:00-22:00'],
  available_slots: 10,
  price: 0
})

const batchRules = {
  campsite_id: [{ required: true, message: '请选择营地', trigger: 'change' }],
  start_date: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  end_date: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑场次' : '新增场次')

const fetchCampsites = async () => {
  try {
    const res = await api.campsites.getList({ page: 1, per_page: 100 })
    if (res.success) {
      campsites.value = res.data.items
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchSessions = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (campsiteId.value) params.campsite_id = campsiteId.value
    if (date.value) params.date = dayjs(date.value).format('YYYY-MM-DD')
    if (status.value) params.status = status.value
    
    const res = await api.sessions.getList(params)
    if (res.success) {
      sessions.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchSessions()
}

const resetForm = () => {
  form.id = null
  form.campsite_id = null
  form.date = null
  form.time_slot = ''
  form.available_slots = 10
  form.price = 0
  form.status = 'available'
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.id = row.id
  form.campsite_id = row.campsite_id
  form.date = row.date ? dayjs(row.date).toDate() : null
  form.time_slot = row.time_slot
  form.available_slots = row.available_slots
  form.price = row.price
  form.status = row.status
  isEdit.value = true
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该场次？', '删除确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.sessions.delete(row.id)
    if (res.success) {
      ElMessage.success('删除成功')
      fetchSessions()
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
        const data = {
          ...form,
          date: form.date ? dayjs(form.date).format('YYYY-MM-DD') : null
        }
        
        let res
        if (isEdit.value) {
          res = await api.sessions.update(form.id, data)
        } else {
          res = await api.sessions.create(data)
        }
        
        if (res.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchSessions()
        }
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleBatchAdd = () => {
  batchForm.campsite_id = null
  batchForm.start_date = null
  batchForm.end_date = null
  batchForm.time_slots = ['上午 09:00-12:00', '下午 14:00-17:00', '晚上 19:00-22:00']
  batchForm.available_slots = 10
  batchForm.price = 0
  batchDialogVisible.value = true
}

const handleBatchSubmit = async () => {
  if (!batchFormRef.value) return
  
  await batchFormRef.value.validate(async (valid) => {
    if (valid) {
      batchSubmitting.value = true
      try {
        const data = {
          campsite_id: batchForm.campsite_id,
          start_date: batchForm.start_date ? dayjs(batchForm.start_date).format('YYYY-MM-DD') : null,
          end_date: batchForm.end_date ? dayjs(batchForm.end_date).format('YYYY-MM-DD') : null,
          time_slots: batchForm.time_slots,
          available_slots: batchForm.available_slots,
          price: batchForm.price
        }
        
        const res = await api.sessions.batchCreate(data)
        if (res.success) {
          ElMessage.success(res.message)
          batchDialogVisible.value = false
          fetchSessions()
        }
      } finally {
        batchSubmitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchCampsites()
  fetchSessions()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
</style>
