<template>
  <div class="dashboard-page">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
              "
            >
              <el-icon :size="32"><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.products }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
              "
            >
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.orders }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%);
              "
            >
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.users }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div
              class="stat-icon"
              style="
                background: linear-gradient(135deg, #909399 0%, #606266 100%);
              "
            >
              <el-icon :size="32"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ stats.sales.toFixed(2) }}</div>
              <div class="stat-label">总销售额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>最新订单</span>
            <router-link to="/admin/orders" class="more-link"
              >查看全部 ></router-link
            >
          </template>
          <el-table
            :data="recentOrders"
            v-loading="loading"
            style="width: 100%"
          >
            <el-table-column prop="order_no" label="订单号" width="180" />
            <el-table-column prop="total_amount" label="金额" width="100">
              <template #default="{ row }">
                <span style="color: #ff6b35; font-weight: bold"
                  >¥{{ row.total_amount }}</span
                >
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="下单时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.created_at) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button
                  type="primary"
                  link
                  size="small"
                  @click="goToOrderDetail(row.id)"
                >
                  详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>热销商品</span>
          </template>
          <div class="hot-products">
            <div
              v-for="(product, index) in hotProducts"
              :key="product.id"
              class="hot-product-item"
            >
              <div class="rank" :class="{ 'top-three': index < 3 }">
                {{ index + 1 }}
              </div>
              <div class="product-info">
                <div class="product-name">{{ product.name }}</div>
                <div class="product-meta">
                  <span>销量: {{ product.sales }}</span>
                  <span style="color: #ff6b35">¥{{ product.price }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getProducts } from "@/api/product";
import { getAdminOrders } from "@/api/order";
import { getCategories } from "@/api/category";

const router = useRouter();
const loading = ref(false);
const recentOrders = ref([]);
const hotProducts = ref([]);

const stats = reactive({
  products: 0,
  orders: 0,
  users: 0,
  sales: 0,
});

const getStatusType = (status) => {
  const typeMap = {
    pending: "warning",
    paid: "primary",
    shipped: "info",
    delivered: "success",
    cancelled: "danger",
  };
  return typeMap[status] || "info";
};

const getStatusText = (status) => {
  const textMap = {
    pending: "待付款",
    paid: "已付款",
    shipped: "已发货",
    delivered: "已完成",
    cancelled: "已取消",
  };
  return textMap[status] || status;
};

const formatDate = (dateStr) => {
  if (!dateStr) return "";
  return new Date(dateStr).toLocaleString("zh-CN");
};

const goToOrderDetail = (id) => {
  router.push({ name: "OrderDetail", params: { id } });
};

const fetchDashboardData = async () => {
  loading.value = true;
  try {
    const [productsRes, ordersRes, categoriesRes] = await Promise.all([
      getProducts({ page: 1, page_size: 100 }),
      getAdminOrders({ page: 1, page_size: 10 }),
      getCategories(),
    ]);

    stats.products = productsRes.data.total || productsRes.data.length || 0;
    stats.orders = ordersRes.data.total || ordersRes.data.length || 0;

    recentOrders.value = ordersRes.data.items || ordersRes.data || [];

    const allProducts = productsRes.data.items || productsRes.data || [];
    hotProducts.value = [...allProducts]
      .sort((a, b) => (b.sales || 0) - (a.sales || 0))
      .slice(0, 5);

    const paidOrders = recentOrders.value.filter((o) =>
      ["paid", "shipped", "delivered"].includes(o.status),
    );
    stats.sales = paidOrders.reduce((sum, o) => sum + (o.total_amount || 0), 0);
  } catch (error) {
    console.error("获取仪表盘数据失败:", error);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchDashboardData();
});
</script>

<style lang="scss" scoped>
.dashboard-page {
  .stat-card {
    :deep(.el-card__body) {
      padding: 20px;
    }
  }

  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
  }

  .stat-info {
    .stat-value {
      font-size: 24px;
      font-weight: bold;
      color: #333;
    }

    .stat-label {
      font-size: 14px;
      color: #999;
      margin-top: 4px;
    }
  }

  .more-link {
    float: right;
    color: #999;
    font-size: 14px;
    text-decoration: none;

    &:hover {
      color: #ff6b35;
    }
  }

  .hot-products {
    .hot-product-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .rank {
        width: 24px;
        height: 24px;
        border-radius: 50%;
        background: #f0f0f0;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        color: #999;

        &.top-three {
          background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
          color: white;
          font-weight: bold;
        }
      }

      .product-info {
        flex: 1;

        .product-name {
          font-size: 14px;
          color: #333;
          margin-bottom: 4px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .product-meta {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
}
</style>
