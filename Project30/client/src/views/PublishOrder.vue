<template>
  <Layout>
    <div class="publish-container">
      <el-card class="publish-card">
        <template #header>
          <span>发布订单</span>
        </template>
        
        <el-form 
          :model="form" 
          :rules="rules" 
          ref="formRef" 
          label-width="120px"
          class="publish-form"
        >
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="订单标题" prop="title">
                <el-input v-model="form.title" placeholder="请输入订单标题" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="订单分类" prop="category_id">
                <el-select v-model="form.category_id" placeholder="请选择订单分类" style="width: 100%">
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="订单描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请详细描述订单需求..."
            />
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="报酬金额" prop="reward">
                <el-input-number 
                  v-model="form.reward" 
                  :min="0" 
                  :precision="2"
                  :step="1"
                  style="width: 100%"
                >
                  <template #prefix>¥</template>
                </el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="截止时间" prop="deadline">
                <el-date-picker
                  v-model="form.deadline"
                  type="datetime"
                  placeholder="请选择截止时间"
                  style="width: 100%"
                  :disabled-date="disabledDate"
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-divider content-position="left">地点信息</el-divider>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="取件地点" prop="location_pickup">
                <el-input v-model="form.location_pickup" placeholder="请输入取件地点" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="送达地点" prop="location_dropoff">
                <el-input v-model="form.location_dropoff" placeholder="请输入送达地点" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-divider content-position="left">联系方式</el-divider>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="联系人" prop="contact_name">
                <el-input v-model="form.contact_name" placeholder="请输入联系人姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="联系电话" prop="contact_phone">
                <el-input v-model="form.contact_phone" placeholder="请输入联系电话" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="微信号" prop="contact_wechat">
                <el-input v-model="form.contact_wechat" placeholder="请输入微信号（选填）" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
              <el-icon><Plus /></el-icon>
              发布订单
            </el-button>
            <el-button size="large" @click="resetForm">
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import Layout from '@/components/Layout.vue'
import { createOrder } from '@/api/orders'
import { getCategories } from '@/api/categories'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)
const categories = ref([])

const form = reactive({
  title: '',
  description: '',
  reward: 0,
  category_id: null,
  deadline: null,
  location_pickup: '',
  location_dropoff: '',
  contact_name: '',
  contact_phone: '',
  contact_wechat: ''
})

const rules = {
  title: [
    { required: true, message: '请输入订单标题', trigger: 'blur' },
    { min: 2, max: 200, message: '标题长度需在2-200个字符之间', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入订单描述', trigger: 'blur' },
    { min: 10, message: '描述至少10个字符', trigger: 'blur' }
  ],
  category_id: [
    { required: true, message: '请选择订单分类', trigger: 'change' }
  ],
  reward: [
    { required: true, message: '请输入报酬金额', trigger: 'blur' },
    { type: 'number', min: 0, message: '报酬必须大于等于0', trigger: 'blur' }
  ],
  location_pickup: [
    { required: true, message: '请输入取件地点', trigger: 'blur' }
  ],
  location_dropoff: [
    { required: true, message: '请输入送达地点', trigger: 'blur' }
  ],
  contact_name: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contact_phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.categories || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    const orderData = {
      ...form,
      deadline: form.deadline ? dayjs(form.deadline).format('YYYY-MM-DD HH:mm:ss') : null
    }
    
    await createOrder(orderData)
    ElMessage.success('订单发布成功')
    router.push('/my-orders')
  } catch (error) {
    console.error('发布订单失败:', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formRef.value.resetFields()
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.publish-container {
  max-width: 1000px;
  margin: 0 auto;
}

.publish-card {
  margin-bottom: 20px;
}

.publish-form {
  max-width: 800px;
}
</style>
