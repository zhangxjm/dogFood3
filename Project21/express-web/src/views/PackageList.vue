<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>库存管理</span>
      </div>
    </template>
    
    <el-form :inline="true" :model="searchForm" style="margin-bottom: 20px">
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="loadData">
          <el-option label="待入库" :value="0" />
          <el-option label="在库中" :value="1" />
          <el-option label="已取件" :value="2" />
          <el-option label="已过期" :value="3" />
          <el-option label="已退回" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="搜索">
        <el-input v-model="searchForm.keyword" placeholder="单号/取件码/姓名/电话" clearable @keyup.enter="loadData" style="width: 250px" />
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
      <el-table-column prop="receiverPhone" label="电话" width="120" />
      <el-table-column prop="expressCompany" label="快递公司" width="100" />
      <el-table-column prop="weight" label="重量(kg)" width="100" />
      <el-table-column prop="freight" label="运费" width="100">
        <template #default="{ row }">
          ¥{{ row.freight }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="inTime" label="入库时间" width="160">
        <template #default="{ row }">
          {{ row.inTime ? formatTime(row.inTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="expireTime" label="过期时间" width="160">
        <template #default="{ row }">
          {{ row.expireTime ? formatTime(row.expireTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
          <el-button type="danger" link @click="handleDelete(row)" v-if="row.status !== 2">删除</el-button>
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

  <el-dialog v-model="dialogVisible" title="快递详情" width="600px">
    <el-descriptions :column="2" border v-if="currentPackage">
      <el-descriptions-item label="快递单号">{{ currentPackage.trackingNumber }}</el-descriptions-item>
      <el-descriptions-item label="取件码">{{ currentPackage.pickupCode }}</el-descriptions-item>
      <el-descriptions-item label="快递公司">{{ currentPackage.expressCompany }}</el-descriptions-item>
      <el-descriptions-item label="包裹类型">{{ currentPackage.packageType }}</el-descriptions-item>
      <el-descriptions-item label="重量">{{ currentPackage.weight }} kg</el-descriptions-item>
      <el-descriptions-item label="运费">¥{{ currentPackage.freight }}</el-descriptions-item>
      <el-descriptions-item label="状态" :span="2">
        <el-tag :type="getStatusType(currentPackage.status)">
          {{ getStatusText(currentPackage.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="收件人">{{ currentPackage.receiverName }}</el-descriptions-item>
      <el-descriptions-item label="收件人电话">{{ currentPackage.receiverPhone }}</el-descriptions-item>
      <el-descriptions-item label="收件人地址" :span="2">{{ currentPackage.receiverAddress }}</el-descriptions-item>
      <el-descriptions-item label="寄件人">{{ currentPackage.senderName }}</el-descriptions-item>
      <el-descriptions-item label="寄件人电话">{{ currentPackage.senderPhone }}</el-descriptions-item>
      <el-descriptions-item label="寄件人地址" :span="2">{{ currentPackage.senderAddress }}</el-descriptions-item>
      <el-descriptions-item label="入库时间">{{ currentPackage.inTime ? formatTime(currentPackage.inTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="出库时间">{{ currentPackage.outTime ? formatTime(currentPackage.outTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="过期时间" :span="2">{{ currentPackage.expireTime ? formatTime(currentPackage.expireTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="备注" :span="2">{{ currentPackage.remark || '-' }}</el-descriptions-item>
    </el-descriptions>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPackagePage, getPackageById, deletePackage } from '../api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const currentPackage = ref(null)

const searchForm = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null,
  keyword: ''
})

const statusMap = {
  0: { text: '待入库', type: 'warning' },
  1: { text: '在库中', type: 'success' },
  2: { text: '已取件', type: 'primary' },
  3: { text: '已过期', type: 'danger' },
  4: { text: '已退回', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPackagePage(searchForm.pageNum, searchForm.pageSize, searchForm.status, searchForm.keyword)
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
  searchForm.status = null
  searchForm.keyword = ''
  loadData()
}

const viewDetail = async (row) => {
  try {
    const res = await getPackageById(row.id)
    currentPackage.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该快递吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePackage(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>
