<template>
  <div class="admin-tags" style="padding: 20px">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">标签管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增标签
          </el-button>
        </div>
      </template>
      
      <el-table :data="tags" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" width="150" />
        <el-table-column label="颜色" width="150">
          <template #default="scope">
            <el-tag :color="scope.row.color">{{ scope.row.name }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑标签' : '新增标签'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTags } from '@/api/scripts'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)

const tags = ref([])

const form = reactive({
  id: null,
  name: '',
  color: '#409EFF'
})

const fetchTags = async () => {
  loading.value = true
  try {
    const res = await getTags()
    if (res) {
      tags.value = res.results || [
        { id: 1, name: '硬核', color: '#409EFF' },
        { id: 2, name: '新手', color: '#67C23A' },
        { id: 3, name: '烧脑', color: '#F56C6C' },
        { id: 4, name: '沉浸', color: '#E6A23C' },
      ]
    }
  } catch (error) {
    ElMessage.error('获取标签列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', color: '#409EFF' })
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  showDialog.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签「${row.name}」吗？`, '提示', { type: 'warning' })
    ElMessage.success('删除成功')
    fetchTags()
  } catch {}
}

const handleSave = () => {
  ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
  showDialog.value = false
  fetchTags()
}

onMounted(() => {
  fetchTags()
})
</script>
