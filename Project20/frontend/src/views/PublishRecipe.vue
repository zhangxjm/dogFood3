<template>
  <div class="publish-page">
    <div class="container">
      <h1 class="page-title">{{ isEdit ? '编辑菜谱' : '发布菜谱' }}</h1>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        class="publish-form"
      >
        <el-card class="form-card">
          <template #header>
            <span><el-icon><Document /></el-icon> 基本信息</span>
          </template>
          
          <el-form-item label="菜谱名称" prop="title">
            <el-input v-model="form.title" placeholder="请输入菜谱名称" maxlength="100" />
          </el-form-item>
          
          <el-form-item label="菜谱简介" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="请输入菜谱简介"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="封面图片" prop="cover_image">
            <el-upload
              ref="uploadRef"
              class="cover-uploader"
              action="/api/recipes/"
              :auto-upload="false"
              :on-change="handleCoverChange"
              :show-file-list="false"
              accept="image/*"
            >
              <div v-if="form.cover_image" class="cover-preview">
                <img :src="form.cover_image" class="cover-image" />
                <div class="cover-overlay">
                  <el-icon><Edit /></el-icon>
                  <span>更换图片</span>
                </div>
              </div>
              <div v-else class="cover-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <p>点击上传封面图片</p>
              </div>
            </el-upload>
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="分类" prop="category">
                <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="菜系" prop="cuisine">
                <el-select v-model="form.cuisine" placeholder="请选择菜系" style="width: 100%">
                  <el-option
                    v-for="cuisine in cuisines"
                    :key="cuisine.id"
                    :label="cuisine.name"
                    :value="cuisine.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="难度" prop="difficulty">
                <el-select v-model="form.difficulty" placeholder="请选择难度" style="width: 100%">
                  <el-option label="简单" value="easy" />
                  <el-option label="中等" value="medium" />
                  <el-option label="困难" value="hard" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="烹饪时间">
                <el-input-number
                  v-model="form.cook_time"
                  :min="1"
                  :max="999"
                  style="width: 100%"
                />
                <span class="unit">分钟</span>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="用餐人数">
                <el-input-number
                  v-model="form.servings"
                  :min="1"
                  :max="99"
                  style="width: 100%"
                />
                <span class="unit">人份</span>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <el-card class="form-card">
          <template #header>
            <div class="flex-between">
              <span><el-icon><List /></el-icon> 食材用料</span>
              <el-button type="primary" link @click="addIngredient">
                <el-icon><Plus /></el-icon> 添加食材
              </el-button>
            </div>
          </template>
          
          <div class="ingredients-list" v-if="form.ingredients.length > 0">
            <div
              class="ingredient-row"
              v-for="(ingredient, index) in form.ingredients"
              :key="index"
            >
              <span class="index">{{ index + 1 }}</span>
              <el-input
                v-model="ingredient.name"
                placeholder="食材名称"
                style="flex: 1"
              />
              <el-input
                v-model="ingredient.quantity"
                placeholder="用量"
                style="width: 120px"
              />
              <el-input
                v-model="ingredient.unit"
                placeholder="单位"
                style="width: 80px"
              />
              <el-button type="danger" link @click="removeIngredient(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          <el-empty v-else description="暂无食材，请添加" :image-size="60" />
        </el-card>

        <el-card class="form-card">
          <template #header>
            <div class="flex-between">
              <span><el-icon><Edit /></el-icon> 做法步骤</span>
              <el-button type="primary" link @click="addStep">
                <el-icon><Plus /></el-icon> 添加步骤
              </el-button>
            </div>
          </template>
          
          <div class="steps-list" v-if="form.steps.length > 0">
            <div
              class="step-row"
              v-for="(step, index) in form.steps"
              :key="index"
            >
              <div class="step-header">
                <span class="step-number">步骤 {{ index + 1 }}</span>
                <el-button type="danger" link @click="removeStep(index)">
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </div>
              <el-form-item>
                <el-input
                  v-model="step.description"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入步骤描述"
                />
              </el-form-item>
              <el-form-item>
                <label class="step-label">步骤图片（可选）</label>
                <el-upload
                  class="step-uploader"
                  :auto-upload="false"
                  :on-change="(file) => handleStepImageChange(file, index)"
                  :show-file-list="false"
                  accept="image/*"
                >
                  <div v-if="step.image" class="step-image-preview">
                    <img :src="step.image" />
                  </div>
                  <div v-else class="step-image-placeholder">
                    <el-icon><Plus /></el-icon>
                    <span>上传图片</span>
                  </div>
                </el-upload>
              </el-form-item>
            </div>
          </div>
          <el-empty v-else description="暂无步骤，请添加" :image-size="60" />
        </el-card>

        <el-card class="form-card">
          <template #header>
            <span><el-icon><Picture /></el-icon> 作品图片（可选）</span>
          </template>
          
          <el-upload
            class="images-uploader"
            :auto-upload="false"
            :on-change="handleImagesChange"
            :on-remove="handleImagesRemove"
            :file-list="imageFileList"
            list-type="picture-card"
            accept="image/*"
            :limit="9"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多可上传9张图片</div>
        </el-card>

        <div class="form-actions">
          <el-button :loading="saving" size="large" @click="saveDraft">
            保存草稿
          </el-button>
          <el-button type="primary" :loading="submitting" size="large" @click="submitRecipe">
            提交审核
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const uploadRef = ref(null)
const saving = ref(false)
const submitting = ref(false)
const categories = ref([])
const cuisines = ref([])
const imageFileList = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  description: '',
  cover_image: '',
  coverImageFile: null,
  category: null,
  cuisine: null,
  difficulty: 'medium',
  cook_time: 30,
  servings: 2,
  ingredients: [],
  steps: [],
  images: [],
  status: 'draft',
})

