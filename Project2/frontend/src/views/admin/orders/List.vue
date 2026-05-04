<template>
  <div class="admin-orders-page">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>

    <el-card shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单号">
          <el-input
            v-model="searchForm.order_no"
            placeholder="请输入订单号"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            style="width: 140px"
          >
            <el-option label="待付款" value="pending" />
            <el-option label="已付款" value="paid" />
            <el-option label="已发货" value="shipped" />
            <el-option label="已完成" value="delivered" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="orders" v-loading="loading" style="width: 100%">
        <el-table-column prop="order_no" label="订单号" width="180" />
        <el-table-column prop="receiver_name" label="收货人" width="100" />
        <el-table-column prop="receiver_phone" label="手机号" width="120" />
        <el-table-column prop="total_amount" label="订单金额" width="100">
          <template #default="{ row }">
            <span style="color: #ff6b35; font-weight: bold"
              >¥{{ row.total_amount }}</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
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
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="goToDetail(row.id)"
              >详情</el-button
            >
            <template v-if="row.status === 'paid'">
              <el-button
                type="warning"
                link
                size="small"
                @click="handleShip(row)"
                >发货</el-button
              >
            </template>
            <template v-if="row.status === 'pending'">
              <el-button
                type="primary"
                link
                size="small"
                @click="handlePay(row)"
                >标记付款</el-button
              >
              <el-button
                type="danger"
                link
                size="small"
                @click="handleCancel(row)"
                >取消订单</el-button
              >
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.page_size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchOrders"
          @current-change="fetchOrders"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { getAdminOrders, updateOrderStatus, payOrder } from "@/api/order";

const router = useRouter();
const loading = ref(false);
const orders = ref([]);

const searchForm = reactive({
  order_no: "",
  status: null,
});

const pagination = reactive({
  page: 1,
  page_size: 10,
  total: 0,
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

const goToDetail = (id) => {
  router.push({ name: "OrderDetail", params: { id } });
};

const fetchOrders = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.page_size,
      ...searchForm,
    };
    const res = await getAdminOrders(params);
    if (res.data.items) {
      orders.value = res.data.items;
      pagination.total = res.data.total;
    } else {
      orders.value = res.data;
      pagination.total = res.data.length;
    }
  } catch (error) {
    console.error("获取订单列表失败:", error);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pagination.page = 1;
  fetchOrders();
};

const handleReset = () => {
  searchForm.order_no = "";
  searchForm.status = null;
  pagination.page = 1;
  fetchOrders();
};

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm("确定要标记该订单为已付款吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await payOrder(row.id);
    ElMessage.success("操作成功");
    fetchOrders();
  } catch (error) {
    if (error !== "cancel") {
      console.error("操作失败:", error);
    }
  }
};

const handleShip = async (row) => {
  try {
    await ElMessageBox.confirm("确定要标记该订单为已发货吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await updateOrderStatus(row.id, "shipped");
    ElMessage.success("发货成功");
    fetchOrders();
  } catch (error) {
    if (error !== "cancel") {
      console.error("操作失败:", error);
    }
  }
};

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm("确定要取消该订单吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await updateOrderStatus(row.id, "cancelled");
    ElMessage.success("取消成功");
    fetchOrders();
  } catch (error) {
    if (error !== "cancel") {
      console.error("操作失败:", error);
    }
  }
};

onMounted(() => {
  fetchOrders();
});
</script>

<style lang="scss" scoped>
.admin-orders-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }

  .search-form {
    margin-bottom: 20px;
  }

  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
