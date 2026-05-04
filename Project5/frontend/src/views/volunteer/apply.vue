<template>
  <div class="apply-container">
    <el-card>
      <template #header>
        <span>志愿者申请</span>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" style="max-width: 900px;">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="volunteerName">
              <el-input v-model="form.volunteerName" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号">
              <el-input v-model="form.idCard" placeholder="请输入身份证号（可选）" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="0">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker
                v-model="form.birthDate"
                type="date"
                placeholder="选择出生日期"
                style="width: 100%;"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="居住地址">
              <el-input v-model="form.address" placeholder="请输入居住地址" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="技能特长">
          <el-input
            v-model="form.skills"
            type="textarea"
            :rows="3"
            placeholder="请描述您的技能特长，如：电脑维修、家政服务、心理咨询等"
          />
        </el-form-item>
        
        <el-form-item label="服务领域">
          <el-input
            v-model="form.serviceAreas"
            type="textarea"
            :rows="3"
            placeholder="请描述您愿意服务的领域，如：老人陪护、儿童辅导、社区活动等"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            提交申请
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
import { applyVolunteer } from '@/api/volunteer'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  volunteerName: '',
  phone: '',
  idCard: '',
  gender: null,
  birthDate: null,
  address: '',
  skills: '',
  serviceAreas: '',
  photo: ''
})

const rules = {
  volunteerName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await applyVolunteer(form)
    ElMessage.success('申请已提交，请等待审核')
    router.push('/volunteer')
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
.apply-container {
  :deep(.el-form) {
    max-width: 900px;
    margin: 0 auto;
  }
}
</style>
