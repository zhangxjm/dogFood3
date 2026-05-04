<template>
  <div class="editor-page">
    <div class="editor-container">
      <div class="editor-toolbar">
        <h3>贺卡编辑器</h3>
        <div class="toolbar-actions">
          <el-button @click="saveCard">
            <el-icon><DocumentAdd /></el-icon>
            保存贺卡
          </el-button>
          <el-button type="primary" @click="saveAndShare" :loading="sharing">
            <el-icon><Share /></el-icon>
            保存并分享
          </el-button>
        </div>
      </div>

      <div class="editor-layout">
        <div class="settings-panel">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="文字设置" name="text">
              <el-form label-position="top" class="settings-form">
                <el-form-item label="贺卡标题">
                  <el-input v-model="cardForm.title" placeholder="请输入贺卡标题" />
                </el-form-item>
                
                <el-form-item label="贺卡内容">
                  <el-input
                    v-model="cardForm.custom_text"
                    type="textarea"
                    :rows="6"
                    placeholder="请输入贺卡内容，支持换行"
                  />
                </el-form-item>
                
                <el-form-item label="字体">
                  <el-select v-model="cardForm.font" placeholder="选择字体" style="width: 100%">
                    <el-option label="Arial" value="Arial" />
                    <el-option label="Times New Roman" value="Times New Roman" />
                    <el-option label="SimHei" value="SimHei" />
                    <el-option label="Microsoft YaHei" value="Microsoft YaHei" />
                    <el-option label="Georgia" value="Georgia" />
                    <el-option label="Courier New" value="Courier New" />
                  </el-select>
                </el-form-item>
                
                <el-form-item label="字体大小">
                  <el-slider v-model="cardForm.font_size" :min="12" :max="72" :step="2" show-input />
                </el-form-item>
                
                <el-form-item label="字体颜色">
                  <el-color-picker v-model="cardForm.font_color" />
                </el-form-item>
                
                <el-form-item label="文字对齐">
                  <el-radio-group v-model="cardForm.text_align">
                    <el-radio-button label="left">左对齐</el-radio-button>
                    <el-radio-button label="center">居中</el-radio-button>
                    <el-radio-button label="right">右对齐</el-radio-button>
                  </el-radio-group>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="背景设置" name="background">
              <el-form label-position="top" class="settings-form">
                <el-form-item label="背景颜色">
                  <el-color-picker v-model="cardForm.background_color" />
                </el-form-item>
                
                <el-form-item label="选择预设模板">
                  <div class="template-list">
                    <div 
                      v-for="template in templates" 
                      :key="template.id"
                      class="template-item"
                      :class="{ active: selectedTemplateId === template.id }"
                      @click="selectTemplate(template)"
                    >
                      <div 
                        class="template-preview-small"
                        :style="{ backgroundColor: template.background_color }"
                      >
                        <el-image 
                          v-if="template.thumbnail_url"
                          :src="template.thumbnail_url" 
                          fit="cover"
                        />
                      </div>
                      <span class="template-name">{{ template.name }}</span>
                    </div>
                  </div>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </div>

        <div class="preview-panel">
          <div class="preview-wrapper">
            <div 
              class="card-preview"
              :style="cardPreviewStyle"
            >
              <el-image 
                v-if="cardForm.background_image"
                :src="cardForm.background_image"
                fit="cover"
                class="background-image"
              />
              <div 
                class="card-content"
                :style="cardContentStyle"
              >
                <h2 class="card-title">{{ cardForm.title || '贺卡标题' }}</h2>
                <p class="card-text">{{ cardForm.custom_text || '请输入贺卡内容...' }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showShareDialog" title="分享贺卡" width="500px">
      <div class="share-content" v-if="shareLink">
        <p>您的贺卡已创建成功！复制下方链接分享给朋友：</p>
        <el-input
          v-model="shareLink"
          readonly
          :suffix-icon="CopyDocument"
          @click="copyShareLink"
        />
        <p class="share-hint">点击链接可快速复制</p>
        
        <div class="share-preview">
          <h4>贺卡预览</h4>
          <div 
            class="share-card-preview"
            :style="cardPreviewStyle"
          >
            <el-image 
              v-if="cardForm.background_image"
              :src="cardForm.background_image"
              fit="cover"
              class="background-image"
            />
            <div 
              class="card-content"
              :style="cardContentStyle"
            >
              <h2 class="card-title">{{ cardForm.title }}</h2>
              <p class="card-text">{{ cardForm.custom_text }}</p>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showShareDialog = false">关闭</el-button>
        <el-button type="primary" @click="copyShareLink">
          <el-icon><CopyDocument /></el-icon>
          复制链接
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  DocumentAdd, Share, CopyDocument 
} from '@element-plus/icons-vue'
import api from '@/api'

const route = useRoute()
const router = useRouter()

const activeTab = ref('text')
const templates = ref([])
const selectedTemplateId = ref(null)
const sharing = ref(false)
const showShareDialog = ref(false)
const shareLink = ref('')
const savedCardId = ref(null)

const cardForm = ref({
  title: '',
  custom_text: '',
  font: 'Arial',
  font_size: 24,
  font_color: '#000000',
  text_align: 'center',
  background_color: '#ffffff',
  background_image: '',
  template_id: null,
  is_public: false
})

