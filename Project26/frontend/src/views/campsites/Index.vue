<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">营地列表</h1>
        <div class="search-bar" style="margin: 0;">
          <el-input v-model="keyword" placeholder="搜索营地名称或位置" clearable @keyup.enter="search" />
          <el-select v-model="status" placeholder="状态筛选" clearable>
            <el-option label="可用" value="available" />
            <el-option label="维护中" value="maintenance" />
          </el-select>
          <el-button type="primary" @click="search">搜索</el-button>
        </div>
      </div>
      
      <el-empty v-if="loading && campsites.length === 0" description="加载中..." />
      
      <div v-else-if="campsites.length === 0" class="empty-state">
        <el-icon :size="60"><DocumentRemove /></el-icon>
        <p>暂无营地数据</p>
      </div>
      
      <div v-else class="card-list">
        <router-link v-for="item in campsites" :key="item.id" :to="`/campsites/${item.id}`">
          <el-card class="campsite-card" :body-style="{ padding: 0 }">
            <div class="campsite-image">
              <img v-if="item.images && item.images.length > 0" :src="item.images[0]" :alt="item.name" />
              <el-icon v-else :size="48"><Picture /></el-icon>
            </div>
            <div class="campsite-info">
              <h3 class="campsite-name">{{ item.name }}</h3>
              <div class="campsite-location">
                <el-icon><Location /></el-icon>
                {{ item.location }}
              </div>
              <div class="rating">
                <el-rate v-model="item.rating" disabled :max="5" :show-text="false" size="small" />
                <span>{{ item.rating }} ({{ item.review_count }}条评价)</span>
              </div>
              <div class="campsite-footer mt-10">
                <div class="campsite-price">
                  ¥{{ item.price_per_session }}<span>/场</span>
                </div>
                <el-tag v-if="item.status === 'available'" type="success">可预订</el-tag>
                <el-tag v-else type="warning">维护中</el-tag>
              </div>
            </div>
          </el-card>
        </router-link>
      </div>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="perPage"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchCampsites"
          @current-change="fetchCampsites"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'
import Header from '@/components/Header.vue'
import { DocumentRemove, Picture, Location } from '@element-plus/icons-vue'

const campsites = ref([])
const keyword = ref('')
const status = ref('')
const page = ref(1)
const perPage = ref(12)
const total = ref(0)
const loading = ref(false)

const fetchCampsites = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (status.value) params.status = status.value
    
    const res = await api.campsites.getList(params)
    if (res.success) {
      campsites.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchCampsites()
}

onMounted(() => {
  fetchCampsites()
})
</script>
