<template>
  <div class="publish">
    <el-card shadow="hover">
      <template #header>
        <h3 style="margin: 0;">发布新作品</h3>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 800px;">
        <el-form-item label="作品类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="illustration">插画作品</el-radio>
            <el-radio label="novel">小说作品</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="作品标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入作品标题" maxlength="100" show-word-limit />
        </el-form-item>
        
        <el-form-item label="作品分类" prop="category_id">
          <el-select v-model="form.category_id" placeholder="请选择分类" style="width: 100%;">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="作品封面" prop="cover">
          <el-upload
            action="#"
            :auto-upload="false"
            :on-change="handleCoverChange"
            :limit="1"
          >
            <el-button type="primary">上传封面</el-button>
            <template #tip>
              <div class="el-upload__tip">建议尺寸 800x600，支持 jpg、png 格式</div>
            </template>
          </el-upload>
          <div v-if="form.cover" style="margin-top: 10px;">
            <div style="width: 200px; height: 150px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 4px;"></div>
          </div>
        </el-form-item>
        
        <el-form-item label="作品简介" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入作品简介"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="作品内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="12"
            placeholder="请输入作品内容，插画作品可填写作品描述，小说作品填写正文内容"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            <el-icon><Upload /></el-icon>
            发布作品
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

export default {
  name: 'Publish',
  setup() {
    const router = useRouter()
    const formRef = ref(null)
    const submitting = ref(false)
    const categories = ref([])
    
    const form = reactive({
      type: 'illustration',
      title: '',
      category_id: null,
      cover: '',
      description: '',
      content: ''
    })
    
    const rules = {
      title: [{ required: true, message: '请输入作品标题', trigger: 'blur' }],
      category_id: [{ required: true, message: '请选择分类', trigger: 'change' }],
      description: [{ required: true, message: '请输入作品简介', trigger: 'blur' }],
      content: [{ required: true, message: '请输入作品内容', trigger: 'blur' }]
    }
    
    const handleCoverChange = (file) => {
      form.cover = file.name
    }
    
    const loadCategories = async () => {
      try {
        const type = form.type === 'illustration' ? 'illustration' : 'novel'
        const res = await axios.get(`/api/categories?type=${type}`)
        categories.value = res.data
        form.category_id = null
      } catch (err) {
        console.error('加载分类失败:', err)
      }
    }
    
    watch(() => form.type, () => {
      loadCategories()
    })
    
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            const user = localStorage.getItem('currentUser')
            if (!user) {
              ElMessage.warning('请先登录')
              submitting.value = false
              return
            }
            const currentUser = JSON.parse(user)
            
            if (!form.cover) {
              form.cover = `/static/cover_${form.type}.png`
            }
            
            const res = await axios.post('/api/works', form, {
              params: { author_id: currentUser.id }
            })
            
            ElMessage.success('作品发布成功！')
            router.push(`/work/${res.data.id}`)
          } catch (err) {
            ElMessage.error('发布失败，请重试')
            console.error(err)
          } finally {
            submitting.value = false
          }
        }
      })
    }
    
    const resetForm = () => {
      if (formRef.value) {
        formRef.value.resetFields()
      }
    }
    
    onMounted(() => {
      loadCategories()
    })
    
    return {
      formRef,
      submitting,
      categories,
      form,
      rules,
      handleCoverChange,
      handleSubmit,
      resetForm
    }
  }
}
</script>

<style scoped>
.publish :deep(.el-card__body) {
  padding: 30px;
}
</style>
