<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.studentCount }}</div>
              <div class="stat-label">学员总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon><Notebook /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.courseCount }}</div>
              <div class="stat-label">课程总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.attendanceCount }}</div>
              <div class="stat-label">今日打卡</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.teacherCount }}</div>
              <div class="stat-label">教师总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>系统简介</span>
          </template>
          <div class="system-info">
            <p>欢迎使用书法艺术培训机构管理系统！</p>
            <p>本系统是一个专业的书法培训机构管理平台，提供以下核心功能：</p>
            <ul>
              <li>学员管理：学员信息录入、编辑、查询</li>
              <li>课程管理：课程创建、课程安排</li>
              <li>上课打卡：学员上课签到，自动扣课时</li>
              <li>作业管理：作业发布、提交、批改</li>
              <li>成绩管理：成绩录入、查询、统计</li>
            </ul>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/student')">
              <el-icon><User /></el-icon>
              <span>学员管理</span>
            </el-button>
            <el-button type="success" @click="$router.push('/course')">
              <el-icon><Notebook /></el-icon>
              <span>课程管理</span>
            </el-button>
            <el-button type="warning" @click="$router.push('/attendance')">
              <el-icon><Calendar /></el-icon>
              <span>上课打卡</span>
            </el-button>
            <el-button type="danger" @click="$router.push('/homework')">
              <el-icon><Document /></el-icon>
              <span>作业管理</span>
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive } from 'vue'

const stats = reactive({
  studentCount: 0,
  courseCount: 0,
  attendanceCount: 0,
  teacherCount: 0
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 20px;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 24px;
      }
      
      .stat-info {
        .stat-value {
          font-size: 28px;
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
  
  .system-info {
    p {
      margin: 10px 0;
      color: #606266;
      line-height: 1.6;
    }
    ul {
      margin: 10px 0 10px 20px;
      li {
        color: #606266;
        line-height: 1.8;
      }
    }
  }
  
  .quick-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 15px;
    
    .el-button {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      width: 120px;
      height: 80px;
      font-size: 14px;
      
      .el-icon {
        font-size: 24px;
        margin-bottom: 5px;
      }
    }
  }
}
</style>