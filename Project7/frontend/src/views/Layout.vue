<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="layout-aside">
      <div class="logo">
        <el-icon><Document /></el-icon>
        <span>乐器培训管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="layout-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Collection /></el-icon>
            <span>基础管理</span>
          </template>
          <el-menu-item index="/category">乐器分类</el-menu-item>
          <el-menu-item index="/course">课程管理</el-menu-item>
          <el-menu-item index="/teacher">教师管理</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="2">
          <template #title>
            <el-icon><User /></el-icon>
            <span>学员管理</span>
          </template>
          <el-menu-item index="/student">学员管理</el-menu-item>
          <el-menu-item index="/parent">家长管理</el-menu-item>
          <el-menu-item index="/class">班级管理</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="3">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>教学管理</span>
          </template>
          <el-menu-item index="/schedule">课表安排</el-menu-item>
          <el-menu-item index="/attendance">考勤管理</el-menu-item>
          <el-menu-item index="/lesson">课时记录</el-menu-item>
          <el-menu-item index="/homework">作业通知</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="4">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/payment">缴费记录</el-menu-item>
          <el-menu-item index="/statistics">营收统计</el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/review">
          <el-icon><ChatDotRound /></el-icon>
          <span>课程评价</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              <span>管理员</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人设置</el-dropdown-item>
                <el-dropdown-item divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '首页')
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  
  .layout-aside {
    background-color: #304156;
    
    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 18px;
      font-weight: bold;
      border-bottom: 1px solid #1f2d3d;
      
      .el-icon {
        margin-right: 8px;
        font-size: 24px;
      }
    }
    
    .layout-menu {
      border-right: none;
    }
  }
  
  .layout-header {
    background-color: #fff;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    
    .header-right {
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        
        .el-icon {
          margin-right: 5px;
        }
      }
    }
  }
  
  .layout-main {
    background-color: #f0f2f5;
    padding: 20px;
  }
}
</style>
