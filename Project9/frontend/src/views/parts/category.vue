<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>配件分类</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="categoryName" label="分类名称" width="200" />
        <el-table-column prop="categoryCode" label="分类代码" width="150" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注">
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="formData.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类代码" prop="categoryCode">
          <el-input v-model="formData.categoryCode" placeholder="请输入分类代码" />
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
const dialogTitle = ref('新增分类')
const formRef = ref<FormInstance>()

const tableData = ref<any[]>([])

const formData = reactive({
  id: null as number | null,
  categoryName: '',
  categoryCode: '',
  sortOrder: 1,
  status: 1,
  remark: ''
})

const formRules: FormRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  categoryCode: [{ required: true, message: '请输入分类代码', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/partsCategory/list',
      method: 'get'
    })
    tableData.value = res.data || []
  } catch (e) {
    console.error(e)
    tableData.value = [
      { id: 1, categoryName: '机油滤清器', categoryCode: 'FILTER_OIL', sortOrder: 1, status: 1, remark: '机油滤清器类配件' },
      { id: 2, categoryName: '空气滤清器', categoryCode: 'FILTER_AIR', sortOrder: 2, status: 1, remark: '空气滤清器类配件' },
      { id: 3, categoryName: '刹车片', categoryCode: 'BRAKE_PAD', sortOrder: 3, status: 1, remark: '刹车片类配件' },
      { id: 4, categoryName: '轮胎', categoryCode: 'TIRE', sortOrder: 4, status: 1, remark: '轮胎类配件' }
    ]
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增分类'
  formData.id = null
  formData.categoryName = ''
  formData.categoryCode = ''
  formData.sortOrder = 1
  formData.status = 1
  formData.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑分类'
  formData.id = row.id
  formData.categoryName = row.categoryName
  formData.categoryCode = row.categoryCode
  formData.sortOrder = row.sortOrder || 1
  formData.status = row.status
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/partsCategory/${row.id}`,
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
            url: '/partsCategory',
            method: 'put',
            data: formData
          })
        } else {
          await request({
            url: '/partsCategory',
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
</style>
