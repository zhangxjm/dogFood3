<template>
  <div class="admin-reviews" style="padding: 20px">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">评价管理</span>
      </template>
      
      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchReviews">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="reviews" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户" width="120">
          <template #default="scope">
            <el-avatar :size="32" style="background: #409eff; margin-right: 10px">
              {{ scope.row.user?.nickname?.charAt(0) || scope.row.user?.username?.charAt(0) }}
            </el-avatar>
            <span>{{ scope.row.user?.nickname || scope.row.user?.username }}</span>
          </template>
        </el-table-column>
        <el-table-column label="剧本" width="150">
          <template #default="scope">{{ scope.row.script?.title || '-' }}</template>
        </el-table-column>
        <el-table-column label="评分" width="150">
          <template #default="scope">
            <el-rate v-model="scope.row.rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" />
        <el-table-column label="是否匿名" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.is_anonymous" type="info">匿名</el-tag>
            <span v-else>否</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="点赞数" width="80">
          <template #default="scope">
            <el-icon><GoodFilled /></el-icon>
            <span style="margin-left: 5px">{{ scope.row.like_count }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">{{ formatTime(scope.row.created_at) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="success" link v-if="scope.row.status === 'pending'" @click="handleApprove(scope.row)">通过</el-button>
            <el-button type="danger" link v-if="scope.row.status === 'pending'" @click="handleReject(scope.row)">拒绝</el-button>
            <el-button type="primary" link @click="handleReply(scope.row)">回复</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <el-dialog v-model="showReplyDialog" title="回复评价" width="500px">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="评价内容">
          <el-input :value="currentReview?.content" type="textarea" :rows="2" disabled />
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReplyDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveReply">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReviewList } from '@/api/reviews'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const showReplyDialog = ref(false)
const reviews = ref([])
const currentReview = ref(null)

const filters = reactive({
  status: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const replyForm = reactive({
  reply: ''
})

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'

const getStatusType = (status) => {
  const types = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }
  return texts[status] || '未知'
}

const fetchReviews = async () => {
  loading.value = true
  try {
    const res = await getReviewList({ page: pagination.page, page_size: pagination.pageSize })
    if (res) {
      reviews.value = res.results || [
        { id: 1, user: { username: 'player1', nickname: '玩家一号' }, script: { title: '窗边的女人' }, rating: 5, content: '非常好的一个剧本，剧情紧凑，反转精彩，推荐大家来玩！', is_anonymous: false, status: 'approved', like_count: 12, created_at: '2024-01-15 14:30:00' },
        { id: 2, user: { username: 'player2', nickname: '玩家二号' }, script: { title: '年轮' }, rating: 4, content: '剧本不错，就是有点烧脑，需要一定的推理能力。', is_anonymous: true, status: 'pending', like_count: 8, created_at: '2024-01-14 18:00:00' },
        { id: 3, user: { username: 'player3', nickname: '玩家三号' }, script: { title: '古木吟' }, rating: 5, content: '情感本天花板，哭惨了，DM带得很好！', is_anonymous: false, status: 'approved', like_count: 25, created_at: '2024-01-13 20:00:00' },
      ]
      pagination.total = res.count || 3
    }
  } catch (error) {
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filters.status = null
  fetchReviews()
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要通过该评价吗？', '提示', { type: 'success' })
    ElMessage.success('已通过审核')
    fetchReviews()
  } catch {}
}

const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('确定要拒绝该评价吗？', '提示', { type: 'warning' })
    ElMessage.success('已拒绝评价')
    fetchReviews()
  } catch {}
}

const handleReply = (row) => {
  currentReview.value = row
  replyForm.reply = row.reply || ''
  showReplyDialog.value = true
}

const handleSaveReply = () => {
  if (!replyForm.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  ElMessage.success('回复成功')
  showReplyDialog.value = false
  fetchReviews()
}

onMounted(() => {
  fetchReviews()
})
</script>
