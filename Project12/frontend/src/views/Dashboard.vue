<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card income">
          <div class="stat-icon">
            <el-icon :size="40"><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ summary.total_income.toFixed(2) }}</div>
            <div class="stat-label">本月收入</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card expense">
          <div class="stat-icon">
            <el-icon :size="40"><Wallet /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              ¥{{ summary.total_expense.toFixed(2) }}
            </div>
            <div class="stat-label">本月支出</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card balance">
          <div class="stat-icon">
            <el-icon :size="40"><Coin /></el-icon>
          </div>
          <div class="stat-info">
            <div
              class="stat-value"
              :class="summary.balance >= 0 ? 'positive' : 'negative'"
            >
              ¥{{ summary.balance.toFixed(2) }}
            </div>
            <div class="stat-label">本月结余</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card count">
          <div class="stat-icon">
            <el-icon :size="40"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ summary.transaction_count }}</div>
            <div class="stat-label">本月记账笔数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速记账</span>
          </template>
          <el-form :model="quickForm" label-position="top">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="类型">
                  <el-radio-group v-model="quickForm.type">
                    <el-radio value="expense">支出</el-radio>
                    <el-radio value="income">收入</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="金额">
                  <el-input-number
                    v-model="quickForm.amount"
                    :min="0"
                    :precision="2"
                    style="width: 100%"
                    placeholder="请输入金额"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="分类">
                  <el-select
                    v-model="quickForm.category_id"
                    placeholder="请选择分类"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="cat in currentCategories"
                      :key="cat.id"
                      :label="cat.name"
                      :value="cat.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="日期">
                  <el-date-picker
                    v-model="quickForm.transaction_date"
                    type="datetime"
                    placeholder="选择日期时间"
                    style="width: 100%"
                    format="YYYY-MM-DD HH:mm"
                    value-format="YYYY-MM-DD HH:mm"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="备注">
              <el-input
                v-model="quickForm.description"
                placeholder="请输入备注（可选）"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                @click="handleQuickAdd"
                :loading="adding"
              >
                快速记账
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近记账</span>
          </template>
          <el-table :data="recentTransactions" style="width: 100%" size="small">
            <el-table-column prop="transaction_date" label="时间" width="150" />
            <el-table-column label="分类" width="100">
              <template #default="{ row }">
                <el-tag :color="row.category.color" size="small">
                  {{ row.category.name }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="description"
              label="备注"
              show-overflow-tooltip
            />
            <el-table-column label="金额" width="100" align="right">
              <template #default="{ row }">
                <span
                  :class="
                    row.category.type === 'income'
                      ? 'income-text'
                      : 'expense-text'
                  "
                >
                  {{ row.category.type === "income" ? "+" : "-" }}¥{{
                    row.amount.toFixed(2)
                  }}
                </span>
              </template>
            </el-table-column>
          </el-table>
          <el-empty
            v-if="recentTransactions.length === 0"
            description="暂无记账记录"
          />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>支出分类统计</span>
          </template>
          <div ref="expenseChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>超支提醒</span>
          </template>
          <div v-if="overbudgetItems.length > 0">
            <el-alert
              v-for="(item, index) in overbudgetItems"
              :key="index"
              :title="
                item.is_total ? '总预算超支' : `${item.category.name} 预算超支`
              "
              type="error"
              :closable="false"
              show-icon
              style="margin-bottom: 10px"
            >
              <template #default>
                <p>
                  预算: ¥{{ item.amount.toFixed(2) }} | 已支出: ¥{{
                    item.spent.toFixed(2)
                  }}
                  | 超支: ¥{{ item.overage.toFixed(2) }}
                </p>
              </template>
            </el-alert>
          </div>
          <el-empty
            v-else
            description="本月暂无超支，继续保持！"
            :image-size="80"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, nextTick } from "vue";
import { ElMessage } from "element-plus";
import * as echarts from "echarts";
import { transactionApi, categoryApi, budgetApi, reportApi } from "../api";

const expenseChartRef = ref(null);
let expenseChart = null;

const summary = reactive({
  total_income: 0,
  total_expense: 0,
  balance: 0,
  transaction_count: 0,
});

const recentTransactions = ref([]);
const overbudgetItems = ref([]);
const categories = ref([]);
const adding = ref(false);

