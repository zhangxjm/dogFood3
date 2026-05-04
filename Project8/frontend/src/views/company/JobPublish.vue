<template>
  <div class="job-publish-page container">
    <div class="page-header">
      <h1 class="page-title">{{ isEdit ? '编辑岗位' : '发布新岗位' }}</h1>
    </div>
    
    <div class="card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
      >
        <el-form-item label="岗位标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入岗位标题，如：校园快递分拣员"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位分类" prop="category_id">
              <el-select
                v-model="form.category_id"
                placeholder="请选择岗位分类"
                style="width: 100%;"
              >
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作地点" prop="location">
              <el-input
                v-model="form.location"
                placeholder="请输入工作地点"
                maxlength="100"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="薪资下限" prop="salary_min">
              <el-input-number
                v-model="form.salary_min"
                :min="0"
                :max="99999"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="薪资上限" prop="salary_max">
              <el-input-number
                v-model="form.salary_max"
                :min="0"
                :max="99999"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="薪资单位" prop="salary_unit">
              <el-select v-model="form.salary_unit" placeholder="请选择" style="width: 100%;">
                <el-option label="元" value="元" />
                <el-option label="K" value="K" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="薪资类型" prop="salary_type">
              <el-select v-model="form.salary_type" placeholder="请选择" style="width: 100%;">
                <el-option label="时薪" value="hourly" />
                <el-option label="日薪" value="daily" />
                <el-option label="月薪" value="monthly" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作时间" prop="work_time">
              <el-input
                v-model="form.work_time"
                placeholder="如：每天9:00-18:00，或周末双休"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作天数" prop="work_days">
              <el-input
                v-model="form.work_days"
                placeholder="如：每周5天，或至少10天"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="start_date">
              <el-date-picker
                v-model="form.start_date"
                type="date"
                placeholder="选择开始日期"
                style="width: 100%;"
                :disabled-date="disabledStartDate"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="end_date">
              <el-date-picker
                v-model="form.end_date"
                type="date"
                placeholder="选择结束日期（可选）"
                style="width: 100%;"
                :disabled-date="disabledEndDate"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="岗位描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述岗位的工作内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="岗位要求" prop="requirements">
          <el-input
            v-model="form.requirements"
            type="textarea"
            :rows="3"
            placeholder="请描述岗位的任职要求（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="福利待遇" prop="benefits">
          <el-input
            v-model="form.benefits"
            type="textarea"
            :rows="3"
            placeholder="请描述岗位的福利待遇（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contact_person">
              <el-input v-model="form.contact_person" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contact_phone">
              <el-input v-model="form.contact_phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="岗位标签">
          <el-switch v-model="form.is_hot" active-text="热门岗位" />
          <el-switch v-model="form.is_recommended" active-text="推荐岗位" class="ml-20" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit" size="large">
            {{ isEdit ? '保存修改' : '发布岗位' }}
          </el-button>
          <el-button @click="$router.back()" size="large">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import api from '@/api'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const form = reactive({
  title: '',
  category_id: null,
  location: '',
  salary_min: 100,
  salary_max: 200,
  salary_unit: '元',
  salary_type: 'daily',
  work_time: '',
  work_days: '',
  start_date: '',
  end_date: '',
  description: '',
  requirements: '',
  benefits: '',
  contact_person: '',
  contact_phone: '',
  location_detail: '',
  is_hot: false,
  is_recommended: false
})

const rules = {
  title: [
    { required: true, message: '请输入岗位标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  category_id: [
    { required: true, message: '请选择岗位分类', trigger: 'change' }
  ],
  location: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  salary_min: [
    { required: true, message: '请输入薪资下限', trigger: 'blur' }
  ],
  salary_max: [
    { required: true, message: '请输入薪资上限', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入岗位描述', trigger: 'blur' },
    { min: 10, message: '描述至少10个字', trigger: 'blur' }
  ]
}

const disabledStartDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const disabledEndDate = (time) => {
  if (form.start_date) {
    return time.getTime() < new Date(form.start_date).getTime()
  }
  return time.getTime() < Date.now() - 8.64e7
}

const loadCategories = async () => {
  try {
    const response = await api.category.getList()
    if (response.success) {
      categories.value = response.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadJobDetail = async () => {
  if (!isEdit.value) return
  
  try {
    const response = await api.job.getDetail(route.params.id)
    if (response.success) {
      const data = response.data
      form.title = data.title || ''
      form.category_id = data.category_id
      form.location = data.location || ''
      form.salary_min = data.salary_min
      form.salary_max = data.salary_max
      form.salary_unit = data.salary_unit || '元'
      form.salary_type = data.salary_type || 'daily'
      form.work_time = data.work_time || ''
      form.work_days = data.work_days || ''
      form.start_date = data.start_date || ''
      form.end_date = data.end_date || ''
      form.description = data.description || ''
      form.requirements = data.requirements || ''
      form.benefits = data.benefits || ''
      form.contact_person = data.contact_person || ''
      form.contact_phone = data.contact_phone || ''
      form.location_detail = data.location_detail || ''
      form.is_hot = !!data.is_hot
      form.is_recommended = !!data.is_recommended
    }
  } catch (error) {
    console.error('加载岗位详情失败:', error)
    ElMessage.error('加载岗位详情失败')
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (form.salary_max < form.salary_min) {
    ElMessage.error('薪资上限不能低于薪资下限')
    return
  }
  
  submitting.value = true
  try {
    const submitData = { ...form }
    
    if (!submitData.start_date) {
      delete submitData.start_date
    }
    if (!submitData.end_date) {
      delete submitData.end_date
    }
    
    let response
    if (isEdit.value) {
      response = await api.job.update(route.params.id, submitData)
    } else {
      response = await api.job.create(submitData)
    }
    
    if (response.success) {
      ElMessage.success(isEdit.value ? '修改成功' : '发布成功')
      router.push('/my-jobs')
    } else {
      ElMessage.error(response.message || (isEdit.value ? '修改失败' : '发布失败'))
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCategories()
  if (isEdit.value) {
    loadJobDetail()
  }
})
</script>

<style scoped>
.job-publish-page {
  min-height: calc(100vh - 60px - 200px);
  
  .page-header {
    margin-bottom: 20px;
  }
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>
