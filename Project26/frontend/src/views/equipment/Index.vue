<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">装备租赁</h1>
      </div>
      
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索装备名称" clearable @keyup.enter="search" style="width: 300px;" />
        <el-select v-model="category" placeholder="分类筛选" clearable @change="search">
          <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
        </el-select>
        <el-button type="primary" @click="search">搜索</el-button>
      </div>
      
      <div v-if="equipmentList.length === 0 && !loading" class="empty-state">
        <el-icon :size="60"><Box /></el-icon>
        <p>暂无装备数据</p>
      </div>
      
      <div v-else class="card-list">
        <el-card v-for="item in equipmentList" :key="item.id" class="campsite-card" :body-style="{ padding: 0 }">
          <div class="campsite-image">
            <img v-if="item.image" :src="item.image" :alt="item.name" />
            <el-icon v-else :size="48"><Picture /></el-icon>
          </div>
          <div class="campsite-info">
            <h3 class="campsite-name">{{ item.name }}</h3>
            <el-tag size="small" type="info">{{ item.category }}</el-tag>
            <p class="mt-10" style="color: #606266; font-size: 13px;">{{ item.description || '暂无描述' }}</p>
            <div class="campsite-footer mt-10">
              <div class="campsite-price">
                ¥{{ item.price_per_day }}<span>/天</span>
              </div>
              <div style="font-size: 13px; color: #909399;">
                库存: {{ item.available_quantity }}/{{ item.stock }}
              </div>
            </div>
            <el-button
              type="primary"
              size="small"
              :disabled="item.available_quantity === 0"
              style="width: 100%; margin-top: 10px;"
              @click="addToCart(item)"
            >
              {{ item.available_quantity > 0 ? '加入租赁' : '暂无库存' }}
            </el-button>
          </div>
        </el-card>
      </div>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="perPage"
          :page-sizes="[12, 24, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchEquipment"
          @current-change="fetchEquipment"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/api'
import Header from '@/components/Header.vue'
import { Box, Picture } from '@element-plus/icons-vue'

const equipmentList = ref([])
const categories = ref([])
const keyword = ref('')
const category = ref('')
const page = ref(1)
const perPage = ref(12)
const total = ref(0)
const loading = ref(false)

const fetchEquipment = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (category.value) params.category = category.value
    
    const res = await api.equipment.getList(params)
    if (res.success) {
      equipmentList.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await api.equipment.getCategories()
    if (res.success) {
      categories.value = res.data
    }
  } catch (e) {
    categories.value = []
  }
}

const search = () => {
  page.value = 1
  fetchEquipment()
}

const addToCart = (item) => {
  ElMessage.info('请在预订营地时一并选择租赁装备')
}

onMounted(() => {
  fetchEquipment()
  fetchCategories()
})
</script>
