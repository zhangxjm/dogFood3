<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon size="24"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData?.today?.totalRevenue || 0 }} 元</div>
              <div class="stat-label">今日营收</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData?.today?.orderCount || 0 }} 单</div>
              <div class="stat-label">今日订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon size="24"><Grid /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData?.today?.activeOrderCount || 0 }} / {{ dashboardData?.today?.totalTableCount || 0 }}</div>
              <div class="stat-label">使用中/总球桌</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon size="24"><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData?.today?.totalRecharge || 0 }} 元</div>
              <div class="stat-label">今日充值</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>进行中的订单</span>
              <el-button type="primary" size="small" @click="refreshActiveOrders">
                <el-icon><Refresh /></el-icon> 刷新
              </el-button>
            </div>
          </template>
          <el-table :data="activeOrders" v-loading="loading" style="width: 100%">
            <el-table-column prop="tableNo" label="球桌号" width="100" />
            <el-table-column label="状态" width="100">
              <template #default>
                <el-tag type="danger">使用中</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开台时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column label="已用时" width="120">
              <template #default="{ row }">
                <span class="duration">{{ row.durationDisplay }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="currentAmount" label="当前金额" width="120">
              <template #default="{ row }">
                <span class="amount">¥{{ row.currentAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="会员">
              <template #default="{ row }">
                <span v-if="row.member">{{ row.member.name }} (余额: ¥{{ row.member.balance }})</span>
                <span v-else class="no-member">散客</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="openSettlementDialog(row)">
                  结算
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="activeOrders.length === 0" description="暂无进行中的订单" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>球桌状态</span>
          </template>
          <div class="table-status-grid">
            <div
              v-for="table in allTables"
              :key="table.id"
              class="table-item"
              :class="{ active: table.status === 1 }"
              @click="handleTableClick(table)"
            >
              <div class="table-no">{{ table.tableNo }}</div>
              <div class="table-type">{{ table.type }}</div>
              <div class="table-rate">¥{{ table.hourlyRate }}/小时</div>
              <div class="table-status">
                <el-tag :type="table.status === 0 ? 'success' : 'danger'" size="small">
                  {{ table.status === 0 ? '空闲' : '使用中' }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="openTableDialogVisible"
      title="开台"
      width="500px"
    >
      <el-form :model="openTableForm" label-width="100px">
        <el-form-item label="球桌">
          <el-input :value="selectedTable?.tableNo" disabled />
        </el-form-item>
        <el-form-item label="单价">
          <el-input :value="`¥${selectedTable?.hourlyRate}/小时`" disabled />
        </el-form-item>
        <el-form-item label="会员手机号">
          <el-input
            v-model="openTableForm.memberPhone"
            placeholder="请输入会员手机号（选填）"
            @blur="handleMemberPhoneBlur"
          />
        </el-form-item>
        <el-form-item v-if="selectedMember" label="会员信息">
          <div class="member-info">
            <span>姓名: {{ selectedMember.name }}</span>
            <span>余额: ¥{{ selectedMember.balance }}</span>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="openTableForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="openTableDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleOpenTable">确认开台</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="settlementDialogVisible"
      title="订单结算"
      width="500px"
    >
      <el-descriptions :column="1" border v-if="currentSettlementOrder">
        <el-descriptions-item label="球桌号">{{ currentSettlementOrder.tableNo }}</el-descriptions-item>
        <el-descriptions-item label="开台时间">{{ formatTime(currentSettlementOrder.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="已用时">{{ currentSettlementOrder.durationDisplay }}</el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ currentSettlementOrder.hourlyRate }}/小时</el-descriptions-item>
        <el-descriptions-item label="当前金额">
          <span style="color: #F56C6C; font-size: 18px; font-weight: bold">
            ¥{{ currentSettlementOrder.currentAmount }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentSettlementOrder.member" label="会员">
          {{ currentSettlementOrder.member.name }} (余额: ¥{{ currentSettlementOrder.member.balance }})
        </el-descriptions-item>
      </el-descriptions>
      <el-form :model="settlementForm" label-width="100px" style="margin-top: 20px">
        <el-form-item label="支付方式">
          <el-select v-model="settlementForm.paymentMethod" placeholder="请选择支付方式">
            <el-option label="现金" value="CASH" />
            <el-option label="微信支付" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option
              v-if="currentSettlementOrder?.member"
              label="会员余额"
              value="MEMBER"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="settlementDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSettlement">确认结算</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDashboardStatistics } from '@/api/statistics'
import { getAllTables } from '@/api/table'
import { openTable, settlementOrder } from '@/api/order'
import { getMemberByPhone } from '@/api/member'
import dayjs from 'dayjs'

const loading = ref(false)
const submitting = ref(false)
const dashboardData = ref(null)
const activeOrders = ref([])
const allTables = ref([])

const openTableDialogVisible = ref(false)
const selectedTable = ref(null)
const selectedMember = ref(null)
const openTableForm = reactive({
  memberPhone: '',
  remark: ''
})

const settlementDialogVisible = ref(false)
const currentSettlementOrder = ref(null)
const settlementForm = reactive({
  paymentMethod: 'CASH'
})

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

const fetchDashboardData = async () => {
  loading.value = true
  try {
    const res = await getDashboardStatistics()
    if (res.code === 200) {
      dashboardData.value = res.data
      activeOrders.value = res.data.activeOrders || []
    }
  } catch (error) {
    console.error('获取工作台数据失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchAllTables = async () => {
  try {
    const res = await getAllTables()
    if (res.code === 200) {
      allTables.value = res.data
    }
  } catch (error) {
    console.error('获取球桌列表失败:', error)
  }
}

const refreshActiveOrders = () => {
  fetchDashboardData()
}

const handleTableClick = (table) => {
  if (table.status === 0) {
    selectedTable.value = table
    selectedMember.value = null
    openTableForm.memberPhone = ''
    openTableForm.remark = ''
    openTableDialogVisible.value = true
  } else {
    const activeOrder = activeOrders.value.find(o => o.tableId === table.id)
    if (activeOrder) {
      openSettlementDialog(activeOrder)
    }
  }
}

const handleMemberPhoneBlur = async () => {
  if (openTableForm.memberPhone) {
    try {
      const res = await getMemberByPhone(openTableForm.memberPhone)
      if (res.code === 200 && res.data) {
        selectedMember.value = res.data
      } else {
        selectedMember.value = null
      }
    } catch (error) {
      selectedMember.value = null
    }
  } else {
    selectedMember.value = null
  }
}

const handleOpenTable = async () => {
  if (!selectedTable.value) return
  
  submitting.value = true
  try {
    const data = {
      tableId: selectedTable.value.id,
      memberPhone: openTableForm.memberPhone || null,
      memberId: selectedMember.value?.id || null,
      remark: openTableForm.remark || null
    }
    const res = await openTable(data)
    if (res.code === 200) {
      ElMessage.success('开台成功')
      openTableDialogVisible.value = false
      fetchDashboardData()
      fetchAllTables()
    }
  } catch (error) {
    console.error('开台失败:', error)
  } finally {
    submitting.value = false
  }
}

const openSettlementDialog = (order) => {
  currentSettlementOrder.value = order
  settlementForm.paymentMethod = order.member ? 'MEMBER' : 'CASH'
  settlementDialogVisible.value = true
}

const handleSettlement = async () => {
  if (!currentSettlementOrder.value) return
  
  try {
    await ElMessageBox.confirm(
      `确认结算？金额: ¥${currentSettlementOrder.value.currentAmount}`,
      '结算确认',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    submitting.value = true
    const data = {
      orderId: currentSettlementOrder.value.orderId,
      paymentMethod: settlementForm.paymentMethod,
      memberId: currentSettlementOrder.value.member?.id || null
    }
    const res = await settlementOrder(data)
    if (res.code === 200) {
      ElMessage.success('结算成功')
      settlementDialogVisible.value = false
      fetchDashboardData()
      fetchAllTables()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('结算失败:', error)
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchDashboardData()
  fetchAllTables()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 20px;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
      
      .stat-info {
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
      }
    }
  }
  
  .duration {
    color: #E6A23C;
    font-weight: bold;
  }
  
  .amount {
    color: #F56C6C;
    font-weight: bold;
  }
  
  .no-member {
    color: #909399;
  }
  
  .member-info {
    display: flex;
    gap: 20px;
    color: #606266;
  }
  
  .table-status-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    
    .table-item {
      border: 1px solid #dcdfe6;
      border-radius: 8px;
      padding: 15px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409EFF;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      }
      
      &.active {
        border-color: #F56C6C;
        background-color: #fef0f0;
      }
      
      .table-no {
        font-size: 18px;
        font-weight: bold;
        color: #303133;
      }
      
      .table-type {
        font-size: 12px;
        color: #909399;
        margin: 5px 0;
      }
      
      .table-rate {
        font-size: 14px;
        color: #409EFF;
        margin: 5px 0;
      }
      
      .table-status {
        margin-top: 8px;
      }
    }
  }
}
</style>
