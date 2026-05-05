<template>
  <div class="course-category-manage">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="header-title">课程分类管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增分类
          </el-button>
        </div>
      </template>

      <div v-loading="loading" class="table-container">
        <el-table 
          :data="categoryList" 
          row-key="id" 
          border 
          default-expand-all
          :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        >
          <el-table-column prop="categoryName" label="分类名称" min-width="200">
            <template #default="{ row }">
              <span :style="{ paddingLeft: (getLevel(row) * 20) + 'px' }">
                {{ row.categoryName }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleAddChild(row)">
                新增子分类
              </el-button>
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
      >
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="treeData"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="请选择上级分类（不选则为顶级分类）"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getCourseCategoryTree, getCourseCategoryList, createCourseCategory, updateCourseCategory, deleteCourseCategory } from '@/api/course'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const categoryList = ref([])
const formRef = ref<FormInstance>()

const isEdit = ref(false)

const form = reactive({
  id: undefined,
  parentId: undefined,
  categoryName: '',
  sortOrder: 0,
  status: 1
})

const rules: FormRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ]
}

const treeData = computed(() => {
  const addRootNode = (list) => {
    const root = { id: 0, categoryName: '顶级分类', children: list }
    return [root]
  }
  return addRootNode(categoryList.value || [])
})

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getLevel = (row) => {
  if (!row.parentId || row.parentId === 0) return 0
  return 1
}

const getCategoryList = async () => {
  loading.value = true
  try {
    const res = await getCourseCategoryTree()
    categoryList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取分类列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = undefined
  form.parentId = undefined
  form.categoryName = ''
  form.sortOrder = 0
  form.status = 1
  isEdit.value = false
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增分类'
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  resetForm()
  form.parentId = row.id
  dialogTitle.value = '新增子分类'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  form.id = row.id
  form.parentId = row.parentId || 0
  form.categoryName = row.categoryName
  form.sortOrder = row.sortOrder || 0
  form.status = row.status
  isEdit.value = true
  dialogTitle.value = '编辑分类'
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '删除确认', {
      type: 'warning'
    })
    await deleteCourseCategory(row.id)
    ElMessage.success('删除成功')
    getCategoryList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateCourseCategory(form.id, form)
          ElMessage.success('更新成功')
        } else {
          const data = { ...form }
          if (!data.parentId || data.parentId === 0) {
            data.parentId = 0
          }
          await createCourseCategory(data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        getCategoryList()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  getCategoryList()
})
</script>

<style scoped lang="scss">
.course-category-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .header-title {
    font-weight: bold;
    font-size: 16px;
  }
}

.table-container {
  min-height: 400px;
}
</style>
