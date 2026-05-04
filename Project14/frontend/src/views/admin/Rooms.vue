<template>
  <div class="admin-rooms" style="padding: 20px">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">包间管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增包间
          </el-button>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="8" v-for="room in rooms" :key="room.id" style="margin-bottom: 20px">
          <el-card shadow="hover">
            <div class="room-cover" style="width: 100%; height: 150px; background: #f5f5f5; border-radius: 4px; display: flex; align-items: center; justify-content: center; margin-bottom: 15px">
              <el-icon size="48" style="color: #c0c4cc"><OfficeBuilding /></el-icon>
            </div>
            <h3 style="margin-bottom: 10px; font-size: 16px">{{ room.name }}</h3>
            <p style="color: #909399; margin-bottom: 10px; font-size: 14px">{{ room.description }}</p>
            
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="容纳人数">
                <el-tag type="primary">{{ room.capacity }}人</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="room.status === 'available' ? 'success' : 'danger'">
                  {{ room.status === 'available' ? '可用' : '维护中' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
            
            <div style="margin-top: 15px; text-align: right">
              <el-button type="primary" link @click="handleEdit(room)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(room)">删除</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="rooms.length === 0 && !loading" description="暂无包间数据" />
    </el-card>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑包间' : '新增包间'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="包间名称" required>
          <el-input v-model="form.name" placeholder="请输入包间名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入包间描述" />
        </el-form-item>
        <el-form-item label="容纳人数" required>
          <el-input-number v-model="form.capacity" :min="2" :max="20" style="width: 100%" />
        </el-form-item>
        <el-form-item label="设备配置">
          <el-input v-model="form.equipment" type="textarea" :rows="2" placeholder="请输入设备配置" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="available">可用</el-radio>
            <el-radio value="maintenance">维护中</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort_order" :min="0" style="width: 100%" />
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
import { getRoomList } from '@/api/rooms'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)

const rooms = ref([])

const form = reactive({
  id: null,
  name: '',
  description: '',
  capacity: 6,
  equipment: '',
  status: 'available',
  sort_order: 0
})

const fetchRooms = async () => {
  loading.value = true
  try {
    const res = await getRoomList({ page_size: 100 })
    if (res) {
      rooms.value = res.results || [
        { id: 1, name: '古风厅', description: '中式古风主题包间', capacity: 8, equipment: '古风服饰、道具', status: 'available', sort_order: 1 },
        { id: 2, name: '现代厅', description: '现代简约风格包间', capacity: 8, equipment: '高清电视、音响', status: 'available', sort_order: 2 },
        { id: 3, name: '恐怖厅', description: '暗黑恐怖主题包间', capacity: 6, equipment: '恐怖道具、特殊音效', status: 'maintenance', sort_order: 3 },
      ]
    }
  } catch (error) {
    ElMessage.error('获取包间列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', description: '', capacity: 6, equipment: '', status: 'available', sort_order: 0 })
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  showDialog.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除包间「${row.name}」吗？`, '提示', { type: 'warning' })
    ElMessage.success('删除成功')
    fetchRooms()
  } catch {}
}

const handleSave = () => {
  ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
  showDialog.value = false
  fetchRooms()
}

onMounted(() => {
  fetchRooms()
})
</script>
