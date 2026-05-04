<template>
  <div class="submit-container">
    <el-card>
      <template #header>
        <span>提交投诉建议</span>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 800px;">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="complaint">投诉</el-radio>
            <el-radio value="suggestion">建议</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="200" />
        </el-form-item>
        
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请详细描述您的投诉或建议"
          />
        </el-form-item>
        
        <el-form-item label="匿名提交">
          <el-switch v-model="form.anonymous" active-text="匿名" inactive-text="实名" />
          <el-text class="text-desc" size="small">匿名提交将隐藏您的个人信息</el-text>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            提交
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="goBack">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createComplaint } from '@/api/complaint'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  type: 'suggestion',
  title: '',
  content: '',
  anonymous: 0,
  images: ''
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容不能少于10个字', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = { ...form }
    data.anonymous = form.anonymous ? 1 : 0
    await createComplaint(data)
    ElMessage.success('提交成功')
    router.push('/complaint')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  formRef.value.resetFields()
}

const goBack = () => {
  router.go(-1)
}
</script>

<style lang="scss" scoped>
.submit-container {
  :deep(.el-form) {
    max-width: 800px;
    margin: 0 auto;
  }
  
  .text-desc {
    margin-left: 10px;
  }
}
</style>
