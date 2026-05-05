<template>
  <div class="rooms-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会议室列表</span>
          <el-button type="primary" v-if="userStore.isAdmin" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增会议室
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="名称/位置" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="可用" :value="1" />
            <el-option label="维护中" :value="0" />
            <el-option label="禁用" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="roomList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roomName" label="会议室名称" width="150" />
        <el-table-column prop="location" label="位置" width="150" />
        <el-table-column prop="capacity" label="容纳人数" width="100" />
        <el-table-column prop="equipment" label="设备配置" min-width="200">
          <template #default="{ row }">
            <el-tag v-for="(item, index) in row.equipmentList" :key="index" style="margin-right: 5px; margin-bottom: 5px;">
              {{ item }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="primary" link v-if="userStore.isAdmin" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link v-if="userStore.isAdmin" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="会议室名称" prop="roomName">
          <el-input v-model="form.roomName" placeholder="请输入会议室名称" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="1000" />
        </el-form-item>
        <el-form-item label="设备配置" prop="equipment">
          <el-select v-model="equipmentList" multiple placeholder="请选择设备" style="width: 100%;">
            <el-option label="投影仪" value="投影仪" />
            <el-option label="白板" value="白板" />
            <el-option label="电子白板" value="电子白板" />
            <el-option label="音响系统" value="音响系统" />
            <el-option label="视频会议系统" value="视频会议系统" />
            <el-option label="麦克风" value="麦克风" />
            <el-option label="茶水设备" value="茶水设备" />
            <el-option label="培训桌椅" value="培训桌椅" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="form.id">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">可用</el-radio>
            <el-radio :value="0">维护中</el-radio>
            <el-radio :value="2">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="会议室详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="会议室名称">{{ currentRoom.roomName }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ currentRoom.location }}</el-descriptions-item>
        <el-descriptions-item label="容纳人数">{{ currentRoom.capacity }}人</el-descriptions-item>
        <el-descriptions-item label="设备配置">
          <el-tag v-for="(item, index) in currentRoom.equipmentList" :key="index" style="margin-right: 5px; margin-bottom: 5px;">
            {{ item }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="描述">{{ currentRoom.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRoom.status)">{{ getStatusText(currentRoom.status) }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRooms, addRoom, updateRoom, deleteRoom } from '@/api/room'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)

const roomList = ref([])
const currentRoom = ref({})
const equipmentList = ref([])

const searchForm = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  roomName: '',
  location: '',
  capacity: 10,
  equipment: '',
  description: '',
  status: 1
})

const rules = {
  roomName: [{ required: true, message: '请输入会议室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const dialogTitle = computed(() => form.id ? '编辑会议室' : '新增会议室')

watch(equipmentList, (newVal) => {
  form.equipment = newVal.join(',')
})

function getStatusType(status) {
  const map = { 1: 'success', 0: 'warning', 2: 'danger' }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { 1: '可用', 0: '维护中', 2: '禁用' }
  return map[status] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.current,
      pageSize: pagination.size,
      keyword: searchForm.keyword || undefined,
      status: searchForm.status
    }
    const res = await getRooms(params)
    roomList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载会议室列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.status = null
  handleSearch()
}

function handleAdd() {
  form.id = null
  form.roomName = ''
  form.location = ''
  form.capacity = 10
  form.equipment = ''
  form.description = ''
  form.status = 1
  equipmentList.value = []
  dialogVisible.value = true
}

function handleEdit(row) {
  form.id = row.id
  form.roomName = row.roomName
  form.location = row.location
  form.capacity = row.capacity
  form.equipment = row.equipment || ''
  form.description = row.description || ''
  form.status = row.status
  equipmentList.value = row.equipmentList || []
  dialogVisible.value = true
}

function handleView(row) {
  currentRoom.value = row
  detailVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该会议室吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteRoom(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (form.id) {
      await updateRoom(form.id, form)
    } else {
      await addRoom(form)
    }
    ElMessage.success(form.id ? '更新成功' : '添加成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
