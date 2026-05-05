<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>房间管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加房间
          </el-button>
        </div>
      </template>

      <el-table :data="rooms" v-loading="loading" stripe>
        <el-table-column prop="roomNumber" label="房间号" />
        <el-table-column prop="type" label="类型">
          <template #default="scope">
            <el-tag :type="roomTypeTagMap[scope.row.type]">
              {{ roomTypeMap[scope.row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="capacity" label="容纳数量" />
        <el-table-column prop="pricePerDay" label="日价格">
          <template #default="scope">
            ¥{{ scope.row.pricePerDay }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="roomStatusTagMap[scope.row.status]">
              {{ roomStatusMap[scope.row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              v-if="scope.row.status !== 'occupied'"
              type="danger"
              link
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑房间' : '添加房间'"
      width="600px"
      @close="resetForm"
    >
      <el-form
        :model="roomForm"
        :rules="rules"
        ref="roomFormRef"
        label-width="100px"
      >
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="roomForm.roomNumber" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="房间类型" prop="type">
          <el-select v-model="roomForm.type" placeholder="请选择房间类型" style="width: 100%">
            <el-option label="标准间" value="standard" />
            <el-option label="高级间" value="premium" />
            <el-option label="豪华间" value="luxury" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间名称" prop="name">
          <el-input v-model="roomForm.name" placeholder="请输入房间名称" />
        </el-form-item>
        <el-form-item label="容纳数量" prop="capacity">
          <el-input-number v-model="roomForm.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="日价格" prop="pricePerDay">
          <el-input-number v-model="roomForm.pricePerDay" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="roomForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="可用" value="available" />
            <el-option label="维护中" value="maintenance" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="roomForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { roomApi } from '../api'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const rooms = ref([])
const roomFormRef = ref(null)

const roomForm = reactive({
  id: null,
  roomNumber: '',
  type: 'standard',
  name: '',
  capacity: 1,
  pricePerDay: 0,
  status: 'available',
  description: ''
})

const roomTypeMap = {
  standard: '标准间',
  premium: '高级间',
  luxury: '豪华间'
}

const roomTypeTagMap = {
  standard: 'info',
  premium: 'primary',
  luxury: 'warning'
}

const roomStatusMap = {
  available: '可用',
  occupied: '已占用',
  maintenance: '维护中'
}

const roomStatusTagMap = {
  available: 'success',
  occupied: 'danger',
  maintenance: 'warning'
}

const rules = {
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  type: [{ required: true, message: '请选择房间类型', trigger: 'change' }],
  pricePerDay: [{ required: true, message: '请输入日价格', trigger: 'blur' }]
}

const fetchRooms = async () => {
  loading.value = true
  try {
    const res = await roomApi.getList()
    rooms.value = res.data
  } catch (error) {
    console.error('Fetch rooms error:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(roomForm, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该房间吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await roomApi.delete(row.id)
      ElMessage.success('删除成功')
      fetchRooms()
    } catch (error) {
      console.error('Delete room error:', error)
    }
  }).catch(() => {})
}

const resetForm = () => {
  Object.assign(roomForm, {
    id: null,
    roomNumber: '',
    type: 'standard',
    name: '',
    capacity: 1,
    pricePerDay: 0,
    status: 'available',
    description: ''
  })
  if (roomFormRef.value) {
    roomFormRef.value.resetFields()
  }
}

const handleSubmit = async () => {
  if (!roomFormRef.value) return
  await roomFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await roomApi.update(roomForm.id, roomForm)
          ElMessage.success('编辑成功')
        } else {
          await roomApi.create(roomForm)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchRooms()
      } catch (error) {
        console.error('Submit room error:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchRooms()
})
</script>
