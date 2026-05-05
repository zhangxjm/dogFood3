<template>
  <div class="seat-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>座位管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加座位
          </el-button>
        </div>
      </template>
      
      <el-table :data="seats" style="width: 100%" v-loading="loading">
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="area" label="区域" width="100" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'VIP' ? 'warning' : 'info'">
              {{ scope.row.type === 'VIP' ? 'VIP座位' : '普通座位' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '可用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑座位' : '添加座位'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="座位号" prop="seatNumber">
          <el-input v-model="form.seatNumber" placeholder="请输入座位号" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="form.floor" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="区域" prop="area">
          <el-input v-model="form.area" placeholder="请输入区域" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="普通座位" value="NORMAL" />
            <el-option label="VIP座位" value="VIP" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { seatApi } from '@/api/seat'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const seats = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  seatNumber: '',
  floor: 1,
  area: '',
  type: 'NORMAL',
  description: ''
})

const rules = {
  seatNumber: [
    { required: true, message: '请输入座位号', trigger: 'blur' }
  ],
  floor: [
    { required: true, message: '请选择楼层', trigger: 'blur' }
  ],
  area: [
    { required: true, message: '请输入区域', trigger: 'blur' }
  ]
}

const loadSeats = async () => {
  loading.value = true
  try {
    const res = await seatApi.getAllSeats()
    if (res.data.code === 200) {
      seats.value = res.data.data
    }
  } catch (error) {
    console.error('加载座位失败:', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = null
  form.seatNumber = ''
  form.floor = 1
  form.area = ''
  form.type = 'NORMAL'
  form.description = ''
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.seatNumber = row.seatNumber
  form.floor = row.floor
  form.area = row.area
  form.type = row.type
  form.description = row.description
  dialogVisible.value = true
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      `确定要${newStatus === 1 ? '启用' : '禁用'}该座位吗？`,
      '提示',
      { type: 'warning' }
    )
    const res = await seatApi.updateStatus(row.id, newStatus)
    if (res.data.code === 200) {
      ElMessage.success('操作成功')
      loadSeats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该座位吗？', '提示', { type: 'warning' })
    const res = await seatApi.deleteSeat(row.id)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      loadSeats()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (isEdit.value) {
          res = await seatApi.updateSeat(form.id, form)
        } else {
          res = await seatApi.createSeat(form)
        }
        if (res.data.code === 200) {
          ElMessage.success(isEdit.value ? '编辑成功' : '添加成功')
          dialogVisible.value = false
          loadSeats()
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

onMounted(() => {
  loadSeats()
})
</script>

<style lang="scss" scoped>
.seat-management {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
