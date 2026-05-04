<template>
  <el-card class="admin-card">
    <template #header>
      <div class="card-header">
        <span>作者管理</span>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增作者
        </el-button>
      </div>
    </template>
    
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="朝代">
        <el-select v-model="searchForm.dynasty_id" placeholder="全部朝代" clearable @change="handleSearch">
          <el-option
            v-for="dynasty in dynasties"
            :key="dynasty.id"
            :label="dynasty.name"
            :value="dynasty.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="关键词">
        <el-input
          v-model="searchForm.keyword"
          placeholder="作者名称"
          clearable
          @keyup.enter="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </el-form-item>
    </el-form>
    
    <div v-loading="loading" class="table-wrapper">
      <el-empty v-if="authors.length === 0" description="暂无作者数据" />
      
      <el-table v-else :data="authors" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="作者名称" min-width="120" />
        <el-table-column prop="dynasty_name" label="朝代" width="100" />
        <el-table-column prop="birth_year" label="生卒年份" width="150">
          <template #default="scope">
            {{ formatLifetime(scope.row.birth_year, scope.row.death_year) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div v-if="authors.length > 0" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchAuthors"
        @current-change="fetchAuthors"
      />
    </div>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="作者名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入作者名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="所属朝代" prop="dynasty_id">
          <el-select v-model="form.dynasty_id" placeholder="请选择朝代" style="width: 100%">
            <el-option
              v-for="dynasty in dynasties"
              :key="dynasty.id"
              :label="dynasty.name"
              :value="dynasty.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生年份" prop="birth_year">
              <el-input v-model="form.birth_year" placeholder="如：701年" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="逝世年份" prop="death_year">
              <el-input v-model="form.death_year" placeholder="如：762年" maxlength="20" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入作者简介"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const authors = ref([])
const dynasties = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const searchForm = reactive({
  dynasty_id: null,
  keyword: ''
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const form = reactive({
  name: '',
  dynasty_id: null,
  birth_year: '',
  death_year: '',
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入作者名称', trigger: 'blur' },
    { max: 100, message: '名称长度不能超过 100 个字符', trigger: 'blur' }
  ],
  dynasty_id: [
    { required: true, message: '请选择朝代', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑作者' : '新增作者')

const formatLifetime = (birth, death) => {
  if (!birth && !death) return '-'
  if (birth && !death) return birth
  if (!birth && death) return death
  return `${birth} - ${death}`
}

const resetForm = () => {
  form.name = ''
  form.dynasty_id = null
  form.birth_year = ''
  form.death_year = ''
  form.description = ''
  isEdit.value = false
  editingId.value = null
}

const fetchDynasties = async () => {
  try {
    const data = await adminApi.getDynasties()
    dynasties.value = data || []
  } catch (error) {
    console.error('获取朝代列表失败:', error)
  }
}

const fetchAuthors = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value
    }
    if (searchForm.dynasty_id) {
      params.dynasty_id = searchForm.dynasty_id
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    
    const data = await adminApi.getAuthors(params)
    authors.value = data.items || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取作者列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  fetchAuthors()
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  editingId.value = row.id
  form.name = row.name
  form.dynasty_id = row.dynasty_id
  form.birth_year = row.birth_year || ''
  form.death_year = row.death_year || ''
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除作者"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.deleteAuthor(row.id)
      ElMessage.success('删除成功')
      fetchAuthors()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await adminApi.updateAuthor(editingId.value, form)
      ElMessage.success('修改成功')
    } else {
      await adminApi.createAuthor(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchAuthors()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchDynasties()
  fetchAuthors()
})
</script>

<style lang="scss" scoped>
.admin-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
