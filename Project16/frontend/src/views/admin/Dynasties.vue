<template>
  <el-card class="admin-card">
    <template #header>
      <div class="card-header">
        <span>朝代管理</span>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增朝代
        </el-button>
      </div>
    </template>
    
    <div v-loading="loading" class="table-wrapper">
      <el-empty v-if="dynasties.length === 0" description="暂无朝代数据" />
      
      <el-table v-else :data="dynasties" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="朝代名称" min-width="150" />
        <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column prop="start_year" label="起始年份" width="120">
          <template #default="scope">
            {{ scope.row.start_year || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="end_year" label="结束年份" width="120">
          <template #default="scope">
            {{ scope.row.end_year || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="sort_order" label="排序" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="朝代名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入朝代名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入朝代简介"
            maxlength="500"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="起始年份" prop="start_year">
              <el-input v-model="form.start_year" placeholder="如：公元前221年" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束年份" prop="end_year">
              <el-input v-model="form.end_year" placeholder="如：公元220年" maxlength="20" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="排序" prop="sort_order">
          <el-input-number v-model="form.sort_order" :min="0" :max="1000" />
          <span class="form-tip">数字越小越靠前</span>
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
const dynasties = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const form = reactive({
  name: '',
  description: '',
  start_year: '',
  end_year: '',
  sort_order: 0
})

const rules = {
  name: [
    { required: true, message: '请输入朝代名称', trigger: 'blur' },
    { max: 50, message: '名称长度不能超过 50 个字符', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑朝代' : '新增朝代')

const resetForm = () => {
  form.name = ''
  form.description = ''
  form.start_year = ''
  form.end_year = ''
  form.sort_order = 0
  isEdit.value = false
  editingId.value = null
}

const fetchDynasties = async () => {
  loading.value = true
  try {
    const data = await adminApi.getDynasties()
    dynasties.value = data || []
  } catch (error) {
    console.error('获取朝代列表失败:', error)
  } finally {
    loading.value = false
  }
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
  form.description = row.description || ''
  form.start_year = row.start_year || ''
  form.end_year = row.end_year || ''
  form.sort_order = row.sort_order || 0
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除朝代"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.deleteDynasty(row.id)
      ElMessage.success('删除成功')
      fetchDynasties()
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
      await adminApi.updateDynasty(editingId.value, form)
      ElMessage.success('修改成功')
    } else {
      await adminApi.createDynasty(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchDynasties()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchDynasties()
})
</script>

<style lang="scss" scoped>
.admin-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .form-tip {
    font-size: 12px;
    color: #909399;
    margin-left: 10px;
  }
}
</style>
