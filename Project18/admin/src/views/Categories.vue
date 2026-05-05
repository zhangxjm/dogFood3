<template>
  <div class="categories-container">
    <el-card shadow="never" class="action-card">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加分类
      </el-button>
    </el-card>
    
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="categories"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'has_children' }"
        default-expand-all
      >
        <el-table-column prop="name" label="分类名称" min-width="200">
          <template #default="{ row }">
            <div class="name-cell">
              <el-image
                v-if="row.icon"
                :src="row.icon"
                fit="cover"
                class="category-icon"
              />
              <el-icon v-else class="default-icon">
                <Folder />
              </el-icon>
              <span class="category-name">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="parent_id" label="父级分类" width="150">
          <template #default="{ row }">
            {{ row.parent_id ? getParentName(row.parent_id) : '顶级分类' }}
          </template>
        </el-table-column>
        
        <el-table-column prop="product_count" label="商品数量" width="120">
          <template #default="{ row }">
            <el-badge :value="row.product_count || 0" class="item">
              <el-button type="primary" link size="small">查看</el-button>
            </el-badge>
          </template>
        </el-table-column>
        
        <el-table-column prop="sort_order" label="排序" width="100">
          <template #default="{ row }">
            <el-input-number
              v-model="row.sort_order"
              :min="0"
              :max="999"
              size="small"
              @change="updateSort(row)"
            />
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleAddChild(row)">添加子分类</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '添加分类'"
      width="500px"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input
            v-model="categoryForm.name"
            placeholder="请输入分类名称"
          />
        </el-form-item>
        
        <el-form-item label="父级分类" prop="parent_id">
          <el-tree-select
            v-model="categoryForm.parent_id"
            :data="parentOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择父级分类（不选则为顶级分类）"
            :clearable="true"
            check-strictly
          />
        </el-form-item>
        
        <el-form-item label="图标" prop="icon">
          <el-upload
            class="icon-uploader"
            :auto-upload="false"
            :on-change="handleIconChange"
            :show-file-list="false"
            accept="image/*"
          >
            <el-image
              v-if="categoryForm.icon"
              :src="categoryForm.icon"
              fit="cover"
              class="upload-icon"
            />
            <el-icon v-else class="upload-placeholder">
              <Plus />
            </el-icon>
          </el-upload>
          <div class="upload-tip">建议尺寸 64x64 像素</div>
        </el-form-item>
        
        <el-form-item label="排序" prop="sort_order">
          <el-input-number
            v-model="categoryForm.sort_order"
            :min="0"
            :max="999"
          />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="categoryForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/api'

const loading = ref(false)
const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentCategory = ref(null)

const categoryFormRef = ref(null)
const categoryForm = reactive({
  id: null,
  name: '',
  parent_id: null,
  icon: '',
  sort_order: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const parentOptions = computed(() => {
  return categories.value.map(c => ({
    ...c,
    children: c.children?.map(ch => ({
      ...ch,
      children: undefined
    }))
  }))
})

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategories({ tree: true })
    categories.value = res.categories || []
  } catch (e) {
    console.error('加载分类列表失败', e)
  } finally {
    loading.value = false
  }
}

const getParentName = (parentId) => {
  const findInTree = (items, id) => {
    for (const item of items) {
      if (item.id === id) return item.name
      if (item.children) {
        const found = findInTree(item.children, id)
        if (found) return found
      }
    }
    return null
  }
  return findInTree(categories.value, parentId) || '-'
}

const resetForm = () => {
  categoryForm.id = null
  categoryForm.name = ''
  categoryForm.parent_id = null
  categoryForm.icon = ''
  categoryForm.sort_order = 0
  categoryForm.status = 1
}

const handleAdd = () => {
  isEdit.value = false
  currentCategory.value = null
  resetForm()
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  isEdit.value = false
  currentCategory.value = null
  resetForm()
  categoryForm.parent_id = row.id
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentCategory.value = row
  categoryForm.id = row.id
  categoryForm.name = row.name
  categoryForm.parent_id = row.parent_id
  categoryForm.icon = row.icon || ''
  categoryForm.sort_order = row.sort_order || 0
  categoryForm.status = row.status
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  if (row.children && row.children.length > 0) {
    ElMessage.warning('该分类下有子分类，请先删除子分类')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteCategory(row.id)
    ElMessage.success('已删除')
    loadCategories()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

const handleIconChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    categoryForm.icon = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const updateSort = async (row) => {
  try {
    await updateCategory(row.id, { sort_order: row.sort_order })
    ElMessage.success('排序已更新')
  } catch (e) {
    console.error('更新排序失败', e)
  }
}

const toggleStatus = async (row) => {
  try {
    await updateCategory(row.id, { status: row.status })
    ElMessage.success(`已${row.status === 1 ? '启用' : '禁用'}`)
  } catch (e) {
    console.error('更新状态失败', e)
  }
}

const handleSubmit = async () => {
  const valid = await categoryFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    const data = {
      name: categoryForm.name,
      parent_id: categoryForm.parent_id,
      icon: categoryForm.icon,
      sort_order: categoryForm.sort_order,
      status: categoryForm.status
    }
    
    if (isEdit.value && categoryForm.id) {
      await updateCategory(categoryForm.id, data)
      ElMessage.success('更新成功')
    } else {
      await createCategory(data)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    loadCategories()
  } catch (e) {
    console.error('提交失败', e)
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.categories-container {
  .action-card {
    margin-bottom: 20px;
  }
  
  .table-card {
    .el-table {
      margin-top: 10px;
    }
  }
}

.name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .category-icon {
    width: 32px;
    height: 32px;
    border-radius: 4px;
  }
  
  .default-icon {
    width: 32px;
    height: 32px;
    font-size: 28px;
    color: #409eff;
  }
  
  .category-name {
    font-size: 14px;
    color: #333;
  }
}

.icon-uploader {
  width: 80px;
  height: 80px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
  
  &:hover {
    border-color: #409eff;
  }
  
  .upload-icon {
    width: 100%;
    height: 100%;
  }
  
  .upload-placeholder {
    font-size: 28px;
    color: #8c939d;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

.item {
  margin-top: 10px;
  margin-right: 40px;
}
</style>
