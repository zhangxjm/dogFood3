<template>
  <div class="budgets">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预算管理</span>
          <div class="header-right">
            <el-date-picker
              v-model="selectedMonth"
              type="month"
              placeholder="选择月份"
              value-format="YYYY-MM"
              style="width: 180px; margin-right: 12px"
              @change="loadBudgets"
            />
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增预算
            </el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="8" v-for="budget in budgets" :key="budget.id">
          <el-card class="budget-card" :body-style="{ padding: '20px' }">
            <div class="budget-header">
              <div class="budget-category">
                <el-tag v-if="budget.category" :color="budget.category.color">
                  {{ budget.category.name }}
                </el-tag>
                <el-tag v-else type="info">总预算</el-tag>
              </div>
              <div class="budget-actions">
                <el-button link type="primary" @click="handleEdit(budget)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button link type="danger" @click="handleDelete(budget)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>

            <div class="budget-stats">
              <div class="budget-spent">
                <span class="label">已支出</span>
                <span class="value">¥{{ budget.spent.toFixed(2) }}</span>
              </div>
              <div class="budget-amount">
                <span class="label">预算金额</span>
                <span class="value">¥{{ budget.amount.toFixed(2) }}</span>
              </div>
            </div>

            <div class="budget-progress">
              <el-progress
                :percentage="Math.round(budget.percentage)"
                :status="
                  budget.percentage >= 100
                    ? 'exception'
                    : budget.percentage >= 80
                      ? 'warning'
                      : ''
                "
              />
            </div>

            <div class="budget-remaining">
              <span :class="budget.remaining >= 0 ? 'positive' : 'negative'">
                {{ budget.remaining >= 0 ? "剩余" : "超支" }}: ¥{{
                  Math.abs(budget.remaining).toFixed(2)
                }}
              </span>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty
        v-if="budgets.length === 0"
        description="暂无预算设置，点击上方按钮添加"
      >
        <template #image>
          <el-icon :size="60" color="#c0c4cc">
            <Coin />
          </el-icon>
        </template>
      </el-empty>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editMode ? '编辑预算' : '新增预算'"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="分类" v-if="!editMode">
          <el-select
            v-model="form.category_id"
            placeholder="总预算（不选则为总预算）"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="cat in expenseCategories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
          <div style="color: #909399; font-size: 12px; margin-top: 8px">
            提示：不选择分类则为该月总预算
          </div>
        </el-form-item>
        <el-form-item label="预算金额" prop="amount">
          <el-input-number
            v-model="form.amount"
            :min="0"
            :precision="2"
            style="width: 100%"
            placeholder="请输入预算金额"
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { budgetApi, categoryApi } from '../api'

const now = new Date()
const selectedMonth = ref(`${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`)

const dialogVisible = ref(false)
const editMode = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const budgets = ref([])
const expenseCategories = ref([])

const editId = ref(null)

const form = reactive({
  category_id: null,
  amount: 0
})

const rules: FormRules = {
  amount: [
    { required: true, message: '请输入预算金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '金额必须大于0', trigger: 'blur' }
  ]
}

const loadBudgets = async () => {
  try {
    const { data } = await budgetApi.getList({ month: selectedMonth.value })
    budgets.value = data
  } catch (error) {
    console.error('Load budgets error:', error)
  }
}

const loadExpenseCategories = async () => {
  try {
    const { data } = await categoryApi.getList({ type: 'expense' })
    expenseCategories.value = data
  } catch (error) {
    console.error('Load categories error:', error)
  }
}

const handleAdd = () => {
  editMode.value = false
  editId.value = null
  form.category_id = null
  form.amount = 0
  dialogVisible.value = true
}

const handleEdit = (budget) => {
  editMode.value = true
  editId.value = budget.id
  form.category_id = budget.category_id
  form.amount = budget.amount
  dialogVisible.value = true
}

const handleDelete = async (budget) => {
  const name = budget.category ? budget.category.name : '总预算'
  try {
    await ElMessageBox.confirm(`确定要删除「${name}」的预算设置吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await budgetApi.delete(budget.id)
    ElMessage.success('删除成功')
    loadBudgets()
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
          await budgetApi.update(editId.value, {
            amount: form.amount
          })
          ElMessage.success('更新成功')
        } else {
          await budgetApi.create({
            amount: form.amount,
            month: selectedMonth.value,
            category_id: form.category_id || null
          })
          ElMessage.success('添加成功')
        }

        dialogVisible.value = false
        loadBudgets()
      } catch (error) {
        console.error('Submit error:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  loadBudgets()
  loadExpenseCategories()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.budget-card {
  margin-bottom: 20px;
}

.budget-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.budget-actions {
  display: flex;
  gap: 8px;
}

.budget-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.budget-spent,
.budget-amount {
  display: flex;
  flex-direction: column;
}

.budget-spent .label,
.budget-amount .label {
  font-size: 12px;
  color: #909399;
}

.budget-spent .value {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.budget-amount .value {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.budget-progress {
  margin-bottom: 12px;
}

.budget-remaining {
  text-align: right;
  font-size: 14px;
}

.budget-remaining .positive {
  color: #67c23a;
}

.budget-remaining .negative {
  color: #f56c6c;
  font-weight: bold;
}
</style>
