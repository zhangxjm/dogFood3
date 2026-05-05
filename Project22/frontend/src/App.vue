<template>
  <el-container style="min-height: 100vh; background: #f5f7fa;">
    <el-header style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 0 20px; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);">
      <el-menu mode="horizontal" :default-active="activeMenu" background-color="transparent" text-color="white" active-text-color="#ffd04b" router style="border-bottom: none;">
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-sub-menu index="news">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>动漫资讯</span>
          </template>
          <el-menu-item index="/news">资讯列表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="works">
          <template #title>
            <el-icon><Picture /></el-icon>
            <span>同人作品</span>
          </template>
          <el-menu-item index="/works/illustration">插画作品</el-menu-item>
          <el-menu-item index="/works/novel">小说作品</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-if="currentUser" index="/publish">
          <el-icon><Edit /></el-icon>
          <span>发布作品</span>
        </el-menu-item>
        <el-sub-menu v-if="currentUser && currentUser.is_admin" index="admin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>管理后台</span>
          </template>
          <el-menu-item index="/admin/review">内容审核</el-menu-item>
          <el-menu-item index="/admin/categories">分类管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
      <div style="position: absolute; right: 20px; top: 15px;">
        <template v-if="currentUser">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="currentUser.avatar">{{ currentUser.username[0] }}</el-avatar>
              <span style="margin-left: 8px;">{{ currentUser.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人主页
                </el-dropdown-item>
                <el-dropdown-item command="myWorks">
                  <el-icon><Collection /></el-icon>
                  我的作品
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon>
                  我的收藏
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" text @click="showLogin = true" style="color: white;">登录</el-button>
          <el-button type="primary" text @click="showRegister = true" style="color: white;">注册</el-button>
        </template>
      </div>
    </el-header>
    
    <el-main style="padding: 20px;">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>
    
    <el-footer style="text-align: center; padding: 20px; color: #909399; background: #fff; border-top: 1px solid #ebeef5;">
      <p>© 2024 动漫资讯同人作品社区 - 让创作更有价值</p>
    </el-footer>
    
    <!-- 登录对话框 -->
    <el-dialog v-model="showLogin" title="用户登录" width="400px">
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" @click="handleLogin">登录</el-button>
      </template>
    </el-dialog>
    
    <!-- 注册对话框 -->
    <el-dialog v-model="showRegister" title="用户注册" width="400px">
      <el-form :model="registerForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const currentUser = ref(null)
    const showLogin = ref(false)
    const showRegister = ref(false)
    const loginForm = ref({ username: '', password: '' })
    const registerForm = ref({ username: '', email: '', password: '' })
    
    const activeMenu = computed(() => {
      return route.path
    })
    
    onMounted(() => {
      const user = localStorage.getItem('currentUser')
      if (user) {
        currentUser.value = JSON.parse(user)
      }
    })
    
    const handleLogin = async () => {
      try {
        const res = await axios.post('/api/login', loginForm.value)
        currentUser.value = res.data
        localStorage.setItem('currentUser', JSON.stringify(res.data))
        showLogin.value = false
        loginForm.value = { username: '', password: '' }
      } catch (err) {
        alert(err.response?.data?.detail || '登录失败')
      }
    }
    
    const handleRegister = async () => {
      try {
        const res = await axios.post('/api/register', registerForm.value)
        alert('注册成功，请登录')
        showRegister.value = false
        registerForm.value = { username: '', email: '', password: '' }
      } catch (err) {
        alert(err.response?.data?.detail || '注册失败')
      }
    }
    
    const handleCommand = (command) => {
      switch (command) {
        case 'profile':
          router.push(`/user/${currentUser.value.id}`)
          break
        case 'myWorks':
          router.push('/my-works')
          break
        case 'favorites':
          router.push('/favorites')
          break
        case 'logout':
          currentUser.value = null
          localStorage.removeItem('currentUser')
          router.push('/')
          break
      }
    }
    
    return {
      currentUser,
      showLogin,
      showRegister,
      loginForm,
      registerForm,
      activeMenu,
      handleLogin,
      handleRegister,
      handleCommand
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.el-menu--horizontal > .el-menu-item,
.el-menu--horizontal > .el-sub-menu > .el-sub-menu__title {
  border-bottom: 2px solid transparent !important;
}

.el-menu--horizontal > .el-menu-item.is-active,
.el-menu--horizontal > .el-sub-menu.is-active > .el-sub-menu__title {
  border-bottom: 2px solid #ffd04b !important;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}
</style>
