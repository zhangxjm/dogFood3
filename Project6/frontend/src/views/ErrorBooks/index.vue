<template>
  <div class="error-books-page">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters">
        <el-form-item label="学科">
          <el-select v-model="filters.subject_id" placeholder="全部学科" clearable @change="handleFilterChange">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="filters.difficulty" placeholder="全部难度" clearable @change="handleFilterChange">
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="filters.tag_id" placeholder="全部标签" clearable @change="handleFilterChange">
            <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id">
              <span style="display: flex; align-items: center;">
                <span :style="{ display: 'inline-block', width: '10px', height: '10px', borderRadius: '50%', background: t.color, marginRight: '8px' }"></span>
                {{ t.name }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input
            v-model="filters.search"
            placeholder="搜索标题/内容"
            clearable
            @keyup.enter="handleFilterChange"
            @clear="handleFilterChange"
          >
            <template #append>
              <el-button @click="handleFilterChange">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="action-card mt-20">
      <div class="action-bar flex-between">
        <div class="action-left">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            批量删除
          </el-button>
        </div>
        <el-button type="primary" @click="goToAdd">
          <el-icon><Plus /></el-icon> 添加错题
        </el-button>
      </div>
    </el-card>

    <div class="error-list mt-20">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :lg="8" v-for="item in errorList" :key="item.id">
          <el-card class="error-card" shadow="hover">
            <div class="card-body">
              <div class="card-header flex-between">
                <div class="subject-tag" :style="{ background: item.subject_color || '#409eff' }">
                  {{ item.subject_name || '未分类' }}
                </div>
                <div class="card-actions">
                  <el-checkbox
                    :model-value="selectedIds.includes(item.id)"
                    @change="val => handleSelectItem(item.id, val)"
                  />
                  <el-icon
                    class="favorite-icon"
                    :class="{ active: item.is_favorite }"
                    @click.stop="handleToggleFavorite(item)"
                  >
                    <component :is="item.is_favorite ? 'StarFilled' : 'Star'" />
                  </el-icon>
                </div>
              </div>

              <div class="card-title" @click="goToDetail(item.id)">
                {{ item.title }}
              </div>

              <div class="card-content ellipsis-2" @click="goToDetail(item.id)">
                {{ item.question_content }}
              </div>

              <div class="card-tags mt-10">
                <el-tag
                  v-for="tag in item.tags"
                  :key="tag.id"
                  :color="tag.color"
                  size="small"
                  effect="light"
                  style="margin-right: 4px; margin-bottom: 4px;"
                >
                  {{ tag.name }}
                </el-tag>
              </div>

              <div class="card-footer flex-between mt-15">
                <div class="difficulty-tag">
                  <el-tag v-if="item.difficulty === 'easy'" size="small" type="success">简单</el-tag>
                  <el-tag v-else-if="item.difficulty === 'medium'" size="small" type="warning">中等</el-tag>
                  <el-tag v-else size="small" type="danger">困难</el-tag>
                </div>
                <div class="mastery-info">
                  <span class="text-secondary">掌握度: </span>
                  <el-rate
                    v-model="item.master_level"
                    :max="10"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value}/10"
                    :size="12"
                  />
                </div>
              </div>
            </div>

            <template #footer>
              <div class="card-footer-actions flex-between">
                <span class="create-time text-secondary">
                  {{ formatDate(item.created_at) }}
                </span>
                <div class="action-btns">
                  <el-button type="primary" link size="small" @click="goToPractice(item.id)">
                    练习
                  </el-button>
                  <el-button type="primary" link size="small" @click="goToEdit(item.id)">
                    编辑
                  </el-button>
                  <el-button type="danger" link size="small" @click="handleDelete(item)">
                    删除
                  </el-button>
                </div>
              </div>
            </template>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="errorList.length === 0 && !loading" description="暂无错题" />

      <div class="pagination-wrapper mt-20" v-if="total > 0">
        <el-pagination
          v-model:current-page="filters.page"
          v-model:page-size="filters.page_size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getErrorBooks, getSubjects, getTags, deleteErrorBook, batchDeleteErrorBooks, toggleFavorite } from '@/api/error'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const errorList = ref([])
const subjects = ref([])
const tags = ref([])
const total = ref(0)
const selectAll = ref(false)
const selectedIds = ref([])

