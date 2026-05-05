<template>
  <div class="consumptions-page">
    <div class="page-header">
      <h2>消费记录</h2>
    </div>

    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="支付方式">
          <el-select v-model="searchForm.payment_method" placeholder="全部" clearable style="width: 120px">
            <el-option label="现金" value="cash" />
            <el-option label="微信" value="wechat" />
            <el-option label="支付宝" value="alipay" />
            <el-option label="会员卡" value="member" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="客户姓名/电话" 
            clearable 
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchConsumptions">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card>
      <el-table :data="consumptions" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="客户信息" width="180">
          <template #default="{ row }">
            <div>
              <div style="font-weight: 500">{{ row.customer_name }}</div>
              <div style="font-size: 12px; color: #909399">{{ row.customer_phone }}</div>
              <el-tag v-if="row.member_name" type="success" size="small" style="margin-top: 4px">
                会员: {{ row.member_name }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="服务信息" min-width="150">
          <template #default="{ row }">
            <div>
              <div>{{ row.service_name }}</div>
              <div style="font-size: 12px; color: #909399">
                技师: {{ row.technician_name }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额信息" width="200">
          <template #default="{ row }">
            <div>
              <div style="color: #F56C6C; font-weight: 500">
                实收: ¥{{ row.actual_amount?.toFixed(2) }}
              </div>
              <div style="font-size: 12px; color: #909399; margin-top: 4px">
                原价: ¥{{ row.price?.toFixed(2) }}
                <span v-if="row.discount_amount && row.discount_amount > 0" style="margin-left: 10px; color: #E6A23C">
                  优惠: ¥{{ row.discount_amount?.toFixed(2) }}
                </span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="80">
          <template #default="{ row }">
            <el-tag :type="getPaymentType(row.payment_method)" size="small">
              {{ getPaymentText(row.payment_method) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="consumption_time" label="消费时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.consumption_time) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog 
      v-model="detailDialogVisible" 
      title="消费详情" 
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentConsumption">
        <el-descriptions-item label="客户姓名">{{ currentConsumption.customer_name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentConsumption.customer_phone }}</el-descriptions-item>
        <el-descriptions-item label="会员信息">
          <el-tag v-if="currentConsumption.member_name" type="success">
            {{ currentConsumption.member_name }} ({{ currentConsumption.member_level }})
          </el-tag>
          <span v-else>非会员</span>
        </el-descriptions-item>
        <el-descriptions-item label="服务技师">{{ currentConsumption.technician_name }}</el-descriptions-item>
        <el-descriptions-item label="服务项目" :span="2">{{ currentConsumption.service_name }}</el-descriptions-item>
        <el-descriptions-item label="原价">¥{{ currentConsumption.price?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">
          <span :style="{ color: currentConsumption.discount_amount > 0 ? '#E6A23C' : '#909399' }">
            ¥{{ (currentConsumption.discount_amount || 0).toFixed(2) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="实收金额">
          <span style="color: #F56C6C; font-weight: bold">¥{{ currentConsumption.actual_amount?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          <el-tag :type="getPaymentType(currentConsumption.payment_method)">
            {{ getPaymentText(currentConsumption.payment_method) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="积分抵扣">
          <span v-if="currentConsumption.points_used > 0" style="color: #409EFF">
            {{ currentConsumption.points_used }} 积分
          </span>
          <span v-else>无</span>
        </el-descriptions-item>
        <el-descriptions-item label="赠送积分">
          <span v-if="currentConsumption.points_earned > 0" style="color: #67C23A">
            +{{ currentConsumption.points_earned }} 积分
          </span>
          <span v-else>无</span>
        </el-descriptions-item>
        <el-descriptions-item label="消费时间" :span="2">
          {{ formatTime(currentConsumption.consumption_time) }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentConsumption.notes || '无' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { consumptionApi } from '@/api'
import dayjs from 'dayjs'

const loading = ref(false)
const consumptions = ref([])
const detailDialogVisible = ref(false)
const currentConsumption = ref(null)

const searchForm = reactive({
  payment_method: '',
  dateRange: [],
  keyword: ''
})

const getPaymentText = (method) => {
  const map = {
    cash: '现金',
    wechat: '微信',
    alipay: '支付宝',
    member: '会员卡',
    other: '其他'
  }
  return map[method] || method
}

const getPaymentType = (method) => {
  const map = {
    cash: 'info',
    wechat: 'primary',
    alipay: 'success',
    member: 'warning',
    other: 'danger'
  }
  return map[method] || 'info'
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const fetchConsumptions = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.payment_method) params.payment_method = searchForm.payment_method
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.start_date = dayjs(searchForm.dateRange[0]).format('YYYY-MM-DD')
      params.end_date = dayjs(searchForm.dateRange[1]).format('YYYY-MM-DD')
    }
    
    const res = await consumptionApi.getAll(params)
    consumptions.value = res.data
  } catch (error) {
    console.error('获取消费记录失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.payment_method = ''
  searchForm.dateRange = []
  searchForm.keyword = ''
  fetchConsumptions()
}

const handleView = async (row) => {
  try {
    const res = await consumptionApi.getById(row.id)
    currentConsumption.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取消费详情失败:', error)
  }
}

onMounted(() => {
  fetchConsumptions()
})
</script>

<style scoped>
.consumptions-page {
  width: 100%;
}
</style>
