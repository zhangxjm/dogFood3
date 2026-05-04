<template>
  <div class="admin-dashboard" style="padding: 20px">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="总用户数" :value="128" suffix="人">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="剧本数量" :value="24" suffix="个">
            <template #prefix>
              <el-icon><Document /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="预约单数" :value="856" suffix="单">
            <template #prefix>
              <el-icon><Tickets /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="总收入" :value="102456" prefix="¥">
            <template #prefix>
              <el-icon><Wallet /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>最近预约</span>
          </template>
          <el-table :data="recentBookings" style="width: 100%">
            <el-table-column prop="booking_no" label="预约编号" width="180" />
            <el-table-column label="剧本">
              <template #default="scope">
                {{ scope.row.script?.title || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="player_count" label="人数" width="80" />
            <el-table-column label="金额" width="100">
              <template #default="scope">
                <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.total_price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.created_at) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>热门剧本 TOP 5</span>
          </template>
          <el-table :data="hotScripts" style="width: 100%">
            <el-table-column prop="rank" label="排名" width="60" align="center">
              <template #default="scope">
                <el-tag v-if="scope.$index === 0" type="danger">#1</el-tag>
                <el-tag v-else-if="scope.$index === 1" type="warning">#2</el-tag>
                <el-tag v-else-if="scope.$index === 2" type="success">#3</el-tag>
                <span v-else>#{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="剧本名称" />
            <el-table-column label="游玩次数" width="100" align="center">
              <template #default="scope">
                <span style="color: #409eff; font-weight: bold">{{ scope.row.play_count }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import dayjs from 'dayjs'

const recentBookings = ref([])
const hotScripts = ref([])

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const types = { pending: 'warning', confirmed: 'primary', paid: 'success', completed: 'success', cancelled: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待确认', confirmed: '已确认', paid: '已支付', completed: '已完成', cancelled: '已取消' }
  return texts[status] || '未知'
}

onMounted(() => {
  recentBookings.value = [
    { booking_no: 'BK202401150001', script: { title: '窗边的女人' }, player_count: 6, total_price: 768, status: 'paid', created_at: '2024-01-15 14:30:00' },
    { booking_no: 'BK202401150002', script: { title: '年轮' }, player_count: 5, total_price: 790, status: 'confirmed', created_at: '2024-01-15 13:00:00' },
    { booking_no: 'BK202401140001', script: { title: '古木吟' }, player_count: 6, total_price: 828, status: 'completed', created_at: '2024-01-14 20:00:00' },
    { booking_no: 'BK202401140002', script: { title: '一点半' }, player_count: 6, total_price: 888, status: 'pending', created_at: '2024-01-14 16:30:00' },
  ]
  
  hotScripts.value = [
    { title: '窗边的女人', play_count: 320 },
    { title: '年轮', play_count: 285 },
    { title: '古木吟', play_count: 256 },
    { title: '一点半', play_count: 198 },
    { title: '搞钱', play_count: 156 },
  ]
})
</script>