const filters = reactive({
  page: 1,
  page_size: 12,
  subject_id: null,
  difficulty: null,
  tag_id: null,
  search: '',
  is_favorite: null
})

const fetchSubjects = async () => {
  try {
    const res = await getSubjects()
    if (res.code === 200) {
      subjects.value = res.data || []
    }
  } catch (error) {
    console.error('获取学科失败:', error)
  }
}

const fetchTags = async () => {
  try {
    const res = await getTags()
    if (res.code === 200) {
      tags.value = res.data || []
    }
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

const fetchErrorBooks = async () => {
  loading.value = true
  try {
    const params = { ...filters }
    if (route.query.subject_id) {
      params.subject_id = route.query.subject_id
    }
    
    const res = await getErrorBooks(params)
    if (res.code === 200) {
      errorList.value = res.data.results || []
      total.value = res.data.count || 0
    }
  } catch (error) {
    console.error('获取错题列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  filters.page = 1
  fetchErrorBooks()
}

const handleSizeChange = (size) => {
  filters.page_size = size
  filters.page = 1
  fetchErrorBooks()
}

const handleCurrentChange = (page) => {
  filters.page = page
  fetchErrorBooks()
}

const handleSelectAll = (val) => {
  if (val) {
    selectedIds.value = errorList.value.map(item => item.id)
  } else {
    selectedIds.value = []
  }
}

const handleSelectItem = (id, val) => {
  if (val) {
    if (!selectedIds.value.includes(id)) {
      selectedIds.value.push(id)
    }
  } else {
    selectedIds.value = selectedIds.value.filter(item => item !== id)
  }
}

const handleToggleFavorite = async (item) => {
  try {
    const res = await toggleFavorite(item.id)
    if (res.code === 200) {
      item.is_favorite = res.data.is_favorite
      ElMessage.success(res.data.is_favorite ? '已收藏' : '已取消收藏')
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除这条错题吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteErrorBook(item.id)
    ElMessage.success('删除成功')
    fetchErrorBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条错题吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await batchDeleteErrorBooks(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    selectAll.value = false
    fetchErrorBooks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
    }
  }
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const goToAdd = () => router.push('/error-books/add')
const goToEdit = (id) => router.push(`/error-books/edit/${id}`)
const goToDetail = (id) => router.push(`/error-books/detail/${id}`)
const goToPractice = (id) => router.push(`/practice?id=${id}`)

onMounted(() => {
  fetchSubjects()
  fetchTags()
  fetchErrorBooks()
})

watch(() => route.query.subject_id, () => {
  if (route.query.subject_id) {
    filters.subject_id = route.query.subject_id
    fetchErrorBooks()
  }
})
</script>

<style lang="scss" scoped>
.error-books-page {
  .filter-card {
    .el-form {
      flex-wrap: wrap;
    }
  }

  .action-card {
    .action-bar {
      .action-left {
        display: flex;
        align-items: center;
        gap: 15px;
      }
    }
  }

  .error-card {
    height: 100%;
    display: flex;
    flex-direction: column;

    .card-body {
      flex: 1;
    }

    .card-header {
      margin-bottom: 10px;

      .subject-tag {
        display: inline-block;
        padding: 2px 8px;
        border-radius: 4px;
        color: #fff;
        font-size: 12px;
      }

      .card-actions {
        display: flex;
        align-items: center;
        gap: 10px;

        .favorite-icon {
          font-size: 18px;
          cursor: pointer;
          color: #c0c4cc;
          transition: all 0.3s;

          &:hover {
            color: #409eff;
          }

          &.active {
            color: #f7ba2a;
          }
        }
      }
    }

    .card-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
      cursor: pointer;

      &:hover {
        color: #409eff;
      }
    }

    .card-content {
      font-size: 13px;
      color: #606266;
      line-height: 1.5;
      cursor: pointer;
    }

    .card-footer {
      .mastery-info {
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }

    .card-footer-actions {
      .create-time {
        font-size: 12px;
      }

      .action-btns {
        display: flex;
        gap: 5px;
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
  }

  .mt-10 {
    margin-top: 10px;
  }

  .mt-15 {
    margin-top: 15px;
  }

  .mt-20 {
    margin-top: 20px;
  }
}
</style>
