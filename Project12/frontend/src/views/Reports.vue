<template>
  <div class="reports">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>统计报表</span>
          <div class="header-right">
            <el-radio-group v-model="reportType" style="margin-right: 20px">
              <el-radio-button value="monthly">月度报表</el-radio-button>
              <el-radio-button value="yearly">年度报表</el-radio-button>
            </el-radio-group>
            <el-date-picker
              v-if="reportType === 'monthly'"
              v-model="selectedMonth"
              type="month"
              placeholder="选择月份"
              value-format="YYYY-MM"
              style="width: 180px"
              @change="loadReport"
            />
            <el-select
              v-else
              v-model="selectedYear"
              placeholder="选择年份"
              style="width: 150px"
              @change="loadReport"
            >
              <el-option
                v-for="year in availableYears"
                :key="year"
                :label="`${year}年`"
                :value="year"
              />
            </el-select>
          </div>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card income">
            <div class="stat-icon">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                ¥{{ reportData.total_income?.toFixed(2) || "0.00" }}
              </div>
              <div class="stat-label">总收入</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card expense">
            <div class="stat-icon">
              <el-icon :size="32"><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                ¥{{ reportData.total_expense?.toFixed(2) || "0.00" }}
              </div>
              <div class="stat-label">总支出</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card balance">
            <div class="stat-icon">
              <el-icon :size="32"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div
                class="stat-value"
                :class="
                  (reportData.balance || 0) >= 0 ? 'positive' : 'negative'
                "
              >
                ¥{{ (reportData.balance || 0).toFixed(2) }}
              </div>
              <div class="stat-label">结余</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card rate">
            <div class="stat-icon">
              <el-icon :size="32"><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                {{
                  reportData.total_income && reportData.total_income > 0
                    ? (
                        (reportData.total_expense / reportData.total_income) *
                        100
                      ).toFixed(1)
                    : "0"
                }}%
              </div>
              <div class="stat-label">支出占收入比</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>支出分类统计</span>
            </template>
            <div ref="expenseChartRef" style="height: 350px"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>收入分类统计</span>
            </template>
            <div ref="incomeChartRef" style="height: 350px"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="24">
          <el-card>
            <template #header>
              <span>{{
                reportType === "monthly" ? "每日收支趋势" : "每月收支趋势"
              }}</span>
            </template>
            <div ref="trendChartRef" style="height: 350px"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row
        :gutter="20"
        style="margin-top: 20px"
        v-if="reportType === 'yearly'"
      >
        <el-col :span="24">
          <el-card>
            <template #header>
              <span>年度月度对比</span>
            </template>
            <el-table :data="monthlyTableData" style="width: 100%">
              <el-table-column
                prop="month"
                label="月份"
                width="120"
                align="center"
              />
              <el-table-column prop="income" label="收入" align="right">
                <template #default="{ row }">
                  <span class="income-text">¥{{ row.income.toFixed(2) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="expense" label="支出" align="right">
                <template #default="{ row }">
                  <span class="expense-text"
                    >¥{{ row.expense.toFixed(2) }}</span
                  >
                </template>
              </el-table-column>
              <el-table-column prop="balance" label="结余" align="right">
                <template #default="{ row }">
                  <span
                    :class="row.balance >= 0 ? 'income-text' : 'expense-text'"
                  >
                    ¥{{ row.balance.toFixed(2) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="收支比" width="120" align="center">
                <template #default="{ row }">
                  <el-progress
                    :percentage="
                      row.income > 0
                        ? Math.min(
                            Math.round((row.expense / row.income) * 100),
                            100,
                          )
                        : 0
                    "
                    :status="
                      row.income > 0 && row.expense / row.income > 0.8
                        ? 'warning'
                        : ''
                    "
                    :stroke-width="16"
                  />
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, nextTick } from "vue";
import * as echarts from "echarts";
import { reportApi } from "../api";

const now = new Date();
const reportType = ref("monthly");
const selectedMonth = ref(
  `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`,
);
const selectedYear = ref(now.getFullYear());

const expenseChartRef = ref(null);
const incomeChartRef = ref(null);
const trendChartRef = ref(null);

let expenseChart = null;
let incomeChart = null;
let trendChart = null;

const reportData = reactive({
  total_income: 0,
  total_expense: 0,
  balance: 0,
  income_by_category: [],
  expense_by_category: [],
  daily_income: [],
  daily_expense: [],
  monthly_data: [],
});

const availableYears = computed(() => {
  const years = [];
  const currentYear = now.getFullYear();
  for (let i = currentYear; i >= currentYear - 5; i--) {
    years.push(i);
  }
  return years;
});

const monthlyTableData = computed(() => {
  return (reportData.monthly_data || []).map((item) => ({
    month: item.month,
    income: item.income,
    expense: item.expense,
    balance: item.balance,
  }));
});

const renderPieChart = (chartRef, data, title, isExpense = true) => {
  if (!chartRef) return;

  nextTick(() => {
    let chart = null;
    if (isExpense) {
      if (!expenseChart) {
        expenseChart = echarts.init(chartRef);
      }
      chart = expenseChart;
    } else {
      if (!incomeChart) {
        incomeChart = echarts.init(chartRef);
      }
      chart = incomeChart;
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

    chart.setOption(option, true);
  });
};

const renderTrendChart = () => {
  if (!trendChartRef.value) return;

  nextTick(() => {
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value);
    }

    let xAxisData = [];
    let incomeData = [];
    let expenseData = [];

    if (reportType.value === "monthly") {
      xAxisData = (reportData.daily_income || []).map(
        (item) => item.date.split("-")[2] + "日",
      );
      incomeData = (reportData.daily_income || []).map((item) => item.amount);
      expenseData = (reportData.daily_expense || []).map((item) => item.amount);
    } else {
      xAxisData = (reportData.monthly_data || []).map(
        (item) => item.month.split("-")[1] + "月",
      );
      incomeData = (reportData.monthly_data || []).map((item) => item.income);
      expenseData = (reportData.monthly_data || []).map((item) => item.expense);
    }

    const option = {
      tooltip: {
        trigger: "axis",
        formatter: (params) => {
          let result = params[0].name + "<br/>";
          params.forEach((item) => {
            result +=
              item.marker +
              item.seriesName +
              ": ¥" +
              item.value.toFixed(2) +
              "<br/>";
          });
          return result;
        },
      },
      legend: {
        data: ["收入", "支出"],
      },
      grid: {
        left: "3%",
        right: "4%",
        bottom: "3%",
        containLabel: true,
      },
      xAxis: {
        type: "category",
        boundaryGap: false,
        data: xAxisData,
      },
      yAxis: {
        type: "value",
        axisLabel: {
          formatter: "¥{value}",
        },
      },
      series: [
        {
          name: "收入",
          type: "line",
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: "rgba(103, 194, 58, 0.3)" },
              { offset: 1, color: "rgba(103, 194, 58, 0.05)" },
            ]),
          },
          lineStyle: {
            color: "#67C23A",
            width: 2,
          },
          itemStyle: {
            color: "#67C23A",
          },
          data: incomeData,
        },
        {
          name: "支出",
          type: "line",
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: "rgba(245, 108, 108, 0.3)" },
              { offset: 1, color: "rgba(245, 108, 108, 0.05)" },
            ]),
          },
          lineStyle: {
            color: "#F56C6C",
            width: 2,
          },
          itemStyle: {
            color: "#F56C6C",
          },
          data: expenseData,
        },
      ],
    };

    trendChart.setOption(option, true);
  });
};

