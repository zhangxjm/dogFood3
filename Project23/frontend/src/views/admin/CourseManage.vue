<template>
  <div class="course-manage">
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryParams" size="default">
        <el-form-item label="课程名称">
          <el-input v-model="queryParams.courseName" placeholder="请输入课程名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="课程分类">
          <el-tree-select
            v-model="queryParams.categoryId"
            :data="categoryTree"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="请选择分类"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增课程
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span class="header-title">课程列表</span>
      </template>

      <div v-loading="loading" class="table-container">
        <el-table :data="courseList" border stripe>
          <el-table-column type="selection" width="55" />
          <el-table-column prop="coverImage" label="封面" width="120">
            <template #default="{ row }">
              <el-image 
                :src="row.coverImage || defaultCover" 
                :preview-src-list="[row.coverImage || defaultCover]"
                fit="cover"
                style="width: 100px; height: 60px; border-radius: 4px;"
              />
            </template>
          </el-table-column>
          <el-table-column prop="courseName" label="课程名称" min-width="200" show-overflow-tooltip />
          <el-table-column prop="categoryName" label="分类" width="120" />
          <el-table-column prop="duration" label="时长" width="100">
            <template #default="{ row }">
              {{ row.duration || 0 }}分钟
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="学习次数" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '上架' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button 
                v-if="row.status === 1" 
                type="warning" 
                link 
                size="small" 
                @click="handleStatusChange(row, 0)"
              >
                下架
              </el-button>
              <el-button 
                v-else 
                type="success" 
                link 
                size="small" 
                @click="handleStatusChange(row, 1)"
              >
                上架
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          class="pagination"
          background
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="queryParams.pageSize"
          :current-page="queryParams.pageNum"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryTree"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            placeholder="请选择课程分类"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入课程描述" 
          />
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="form.coverImage" placeholder="请输入封面图片URL">
            <template #append>
              <el-button>上传</el-button>
            </template>
          </el-input>
          <div v-if="form.coverImage" class="preview-img">
            <el-image 
              :src="form.coverImage" 
              fit="cover"
              style="width: 200px; height: 120px; border-radius: 4px; margin-top: 10px;"
            />
          </div>
        </el-form-item>
        <el-form-item label="课程时长" prop="duration">
          <el-input-number v-model="form.duration" :min="0" :max="9999" />
          <span style="margin-left: 8px; color: #909399;">分钟</span>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getCourseListAdmin, getCourseById, createCourse, updateCourse, deleteCourse, getCourseCategoryTree } from '@/api/course'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增课程')
const courseList = ref([])
const categoryTree = ref([])
const total = ref(0)
const formRef = ref<FormInstance>()

const isEdit = ref(false)

const defaultCover = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20course%20cover%20with%20book%20and%20computer&image_size=square'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  courseName: '',
  categoryId: undefined,
  status: undefined
})

const form = reactive({
  id: undefined,
  courseName: '',
  categoryId: undefined,
  description: '',
  coverImage: '',
  duration: 0,
  sortOrder: 0,
  status: 1
})

const rules: FormRules = {
  courseName: [
    { required: true, message: '请输入课程名称', trigger: 'blur' }
  ]
}

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getCategories = async () => {
  try {
    const res = await getCourseCategoryTree()
    categoryTree.value = res.data || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const getCourseList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.categoryId) delete params.categoryId
    if (params.status === undefined) delete params.status
    
    const res = await getCourseListAdmin(params)
    courseList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = undefined
  form.courseName = ''
  form.categoryId = undefined
  form.description = ''
  form.coverImage = ''
  form.duration = 0
  form.sortOrder = 0
  form.status = 1
  isEdit.value = false
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getCourseList()
}

const handleReset = () => {
  queryParams.courseName = ''
  queryParams.categoryId = undefined
  queryParams.status = undefined
  handleSearch()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  getCourseList()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  getCourseList()
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增课程'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  resetForm()
  try {
    const res = await getCourseById(row.id)
    const data = res.data || {}
    form.id = data.id
    form.courseName = data.courseName
    form.categoryId = data.categoryId
    form.description = data.description
    form.coverImage = data.coverImage
    form.duration = data.duration || 0
    form.sortOrder = data.sortOrder || 0
    form.status = data.status
    isEdit.value = true
    dialogTitle.value = '编辑课程'
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取课程详情失败')
  }
}

const handleStatusChange = async (row, status) => {
  try {
    const action = status === 1 ? '上架' : '下架'
    await ElMessageBox.confirm(`确定要${action}该课程吗？`, '确认', {
      type: 'warning'
    })
    await updateCourse(row.id, { status })
    ElMessage.success(`${action}成功`)
    getCourseList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该课程吗？', '删除确认', {
      type: 'warning'
    })
    await deleteCourse(row.id)
    ElMessage.success('删除成功')
    getCourseList()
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
        const data = { ...form }
        if (isEdit.value) {
          await updateCourse(data.id, data)
          ElMessage.success('更新成功')
        } else {
          await createCourse(data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        getCourseList()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  getCategories()
  getCourseList()
})
</script>

<style scoped lang="scss">
.course-manage {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.header-title {
  font-weight: bold;
  font-size: 16px;
}

.table-container {
  min-height: 400px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.preview-img {
  :deep(.el-image) {
    cursor: pointer;
  }
}
</style>