const quickForm = reactive({
  type: "expense",
  amount: 0,
  category_id: null,
  transaction_date: new Date(),
  description: "",
});

const currentCategories = computed(() => {
  return categories.value.filter((cat) => cat.type === quickForm.type);
});

watch(
  () => quickForm.type,
  () => {
    quickForm.category_id = null;
  },
);

const getCurrentMonthRange = () => {
  const now = new Date();
  const start = new Date(now.getFullYear(), now.getMonth(), 1);
  const end = new Date(now.getFullYear(), now.getMonth() + 1, 0);
  return {
    start_date: start.toISOString().split("T")[0],
    end_date: end.toISOString().split("T")[0],
  };
};

const loadSummary = async () => {
  try {
    const range = getCurrentMonthRange();
    const { data } = await transactionApi.getSummary(range);
    Object.assign(summary, data);
  } catch (error) {
    console.error("Load summary error:", error);
  }
};

const loadRecentTransactions = async () => {
  try {
    const { data } = await reportApi.getRecentTransactions({ limit: 5 });
    recentTransactions.value = data;
  } catch (error) {
    console.error("Load recent transactions error:", error);
  }
};

const loadCategories = async () => {
  try {
    const { data } = await categoryApi.getList();
    categories.value = data;
  } catch (error) {
    console.error("Load categories error:", error);
  }
};

const loadOverbudget = async () => {
  try {
    const { data } = await budgetApi.checkOverbudget();
    overbudgetItems.value = data.overbudget_items || [];
  } catch (error) {
    console.error("Load overbudget error:", error);
  }
};

const loadMonthlySummary = async () => {
  try {
    const { data } = await reportApi.getMonthlySummary({});
    renderExpenseChart(data.expense_by_category);
  } catch (error) {
    console.error("Load monthly summary error:", error);
  }
};

const renderExpenseChart = (data) => {
  if (!expenseChartRef.value) return;

  nextTick(() => {
    if (!expenseChart) {
      expenseChart = echarts.init(expenseChartRef.value);
    }

    const chartData = data.map((item) => ({
      name: item.name,
      value: item.amount,
      itemStyle: { color: item.color },
    }));

    const option = {
      tooltip: {
        trigger: "item",
        formatter: "{b}: ¥{c} ({d}%)",
      },
      legend: {
        orient: "vertical",
        right: 10,
        top: "center",
      },
      series: [
        {
          type: "pie",
          radius: ["40%", "70%"],
          center: ["35%", "50%"],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: "#fff",
            borderWidth: 2,
          },
          label: {
            show: false,
            position: "center",
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: "bold",
            },
          },
          labelLine: {
            show: false,
          },
          data:
            chartData.length > 0
              ? chartData
              : [
                  {
                    name: "暂无数据",
                    value: 1,
                    itemStyle: { color: "#909399" },
                  },
                ],
        },
      ],
    };

    expenseChart.setOption(option);
  });
};

const handleQuickAdd = async () => {
  if (!quickForm.amount || quickForm.amount <= 0) {
    ElMessage.warning("请输入有效的金额");
    return;
  }
  if (!quickForm.category_id) {
    ElMessage.warning("请选择分类");
    return;
  }

  adding.value = true;
  try {
    await transactionApi.create({
      amount: quickForm.amount,
      category_id: quickForm.category_id,
      description: quickForm.description,
      transaction_date: quickForm.transaction_date,
    });
    ElMessage.success("记账成功");
    quickForm.amount = 0;
    quickForm.description = "";
    quickForm.category_id = null;
    await loadAll();
  } catch (error) {
    console.error("Quick add error:", error);
  } finally {
    adding.value = false;
  }
};

const loadAll = async () => {
  await Promise.all([
    loadSummary(),
    loadRecentTransactions(),
    loadCategories(),
    loadOverbudget(),
    loadMonthlySummary(),
  ]);
};

onMounted(() => {
  loadAll();

  window.addEventListener("resize", () => {
    expenseChart?.resize();
  });
});
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-card.income {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: #fff;
}

.stat-card.expense {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  color: #fff;
}

.stat-card.balance {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: #fff;
}

.stat-card.count {
  background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
  color: #fff;
}

.stat-icon {
  opacity: 0.8;
}

.stat-info {
  margin-left: 20px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
}

.stat-value.positive {
  color: #fff;
}

.stat-value.negative {
  color: #ffd7d7;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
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
