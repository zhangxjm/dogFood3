<template>
  <div class="tags-page">
    <el-card class="mb-20">
      <template #header>
        <div class="card-header flex-between">
          <span>标签管理</span>
          <el-button type="primary" @click="handleAddTag">
            <el-icon><Plus /></el-icon> 新建标签
          </el-button>
        </div>
      </template>

      <div class="tag-list">
        <el-empty v-if="tags.length === 0 && !loading" description="暂无标签" />

        <el-row :gutter="20" v-else>
          <el-col :xs="12" :sm="8" :lg="6" v-for="tag in tags" :key="tag.id">
            <el-card class="tag-card" shadow="hover">
              <div class="tag-content flex-between">
                <div class="tag-info flex-center">
                  <div class="tag-color" :style="{ background: tag.color }"></div>
                  <div class="tag-name">{{ tag.name }}</div>
                </div>
                <div class="tag-count">
                  <span class="count-text">{{ tag.error_count || 0 }} 道</span>
                </div>
              </div>

              <template #footer>
                <div class="tag-actions flex-between">
                  <div class="tag-meta">
                    <el-tag v-if="tag.is_system" size="small" type="info">系统标签</el-tag>
                    <span v-else class="text-secondary">自定义标签</span>
                  </div>
                  <div class="action-btns" v-if="!tag.is_system">
                    <el-button type="primary" link size="small" @click="handleEditTag(tag)">
                      编辑
                    </el-button>
                    <el-button type="danger" link size="small" @click="handleDeleteTag(tag)">
                      删除
                    </el-button>
                  </div>
                </div>
              </template>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editMode ? '编辑标签' : '新建标签'" width="400px">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="标签颜色" prop="color">
          <el-color-picker v-model="formData.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTags, createTag, updateTag, deleteTag } from '@/api/error'

const loading = ref(false)
const tags = ref([])
const dialogVisible = ref(false)
const editMode = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const currentTag = ref(null)

const formData = reactive({
  name: '',
  color: '#409eff'
})

const rules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { min: 1, max: 20, message: '标签名称长度为 1-20 个字符', trigger: 'blur' }
  ]
}

const fetchTags = async () => {
  loading.value = true
  try {
    const res = await getTags()
    if (res.code === 200) {
      tags.value = res.data || []
    }
  } catch (error) {
    console.error('获取标签列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAddTag = () => {
  editMode.value = false
  currentTag.value = null
  formData.name = ''
  formData.color = '#409eff'
  dialogVisible.value = true
}

const handleEditTag = (tag) => {
  editMode.value = true
  currentTag.value = tag
  formData.name = tag.name
  formData.color = tag.color
  dialogVisible.value = true
}

const handleDeleteTag = async (tag) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签「${tag.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteTag(tag.id)
    ElMessage.success('删除成功')
    fetchTags()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (editMode.value && currentTag.value) {
          await updateTag(currentTag.value.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createTag(formData)
          ElMessage.success('创建成功')
        }

        dialogVisible.value = false
        fetchTags()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchTags()
})
</script>

<style lang="scss" scoped>
.tags-page {
  .card-header {
    font-weight: 600;
    font-size: 16px;
  }

  .tag-card {
    .tag-content {
      .tag-info {
        gap: 10px;

        .tag-color {
          width: 16px;
          height: 16px;
          border-radius: 50%;
        }

        .tag-name {
          font-size: 15px;
          font-weight: 600;
          color: #303133;
        }
      }

      .tag-count {
        .count-text {
          font-size: 14px;
          color: #409eff;
          font-weight: 600;
        }
      }
    }

    .tag-actions {
      .tag-meta {
        font-size: 12px;
      }

      .action-btns {
        display: flex;
        gap: 5px;
      }
    }
  }

  .mb-20 {
    margin-bottom: 20px;
  }
}
</style>