const rules = {
  title: [{ required: true, message: '请输入菜谱名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入菜谱简介', trigger: 'blur' }],
}

const fetchCategories = async () => {
  try {
    const response = await api.get('/api/categories/')
    categories.value = response.data.results || response.data
  } catch (error) {
    console.error('Failed to fetch categories:', error)
  }
}

const fetchCuisines = async () => {
  try {
    const response = await api.get('/api/cuisines/')
    cuisines.value = response.data.results || response.data
  } catch (error) {
    console.error('Failed to fetch cuisines:', error)
  }
}

const fetchRecipe = async () => {
  if (!isEdit.value) return
  try {
    const id = route.params.id
    const response = await api.get(`/api/recipes/${id}/`)
    const data = response.data
    form.title = data.title
    form.description = data.description
    form.cover_image = data.cover_image
    form.category = data.category
    form.cuisine = data.cuisine
    form.difficulty = data.difficulty
    form.cook_time = data.cook_time
    form.servings = data.servings
    form.ingredients = data.ingredients || []
    form.steps = data.steps || []
    form.images = data.images || []
    form.status = data.status
  } catch (error) {
    console.error('Failed to fetch recipe:', error)
  }
}

const handleCoverChange = (file) => {
  form.coverImageFile = file.raw
  const reader = new FileReader()
  reader.onload = (e) => {
    form.cover_image = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const handleStepImageChange = (file, index) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    form.steps[index].image = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const handleImagesChange = (file, fileList) => {
  imageFileList.value = fileList
}

const handleImagesRemove = (file, fileList) => {
  imageFileList.value = fileList
}

const addIngredient = () => {
  form.ingredients.push({
    name: '',
    quantity: '',
    unit: '',
    sort_order: form.ingredients.length,
  })
}

const removeIngredient = (index) => {
  form.ingredients.splice(index, 1)
}

const addStep = () => {
  form.steps.push({
    step_number: form.steps.length + 1,
    description: '',
    image: '',
    duration: null,
  })
}

const removeStep = (index) => {
  form.steps.splice(index, 1)
  form.steps.forEach((step, i) => {
    step.step_number = i + 1
  })
}

const validateForm = async () => {
  if (!formRef.value) return false
  
  try {
    await formRef.value.validate()
    return true
  } catch {
    return false
  }
}

const prepareFormData = () => {
  const formData = new FormData()
  
  formData.append('title', form.title)
  formData.append('description', form.description)
  formData.append('difficulty', form.difficulty)
  formData.append('cook_time', form.cook_time)
  formData.append('servings', form.servings)
  
  if (form.category) formData.append('category', form.category)
  if (form.cuisine) formData.append('cuisine', form.cuisine)
  
  if (form.coverImageFile) {
    formData.append('cover_image', form.coverImageFile)
  }
  
  formData.append('status', form.status)
  
  formData.append('ingredients', JSON.stringify(form.ingredients))
  formData.append('steps', JSON.stringify(form.steps))
  
  return formData
}

const saveDraft = async () => {
  const valid = await validateForm()
  if (!valid) return
  
  saving.value = true
  form.status = 'draft'
  
  try {
    const formData = prepareFormData()
    
    if (isEdit.value) {
      await api.patch(`/api/recipes/${route.params.id}/`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
    } else {
      await api.post('/api/recipes/', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
    }
    
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('Failed to save draft:', error)
  } finally {
    saving.value = false
  }
}

const submitRecipe = async () => {
  const valid = await validateForm()
  if (!valid) return
  
  if (form.ingredients.length === 0) {
    ElMessage.warning('请至少添加一种食材')
    return
  }
  
  if (form.steps.length === 0) {
    ElMessage.warning('请至少添加一个步骤')
    return
  }
  
  try {
    await ElMessageBox.confirm('确认提交审核吗？提交后将无法修改，等待管理员审核。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  
  submitting.value = true
  form.status = 'pending'
  
  try {
    const formData = prepareFormData()
    
    if (isEdit.value) {
      await api.patch(`/api/recipes/${route.params.id}/`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
    } else {
      await api.post('/api/recipes/', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
    }
    
    ElMessage.success('提交成功，请等待审核')
    router.push('/my-recipes')
  } catch (error) {
    console.error('Failed to submit recipe:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchCategories()
  fetchCuisines()
  fetchRecipe()
})
</script>

<style scoped>
.publish-page {
  background: #f5f5f5;
  min-height: calc(100vh - 140px);
  padding: 20px 0;
}

.page-title {
  font-size: 28px;
  margin-bottom: 20px;
  color: #333;
}

.form-card {
  margin-bottom: 20px;
}

.form-card :deep(.el-card__header) {
  background: #f5f7fa;
}

.unit {
  margin-left: 8px;
  color: #999;
}

.cover-uploader {
  width: 300px;
  height: 200px;
}

.cover-preview {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border-radius: 8px;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}

.cover-preview:hover .cover-overlay {
  opacity: 1;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #909399;
  cursor: pointer;
  transition: all 0.3s;
}

.cover-placeholder:hover {
  border-color: #409EFF;
  color: #409EFF;
}

.upload-icon {
  font-size: 36px;
  margin-bottom: 8px;
}

.ingredients-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ingredient-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.ingredient-row .index {
  width: 30px;
  height: 30px;
  background: #409EFF;
  color: #fff;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 12px;
  flex-shrink: 0;
}

.steps-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.step-row {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.step-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.step-number {
  font-weight: bold;
  color: #409EFF;
}

.step-label {
  display: block;
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
}

.step-uploader {
  width: 200px;
}

.step-image-preview,
.step-image-placeholder {
  width: 200px;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
}

.step-image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.step-image-placeholder {
  border: 2px dashed #dcdfe6;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #909399;
  cursor: pointer;
  transition: all 0.3s;
}

.step-image-placeholder:hover {
  border-color: #409EFF;
  color: #409EFF;
}

.images-uploader {
  margin-bottom: 12px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}
</style>
