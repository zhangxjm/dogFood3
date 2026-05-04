<template>
  <div class="publish-container">
    <el-card>
      <template #header>
        <span>发布邻里求助</span>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 800px;">
        <el-form-item label="求助标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入求助标题" maxlength="100" />
        </el-form-item>
        
        <el-form-item label="求助类型" prop="helpType">
          <el-select v-model="form.helpType" placeholder="请选择求助类型" style="width: 100%;">
            <el-option label="日常代劳" value="daily" />
            <el-option label="陪护照顾" value="care" />
            <el-option label="学习辅导" value="study" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="求助内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请详细描述您的求助需求"
          />
        </el-form-item>
        
        <el-form-item label="求助地点">
          <el-input v-model="form.location" placeholder="请输入求助地点" maxlength="200" />
        </el-form-item>
        
        <el-form-item label="截止时间">
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            placeholder="选择截止时间"
            style="width: 100%;"
          />
        </el-form-item>
        
        <el-form-item label="报酬说明">
          <el-input v-model="form.reward" placeholder="请输入报酬说明（可选）" maxlength="100" />
        </el-form-item>
        
        <el-form-item label="联系方式">
          <el-input v-model="form.contactWay" placeholder="请输入联系方式（可选）" maxlength="100" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            发布求助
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
import { createHelp } from '@/api/help'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  title: '',
  helpType: '',
  content: '',
  location: '',
  deadline: null,
  reward: '',
  contactWay: '',
  images: ''
})

const rules = {
  title: [{ required: true, message: '请输入求助标题', trigger: 'blur' }],
  helpType: [{ required: true, message: '请选择求助类型', trigger: 'change' }],
  content: [
    { required: true, message: '请输入求助内容', trigger: 'blur' },
    { min: 10, message: '内容不能少于10个字', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = { ...form }
    if (form.deadline) {
      data.deadline = form.deadline.toISOString()
    }
    await createHelp(data)
    ElMessage.success('发布成功')
    router.push('/help')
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
.publish-container {
  :deep(.el-form) {
    max-width: 800px;
    margin: 0 auto;
  }
}
</style>
