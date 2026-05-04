<template>
  <div class="admin-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="请输入关键词" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.infoType" placeholder="全部类型" clearable>
            <el-option label="生活服务" value="life" />
            <el-option label="政策法规" value="policy" />
            <el-option label="健康养生" value="health" />
            <el-option label="安全知识" value="safety" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>资讯管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增资讯
          </el-button>
        </div>
      </template>
      
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="infoType" label="类型" width="100">
          <template #default="{ row }">
            {{ getTypeText(row.infoType) }}
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status !== 1" 
              type="success" 
              link 
              size="small" 
              @click="handlePublish(row)"
            >发布</el-button>
            <el-button 
              v-if="row.status === 1" 
              type="warning" 
              link 
              size="small" 
              @click="handleOffline(row)"
            >下架</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="searchForm.current"
        :page-size="searchForm.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="资讯标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资讯标题" />
        </el-form-item>
        <el-form-item label="资讯类型" prop="infoType">
          <el-select v-model="form.infoType" placeholder="请选择资讯类型" style="width: 100%;">
            <el-option label="生活服务" value="life" />
            <el-option label="政策法规" value="policy" />
            <el-option label="健康养生" value="health" />
            <el-option label="安全知识" value="safety" />
          </el-select>
        </el-form-item>
        <el-form-item label="资讯来源">
          <el-input v-model="form.source" placeholder="请输入资讯来源" />
        </el-form-item>
        <el-form-item label="资讯内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请输入资讯内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConveniencePage, createConvenience, updateConvenience, publishConvenience, offlineConvenience, deleteConvenience } from '@/api/convenience'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const list = ref([])
const total = ref(0)

const searchForm = reactive({
  current: 1,
  size: 10,
  keyword: '',
  infoType: '',
  status: undefined
})

const form = reactive({
  id: null,
  title: '',
  infoType: '',
  source: '',
  content: '',
  coverImage: ''
})

const rules = {
  title: [{ required: true, message: '请输入资讯标题', trigger: 'blur' }],
  infoType: [{ required: true, message: '请选择资讯类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入资讯内容', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑资讯' : '新增资讯')

const formatDate = (date) => {
  if (!date) return ''
  return date.substring(0, 16).replace('T', ' ')
}

const getTypeText = (type) => {
  const texts = {
    'life': '生活服务',
    'policy': '政策法规',
    'health': '健康养生',
    'safety': '安全知识'
  }
  return texts[type] || type
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '已发布', 2: '已下架' }
  return texts[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { current: searchForm.current, size: searchForm.size }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.infoType) params.infoType = searchForm.infoType
    if (searchForm.status !== undefined) params.status = searchForm.status
    
    const res = await getConveniencePage(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { searchForm.current = 1; fetchData() }
const handleReset = () => { searchForm.keyword = ''; searchForm.infoType = ''; searchForm.status = undefined; fetchData() }
const handleSizeChange = (size) => { searchForm.size = size; fetchData() }
const handleCurrentChange = (current) => { searchForm.current = current; fetchData() }

const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
  Object.assign(form, { id: null, title: '', infoType: '', source: '', content: '', coverImage: '' })
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogVisible.value = true
  Object.assign(form, { id: row.id, title: row.title, infoType: row.infoType, source: row.source || '', content: row.content || '', coverImage: row.coverImage || '' })
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateConvenience(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await createConvenience(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
  } finally {
    submitLoading.value = false
  }
}

const handlePublish = async (row) => {
  await ElMessageBox.confirm('确定发布该资讯吗？', '提示', { type: 'warning' })
  await publishConvenience(row.id)
  ElMessage.success('发布成功')
  fetchData()
}

const handleOffline = async (row) => {
  await ElMessageBox.confirm('确定下架该资讯吗？', '提示', { type: 'warning' })
  await offlineConvenience(row.id)
  ElMessage.success('下架成功')
  fetchData()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该资讯吗？', '提示', { type: 'warning' })
  await deleteConvenience(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.admin-page {
  .search-card { margin-bottom: 20px; }
  
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .pagination { margin-top: 20px; text-align: right; }
  }
}
</style>
