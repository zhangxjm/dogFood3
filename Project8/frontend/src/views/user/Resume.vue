<template>
  <div class="resume-page container">
    <div class="page-header">
      <h1 class="page-title">我的简历</h1>
    </div>
    
    <div class="card" v-loading="loading">
      <el-alert
        v-if="!hasResume"
        title="您还没有创建简历"
        type="info"
        :closable="false"
        class="mb-20"
      >
        <template #default>
          完善您的简历将有助于企业更好地了解您，提高申请成功率。
        </template>
      </el-alert>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
      >
        <el-divider>基本信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="real_name">
              <el-input v-model="form.real_name" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio label="male">男</el-radio>
                <el-radio label="female">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthday">
              <el-date-picker
                v-model="form.birthday"
                type="date"
                placeholder="选择出生日期"
                style="width: 100%;"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="form.city" placeholder="请输入所在城市" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider>教育背景</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学校" prop="school">
              <el-input v-model="form.school" placeholder="请输入学校名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="form.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历" prop="education">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%;">
                <el-option label="高中" value="high_school" />
                <el-option label="大专" value="college" />
                <el-option label="本科" value="bachelor" />
                <el-option label="硕士" value="master" />
                <el-option label="博士" value="doctor" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入学年份" prop="enrollment_year">
              <el-input-number
                v-model="form.enrollment_year"
                :min="1990"
                :max="2030"
                placeholder="请选择入学年份"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider>技能与经验</el-divider>
        
        <el-form-item label="技能标签" prop="skills">
          <el-select
            v-model="form.skills"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="请输入技能，可多选（按回车添加）"
            style="width: 100%;"
          >
            <el-option label="Office办公" value="Office办公" />
            <el-option label="Word" value="Word" />
            <el-option label="Excel" value="Excel" />
            <el-option label="PPT" value="PPT" />
            <el-option label="英语" value="英语" />
            <el-option label="沟通能力" value="沟通能力" />
            <el-option label="团队协作" value="团队协作" />
            <el-option label="抗压能力" value="抗压能力" />
            <el-option label="学习能力" value="学习能力" />
            <el-option label="吃苦耐劳" value="吃苦耐劳" />
            <el-option label="责任心强" value="责任心强" />
            <el-option label="Python" value="Python" />
            <el-option label="Java" value="Java" />
            <el-option label="前端开发" value="前端开发" />
            <el-option label="设计" value="设计" />
            <el-option label="摄影" value="摄影" />
            <el-option label="剪辑" value="剪辑" />
          </el-select>
          <div class="tip-text">支持手动输入技能标签</div>
        </el-form-item>
        
        <el-form-item label="工作经验" prop="experience">
          <el-input
            v-model="form.experience"
            type="textarea"
            :rows="4"
            placeholder="请描述您的工作经验或社会实践经历（可选）"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="自我评价" prop="self_introduction">
          <el-input
            v-model="form.self_introduction"
            type="textarea"
            :rows="3"
            placeholder="请做一下简单的自我介绍（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit" size="large">
            保存简历
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const hasResume = ref(false)

const form = reactive({
  real_name: '',
  gender: '',
  phone: '',
  email: '',
  birthday: '',
  city: '',
  school: '',
  major: '',
  education: '',
  enrollment_year: null,
  skills: [],
  experience: '',
  self_introduction: ''
})

const rules = {
  real_name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const loadResume = async () => {
  loading.value = true
  try {
    const response = await api.resume.getDetail()
    if (response.success && response.data) {
      hasResume.value = true
      const data = response.data
      form.real_name = data.real_name || ''
      form.gender = data.gender || ''
      form.phone = data.phone || ''
      form.email = data.email || ''
      form.birthday = data.birthday || ''
      form.city = data.city || ''
      form.school = data.school || ''
      form.major = data.major || ''
      form.education = data.education || ''
      form.enrollment_year = data.enrollment_year
      form.skills = data.skills || []
      form.experience = data.experience || ''
      form.self_introduction = data.self_introduction || ''
    } else {
      hasResume.value = false
      if (userStore.user) {
        form.real_name = userStore.user.real_name || ''
        form.phone = userStore.user.phone || ''
        form.email = userStore.user.email || ''
      }
    }
  } catch (error) {
    console.error('加载简历失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    const submitData = { ...form }
    if (Array.isArray(submitData.skills)) {
      submitData.skills = submitData.skills.join(',')
    }
    
    let response
    if (hasResume.value) {
      response = await api.resume.update(submitData)
    } else {
      response = await api.resume.create(submitData)
    }
    
    if (response.success) {
      ElMessage.success('保存成功')
      hasResume.value = true
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存简历失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadResume()
})
</script>

<style scoped>
.resume-page {
  min-height: calc(100vh - 60px - 200px);
  
  .page-header {
    margin-bottom: 20px;
  }
}

.tip-text {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

:deep(.el-divider__text) {
  font-weight: bold;
  font-size: 16px;
}
</style>
