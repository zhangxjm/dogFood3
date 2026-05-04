<template>
  <el-config-provider :locale="zhCn">
    <el-container class="app-container">
      <el-header class="app-header">
        <div class="header-content">
          <router-link to="/" class="logo">
            <el-icon size="28"><Postcard /></el-icon>
            <span class="title">在线贺卡制作</span>
          </router-link>
          <div class="nav-menu">
            <router-link to="/" class="nav-item">首页</router-link>
            <router-link to="/templates" class="nav-item">模板广场</router-link>
            <template v-if="isLoggedIn">
              <router-link to="/my-cards" class="nav-item"
                >我的贺卡</router-link
              >
              <router-link to="/favorites" class="nav-item"
                >我的收藏</router-link
              >
              <template v-if="isAdmin">
                <router-link to="/admin" class="nav-item">管理后台</router-link>
              </template>
            </template>
          </div>
          <div class="user-actions">
            <template v-if="isLoggedIn">
              <el-dropdown @command="handleCommand">
                <span class="user-info">
                  <el-avatar :size="32" icon="UserFilled" />
                  <span class="username">{{ userInfo.username }}</span>
                  <el-icon><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile"
                      >个人中心</el-dropdown-item
                    >
                    <el-dropdown-item divided command="logout"
                      >退出登录</el-dropdown-item
                    >
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button type="primary" @click="showLogin = true"
                >登录</el-button
              >
              <el-button @click="showRegister = true">注册</el-button>
            </template>
          </div>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
      <el-footer class="app-footer">
        <p>&copy; 2024 在线贺卡制作分享系统 - 让祝福传递每一刻</p>
      </el-footer>
    </el-container>

    <el-dialog
      v-model="showLogin"
      title="用户登录"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" :loading="loginLoading" @click="handleLogin"
          >登录</el-button
        >
      </template>
    </el-dialog>

    <el-dialog
      v-model="showRegister"
      title="用户注册"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名(2-50字符)"
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱(可选)"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码(至少6位)"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button
          type="primary"
          :loading="registerLoading"
          @click="handleRegister"
          >注册</el-button
        >
      </template>
    </el-dialog>
  </el-config-provider>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import zhCn from "element-plus/dist/locale/zh-cn.mjs";
import { Postcard, UserFilled, ArrowDown } from "@element-plus/icons-vue";
import { useUserStore } from "@/store/user";

const router = useRouter();
const userStore = useUserStore();

const showLogin = ref(false);
const showRegister = ref(false);
const loginLoading = ref(false);
const registerLoading = ref(false);

const loginFormRef = ref(null);
const registerFormRef = ref(null);

const loginForm = ref({
  username: "",
  password: "",
});

const registerForm = ref({
  username: "",
  email: "",
  password: "",
  confirmPassword: "",
});

const isLoggedIn = computed(() => userStore.isLoggedIn);
const isAdmin = computed(() => userStore.isAdmin);
const userInfo = computed(() => userStore.userInfo);

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.value.password) {
    callback(new Error("两次输入的密码不一致"));
  } else {
    callback();
  }
};

const loginRules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
};

const registerRules = {
  username: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    {
      min: 2,
      max: 50,
      message: "用户名长度在 2 到 50 个字符",
      trigger: "blur",
    },
  ],
  email: [{ type: "email", message: "请输入正确的邮箱地址", trigger: "blur" }],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于 6 个字符", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请再次输入密码", trigger: "blur" },
    { validator: validateConfirmPassword, trigger: "blur" },
  ],
};

const handleLogin = async () => {
  if (!loginFormRef.value) return;
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loginLoading.value = true;
      try {
        await userStore.login(
          loginForm.value.username,
          loginForm.value.password,
        );
        showLogin.value = false;
        loginForm.value = { username: "", password: "" };
        ElMessage.success("登录成功");
      } catch (error) {
        ElMessage.error(error.response?.data?.detail || "登录失败");
      } finally {
        loginLoading.value = false;
      }
    }
  });
};

const handleRegister = async () => {
  if (!registerFormRef.value) return;
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registerLoading.value = true;
      try {
        await userStore.register({
          username: registerForm.value.username,
          email: registerForm.value.email || undefined,
          password: registerForm.value.password,
        });
        showRegister.value = false;
        registerForm.value = {
          username: "",
          email: "",
          password: "",
          confirmPassword: "",
        };
        ElMessage.success("注册成功，请登录");
        showLogin.value = true;
      } catch (error) {
        ElMessage.error(error.response?.data?.detail || "注册失败");
      } finally {
        registerLoading.value = false;
      }
    }
  });
};

const handleCommand = async (command) => {
  switch (command) {
    case "profile":
      router.push("/profile");
      break;
    case "logout":
      try {
        await ElMessageBox.confirm("确定要退出登录吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        userStore.logout();
        router.push("/");
        ElMessage.success("已退出登录");
      } catch {
        // 用户取消
      }
      break;
  }
};

onMounted(() => {
  userStore.initFromStorage();
});
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family:
    "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB",
    "Microsoft YaHei", Arial, sans-serif;
}

.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 64px;
  line-height: 64px;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 100%;
}

.logo {
  display: flex;
  align-items: center;
  color: #fff;
  text-decoration: none;
  font-size: 20px;
  font-weight: bold;
}

.logo .title {
  margin-left: 10px;
}

.nav-menu {
  display: flex;
  gap: 30px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 15px;
  transition: color 0.3s;
}

.nav-item:hover,
.nav-item.router-link-active {
  color: #fff;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  color: #fff;
  cursor: pointer;
}

.user-info .username {
  margin: 0 8px;
  font-size: 14px;
}

.app-main {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}

.app-footer {
  background-color: #303133;
  color: #909399;
  text-align: center;
  padding: 20px 0;
  font-size: 14px;
}

.app-footer p {
  margin: 0;
}
</style>
