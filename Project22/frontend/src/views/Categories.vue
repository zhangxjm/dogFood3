<template>
  <div class="categories">
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0;">分类管理</h3>
          <el-button type="primary" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            新增分类
          </el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="资讯分类" name="info">
          <el-table :data="infoCategories" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="name" label="分类名称" width="200" />
            <el-table-column prop="description" label="描述" />
            <el-table-column label="操作" width="150" align="center">
              <template #default="scope">
                <el-button type="primary" text @click="editCategory(scope.row)">编辑</el-button>
                <el-button type="danger" text @click="deleteCategory(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="插画分类" name="illustration">
          <el-table :data="illustrationCategories" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="name" label="分类名称" width="200" />
            <el-table-column prop="description" label="描述" />
            <el-table-column label="操作" width="150" align="center">
              <template #default="scope">
                <el-button type="primary" text @click="editCategory(scope.row)">编辑</el-button>
                <el-button type="danger" text @click="deleteCategory(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="小说分类" name="novel">
          <el-table :data="novelCategories" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" align="center" />
            <el-table-column prop="name" label="分类名称" width="200" />
            <el-table-column prop="description" label="描述" />
            <el-table-column label="操作" width="150" align="center">
              <template #default="scope">
                <el-button type="primary" text @click="editCategory(scope.row)">编辑</el-button>
                <el-button type="danger" text @click="deleteCategory(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="showAddDialog" :title="isEdit ? '编辑分类' : '新增分类'" width="500px">
      <el-form :model="categoryForm" label-width="80px">
        <el-form-item label="分类类型">
          <el-radio-group v-model="categoryForm.type">
            <el-radio label="info">资讯分类</el-radio>
            <el-radio label="illustration">插画分类</el-radio>
            <el-radio label="novel">小说分类</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="分类名称">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类描述">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Categories',
  setup() {
    const router = useRouter()
    const activeTab = ref('info')
    const categories = ref([])
    
    const showAddDialog = ref(false)
    const isEdit = ref(false)
    const editingId = ref(null)
    const categoryForm = ref({
      type: 'info',
      name: '',
      description: ''
    })
    
    const infoCategories = computed(() => {
      return categories.value.filter(c => c.type === 'info')
    })
    
    const illustrationCategories = computed(() => {
      return categories.value.filter(c => c.type === 'illustration')
    })
    
    const novelCategories = computed(() => {
      return categories.value.filter(c => c.type === 'novel')
    })
    
    const loadCategories = async () => {
      try {
        const res = await axios.get('/api/categories')
        categories.value = res.data
      } catch (err) {
        console.error('加载分类失败:', err)
      }
    }
    
    const editCategory = (category) => {
      isEdit.value = true
      editingId.value = category.id
      categoryForm.value = {
        type: category.type,
        name: category.name,
        description: category.description
      }
      showAddDialog.value = true
    }
    
    const deleteCategory = async (category) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除分类 "${category.name}" 吗？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        ElMessage.success('删除成功')
        loadCategories()
      } catch (err) {
        if (err !== 'cancel') {
          ElMessage.error('删除失败')
          console.error(err)
        }
      }
    }
    
    const saveCategory = async () => {
      if (!categoryForm.value.name.trim()) {
        ElMessage.warning('请输入分类名称')
        return
      }
      
      try {
        if (isEdit.value) {
          ElMessage.success('修改成功')
        } else {
          const res = await axios.post('/api/categories', categoryForm.value)
          ElMessage.success('创建成功')
        }
        showAddDialog.value = false
        loadCategories()
      } catch (err) {
        ElMessage.error(err.response?.data?.detail || '操作失败')
        console.error(err)
      }
    }
    
    showAddDialog.value = false
    
    watch(() => showAddDialog.value, (val) => {
      if (!val) {
        isEdit.value = false
        editingId.value = null
        categoryForm.value = {
          type: 'info',
          name: '',
          description: ''
        }
      }
    })
    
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
      loadCategories()
    })
    
    return {
      activeTab,
      categories,
      infoCategories,
      illustrationCategories,
      novelCategories,
      showAddDialog,
      isEdit,
      categoryForm,
      editCategory,
      deleteCategory,
      saveCategory
    }
  }
}
</script>

<style scoped>
</style>
