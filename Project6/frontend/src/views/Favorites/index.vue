<template>
  <div class="favorites-page">
    <el-card>
      <template #header>
        <div class="card-header flex-between">
          <span>我的收藏</span>
          <span class="text-secondary">共 {{ total }} 条</span>
        </div>
      </template>

      <div class="error-list">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :lg="8" v-for="item in errorList" :key="item.id">
            <el-card class="error-card" shadow="hover">
              <div class="card-body">
                <div class="card-header flex-between">
                  <div class="subject-tag" :style="{ background: item.subject_color || '#409eff' }">
                    {{ item.subject_name || '未分类' }}
                  </div>
                  <el-icon
                    class="favorite-icon active"
                    @click.stop="handleToggleFavorite(item)"
                  >
                    <StarFilled />
                  </el-icon>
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
                    <el-button type="primary" link size="small" @click="goToDetail(item.id)">
                      详情
                    </el-button>
                  </div>
                </div>
              </template>
            </el-card>
          </el-col>
        </el-row>

        <el-empty v-if="errorList.length === 0 && !loading" description="暂无收藏的错题" />

        <div class="pagination-wrapper mt-20" v-if="total > 0">
          <el-pagination
            v-model:current-page="filters.page"
            v-model:page-size="filters.page_size"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchData"
            @current-change="fetchData"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getErrorBooks, toggleFavorite } from '@/api/error'

const router = useRouter()

const loading = ref(false)
const errorList = ref([])
const total = ref(0)

const filters = reactive({
  page: 1,
  page_size: 12,
  is_favorite: true
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getErrorBooks(filters)
    if (res.code === 200) {
      errorList.value = res.data.results || []
      total.value = res.data.count || 0
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleToggleFavorite = async (item) => {
  try {
    const res = await toggleFavorite(item.id)
    if (res.code === 200) {
      item.is_favorite = res.data.is_favorite
      if (!res.data.is_favorite) {
        ElMessage.success('已取消收藏')
        fetchData()
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const goToDetail = (id) => router.push(`/error-books/detail/${id}`)
const goToPractice = (id) => router.push(`/practice?id=${id}`)

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.favorites-page {
  .card-header {
    font-weight: 600;
    font-size: 16px;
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

      .favorite-icon {
        font-size: 18px;
        cursor: pointer;
        color: #f7ba2a;
        transition: all 0.3s;

        &:hover {
          transform: scale(1.1);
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

  .mt-20 {
    margin-top: 20px;
  }
}
</style>
