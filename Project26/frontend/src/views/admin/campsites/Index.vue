<template>
  <div>
    <div class="flex flex-between mb-20">
      <h2 style="margin: 0;">营地管理</h2>
      <el-button type="primary" @click="handleAdd">新增营地</el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索营地名称或位置" clearable @keyup.enter="search" style="width: 250px;" />
      <el-select v-model="status" placeholder="状态筛选" clearable @change="search">
        <el-option label="可用" value="available" />
        <el-option label="维护中" value="maintenance" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    
    <el-table :data="campsites" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="营地名称" min-width="150" />
      <el-table-column prop="location" label="地址" min-width="200" />
      <el-table-column prop="price_per_session" label="价格" width="100">
        <template #default="{ row }">
          ¥{{ row.price_per_session }}
        </template>
      </el-table-column>
      <el-table-column prop="capacity" label="容纳人数" width="100" />
      <el-table-column prop="rating" label="评分" width="100">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled size="small" />
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'available' ? 'success' : 'warning'">
            {{ row.status === 'available' ? '可用' : '维护中' }}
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
        @size-change="fetchCampsites"
        @current-change="fetchCampsites"
      />
    </div>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="营地名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入营地名称" />
        </el-form-item>
        <el-form-item label="地址" prop="location">
          <el-input v-model="form.location" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="价格" prop="price_per_session">
          <el-input-number v-model="form.price_per_session" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%;">
            <el-option label="可用" value="available" />
            <el-option label="维护中" value="maintenance" />
          </el-select>
        </el-form-item>
        <el-form-item label="设施服务">
          <el-select v-model="form.amenities" multiple placeholder="选择设施服务" style="width: 100%;">
            <el-option label="WiFi" value="WiFi" />
            <el-option label="电源" value="电源" />
            <el-option label="水源" value="水源" />
            <el-option label="卫生间" value="卫生间" />
            <el-option label="淋浴" value="淋浴" />
            <el-option label="停车场" value="停车场" />
            <el-option label="烧烤区" value="烧烤区" />
            <el-option label="租赁服务" value="租赁服务" />
          </el-select>
        </el-form-item>
        <el-form-item label="图片">
          <div v-if="form.images && form.images.length > 0" class="upload-preview mb-10">
            <div v-for="(img, index) in form.images" :key="index" class="upload-preview-item">
              <img :src="img" :alt="`图片${index + 1}`" />
              <span class="remove-btn" @click="removeImage(index)">×</span>
            </div>
          </div>
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            list-type="picture-card"
            :limit="9 - (form.images?.length || 0)"
            :multiple="true"
          >
            <el-icon :size="20"><Plus /></el-icon>
          </el-upload>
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
import { Plus } from '@element-plus/icons-vue'

const campsites = ref([])
const keyword = ref('')
const status = ref('')
const page = ref(1)
const perPage = ref(10)
const total = ref(0)
const loading = ref(false)
const submitting = ref(false)

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  location: '',
  description: '',
  price_per_session: 0,
  capacity: 10,
  status: 'available',
  amenities: [],
  images: []
})

const rules = {
  name: [{ required: true, message: '请输入营地名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  price_per_session: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑营地' : '新增营地')
const uploadUrl = '/api/upload/images'
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const fetchCampsites = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (status.value) params.status = status.value
    
    const res = await api.campsites.getList(params)
    if (res.success) {
      campsites.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchCampsites()
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.location = ''
  form.description = ''
  form.price_per_session = 0
  form.capacity = 10
  form.status = 'available'
  form.amenities = []
  form.images = []
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.id = row.id
  form.name = row.name
  form.location = row.location
  form.description = row.description || ''
  form.price_per_session = row.price_per_session
  form.capacity = row.capacity
  form.status = row.status
  form.amenities = row.amenities || []
  form.images = row.images || []
  isEdit.value = true
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该营地？', '删除确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.campsites.delete(row.id)
    if (res.success) {
      ElMessage.success('删除成功')
      fetchCampsites()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleUploadSuccess = (response) => {
  if (response.success && response.data?.files) {
    response.data.files.forEach(file => {
      form.images.push(file.url)
    })
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const removeImage = (index) => {
  form.images.splice(index, 1)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        let res
        if (isEdit.value) {
          res = await api.campsites.update(form.id, form)
        } else {
          res = await api.campsites.create(form)
        }
        
        if (res.success) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchCampsites()
        }
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchCampsites()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
.mb-10 {
  margin-bottom: 10px;
}
</style>