const loadReport = async () => {
  try {
    let data;
    if (reportType.value === "monthly") {
      const [year, month] = selectedMonth.value.split("-").map(Number);
      const response = await reportApi.getMonthlySummary({ year, month });
      data = response.data;
    } else {
      const response = await reportApi.getYearlySummary({
        year: selectedYear.value,
      });
      data = response.data;
    }

    Object.assign(reportData, data);

    nextTick(() => {
      renderPieChart(
        expenseChartRef.value,
        reportData.expense_by_category || [],
        "支出",
        true,
      );
      renderPieChart(
        incomeChartRef.value,
        reportData.income_by_category || [],
        "收入",
        false,
      );
      renderTrendChart();
    });
  } catch (error) {
    console.error("Load report error:", error);
  }
};

watch(reportType, () => {
  loadReport();
});

onMounted(() => {
  loadReport();

  window.addEventListener("resize", () => {
    expenseChart?.resize();
    incomeChart?.resize();
    trendChart?.resize();
  });
});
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

.stat-card {
  display: flex;
  align-items: center;
  padding: 16px;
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

.stat-card.rate {
  background: linear-gradient(135deg, #e6a23c 0%, #eeba74 100%);
  color: #fff;
}

.stat-icon {
  opacity: 0.8;
}

.stat-info {
  margin-left: 16px;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
}

.stat-value.positive {
  color: #fff;
}

.stat-value.negative {
  color: #ffd7d7;
}

.stat-label {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}

.income-text {
  color: #67c23a;
  font-weight: 500;
}

.expense-text {
  color: #f56c6c;
  font-weight: 500;
}
</style>
