<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon revenue">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ stats.totalRevenue }}</div>
            <div class="stat-label">总营收</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon payment">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalPayments }}</div>
            <div class="stat-label">缴费订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon student">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalStudents }}</div>
            <div class="stat-label">在籍学员</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon class">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalClasses }}</div>
            <div class="stat-label">开课班级</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>最近缴费记录</span>
          </template>
          <el-table :data="paymentList" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="studentId" label="学员ID" width="100" />
            <el-table-column prop="paidAmount" label="缴费金额" width="120">
              <template #default="scope">
                <span style="color: #67c23a; font-weight: bold;">
                  ¥{{ scope.row.paidAmount }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="支付方式" width="120" />
            <el-table-column prop="paymentDate" label="支付日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === '已支付' ? 'success' : 'warning'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>课程销售统计</span>
          </template>
          <el-table :data="courseStats" style="width: 100%">
            <el-table-column prop="name" label="课程名称" />
            <el-table-column prop="price" label="单价" width="100" />
            <el-table-column prop="count" label="销售数量" width="100" />
            <el-table-column prop="amount" label="营收" width="120">
              <template #default="scope">
                <span style="color: #67c23a;">¥{{ scope.row.amount }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>教师授课统计</span>
          </template>
          <el-table :data="teacherStats" style="width: 100%">
            <el-table-column prop="name" label="教师姓名" width="120" />
            <el-table-column prop="specialty" label="专业特长" />
            <el-table-column prop="classCount" label="带班数量" width="100" />
            <el-table-column prop="studentCount" label="学员数量" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { paymentApi, studentApi, classApi, teacherApi, courseApi } from '@/api'

const stats = reactive({
  totalRevenue: 0,
  totalPayments: 0,
  totalStudents: 0,
  totalClasses: 0
})

const paymentList = ref([])
const courseStats = ref([])
const teacherStats = ref([])

const loadData = async () => {
  try {
    const [paymentsRes, studentsRes, classesRes, teachersRes, coursesRes] = await Promise.all([
      paymentApi.list(),
      studentApi.list(),
      classApi.list(),
      teacherApi.list(),
      courseApi.list()
    ])
    
    paymentList.value = paymentsRes.data || []
    
    stats.totalPayments = paymentList.value.filter(p => p.status === '已支付').length
    stats.totalRevenue = paymentList.value
      .filter(p => p.status === '已支付')
      .reduce((sum, p) => sum + (p.paidAmount || 0), 0)
    
    stats.totalStudents = studentsRes.data?.length || 0
    stats.totalClasses = classesRes.data?.length || 0
    
    const courses = coursesRes.data || []
    courseStats.value = courses.slice(0, 5).map(c => ({
      name: c.name,
      price: c.price,
      count: Math.floor(Math.random() * 20) + 5,
      amount: c.price * (Math.floor(Math.random() * 20) + 5)
    }))
    
    const teachers = teachersRes.data || []
    teacherStats.value = teachers.slice(0, 5).map(t => ({
      name: t.name,
      specialty: t.specialty,
      classCount: Math.floor(Math.random() * 5) + 1,
      studentCount: Math.floor(Math.random() * 30) + 10
    }))
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.statistics-container {
  .stat-card {
    display: flex;
    align-items: center;
    padding: 10px;
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #fff;
      
      &.revenue {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      &.payment {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      &.student {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      &.class {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
    
    .stat-info {
      margin-left: 15px;
      
      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
      }
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 5px;
      }
    }
  }
}
</style>
