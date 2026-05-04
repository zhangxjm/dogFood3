<template>
  <div class="error-edit-page">
    <el-card>
      <template #header>
        <div class="card-header flex-between">
          <span>{{ isEdit ? '编辑错题' : '添加错题' }}</span>
          <el-button type="primary" link @click="goBack">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :xs="24" :lg="12">
            <el-form-item label="错题标题" prop="title">
              <el-input v-model="formData.title" placeholder="请输入错题标题" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :lg="12">
            <el-form-item label="所属学科" prop="subject">
              <el-select v-model="formData.subject" placeholder="请选择学科" style="width: 100%;">
                <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :lg="12">
            <el-form-item label="难度" prop="difficulty">
              <el-select v-model="formData.difficulty" placeholder="请选择难度" style="width: 100%;">
                <el-option label="简单" value="easy" />
                <el-option label="中等" value="medium" />
                <el-option label="困难" value="hard" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :lg="12">
            <el-form-item label="来源" prop="source">
              <el-select v-model="formData.source" placeholder="请选择来源" style="width: 100%;">
                <el-option label="作业" value="homework" />
                <el-option label="考试" value="exam" />
                <el-option label="练习" value="exercise" />
                <el-option label="课本" value="textbook" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :xs="24" :lg="12">
            <el-form-item label="相关知识点">
              <el-cascader
                v-model="formData.knowledge_point_ids"
                :options="knowledgePointOptions"
                :props="{ multiple: true, label: 'name', value: 'id', children: 'children' }"
                placeholder="请选择知识点"
                style="width: 100%;"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :lg="12">
            <el-form-item label="标签">
              <el-select
                v-model="formData.tag_ids"
                multiple
                filterable
                allow-create
                default-first-option
                placeholder="请选择或创建标签"
                style="width: 100%;"
              >
                <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id">
                  <span style="display: flex; align-items: center;">
                    <span :style="{ display: 'inline-block', width: '10px', height: '10px', borderRadius: '50%', background: t.color, marginRight: '8px' }"></span>
                    {{ t.name }}
                  </span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">题目信息</el-divider>

        <el-form-item label="题目内容" prop="question_content">
          <el-input
            v-model="formData.question_content"
            type="textarea"
            :rows="4"
            placeholder="请输入题目内容"
          />
        </el-form-item>

        <el-form-item label="题目图片">
          <el-upload
            class="avatar-uploader"
            :auto-upload="false"
            :show-file-list="true"
            :limit="5"
            accept="image/*"
          >
            <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 JPG、PNG、GIF 格式，最多上传 5 张</div>
        </el-form-item>

        <el-divider content-position="left">答案信息</el-divider>

        <el-form-item label="答案内容" prop="answer_content">
          <el-input
            v-model="formData.answer_content"
            type="textarea"
            :rows="4"
            placeholder="请输入答案内容"
          />
        </el-form-item>

        <el-form-item label="答案图片">
          <el-upload
            class="avatar-uploader"
            :auto-upload="false"
            :show-file-list="true"
            :limit="5"
            accept="image/*"
          >
            <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-divider content-position="left">错误分析</el-divider>

        <el-form-item label="解析内容">
          <el-input
            v-model="formData.analysis_content"
            type="textarea"
            :rows="3"
            placeholder="请输入解析内容（可选）"
          />
        </el-form-item>

        <el-form-item label="我的错误答案">
          <el-input
            v-model="formData.wrong_answer"
            type="textarea"
            :rows="2"
            placeholder="请输入当时做错的答案（可选）"
          />
        </el-form-item>

        <el-form-item label="错误原因">
          <el-input
            v-model="formData.error_reason"
            type="textarea"
            :rows="2"
            placeholder="请分析错误原因（可选）"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '添加错题' }}
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSubjects, getTags, getKnowledgePoints, getErrorBookDetail, createErrorBook, updateErrorBook } from '@/api/error'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const loading = ref(false)
const subjects = ref([])
const tags = ref([])
const knowledgePointOptions = ref([])

