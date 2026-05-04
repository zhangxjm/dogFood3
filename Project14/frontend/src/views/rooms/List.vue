<template>
  <div class="rooms-list" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">包间列表</span>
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
              <el-descriptions-item label="设备配置">{{ room.equipment }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="room.status === 'available' ? 'success' : 'danger'">
                  {{ room.status === 'available' ? '可用' : '维护中' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="rooms.length === 0 && !loading" description="暂无包间数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRoomList } from '@/api/rooms'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const rooms = ref([])

const fetchRooms = async () => {
  loading.value = true
  try {
    const res = await getRoomList({ page_size: 100 })
    if (res) {
      rooms.value = res.results || []
    }
  } catch (error) {
    ElMessage.error('获取包间列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRooms()
})
</script>
