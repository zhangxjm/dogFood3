<template>
  <div class="artworks-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">作品上传</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Upload /></el-icon>
            上传作品
          </el-button>
        </div>
      </template>
      
      <div class="search-form">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="学员">
            <el-select v-model="searchForm.student_id" placeholder="请选择学员" clearable filterable>
              <el-option v-for="item in students" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchData">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-row :gutter="20">
        <el-col :span="6" v-for="item in tableData" :key="item.id">
          <el-card class="artwork-card" shadow="hover">
            <div class="artwork-image" @click="handlePreview(item)">
              <el-image
                :src="item.image_url || 'https://picsum.photos/300/200'"
                :preview-src-list="[item.image_url || 'https://picsum.photos/300/200']"
                fit="cover"
                style="width: 100%; height: 200px"
              />
            </div>
            <div class="artwork-info">
              <div class="artwork-title">{{ item.title }}</div>
              <div class="artwork-meta">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ item.student_name }}
                </span>
                <span v-if="item.teacher_name" class="meta-item">
                  <el-icon><UserFilled /></el-icon>
                  {{ item.teacher_name }}
                </span>
              </div>
              <div class="artwork-description" v-if="item.description">
                {{ item.description }}
              </div>
              <div class="artwork-score" v-if="item.score">
                <el-rate v-model="item.score" disabled :max="10" />
                <span class="score-text">{{ item.score }}分</span>
              </div>
              <div class="artwork-actions">
                <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(item)">删除</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[12, 24, 48]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="学员" prop="student_id">
          <el-select v-model="form.student_id" placeholder="请选择学员" style="width: 100%" filterable>
            <el-option v-for="item in students" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="作品标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入作品标题" />
        </el-form-item>
        <el-form-item label="作品图片" prop="image">
          <el-upload
            class="upload-demo"
            drag
            :auto-upload="false"
            :on-change="handleFileChange"
            :limit="1"
            accept="image/*"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">只能上传 jpg/png/gif/webp 文件，且不超过 10MB</div>
            </template>
          </el-upload>
          <div v-if="form.image_url && !uploadFile" class="preview-image">
            <el-image :src="form.image_url" style="width: 200px; height: 150px" fit="cover" />
          </div>
        </el-form-item>
        <el-form-item label="作品描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入作品描述" />
        </el-form-item>
        <el-form-item label="指导教师">
          <el-select v-model="form.teacher_id" placeholder="请选择指导教师" style="width: 100%" clearable>
            <el-option v-for="item in teachers" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="form.score" :max="10" allow-half />
          <span v-if="form.score" style="margin-left: 10px">{{ form.score }}分</span>
        </el-form-item>
        <el-form-item label="教师点评">
          <el-input v-model="form.feedback" type="textarea" :rows="2" placeholder="请输入教师点评" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { artworkApi, studentApi, teacherApi } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const students = ref([])
const teachers = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref(null)
const uploadFile = ref(null)

const searchForm = reactive({
  student_id: null
})

const pagination = reactive({
  page: 1,
  pageSize: 12,
  total: 0
})

const form = reactive({
  id: null,
  student_id: null,
  title: '',
  image: null,
  image_url: '',
  description: '',
  teacher_id: null,
  score: null,
  feedback: ''
})

const rules = {
  student_id: [{ required: true, message: '请选择学员', trigger: 'change' }],
  title: [{ required: true, message: '请输入作品标题', trigger: 'blur' }]
}

const handleFileChange = (file) => {
  uploadFile.value = file.raw
}

const handlePreview = (item) => {
  console.log('预览作品:', item)
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.student_id) params.student_id = searchForm.student_id
    
    const res = await artworkApi.getList(params)
    tableData.value = res.data || []
    pagination.total = res.data?.length || 0
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStudents = async () => {
  try {
    const res = await studentApi.getList()
    students.value = res.data || []
  } catch (error) {
    console.error('获取学员列表失败:', error)
  }
}

const fetchTeachers = async () => {
  try {
    const res = await teacherApi.getList()
    teachers.value = res.data || []
  } catch (error) {
    console.error('获取教师列表失败:', error)
  }
}

const resetSearch = () => {
  searchForm.student_id = null
  fetchData()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '上传作品'
  uploadFile.value = null
  Object.assign(form, {
    id: null,
    student_id: null,
    title: '',
    image: null,
    image_url: '',
    description: '',
    teacher_id: null,
    score: null,
    feedback: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑作品'
  uploadFile.value = null
  Object.assign(form, {
    id: row.id,
    student_id: row.student_id,
    title: row.title,
    image: null,
    image_url: row.image_url,
    description: row.description,
    teacher_id: row.teacher_id,
    score: row.score,
    feedback: row.feedback
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!isEdit.value && !uploadFile.value && !form.image_url) {
        ElMessage.warning('请上传作品图片')
        return
      }
      
      submitLoading.value = true
      try {
        const formData = new FormData()
        formData.append('student_id', form.student_id)
        formData.append('title', form.title)
        if (form.description) formData.append('description', form.description)
        if (form.teacher_id) formData.append('teacher_id', form.teacher_id)
        if (form.score) formData.append('score', form.score)
        if (form.feedback) formData.append('feedback', form.feedback)
        if (uploadFile.value) {
          formData.append('image', uploadFile.value)
        }

        if (isEdit.value) {
          await artworkApi.update(form.id, formData)
          ElMessage.success('更新成功')
        } else {
          await artworkApi.create(formData)
          ElMessage.success('上传成功')
        }
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该作品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await artworkApi.delete(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
  fetchStudents()
  fetchTeachers()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-weight: bold;
  font-size: 16px;
}

.artwork-card {
  margin-bottom: 20px;
  cursor: pointer;
}

.artwork-image {
  margin: -20px -20px 15px -20px;
  overflow: hidden;
  border-radius: 4px 4px 0 0;
}

.artwork-info {
  padding: 0 5px;
}

.artwork-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.artwork-meta {
  margin-bottom: 8px;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  color: #909399;
  margin-right: 15px;
}

.meta-item .el-icon {
  margin-right: 3px;
}

.artwork-description {
  font-size: 13px;
  color: #606266;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.artwork-score {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.score-text {
  margin-left: 8px;
  font-size: 14px;
  color: #f56c6c;
}

.artwork-actions {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.preview-image {
  margin-top: 10px;
}
</style>
