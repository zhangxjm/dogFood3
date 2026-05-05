<template>
  <div class="statistics-container">
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon sales">
              <el-icon :size="24"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ todayStatistics.totalSales || 0 }}</div>
              <div class="stat-label">今日销售额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon order">
              <el-icon :size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ todayStatistics.orderCount || 0 }}</div>
              <div class="stat-label">今日订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon member">
              <el-icon :size="24"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ todayStatistics.memberOrderCount || 0 }}</div>
              <div class="stat-label">会员订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon cash">
              <el-icon :size="24"><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ todayStatistics.cashOrderCount || 0 }}</div>
              <div class="stat-label">散客订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>销售趋势</span>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                @change="handleDateRangeChange"
              />
            </div>
          </template>
          <el-table :data="salesTrendData" style="width: 100%">
            <el-table-column prop="date" label="日期" width="150"></el-table-column>
            <el-table-column prop="sales" label="销售额" width="150">
              <template #default="scope">
                <span class="sales-amount">¥{{ scope.row.sales }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="orderCount" label="订单数"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>商品销量排行</span>
              <el-date-picker
                v-model="productDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                @change="handleProductDateRangeChange"
              />
            </div>
          </template>
          <el-table :data="productSalesData" style="width: 100%">
            <el-table-column type="index" label="排名" width="60"></el-table-column>
            <el-table-column prop="productName" label="商品名称"></el-table-column>
            <el-table-column prop="quantity" label="销量" width="100"></el-table-column>
            <el-table-column prop="amount" label="销售额" width="120">
              <template #default="scope">
                <span class="sales-amount">¥{{ scope.row.amount }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStatisticsToday, getStatisticsRange, getProductStatistics } from '@/api'

const todayStatistics = ref({
  totalSales: 0,
  orderCount: 0,
  memberOrderCount: 0,
  cashOrderCount: 0
})

const dateRange = ref([])
const productDateRange = ref([])
const salesTrendData = ref([])
const productSalesData = ref([])

const loadTodayStatistics = async () => {
  try {
    const res = await getStatisticsToday()
    todayStatistics.value = res.data || {}
  } catch (error) {
    console.error('加载今日统计失败:', error)
  }
}

const handleDateRangeChange = async (val) => {
  if (val && val.length === 2) {
    try {
      const res = await getStatisticsRange(val[0], val[1])
      const dailySales = res.data?.dailySales || {}
      salesTrendData.value = Object.entries(dailySales).map(([date, sales]) => ({
        date,
        sales,
        orderCount: 0
      })).sort((a, b) => a.date.localeCompare(b.date))
    } catch (error) {
      console.error('加载销售趋势失败:', error)
    }
  }
}

const handleProductDateRangeChange = async (val) => {
  if (val && val.length === 2) {
    try {
      const res = await getProductStatistics(val[0], val[1])
      productSalesData.value = res.data || []
    } catch (error) {
      console.error('加载商品销量失败:', error)
    }
  }
}

onMounted(() => {
  loadTodayStatistics()
})
</script>

<style scoped>
.stat-card {
  cursor: pointer;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-icon.sales {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-icon.order {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-icon.member {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-icon.cash {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sales-amount {
  color: #f56c6c;
  font-weight: bold;
}
</style>