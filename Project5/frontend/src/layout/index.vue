<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <div class="header-left">
        <h2 class="logo-text">社区便民服务管理系统</h2>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" icon="UserFilled" />
            <span class="username">{{
              userStore.userInfo?.realName || userStore.userInfo?.username
            }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon> 个人中心
              </el-dropdown-item>
              <el-dropdown-item command="changePwd">
                <el-icon><Lock /></el-icon> 修改密码
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-container>
      <el-aside width="220px" class="layout-aside">
        <el-menu
          :default-active="activeMenu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          :router="true"
        >
          <el-menu-item index="/home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <el-sub-menu index="notice-menu">
            <template #title>
              <el-icon><Bell /></el-icon>
              <span>社区公告</span>
            </template>
            <el-menu-item index="/notice">公告列表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="convenience-menu">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>便民资讯</span>
            </template>
            <el-menu-item index="/convenience">资讯列表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="activity-menu">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>社区活动</span>
            </template>
            <el-menu-item index="/activity">活动列表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="help-menu">
            <template #title>
              <el-icon><HelpFilled /></el-icon>
              <span>邻里求助</span>
            </template>
            <el-menu-item index="/help">求助列表</el-menu-item>
            <el-menu-item index="/help/publish">发布求助</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="repair-menu">
            <template #title>
              <el-icon><Tools /></el-icon>
              <span>便民报修</span>
            </template>
            <el-menu-item index="/repair">报修列表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="complaint-menu">
            <template #title>
              <el-icon><ChatDotRound /></el-icon>
              <span>投诉建议</span>
            </template>
            <el-menu-item index="/complaint">建议列表</el-menu-item>
            <el-menu-item index="/complaint/submit">提交建议</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="volunteer-menu">
            <template #title>
              <el-icon><Star /></el-icon>
              <span>志愿者服务</span>
            </template>
            <el-menu-item index="/volunteer">志愿者列表</el-menu-item>
            <el-menu-item index="/volunteer/apply">志愿者申请</el-menu-item>
          </el-sub-menu>

          <el-sub-menu v-if="userStore.isAdmin" index="admin-menu">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>管理后台</span>
            </template>
            <el-menu-item index="/admin/notice">公告管理</el-menu-item>
            <el-menu-item index="/admin/convenience">资讯管理</el-menu-item>
            <el-menu-item index="/admin/activity">活动管理</el-menu-item>
            <el-menu-item index="/admin/help">求助管理</el-menu-item>
            <el-menu-item index="/admin/repair">报修管理</el-menu-item>
            <el-menu-item index="/admin/complaint">投诉管理</el-menu-item>
            <el-menu-item index="/admin/volunteer">志愿者管理</el-menu-item>
            <el-menu-item index="/admin/building">楼栋管理</el-menu-item>
            <el-menu-item index="/admin/resident">住户管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog v-model="pwdDialogVisible" title="修改密码" width="400px">
      <el-form
        :model="pwdForm"
        :rules="pwdRules"
        ref="pwdFormRef"
        label-width="80px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            type="password"
            v-model="pwdForm.oldPassword"
            placeholder="请输入原密码"
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            type="password"
            v-model="pwdForm.newPassword"
            placeholder="请输入新密码"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            type="password"
            v-model="pwdForm.confirmPassword"
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePwd">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { updatePassword } from "@/api/auth";
import { ElMessage, ElMessageBox } from "element-plus";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const activeMenu = computed(() => route.path);
const pwdDialogVisible = ref(false);
const pwdFormRef = ref(null);
const pwdForm = ref({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
});

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error("两次输入的密码不一致"));
  } else {
    callback();
  }
};

const pwdRules = {
  oldPassword: [{ required: true, message: "请输入原密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请输入新密码", trigger: "blur" },
    { min: 6, message: "密码长度不能少于6位", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请再次输入新密码", trigger: "blur" },
    { validator: validateConfirmPassword, trigger: "blur" },
  ],
};

const handleCommand = async (command) => {
  switch (command) {
    case "profile":
      router.push("/profile");
      break;
    case "changePwd":
      pwdDialogVisible.value = true;
      pwdForm.value = {
        oldPassword: "",
        newPassword: "",
        confirmPassword: "",
      };
      break;
    case "logout":
      ElMessageBox.confirm("确定要退出登录吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        userStore.logout();
        router.push("/login");
        ElMessage.success("已退出登录");
      });
      break;
  }
};

const handleChangePwd = async () => {
  await pwdFormRef.value.validate();
  await updatePassword(pwdForm.value);
  ElMessage.success("密码修改成功");
  pwdDialogVisible.value = false;
};
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.layout-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  color: #fff;

  .header-left {
    .logo-text {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;

      .username {
        margin: 0 8px;
      }
    }
  }
}

.layout-aside {
  background-color: #304156;

  :deep(.el-menu) {
    border-right: none;
  }
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
