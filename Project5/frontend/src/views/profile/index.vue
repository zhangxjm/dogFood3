<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-card">
          <div class="user-info">
            <el-avatar :size="80" icon="UserFilled" />
            <h2 class="user-name">
              {{ userStore.userInfo?.realName || userStore.userInfo?.username }}
            </h2>
            <p class="user-role">
              <el-tag :type="userStore.isAdmin ? 'danger' : 'primary'">
                {{ roleText }}
              </el-tag>
            </p>
          </div>
          <el-divider />
          <div class="user-details">
            <p><span>用户名：</span>{{ userStore.userInfo?.username }}</p>
            <p>
              <span>手机号：</span>{{ userStore.userInfo?.phone || "未设置" }}
            </p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card class="action-card">
          <template #header>
            <span>快捷操作</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in actions" :key="item.path">
              <el-card class="action-item" @click="goTo(item.path)">
                <el-icon :size="32" :color="item.color">{{
                  item.icon
                }}</el-icon>
                <span>{{ item.title }}</span>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();

const roleText = computed(() => {
  const role = userStore.userInfo?.role;
  if (role === "admin") return "管理员";
  if (role === "volunteer") return "志愿者";
  return "住户";
});

const actions = [
  { path: "/notice", title: "社区公告", icon: "Bell", color: "#409eff" },
  { path: "/activity", title: "社区活动", icon: "Calendar", color: "#67c23a" },
  {
    path: "/help/publish",
    title: "发布求助",
    icon: "HelpFilled",
    color: "#e6a23c",
  },
  { path: "/repair", title: "便民报修", icon: "Tools", color: "#f56c6c" },
  {
    path: "/complaint/submit",
    title: "投诉建议",
    icon: "ChatDotRound",
    color: "#909399",
  },
  {
    path: "/volunteer/apply",
    title: "志愿者申请",
    icon: "Star",
    color: "#67c23a",
  },
];

const goTo = (path) => {
  router.push(path);
};
</script>

<style lang="scss" scoped>
.profile-container {
  .user-card {
    .user-info {
      text-align: center;

      .user-name {
        margin: 15px 0 10px;
      }
    }

    .user-details {
      p {
        margin: 10px 0;
        color: #666;

        span {
          color: #999;
        }
      }
    }
  }

  .action-card {
    .action-item {
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
      }

      span {
        display: block;
        margin-top: 10px;
        color: #333;
      }
    }
  }
}
</style>
