<template>
  <div class="host-properties">
    <div class="page-header">
      <h1>我的房源</h1>
      <el-button type="primary" @click="router.push('/host/properties/new')">
        <el-icon><Plus /></el-icon>
        发布新房源
      </el-button>
    </div>
    
    <div class="properties-list" v-loading="loading">
      <el-table :data="properties" style="width: 100%" v-if="properties.length">
        <el-table-column label="房源图片" width="120">
          <template #default="scope">
            <el-image
              :src="scope.row.main_image || 'https://picsum.photos/100/75'"
              fit="cover"
              class="table-image"
            />
          </template>
        </el-table-column>
        
        <el-table-column label="房源标题" min-width="200">
          <template #default="scope">
            <div class="property-title-cell" @click="goToDetail(scope.row.id)">
              {{ scope.row.title }}
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="城市" width="100">
          <template #default="scope">
            {{ scope.row.city }}
          </template>
        </el-table-column>
        
        <el-table-column label="房型" width="100">
          <template #default="scope">
            {{ scope.row.property_type }}
          </template>
        </el-table-column>
        
        <el-table-column label="价格" width="120">
          <template #default="scope">
            <span class="price">¥{{ scope.row.price_per_night }}</span>/晚
          </template>
        </el-table-column>
        
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.is_active ? 'success' : 'info'">
              {{ scope.row.is_active ? '上架中' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="editProperty(scope.row.id)">
              编辑
            </el-button>
            <el-button type="danger" link @click="deleteProperty(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && properties.length === 0" description="暂无房源，点击上方按钮发布新房源" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import hostApi from '../../api/host'

const router = useRouter()

const loading = ref(false)
const properties = ref([])

const fetchProperties = async () => {
  loading.value = true
  try {
    const response = await hostApi.getProperties()
    properties.value = response.data.properties
  } catch (error) {
    console.error('获取房源列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/properties/${id}`)
}

const editProperty = (id) => {
  router.push(`/host/properties/${id}/edit`)
}

const deleteProperty = async (property) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除房源"${property.title}"吗？`,
      '删除房源',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await hostApi.deleteProperty(property.id)
    ElMessage.success('删除成功')
    fetchProperties()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除房源失败:', error)
    }
  }
}

onMounted(() => {
  fetchProperties()
})
</script>

<style scoped>
.host-properties {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.table-image {
  width: 80px;
  height: 60px;
  border-radius: 4px;
}

.property-title-cell {
  cursor: pointer;
  color: #409eff;
  
  &:hover {
    text-decoration: underline;
  }
}

.price {
  font-weight: 600;
  color: #409eff;
}
</style>
