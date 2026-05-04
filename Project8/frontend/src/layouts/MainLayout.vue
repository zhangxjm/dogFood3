<template>
  <div class="main-layout">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon class="logo-icon"><Briefcase /></el-icon>
          校园兼职
        </div>
        
        <nav class="nav-menu">
          <router-link 
            v-for="item in navItems" 
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: isActiveRoute(item.path) }"
          >
            {{ item.name }}
          </router-link>
        </nav>
        
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userStore.user?.avatar">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <span class="ml-10">{{ userStore.user?.username }}</span>
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon class="mr-10"><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="resume" v-if="userStore.userRole === 'student'">
                    <el-icon class="mr-10"><Document /></el-icon>
                    我的简历
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="favorites" v-if="userStore.userRole === 'student'">
                    <el-icon class="mr-10"><Star /></el-icon>
                    我的收藏
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="my-applications" v-if="userStore.userRole === 'student'">
                    <el-icon class="mr-10"><List /></el-icon>
                    我的申请
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="my-jobs" v-if="userStore.userRole === 'company'">
                    <el-icon class="mr-10"><Briefcase /></el-icon>
                    我的岗位
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="job-publish" v-if="userStore.userRole === 'company'">
                    <el-icon class="mr-10"><Plus /></el-icon>
                    发布岗位
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="applications" v-if="userStore.userRole === 'company'">
                    <el-icon class="mr-10"><User /></el-icon>
                    申请管理
                  </el-dropdown-item>
                  
                  <el-dropdown-item command="logout" divided>
                    <el-icon class="mr-10"><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          
          <template v-else>
            <div class="user-actions">
              <span class="login-btn" @click="$router.push('/login')">登录</span>
              <span class="register-btn" @click="$router.push('/register')">注册</span>
            </div>
          </template>
        </div>
      </div>
    </header>
    
    <main class="main-content">
      <router-view />
    </main>
    
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-section">
          <h4>关于我们</h4>
          <ul>
            <li>公司介绍</li>
            <li>联系我们</li>
            <li>加入我们</li>
          </ul>
        </div>
        
        <div class="footer-section">
          <h4>帮助中心</h4>
          <ul>
            <li>使用指南</li>
            <li>常见问题</li>
            <li>意见反馈</li>
          </ul>
        </div>
        
        <div class="footer-section">
          <h4>服务支持</h4>
          <ul>
            <li>用户协议</li>
            <li>隐私政策</li>
            <li>免责声明</li>
          </ul>
        </div>
        
        <div class="footer-section">
          <h4>联系方式</h4>
          <ul>
            <li>客服电话: 400-123-4567</li>
            <li>工作时间: 9:00-18:00</li>
            <li>邮箱: support@campusjob.com</li>
          </ul>
        </div>
      </div>
      
      <div class="footer-bottom">
        <p>© 2024 校园兼职招聘系统 版权所有 | 备案号: 京ICP备12345678号</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Briefcase,
  UserFilled,
  ArrowDown,
  User,
  Document,
  Star,
  List,
  Plus,
  SwitchButton
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const navItems = [
  { name: '首页', path: '/' },
  { name: '兼职岗位', path: '/jobs' },
  { name: '热门兼职', path: '/hot-jobs' }
]

const isActiveRoute = (path) => {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(path)
}

const handleCommand = (command) => {
  const routeMap = {
    'profile': '/profile',
    'resume': '/resume',
    'favorites': '/favorites',
    'my-applications': '/my-applications',
    'my-jobs': '/my-jobs',
    'job-publish': '/job-publish',
    'applications': '/applications'
  }
  
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
    return
  }
  
  if (routeMap[command]) {
    router.push(routeMap[command])
  }
}

onMounted(() => {
  userStore.initAuth()
})
</script>

<style scoped>
.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
  
  &:hover {
    color: #409eff;
  }
}
</style>