const isEdit = computed(() => !!route.params.id)

const formData = reactive({
  title: '',
  subject: null,
  difficulty: 'medium',
  source: 'exercise',
  question_content: '',
  answer_content: '',
  analysis_content: '',
  wrong_answer: '',
  error_reason: '',
  knowledge_point_ids: [],
  tag_ids: []
})

const rules = {
  title: [
    { required: true, message: '请输入错题标题', trigger: 'blur' },
    { min: 2, max: 200, message: '标题长度为 2-200 个字符', trigger: 'blur' }
  ],
  subject: [
    { required: true, message: '请选择学科', trigger: 'change' }
  ],
  question_content: [
    { required: true, message: '请输入题目内容', trigger: 'blur' }
  ],
  answer_content: [
    { required: true, message: '请输入答案内容', trigger: 'blur' }
  ]
}

const fetchSubjects = async () => {
  try {
    const res = await getSubjects()
    if (res.code === 200) {
      subjects.value = res.data || []
    }
  } catch (error) {
    console.error('获取学科失败:', error)
  }
}

const fetchTags = async () => {
  try {
    const res = await getTags()
    if (res.code === 200) {
      tags.value = res.data || []
    }
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

const fetchKnowledgePoints = async (subjectId) => {
  if (!subjectId) {
    knowledgePointOptions.value = []
    return
  }
  
  try {
    const res = await getKnowledgePoints({ subject_id: subjectId })
    if (res.code === 200) {
      knowledgePointOptions.value = res.data || []
    }
  } catch (error) {
    console.error('获取知识点失败:', error)
  }
}

const fetchErrorBookDetail = async (id) => {
  try {
    const res = await getErrorBookDetail(id)
    if (res.code === 200) {
      const data = res.data
      formData.title = data.title
      formData.subject = data.subject
      formData.difficulty = data.difficulty
      formData.source = data.source
      formData.question_content = data.question_content
      formData.answer_content = data.answer_content
      formData.analysis_content = data.analysis_content || ''
      formData.wrong_answer = data.wrong_answer || ''
      formData.error_reason = data.error_reason || ''
      formData.knowledge_point_ids = data.knowledge_points?.map(kp => kp.id) || []
      formData.tag_ids = data.tags?.map(t => t.id) || []
      
      if (data.subject) {
        fetchKnowledgePoints(data.subject)
      }
    }
  } catch (error) {
    console.error('获取错题详情失败:', error)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const submitData = {
          title: formData.title,
          subject: formData.subject,
          difficulty: formData.difficulty,
          source: formData.source,
          question_content: formData.question_content,
          answer_content: formData.answer_content,
          analysis_content: formData.analysis_content,
          wrong_answer: formData.wrong_answer,
          error_reason: formData.error_reason,
          knowledge_point_ids: formData.knowledge_point_ids,
          tag_ids: formData.tag_ids
        }
        
        if (isEdit.value) {
          await updateErrorBook(route.params.id, submitData)
          ElMessage.success('修改成功')
        } else {
          await createErrorBook(submitData)
          ElMessage.success('添加成功')
        }
        
        goBack()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

const goBack = () => {
  router.push('/error-books')
}

watch(() => formData.subject, (newVal) => {
  if (newVal) {
    fetchKnowledgePoints(newVal)
  } else {
    knowledgePointOptions.value = []
  }
})

onMounted(() => {
  fetchSubjects()
  fetchTags()
  
  if (isEdit.value) {
    fetchErrorBookDetail(route.params.id)
  }
})
</script>

<style lang="scss" scoped>
.error-edit-page {
  .card-header {
    font-weight: 600;
    font-size: 16px;
  }

  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);
      
      &:hover {
        border-color: var(--el-color-primary);
      }
    }
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 80px;
    height: 80px;
    text-align: center;
    line-height: 80px;
  }

  .upload-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
}
</style>
