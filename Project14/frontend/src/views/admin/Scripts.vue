<template>
  <div class="admin-scripts" style="padding: 20px">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">剧本管理</span>
          <el-button type="primary" @click="showDialog = true">
            <el-icon><Plus /></el-icon>
            新增剧本
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" placeholder="搜索剧本名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filters.category" placeholder="选择分类" clearable style="width: 150px">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="filters.difficulty" placeholder="选择难度" clearable style="width: 120px">
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
            <el-option label="烧脑" value="extreme" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchScripts">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="scripts" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="剧本名称" min-width="200" />
        <el-table-column label="分类" width="100">
          <template #default="scope">
            {{ scope.row.category?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="难度" width="100">
          <template #default="scope">
            <el-tag :type="getDifficultyType(scope.row.difficulty)">
              {{ getDifficultyText(scope.row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="人数" width="100">
          <template #default="scope">
            {{ scope.row.min_players }}-{{ scope.row.max_players }}人
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="120">
          <template #default="scope">
            <el-rate v-model="scope.row.average_rating" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
              {{ scope.row.status === 'active' ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="热门" width="80" align="center">
          <template #default="scope">
            <el-switch v-model="scope.row.is_hot" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="推荐" width="80" align="center">
          <template #default="scope">
            <el-switch v-model="scope.row.is_recommended" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="editScript(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="deleteScript(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="fetchScripts"
        @current-change="fetchScripts"
      />
    </el-card>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑剧本' : '新增剧本'" width="700px">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="剧本名称" required>
              <el-input v-model="form.title" placeholder="请输入剧本名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" required>
              <el-select v-model="form.category" placeholder="选择分类" style="width: 100%">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="难度" required>
              <el-select v-model="form.difficulty" placeholder="选择难度" style="width: 100%">
                <el-option label="简单" value="easy" />
                <el-option label="中等" value="medium" />
                <el-option label="困难" value="hard" />
                <el-option label="烧脑" value="extreme" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最少人数" required>
              <el-input-number v-model="form.min_players" :min="2" :max="20" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最多人数" required>
              <el-input-number v-model="form.max_players" :min="2" :max="20" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="时长(分钟)" required>
              <el-input-number v-model="form.duration" :min="60" :max="480" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格(元)" required>
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标签">
          <el-select v-model="form.tags" multiple placeholder="选择标签" style="width: 100%">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="剧本描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入剧本描述" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio value="active">上架</el-radio>
                <el-radio value="inactive">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="热门推荐">
              <el-switch v-model="form.is_hot" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="店长推荐">
              <el-switch v-model="form.is_recommended" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveScript">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getScriptList, getCategories, getTags } from '@/api/scripts'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)

const scripts = ref([])
const categories = ref([])
const tags = ref([])

const filters = reactive({
  keyword: '',
  category: null,
  difficulty: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  title: '',
  category: null,
  difficulty: 'medium',
  min_players: 4,
  max_players: 8,
  duration: 240,
  price: 128,
  tags: [],
  description: '',
  status: 'active',
  is_hot: false,
  is_recommended: false
})

const getDifficultyType = (difficulty) => {
  const types = { easy: 'success', medium: 'warning', hard: 'danger', extreme: 'danger' }
  return types[difficulty] || 'info'
}

const getDifficultyText = (difficulty) => {
  const texts = { easy: '简单', medium: '中等', hard: '困难', extreme: '烧脑' }
  return texts[difficulty] || '未知'
}

const fetchScripts = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.pageSize,
      search: filters.keyword,
      category: filters.category,
      difficulty: filters.difficulty
    }
    const res = await getScriptList(params)
    if (res) {
      scripts.value = res.results || []
      pagination.total = res.count || 0
    }
  } catch (error) {
    ElMessage.error('获取剧本列表失败')
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    if (res) {
      categories.value = res.results || []
    }
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const fetchTags = async () => {
  try {
    const res = await getTags()
    if (res) {
      tags.value = res.results || []
    }
  } catch (error) {
    console.error('获取标签失败', error)
  }
}

const resetFilters = () => {
  filters.keyword = ''
  filters.category = null
  filters.difficulty = null
  fetchScripts()
}

const editScript = (row) => {
  isEdit.value = true
  Object.assign(form, {
    ...row,
    category: row.category?.id
  })
  showDialog.value = true
}

const deleteScript = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除剧本「${row.title}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('删除成功')
    fetchScripts()
  } catch {
    // 用户取消
  }
}

const saveScript = () => {
  ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
  showDialog.value = false
  fetchScripts()
}

onMounted(() => {
  fetchCategories()
  fetchTags()
  fetchScripts()
})
</script>
