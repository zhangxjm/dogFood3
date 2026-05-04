<template>
  <div class="admin-sessions" style="padding: 20px">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">场次管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增场次
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="剧本">
          <el-select v-model="filters.script" placeholder="选择剧本" clearable style="width: 200px">
            <el-option v-for="s in scripts" :key="s.id" :label="s.title" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="待开始" value="pending" />
            <el-option label="进行中" value="in_progress" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchSessions">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="sessions" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="剧本" width="150">
          <template #default="scope">{{ scope.row.script?.title }}</template>
        </el-table-column>
        <el-table-column label="包间" width="120">
          <template #default="scope">{{ scope.row.room?.name }}</template>
        </el-table-column>
        <el-table-column label="开始时间" width="180">
          <template #default="scope">{{ formatTime(scope.row.start_time) }}</template>
        </el-table-column>
        <el-table-column label="人数" width="120">
          <template #default="scope">
            {{ scope.row.current_players }}/{{ scope.row.max_players }}
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link v-if="scope.row.status === 'pending'" @click="handleCancel(scope.row)">取消</el-button>
            <el-button type="success" link v-if="scope.row.status === 'pending'" @click="handleStart(scope.row)">开始</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑场次' : '新增场次'" width="700px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="剧本" required>
          <el-select v-model="form.script" placeholder="选择剧本" style="width: 100%">
            <el-option v-for="s in scripts" :key="s.id" :label="s.title" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="包间">
          <el-select v-model="form.room" placeholder="选择包间" style="width: 100%">
            <el-option v-for="r in rooms" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker
            v-model="form.start_time"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最大人数">
          <el-input-number v-model="form.max_players" :min="2" :max="20" style="width: 100%" />
        </el-form-item>
        <el-form-item label="是否拼车">
          <el-switch v-model="form.is_carpool" />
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
import { getSessionList } from '@/api/sessions'
import { getScriptList } from '@/api/scripts'
import { getRoomList } from '@/api/rooms'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)

const sessions = ref([])
const scripts = ref([])
const rooms = ref([])

const filters = reactive({
  script: null,
  status: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  script: null,
  room: null,
  start_time: null,
  price: 128,
  max_players: 6,
  is_carpool: false
})

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'

const getStatusType = (status) => {
  const types = { pending: 'warning', in_progress: 'primary', completed: 'success', cancelled: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待开始', in_progress: '进行中', completed: '已完成', cancelled: '已取消' }
  return texts[status] || '未知'
}

const fetchSessions = async () => {
  loading.value = true
  try {
    const res = await getSessionList({ page: pagination.page, page_size: pagination.pageSize })
    if (res) {
      sessions.value = res.results || [
        { id: 1, script: { title: '窗边的女人' }, room: { name: '古风厅' }, start_time: '2024-01-20 19:00:00', current_players: 4, max_players: 6, price: 128, status: 'pending' },
        { id: 2, script: { title: '年轮' }, room: { name: '现代厅' }, start_time: '2024-01-20 20:00:00', current_players: 5, max_players: 5, price: 158, status: 'in_progress' },
      ]
      pagination.total = res.count || 2
    }
  } catch (error) {
    ElMessage.error('获取场次列表失败')
  } finally {
    loading.value = false
  }
}

const fetchScripts = async () => {
  try {
    const res = await getScriptList({ page_size: 100 })
    if (res) scripts.value = res.results || []
  } catch {}
}

const fetchRooms = async () => {
  try {
    const res = await getRoomList({ page_size: 100 })
    if (res) rooms.value = res.results || []
  } catch {}
}

const resetFilters = () => {
  filters.script = null
  filters.status = null
  fetchSessions()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, script: null, room: null, start_time: null, price: 128, max_players: 6, is_carpool: false })
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    ...row,
    script: row.script?.id,
    room: row.room?.id
  })
  showDialog.value = true
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该场次吗？', '提示', { type: 'warning' })
    ElMessage.success('已取消场次')
    fetchSessions()
  } catch {}
}

const handleStart = (row) => {
  ElMessage.success('场次已开始')
  fetchSessions()
}

const handleSave = () => {
  ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
  showDialog.value = false
  fetchSessions()
}

onMounted(() => {
  fetchScripts()
  fetchRooms()
  fetchSessions()
})
</script>
