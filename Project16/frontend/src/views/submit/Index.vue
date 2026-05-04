<template>
  <el-container class="submit-container">
    <AppHeader />
    <el-main class="submit-main">
      <div class="page-container">
        <el-card class="submit-card">
          <template #header>
            <h2>我要投稿</h2>
          </template>
          
          <el-form
            ref="submitFormRef"
            :model="submitForm"
            :rules="submitRules"
            label-width="100px"
            class="submit-form"
          >
            <el-form-item label="标题" prop="title">
              <el-input
                v-model="submitForm.title"
                placeholder="请输入诗词标题"
                size="large"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item label="诗词类型" prop="poetry_type">
              <el-select v-model="submitForm.poetry_type" placeholder="请选择诗词类型" size="large">
                <el-option label="诗" value="诗" />
                <el-option label="词" value="词" />
                <el-option label="曲" value="曲" />
                <el-option label="赋" value="赋" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="词牌/格律" prop="metrical_pattern">
              <el-input
                v-model="submitForm.metrical_pattern"
                placeholder="词牌名或格律（选填）"
                size="large"
                maxlength="100"
              />
            </el-form-item>
            
            <el-form-item label="诗词内容" prop="content">
              <el-input
                v-model="submitForm.content"
                type="textarea"
                :rows="8"
                placeholder="请输入诗词内容"
                maxlength="5000"
                show-word-limit
              />
            </el-form-item>
            
            <el-form-item label="注释" prop="annotation">
              <el-input
                v-model="submitForm.annotation"
                type="textarea"
                :rows="4"
                placeholder="诗词注释（选填）"
                maxlength="2000"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                @click="handleSubmit"
              >
                提交投稿
              </el-button>
              <el-button size="large" @click="handleReset">
                重置
              </el-button>
            </el-form-item>
          </el-form>
          
          <el-divider />
          
          <el-alert title="投稿须知" type="info" :closable="false">
            <template #default>
              <ul class="tips-list">
                <li>投稿内容需符合相关法律法规，禁止发布违法违规内容</li>
                <li>请确保您的作品为原创，严禁抄袭他人作品</li>
                <li>投稿后需管理员审核，审核通过后会在平台展示</li>
                <li>审核结果会通过系统通知您，请耐心等待</li>
              </ul>
            </template>
          </el-alert>
        </el-card>
      </div>
    </el-main>
    <AppFooter />
  </el-container>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { submissionApi } from '@/api'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const router = useRouter()

const submitFormRef = ref(null)
const loading = ref(false)

const submitForm = reactive({
  title: '',
  poetry_type: '诗',
  metrical_pattern: '',
  content: '',
  annotation: ''
})

const submitRules = {
  title: [
    { required: true, message: '请输入诗词标题', trigger: 'blur' },
    { max: 200, message: '标题长度不能超过 200 个字符', trigger: 'blur' }
  ],
  poetry_type: [
    { required: true, message: '请选择诗词类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入诗词内容', trigger: 'blur' },
    { max: 5000, message: '内容长度不能超过 5000 个字符', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  const valid = await submitFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await submissionApi.create(submitForm)
    ElMessage.success('投稿提交成功，请等待审核')
    router.push('/user/submissions')
  } catch (error) {
    console.error('投稿失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  submitFormRef.value.resetFields()
}
</script>

<style lang="scss" scoped>
.submit-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.submit-main {
  flex: 1;
}

.submit-card {
  max-width: 800px;
  margin: 0 auto;
}

.submit-form {
  max-width: 600px;
  margin: 0 auto;
}

.tips-list {
  margin: 0;
  padding-left: 20px;
  
  li {
    margin-bottom: 5px;
    font-size: 13px;
  }
}
</style>
