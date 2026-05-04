<template>
  <div class="home-container">
    <el-row :gutter="20" class="welcome-section">
      <el-col :span="24">
        <el-card class="welcome-card">
          <div class="welcome-content">
            <h2>欢迎使用社区便民服务管理系统</h2>
            <p>
              这里提供社区公告、便民资讯、活动报名、邻里求助、报修服务等一站式社区服务
            </p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="quick-access-section">
      <el-col :span="6" v-for="item in quickAccess" :key="item.path">
        <el-card
          class="quick-card"
          :body-style="{ padding: '20px' }"
          @click="goTo(item.path)"
        >
          <div class="quick-content">
            <el-icon :size="40" :color="item.color">{{ item.icon }}</el-icon>
            <span class="quick-title">{{ item.title }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-section">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最新公告</span>
              <el-button type="text" @click="goTo('/notice')"
                >查看更多 ></el-button
              >
            </div>
          </template>
          <el-empty v-if="notices.length === 0" description="暂无公告" />
          <div v-else class="notice-list">
            <div
              v-for="item in notices"
              :key="item.id"
              class="notice-item"
              @click="viewNotice(item.id)"
            >
              <span class="notice-title">{{ item.title }}</span>
              <span class="notice-date">{{
                formatDate(item.publishTime)
              }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最新活动</span>
              <el-button type="text" @click="goTo('/activity')"
                >查看更多 ></el-button
              >
            </div>
          </template>
          <el-empty v-if="activities.length === 0" description="暂无活动" />
          <div v-else class="activity-list">
            <div
              v-for="item in activities"
              :key="item.id"
              class="activity-item"
              @click="viewActivity(item.id)"
            >
              <div class="activity-info">
                <span class="activity-title">{{ item.activityName }}</span>
                <span class="activity-desc">{{
                  item.description || "暂无描述"
                }}</span>
                <span class="activity-time">{{
                  formatDate(item.startTime)
                }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getLatestNotices } from "@/api/notice";

const router = useRouter();

const notices = ref([]);
const activities = ref([]);

const quickAccess = [
  { path: "/notice", title: "社区公告", icon: "Bell", color: "#409eff" },
  { path: "/activity", title: "社区活动", icon: "Calendar", color: "#67c23a" },
  { path: "/help", title: "邻里求助", icon: "HelpFilled", color: "#e6a23c" },
  { path: "/repair", title: "便民报修", icon: "Tools", color: "#f56c6c" },
];

const formatDate = (date) => {
  if (!date) return "";
  return date.substring(0, 10);
};

const goTo = (path) => {
  router.push(path);
};

const viewNotice = (id) => {
  router.push(`/notice/${id}`);
};

const viewActivity = (id) => {
  router.push(`/activity/${id}`);
};

onMounted(async () => {
  try {
    const res = await getLatestNotices(5);
    notices.value = res.data || [];
  } catch (e) {
    console.error(e);
  }
});
</script>

<style lang="scss" scoped>
.home-container {
  .welcome-section {
    margin-bottom: 20px;

    .welcome-card {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;

      .welcome-content {
        color: #fff;
        text-align: center;

        h2 {
          margin-bottom: 10px;
        }

        p {
          margin: 0;
          opacity: 0.9;
        }
      }
    }
  }

  .quick-access-section {
    margin-bottom: 20px;

    .quick-card {
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
      }

      .quick-content {
        display: flex;
        flex-direction: column;
        align-items: center;

        .quick-title {
          margin-top: 10px;
          font-size: 16px;
          color: #333;
        }
      }
    }
  }

  .content-section {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }

    .notice-list {
      .notice-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;

        &:last-child {
          border-bottom: none;
        }

        .notice-title {
          flex: 1;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
          color: #333;

          &:hover {
            color: #409eff;
          }
        }

        .notice-date {
          color: #999;
          font-size: 12px;
          margin-left: 15px;
        }
      }
    }

    .activity-list {
      .activity-item {
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;

        &:last-child {
          border-bottom: none;
        }

        .activity-info {
          display: flex;
          flex-direction: column;

          .activity-title {
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;

            &:hover {
              color: #409eff;
            }
          }

          .activity-desc {
            font-size: 14px;
            color: #666;
            margin-bottom: 5px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .activity-time {
            font-size: 12px;
            color: #999;
          }
        }
      }
    }
  }
}
</style>
