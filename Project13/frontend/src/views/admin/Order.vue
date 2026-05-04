<template>
  <div class="admin-order">
    <el-card>
      <template #header>
        <span>订单管理</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="已入园" :value="2" />
            <el-option label="已取消" :value="3" />
            <el-option label="已退款" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单号">
          <el-input
            v-model="searchForm.orderNo"
            placeholder="请输入订单号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="orders" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="visitDate" label="游玩日期" width="120" />
        <el-table-column prop="quantity" label="数量" width="80">
          <template #default="{ row }"> {{ row.quantity }} 张 </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold"
              >¥{{ row.totalAmount }}</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="visitorName" label="游客姓名" width="100" />
        <el-table-column prop="visitorPhone" label="联系电话" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              type="success"
              link
              @click="handleVerify(row)"
            >
              核放入园
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { getOrderPage, verifyOrder } from "@/api/order";

const orders = ref([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const searchForm = reactive({
  status: null,
  orderNo: "",
});

const statusMap = {
  0: { text: "待支付", type: "warning" },
  1: { text: "已支付", type: "success" },
  2: { text: "已入园", type: "info" },
  3: { text: "已取消", type: "info" },
  4: { text: "已退款", type: "danger" },
};

const getStatusText = (status) => statusMap[status]?.text || "未知";
const getStatusType = (status) => statusMap[status]?.type || "info";

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getOrderPage({
      current: currentPage.value,
      size: pageSize.value,
      status: searchForm.status,
      orderNo: searchForm.orderNo,
    });
    orders.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const search = () => {
  currentPage.value = 1;
  loadData();
};

const resetSearch = () => {
  searchForm.status = null;
  searchForm.orderNo = "";
  search();
};

const handleVerify = async (row) => {
  try {
    await ElMessageBox.confirm(
      "确定要核放该订单吗？核放后将标记为已入园。",
      "提示",
      {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      },
    );
    await verifyOrder(row.id);
    ElMessage.success("核放成功");
    loadData();
  } catch (error) {
    if (error !== "cancel") {
      console.error(error);
    }
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
