<template>
  <div class="categories">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增分类
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="支出分类" name="expense">
          <el-row :gutter="20">
            <el-col :span="6" v-for="cat in expenseCategories" :key="cat.id">
              <el-card class="category-card" :body-style="{ padding: '20px' }">
                <div class="category-content">
                  <div
                    class="category-icon"
                    :style="{ backgroundColor: cat.color }"
                  >
                    <el-icon :size="24" color="#fff">
                      <component :is="cat.icon || 'Folder'" />
                    </el-icon>
                  </div>
                  <div class="category-info">
                    <div class="category-name">{{ cat.name }}</div>
                    <div class="category-count">
                      {{ cat.transaction_count }} 条记录
                    </div>
                  </div>
                  <div class="category-actions">
                    <el-button
                      link
                      type="primary"
                      @click="handleEdit(cat)"
                      :disabled="cat.is_default"
                    >
                      <el-icon><Edit /></el-icon>
                    </el-button>
                    <el-button
                      link
                      type="danger"
                      @click="handleDelete(cat)"
                      :disabled="cat.is_default || cat.transaction_count > 0"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
                <el-tag
                  v-if="cat.is_default"
                  type="info"
                  size="small"
                  style="margin-top: 10px"
                  >默认分类</el-tag
                >
              </el-card>
            </el-col>
          </el-row>
          <el-empty
            v-if="expenseCategories.length === 0"
            description="暂无支出分类"
          />
        </el-tab-pane>

        <el-tab-pane label="收入分类" name="income">
          <el-row :gutter="20">
            <el-col :span="6" v-for="cat in incomeCategories" :key="cat.id">
              <el-card class="category-card" :body-style="{ padding: '20px' }">
                <div class="category-content">
                  <div
                    class="category-icon"
                    :style="{ backgroundColor: cat.color }"
                  >
                    <el-icon :size="24" color="#fff">
                      <component :is="cat.icon || 'Folder'" />
                    </el-icon>
                  </div>
                  <div class="category-info">
                    <div class="category-name">{{ cat.name }}</div>
                    <div class="category-count">
                      {{ cat.transaction_count }} 条记录
                    </div>
                  </div>
                  <div class="category-actions">
                    <el-button
                      link
                      type="primary"
                      @click="handleEdit(cat)"
                      :disabled="cat.is_default"
                    >
                      <el-icon><Edit /></el-icon>
                    </el-button>
                    <el-button
                      link
                      type="danger"
                      @click="handleDelete(cat)"
                      :disabled="cat.is_default || cat.transaction_count > 0"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
                <el-tag
                  v-if="cat.is_default"
                  type="info"
                  size="small"
                  style="margin-top: 10px"
                  >默认分类</el-tag
                >
              </el-card>
            </el-col>
          </el-row>
          <el-empty
            v-if="incomeCategories.length === 0"
            description="暂无收入分类"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editMode ? '编辑分类' : '新增分类'"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="类型" v-if="!editMode">
          <el-radio-group v-model="form.type">
            <el-radio value="expense">支出</el-radio>
            <el-radio value="income">收入</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-select
            v-model="form.icon"
            placeholder="选择图标"
            style="width: 100%"
          >
            <el-option label="文件夹" value="Folder" />
            <el-option label="钱袋" value="Wallet" />
            <el-option label="购物袋" value="ShoppingBag" />
            <el-option label="餐具" value="KnifeFork" />
            <el-option label="汽车" value="Van" />
            <el-option label="视频" value="VideoCamera" />
            <el-option label="建筑" value="OfficeBuilding" />
            <el-option label="医疗包" value="MedKit" />
            <el-option label="书本" value="Reading" />
            <el-option label="礼品" value="Present" />
            <el-option label="趋势图" value="TrendCharts" />
          </el-select>
        </el-form-item>
        <el-form-item label="颜色">
          <el-select
            v-model="form.color"
            placeholder="选择颜色"
            style="width: 100%"
          >
            <el-option :value="'#409EFF'">
              <span :style="{ color: '#409EFF' }">■ 蓝色</span>
            </el-option>
            <el-option :value="'#67C23A'">
              <span :style="{ color: '#67C23A' }">■ 绿色</span>
            </el-option>
            <el-option :value="'#E6A23C'">
              <span :style="{ color: '#E6A23C' }">■ 黄色</span>
            </el-option>
            <el-option :value="'#F56C6C'">
              <span :style="{ color: '#F56C6C' }">■ 红色</span>
            </el-option>
            <el-option :value="'#909399'">
              <span :style="{ color: '#909399' }">■ 灰色</span>
            </el-option>
            <el-option :value="'#9B59B6'">
              <span :style="{ color: '#9B59B6' }">■ 紫色</span>
            </el-option>
            <el-option :value="'#1ABC9C'">
              <span :style="{ color: '#1ABC9C' }">■ 青色</span>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting"
          >确定</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { categoryApi } from '../api'

const activeTab = ref('expense')
const dialogVisible = ref(false)
const editMode = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const categories = ref([])

const expenseCategories = computed(() => {
  return categories.value.filter(cat => cat.type === 'expense')
})

const incomeCategories = computed(() => {
  return categories.value.filter(cat => cat.type === 'income')
})

const form = reactive({
  type: 'expense',
  name: '',
  icon: 'Folder',
  color: '#409EFF'
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const editId = ref(null)

const loadCategories = async () => {
  try {
    const { data } = await categoryApi.getList()
    categories.value = data
  } catch (error) {
    console.error('Load categories error:', error)
  }
}

const handleAdd = () => {
  editMode.value = false
  editId.value = null
  form.type = activeTab.value
  form.name = ''
  form.icon = 'Folder'
  form.color = '#409EFF'
  dialogVisible.value = true
}

const handleEdit = (cat) => {
  editMode.value = true
  editId.value = cat.id
  form.type = cat.type
  form.name = cat.name
  form.icon = cat.icon || 'Folder'
  form.color = cat.color
  dialogVisible.value = true
}

const handleDelete = async (cat) => {
  try {
    await ElMessageBox.confirm(`确定要删除分类「${cat.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await categoryApi.delete(cat.id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch {
    // 取消
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (editMode.value && editId.value) {
          await categoryApi.update(editId.value, {
            name: form.name,
            icon: form.icon,
            color: form.color
          })
          ElMessage.success('更新成功')
        } else {
          await categoryApi.create({
            name: form.name,
            type: form.type,
            icon: form.icon,
            color: form.color
          })
          ElMessage.success('添加成功')
        }

        dialogVisible.value = false
        loadCategories()
      } catch (error) {
        console.error('Submit error:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-card {
  margin-bottom: 20px;
  cursor: default;
  transition: all 0.3s;
}

.category-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.category-content {
  display: flex;
  align-items: center;
}

.category-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.category-info {
  flex: 1;
  margin-left: 16px;
}

.category-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.category-count {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.category-actions {
  display: flex;
  gap: 8px;
}
</style>
