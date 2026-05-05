<template>
  <div class="admin-review">
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; gap: 20px;">
          <el-radio-group v-model="activeTab">
            <el-radio-button value="works">待审核作品</el-radio-button>
            <el-radio-button value="news">待审核资讯</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <!-- 作品审核 -->
      <div v-if="activeTab === 'works'">
        <el-table :data="pendingWorks" style="width: 100%">
          <el-table-column prop="title" label="作品标题" min-width="250">
            <template #default="scope">
              <div style="display: flex; align-items: center;">
                <div style="width: 60px; height: 45px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 4px; margin-right: 10px;"></div>
                <div>
                  <div style="font-weight: bold;">{{ scope.row.title }}</div>
                  <div style="font-size: 12px; color: #909399;">
                    {{ scope.row.type === 'illustration' ? '插画' : '小说' }} | 作者ID: {{ scope.row.author_id }}
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="作品简介" min-width="300">
            <template #default="scope">
              <div style="display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">
                {{ scope.row.description }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="created_at" label="提交时间" width="180" align="center">
            <template #default="scope">
              {{ formatDate(scope.row.created_at) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="scope">
              <el-button type="primary" text @click="viewWork(scope.row)">查看</el-button>
              <el-button type="success" text @click="reviewWork(scope.row, true)">通过</el-button>
              <el-button type="danger" text @click="reviewWork(scope.row, false)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="pendingWorks.length === 0" description="暂无待审核作品" />
      </div>
      
      <!-- 资讯审核 -->
      <div v-else>
        <el-table :data="pendingNews" style="width: 100%">
          <el-table-column prop="title" label="资讯标题" min-width="250">
            <template #default="scope">
              <div style="display: flex; align-items: center;">
                <div style="width: 60px; height: 45px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 4px; margin-right: 10px;"></div>
                <div>
                  <div style="font-weight: bold;">{{ scope.row.title }}</div>
                  <div style="font-size: 12px; color: #909399;">
                    作者ID: {{ scope.row.author_id }}
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容摘要" min-width="300">
            <template #default="scope">
              <div style="display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">
                {{ scope.row.content }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="created_at" label="提交时间" width="180" align="center">
            <template #default="scope">
              {{ formatDate(scope.row.created_at) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="scope">
              <el-button type="primary" text @click="viewNews(scope.row)">查看</el-button>
              <el-button type="success" text @click="reviewNews(scope.row, true)">通过</el-button>
              <el-button type="danger" text @click="reviewNews(scope.row, false)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="pendingNews.length === 0" description="暂无待审核资讯" />
      </div>
    </el-card>
    
    <!-- 查看详情对话框 -->
    <el-dialog v-model="showDetailDialog" :title="detailTitle" width="800px">
      <div v-if="currentDetail">
        <h3 style="margin: 0 0 15px 0; font-size: 20px;">{{ currentDetail.title }}</h3>
        <div style="margin-bottom: 15px; font-size: 13px; color: #909399;">
          作者ID: {{ currentDetail.author_id }} | 提交时间: {{ formatDate(currentDetail.created_at) }}
        </div>
        <div v-if="currentDetail.description" style="margin-bottom: 15px; padding: 15px; background: #f5f7fa; border-radius: 4px;">
          <div style="font-weight: bold; margin-bottom: 5px;">作品简介:</div>
          <div>{{ currentDetail.description }}</div>
        </div>
        <div style="padding: 15px; background: #fafafa; border-radius: 4px;">
          <div style="font-weight: bold; margin-bottom: 5px;">{{ currentDetail.type ? '作品内容' : '资讯内容' }}:</div>
          <div style="white-space: pre-wrap; line-height: 1.8;">{{ currentDetail.content }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="success" @click="approveCurrent">通过</el-button>
        <el-button type="danger" @click="rejectCurrent">拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'AdminReview',
  setup() {
    const router = useRouter()
    const activeTab = ref('works')
    const pendingWorks = ref([])
    const pendingNews = ref([])
    
    const showDetailDialog = ref(false)
    const currentDetail = ref(null)
    const detailType = ref('')
    
    const detailTitle = () => {
      return detailType.value === 'works' ? '作品详情' : '资讯详情'
    }
    
    const formatDate = (date) => {
      return new Date(date).toLocaleString()
    }
    
    const loadData = async () => {
      try {
        const [worksRes, newsRes] = await Promise.all([
          axios.get('/api/admin/works/pending'),
          axios.get('/api/admin/news/pending')
        ])
        pendingWorks.value = worksRes.data
        pendingNews.value = newsRes.data
      } catch (err) {
        console.error('加载数据失败:', err)
      }
    }
    
    const viewWork = (work) => {
      currentDetail.value = work
      detailType.value = 'works'
      showDetailDialog.value = true
    }
    
    const viewNews = (news) => {
      currentDetail.value = news
      detailType.value = 'news'
      showDetailDialog.value = true
    }
    
    const reviewWork = async (work, approved) => {
      try {
        await ElMessageBox.confirm(
          `确定要${approved ? '通过' : '拒绝'}该作品的审核吗？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: approved ? 'success' : 'warning'
          }
        )
        
        await axios.put(`/api/admin/works/${work.id}/review`, null, {
          params: { approved }
        })
        
        ElMessage.success(`审核${approved ? '通过' : '拒绝'}成功`)
        loadData()
      } catch (err) {
        if (err !== 'cancel') {
          ElMessage.error('操作失败')
          console.error(err)
        }
      }
    }
    
    const reviewNews = async (news, approved) => {
      try {
        await ElMessageBox.confirm(
          `确定要${approved ? '通过' : '拒绝'}该资讯的审核吗？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: approved ? 'success' : 'warning'
          }
        )
        
        await axios.put(`/api/admin/news/${news.id}/review`, null, {
          params: { approved }
        })
        
        ElMessage.success(`审核${approved ? '通过' : '拒绝'}成功`)
        loadData()
      } catch (err) {
        if (err !== 'cancel') {
          ElMessage.error('操作失败')
          console.error(err)
        }
      }
    }
    
    const approveCurrent = () => {
      if (!currentDetail.value) return
      showDetailDialog.value = false
      if (detailType.value === 'works') {
        reviewWork(currentDetail.value, true)
      } else {
        reviewNews(currentDetail.value, true)
      }
    }
    
    const rejectCurrent = () => {
      if (!currentDetail.value) return
      showDetailDialog.value = false
      if (detailType.value === 'works') {
        reviewWork(currentDetail.value, false)
      } else {
        reviewNews(currentDetail.value, false)
      }
    }
    
    onMounted(() => {
      const user = localStorage.getItem('currentUser')
      if (!user) {
        router.push('/')
        return
      }
      const currentUser = JSON.parse(user)
      if (!currentUser.is_admin) {
        ElMessage.warning('您没有管理员权限')
        router.push('/')
        return
      }
      loadData()
    })
    
    return {
      activeTab,
      pendingWorks,
      pendingNews,
      showDetailDialog,
      currentDetail,
      detailType,
      detailTitle,
      formatDate,
      viewWork,
      viewNews,
      reviewWork,
      reviewNews,
      approveCurrent,
      rejectCurrent
    }
  }
}
</script>

<style scoped>
</style>