const cardPreviewStyle = computed(() => ({
  backgroundColor: cardForm.value.background_color
}))

const cardContentStyle = computed(() => ({
  fontFamily: cardForm.value.font,
  fontSize: `${cardForm.value.font_size}px`,
  color: cardForm.value.font_color,
  textAlign: cardForm.value.text_align
}))

const fetchTemplates = async () => {
  try {
    const response = await api.get('/templates', { params: { limit: 50 } })
    templates.value = response.data
  } catch (error) {
    console.error('获取模板失败:', error)
  }
}

const fetchTemplate = async (templateId) => {
  if (!templateId) return
  try {
    const response = await api.get(`/templates/${templateId}`)
    const template = response.data
    selectedTemplateId.value = template.id
    
    cardForm.value = {
      title: template.name,
      custom_text: template.default_text || '',
      font: template.default_font || 'Arial',
      font_size: template.default_font_size || 24,
      font_color: template.default_font_color || '#000000',
      text_align: template.default_text_align || 'center',
      background_color: template.background_color || '#ffffff',
      background_image: template.background_image || '',
      template_id: template.id,
      is_public: false
    }
    
    api.post(`/templates/${templateId}/use`).catch(() => {})
  } catch (error) {
    console.error('获取模板详情失败:', error)
  }
}

const selectTemplate = (template) => {
  fetchTemplate(template.id)
}

const validateCard = () => {
  if (!cardForm.value.title.trim()) {
    ElMessage.warning('请输入贺卡标题')
    return false
  }
  if (!cardForm.value.custom_text.trim()) {
    ElMessage.warning('请输入贺卡内容')
    return false
  }
  return true
}

const saveCard = async () => {
  if (!validateCard()) return
  
  try {
    const response = await api.post('/cards', cardForm.value)
    savedCardId.value = response.data.id
    ElMessage.success('贺卡保存成功')
    return response.data
  } catch (error) {
    console.error('保存贺卡失败:', error)
    throw error
  }
}

const saveAndShare = async () => {
  if (!validateCard()) return
  
  sharing.value = true
  try {
    let card = null
    if (savedCardId.value) {
      const response = await api.put(`/cards/${savedCardId.value}`, cardForm.value)
      card = response.data
    } else {
      card = await saveCard()
    }
    
    if (card) {
      const shareResponse = await api.post(`/cards/${card.id}/share`)
      const shareToken = shareResponse.data.share_token
      
      const baseUrl = window.location.origin
      shareLink.value = `${baseUrl}/shared/${shareToken}`
      showShareDialog.value = true
    }
  } catch (error) {
    console.error('分享贺卡失败:', error)
  } finally {
    sharing.value = false
  }
}

const copyShareLink = async () => {
  try {
    await navigator.clipboard.writeText(shareLink.value)
    ElMessage.success('链接已复制到剪贴板')
  } catch (error) {
    const input = document.createElement('textarea')
    input.value = shareLink.value
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('链接已复制到剪贴板')
  }
}

onMounted(() => {
  fetchTemplates()
  
  const templateId = route.params.templateId
  if (templateId) {
    fetchTemplate(parseInt(templateId))
  } else {
    cardForm.value = {
      title: '',
      custom_text: '',
      font: 'Arial',
      font_size: 24,
      font_color: '#000000',
      text_align: 'center',
      background_color: '#ffffff',
      background_image: '',
      template_id: null,
      is_public: false
    }
  }
})
</script>

<style scoped>
.editor-page {
  max-width: 1400px;
  margin: 0 auto;
}

.editor-container {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.editor-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid #ebeef5;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.editor-toolbar h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
}

.editor-layout {
  display: flex;
  min-height: 600px;
}

.settings-panel {
  width: 360px;
  border-right: 1px solid #ebeef5;
  padding: 20px;
  overflow-y: auto;
}

.settings-form {
  padding: 10px 0;
}

.template-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.template-item {
  cursor: pointer;
  border: 2px solid transparent;
  border-radius: 8px;
  padding: 8px;
  transition: all 0.3s;
}

.template-item:hover {
  border-color: #409eff;
  background: #ecf5ff;
}

.template-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.template-preview-small {
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  margin-bottom: 8px;
}

.template-preview-small .el-image {
  width: 100%;
  height: 100%;
}

.template-name {
  display: block;
  text-align: center;
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.preview-panel {
  flex: 1;
  padding: 40px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-wrapper {
  width: 100%;
  max-width: 500px;
}

.card-preview {
  aspect-ratio: 3/4;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.background-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.card-content {
  position: relative;
  z-index: 1;
  padding: 40px;
  width: 100%;
}

.card-title {
  font-size: 1.5em;
  margin-bottom: 20px;
  font-weight: 600;
}

.card-text {
  line-height: 1.8;
  white-space: pre-wrap;
}

.share-content {
  text-align: center;
}

.share-content > p {
  margin-bottom: 20px;
  color: #606266;
}

.share-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.share-preview {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.share-preview h4 {
  margin-bottom: 16px;
  color: #303133;
}

.share-card-preview {
  aspect-ratio: 3/4;
  max-width: 300px;
  margin: 0 auto;
  border-radius: 8px;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.share-card-preview .card-content {
  padding: 20px;
  font-size: 14px;
}

.share-card-preview .card-title {
  font-size: 1.3em;
  margin-bottom: 15px;
}
</style>
