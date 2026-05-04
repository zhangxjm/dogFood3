<template>
  <div class="admin-page">
    <div class="page-header">
      <h1>管理后台</h1>
      <p>管理贺卡分类和模板</p>
    </div>

    <el-tabs v-model="activeTab" class="admin-tabs">
      <el-tab-pane label="分类管理" name="categories">
        <div class="tab-toolbar">
          <el-button type="primary" @click="showCategoryDialog = true">
            <el-icon><Plus /></el-icon> 新增分类
          </el-button>
        </div>

        <el-table :data="categories" style="width: 100%" v-loading="categoryLoading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="分类名称" width="150" />
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column prop="icon" label="图标" width="100">
            <template #default="{ row }">
              <span style="font-size: 24px">{{ row.icon }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sort_order" label="排序" width="80" />
          <el-table-column prop="is_featured" label="精选" width="80">
            <template #default="{ row }">
              <el-tag :type="row.is_featured ? 'success' : 'info'">
                {{ row.is_featured ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="editCategory(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="deleteCategory(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="模板管理" name="templates">
        <div class="tab-toolbar">
          <el-button type="primary" @click="showTemplateDialog = true">
            <el-icon><Plus /></el-icon> 新增模板
          </el-button>
          <el-select 
            v-model="filterCategoryId" 
            placeholder="选择分类" 
            clearable
            style="width: 150px; margin-left: 16px"
            @change="fetchTemplates"
          >
            <el-option 
              v-for="category in categories" 
              :key="category.id"
              :label="category.name" 
              :value="category.id"
            />
          </el-select>
        </div>

        <el-table :data="templates" style="width: 100%" v-loading="templateLoading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="模板名称" min-width="180" />
          <el-table-column label="分类" width="120">
            <template #default="{ row }">
              <el-tag>{{ getCategoryName(row.category_id) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="view_count" label="浏览量" width="100" />
          <el-table-column prop="use_count" label="使用量" width="100" />
          <el-table-column prop="is_active" label="启用" width="80">
            <template #default="{ row }">
              <el-tag :type="row.is_active ? 'success' : 'danger'">
                {{ row.is_active ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="is_featured" label="精选" width="80">
            <template #default="{ row }">
              <el-tag :type="row.is_featured ? 'success' : 'info'">
                {{ row.is_featured ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="editTemplate(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="deleteTemplate(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog 
      v-model="showCategoryDialog" 
      :title="editingCategory ? '编辑分类' : '新增分类'"
      width="500px"
    >
      <el-form 
        ref="categoryFormRef" 
        :model="categoryForm" 
        :rules="categoryRules" 
        label-width="100px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input 
            v-model="categoryForm.description" 
            type="textarea" 
            :rows="2"
            placeholder="请输入分类描述"
          />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="categoryForm.icon" placeholder="请输入图标emoji（如：🎉）" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort_order" :min="0" />
        </el-form-item>
        <el-form-item label="设为精选">
          <el-switch v-model="categoryForm.is_featured" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCategoryDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCategory" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showTemplateDialog" 
      :title="editingTemplate ? '编辑模板' : '新增模板'"
      width="600px"
    >
      <el-form 
        ref="templateFormRef" 
        :model="templateForm" 
        :rules="templateRules" 
        label-width="120px"
      >
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="templateForm.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input 
            v-model="templateForm.description" 
            type="textarea" 
            :rows="2"
            placeholder="请输入模板描述"
          />
        </el-form-item>
        <el-form-item label="所属分类" prop="category_id">
          <el-select 
            v-model="templateForm.category_id" 
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option 
              v-for="category in categories" 
              :key="category.id"
              :label="category.name" 
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="缩略图URL">
          <el-input v-model="templateForm.thumbnail_url" placeholder="请输入缩略图URL" />
        </el-form-item>
        <el-form-item label="背景颜色">
          <el-color-picker v-model="templateForm.background_color" />
        </el-form-item>
        <el-form-item label="默认文字">
          <el-input 
            v-model="templateForm.default_text" 
            type="textarea" 
            :rows="3"
            placeholder="请输入默认文字"
          />
        </el-form-item>
        <el-form-item label="默认字体">
          <el-select v-model="templateForm.default_font" placeholder="选择字体" style="width: 100%">
            <el-option label="Arial" value="Arial" />
            <el-option label="Times New Roman" value="Times New Roman" />
            <el-option label="SimHei" value="SimHei" />
            <el-option label="Microsoft YaHei" value="Microsoft YaHei" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认字体大小">
          <el-slider v-model="templateForm.default_font_size" :min="12" :max="72" :step="2" show-input />
        </el-form-item>
        <el-form-item label="默认字体颜色">
          <el-color-picker v-model="templateForm.default_font_color" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="templateForm.is_active" />
        </el-form-item>
        <el-form-item label="设为精选">
          <el-switch v-model="templateForm.is_featured" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showTemplateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitTemplate" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import api from '@/api'

const activeTab = ref('categories')
const categories = ref([])
const templates = ref([])
const filterCategoryId = ref(null)

const categoryLoading = ref(false)
const templateLoading = ref(false)
const submitting = ref(false)

const showCategoryDialog = ref(false)
const showTemplateDialog = ref(false)
const editingCategory = ref(null)
const editingTemplate = ref(null)

const categoryFormRef = ref(null)
const templateFormRef = ref(null)

const categoryForm = ref({
  name: '',
  description: '',
  icon: '',
  sort_order: 0,
  is_featured: false
})

const templateForm = ref({
  name: '',
  description: '',
  category_id: null,
  thumbnail_url: '',
  background_color: '#ffffff',
  default_text: '',
  default_font: 'Arial',
  default_font_size: 24,
  default_font_color: '#000000',
  default_text_align: 'center',
  is_active: true,
  is_featured: false
})

const categoryRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const templateRules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  category_id: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category?.name || '未知分类'
}

const fetchCategories = async () => {
  categoryLoading.value = true
  try {
    const response = await api.get('/categories')
    categories.value = response.data
  } catch (error) {
    console.error('获取分类列表失败:', error)
  } finally {
    categoryLoading.value = false
  }
}

const fetchTemplates = async () => {
  templateLoading.value = true
  try {
    const params = { limit: 100 }
    if (filterCategoryId.value) {
      params.category_id = filterCategoryId.value
    }
    const response = await api.get('/templates', { params })
    templates.value = response.data
  } catch (error) {
    console.error('获取模板列表失败:', error)
  } finally {
    templateLoading.value = false
  }
}

const resetCategoryForm = () => {
  categoryForm.value = {
    name: '',
    description: '',
    icon: '',
    sort_order: 0,
    is_featured: false
  }
  editingCategory.value = null
}

const resetTemplateForm = () => {
  templateForm.value = {
    name: '',
    description: '',
    category_id: null,
    thumbnail_url: '',
    background_color: '#ffffff',
    default_text: '',
    default_font: 'Arial',
    default_font_size: 24,
    default_font_color: '#000000',
    default_text_align: 'center',
    is_active: true,
    is_featured: false
  }
  editingTemplate.value = null
}

const editCategory = (row) => {
  editingCategory.value = row
  categoryForm.value = { ...row }
  showCategoryDialog.value = true
}

const editTemplate = (row) => {
  editingTemplate.value = row
  templateForm.value = { ...row }
  showTemplateDialog.value = true
}

const submitCategory = async () => {
  if (!categoryFormRef.value) return
  
  await categoryFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (editingCategory.value) {
          await api.put(`/categories/${editingCategory.value.id}`, categoryForm.value)
          ElMessage.success('分类更新成功')
        } else {
          await api.post('/categories', categoryForm.value)
          ElMessage.success('分类创建成功')
        }
        showCategoryDialog.value = false
        resetCategoryForm()
        fetchCategories()
      } catch (error) {
        console.error('提交分类失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const submitTemplate = async () => {
  if (!templateFormRef.value) return
  
  await templateFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (editingTemplate.value) {
          await api.put(`/templates/${editingTemplate.value.id}`, templateForm.value)
          ElMessage.success('模板更新成功')
        } else {
          await api.post('/templates', templateForm.value)
          ElMessage.success('模板创建成功')
        }
        showTemplateDialog.value = false
        resetTemplateForm()
        fetchTemplates()
      } catch (error) {
        console.error('提交模板失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const deleteCategory = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await api.delete(`/categories/${row.id}`)
    ElMessage.success('删除成功')
    fetchCategories()
  } catch {
    // 用户取消
  }
}

const deleteTemplate = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个模板吗？', '提示', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await api.delete(`/templates/${row.id}`)
    ElMessage.success('删除成功')
    fetchTemplates()
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  fetchCategories()
  fetchTemplates()
})
</script>

<style scoped>
.admin-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 8px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.admin-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.tab-toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
</style>
