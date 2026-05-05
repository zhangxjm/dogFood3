<template>
  <el-card>
    <template #header>
      <span>取件记录</span>
    </template>
    
    <el-form :inline="true" :model="searchForm" style="margin-bottom: 20px">
      <el-form-item label="搜索">
        <el-input v-model="searchForm.keyword" placeholder="单号/取件码/姓名" clearable @keyup.enter="loadData" style="width: 250px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="trackingNumber" label="快递单号" width="180" />
      <el-table-column prop="pickupCode" label="取件码" width="120" />
      <el-table-column prop="receiverName" label="收件人" width="100" />
      <el-table-column prop="receiverPhone" label="收件人电话" width="120" />
      <el-table-column prop="pickupPersonName" label="取件人" width="100" />
      <el-table-column prop="pickupPersonPhone" label="取件人电话" width="120" />
      <el-table-column prop="idCardNumber" label="身份证号" width="180">
        <template #default="{ row }">
          {{ row.idCardNumber || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="pickupTime" label="取件时间" width="160">
        <template #default="{ row }">
          {{ row.pickupTime ? formatTime(row.pickupTime) : '-' }}
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="searchForm.pageNum"
      v-model:page-size="searchForm.pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="loadData"
      @current-change="loadData"
      style="margin-top: 20px; justify-content: flex-end"
    />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPickupRecords } from '../api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPickupRecords(searchForm.pageNum, searchForm.pageSize, searchForm.keyword)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.pageNum = 1
  searchForm.keyword = ''
  loadData()
}

onMounted(() => {
  loadData()
})
</script>
