<template>
  <div class="transactions">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>记账记录</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增记账
          </el-button>
        </div>
      </template>

      <div class="filter-section">
        <el-form :inline="true" :model="filterForm">
          <el-form-item label="类型">
            <el-select
              v-model="filterForm.type"
              placeholder="全部"
              clearable
              style="width: 120px"
            >
              <el-option label="收入" value="income" />
              <el-option label="支出" value="expense" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类">
            <el-select
              v-model="filterForm.category_id"
              placeholder="全部"
              clearable
              style="width: 150px"
            >
              <el-option
                v-for="cat in categories"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="日期范围">
            <el-date-picker
              v-model="filterForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 280px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="transactions" style="width: 100%" v-loading="loading">
        <el-table-column prop="transaction_date" label="时间" width="160" />
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.category.type === 'income' ? 'success' : 'danger'"
              size="small"
            >
              {{ row.category.type === "income" ? "收入" : "支出" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            <el-tag :color="row.category.color" size="small">
              {{ row.category.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            <span
              :class="
                row.category.type === 'income' ? 'income-text' : 'expense-text'
              "
            >
              {{ row.category.type === "income" ? "+" : "-" }}¥{{
                row.amount.toFixed(2)
              }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          prop="description"
          label="备注"
          show-overflow-tooltip
        />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)"
              >编辑</el-button
            >
            <el-button link type="danger" @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.per_page"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadTransactions"
          @current-change="loadTransactions"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editMode ? '编辑记账' : '新增记账'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio value="expense">支出</el-radio>
            <el-radio value="income">收入</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="form.amount"
            :min="0"
            :precision="2"
            style="width: 100%"
            placeholder="请输入金额"
          />
        </el-form-item>
        <el-form-item label="分类" prop="category_id">
          <el-select
            v-model="form.category_id"
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option
              v-for="cat in formCategories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="transaction_date">
          <el-date-picker
            v-model="form.transaction_date"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入备注（可选）"
          />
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { transactionApi, categoryApi } from '../api'

const loading = ref(false)
const dialogVisible = ref(false)
const editMode = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const transactions = ref([])
const categories = ref([])

const pagination = reactive({
  page: 1,
  per_page: 20,
  total: 0
})

const filterForm = reactive({
  type: '',
  category_id: null,
  dateRange: []
})

const form = reactive({
  type: 'expense',
  amount: 0,
  category_id: null,
  transaction_date: new Date(),
  description: ''
})

const rules: FormRules = {
  amount: [
    { required: true, message: '请输入金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0', trigger: 'blur' }
  ],
  category_id: [{ required: true, message: '请选择分类', trigger: 'change' }],
  transaction_date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const formCategories = computed(() => {
  return categories.value.filter(cat => cat.type === form.type)
})

watch(() => form.type, () => {
  form.category_id = null
})

const loadCategories = async () => {
  try {
    const { data } = await categoryApi.getList()
    categories.value = data
  } catch (error) {
    console.error('Load categories error:', error)
  }
}

const loadTransactions = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      per_page: pagination.per_page
    }

    if (filterForm.type) {
      params.type = filterForm.type
    }
    if (filterForm.category_id) {
      params.category_id = filterForm.category_id
    }
    if (filterForm.dateRange && filterForm.dateRange.length === 2) {
      params.start_date = filterForm.dateRange[0]
      params.end_date = filterForm.dateRange[1]
    }

    const { data } = await transactionApi.getList(params)
    transactions.value = data.items
    pagination.total = data.total
  } catch (error) {
    console.error('Load transactions error:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadTransactions()
}

const handleReset = () => {
  filterForm.type = ''
  filterForm.category_id = null
  filterForm.dateRange = []
  pagination.page = 1
  loadTransactions()
}

const handleAdd = () => {
  editMode.value = false
  form.type = 'expense'
  form.amount = 0
  form.category_id = null
  form.transaction_date = new Date()
  form.description = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editMode.value = true
  form.type = row.category.type
  form.amount = row.amount
  form.category_id = row.category.id
  form.transaction_date = row.transaction_date
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await transactionApi.delete(row.id)
    ElMessage.success('删除成功')
    loadTransactions()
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
        if (editMode.value) {
          const id = transactions.value.find(t =>
            t.transaction_date === form.transaction_date && t.amount === form.amount
          )?.id
          if (id) {
            await transactionApi.update(id, {
              amount: form.amount,
              category_id: form.category_id,
              description: form.description,
              transaction_date: form.transaction_date
            })
            ElMessage.success('更新成功')
          }
        } else {
          await transactionApi.create({
            amount: form.amount,
            category_id: form.category_id,
            description: form.description,
            transaction_date: form.transaction_date
          })
          ElMessage.success('添加成功')
        }

        dialogVisible.value = false
        loadTransactions()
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
  loadTransactions()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.income-text {
  color: #67c23a;
  font-weight: bold;
}

.expense-text {
  color: #f56c6c;
  font-weight: bold;
}
</style>
