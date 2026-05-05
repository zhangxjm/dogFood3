<template>
  <div class="my-works">
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0;">我的作品</h3>
          <el-button type="primary" @click="$router.push('/publish')">
            <el-icon><Plus /></el-icon>
            发布新作品
          </el-button>
        </div>
      </template>
      
      <el-table :data="works" style="width: 100%">
        <el-table-column prop="title" label="作品标题" min-width="250">
          <template #default="scope">
            <div style="display: flex; align-items: center;">
              <div style="width: 60px; height: 45px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 4px; margin-right: 10px;"></div>
              <div>
                <div style="font-weight: bold;">{{ scope.row.title }}</div>
                <div style="font-size: 12px; color: #909399;">
                  {{ scope.row.type === 'illustration' ? '插画' : '小说' }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="views" label="浏览" width="100" align="center" />
        <el-table-column prop="likes_count" label="点赞" width="100" align="center" />
        <el-table-column prop="comments_count" label="评论" width="100" align="center" />
        <el-table-column prop="is_reviewed" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.is_reviewed ? 'success' : 'warning'">
              {{ scope.row.is_reviewed ? '已通过' : '审核中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="180" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <el-button type="primary" text @click="$router.push(`/work/${scope.row.id}`)">
              查看
            </el-button>
            <el-button type="primary" text @click="editWork(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" text @click="deleteWork(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="works.length === 0" description="暂无作品，快去发布一个吧！" />
    </el-card>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑作品" width="600px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="作品标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="作品简介">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="作品内容">
          <el-input v-model="editForm.content" type="textarea" :rows="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'MyWorks',
  setup() {
    const works = ref([])
    const showEditDialog = ref(false)
    const editingWork = ref(null)
    const editForm = reactive({
      title: '',
      description: '',
      content: '',
      type: '',
      category_id: null,
      cover: ''
    })
    
    const currentUser = ref(null)
    
    const formatDate = (date) => {
      return new Date(date).toLocaleString()
    }
    
    const loadWorks = async () => {
      if (!currentUser.value) return
      try {
        const res = await axios.get(`/api/users/${currentUser.value.id}/works`)
        works.value = res.data
      } catch (err) {
        console.error('加载作品失败:', err)
      }
    }
    
    const editWork = (work) => {
      editingWork.value = work
      editForm.title = work.title
      editForm.description = work.description
      editForm.content = work.content
      editForm.type = work.type
      editForm.category_id = work.category_id
      editForm.cover = work.cover
      showEditDialog.value = true
    }
    
    const saveEdit = async () => {
      if (!editingWork.value || !currentUser.value) return
      try {
        await axios.put(`/api/works/${editingWork.value.id}`, editForm, {
          params: { user_id: currentUser.value.id }
        })
        ElMessage.success('保存成功')
        showEditDialog.value = false
        loadWorks()
      } catch (err) {
        ElMessage.error('保存失败')
        console.error(err)
      }
    }
    
    const deleteWork = async (work) => {
      if (!currentUser.value) return
      try {
        await ElMessageBox.confirm('确定要删除这个作品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await axios.delete(`/api/works/${work.id}`, {
          params: { user_id: currentUser.value.id }
        })
        
        ElMessage.success('删除成功')
        loadWorks()
      } catch (err) {
        if (err !== 'cancel') {
          ElMessage.error('删除失败')
          console.error(err)
        }
      }
    }
    
    onMounted(() => {
      const user = localStorage.getItem('currentUser')
      if (user) {
        currentUser.value = JSON.parse(user)
        loadWorks()
      }
    })
    
    return {
      works,
      showEditDialog,
      editForm,
      formatDate,
      editWork,
      saveEdit,
      deleteWork
    }
  }
}
</script>

<style scoped>
</style>
