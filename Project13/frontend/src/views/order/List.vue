<template>
  <div class="order-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <el-tabs
            v-model="activeTab"
            @tab-change="handleTabChange"
            style="margin-bottom: -20px"
          >
            <el-tab-pane label="全部" name="" />
            <el-tab-pane label="待支付" name="0" />
            <el-tab-pane label="已支付" name="1" />
            <el-tab-pane label="已入园" name="2" />
            <el-tab-pane label="已取消" name="3" />
            <el-tab-pane label="已退款" name="4" />
          </el-tabs>
        </div>
      </template>

      <el-table :data="orders" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="visitDate" label="游玩日期" width="120" />
        <el-table-column prop="quantity" label="数量" width="80">
          <template #default="{ row }"> {{ row.quantity }} 张 </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }"> ¥{{ row.totalAmount }} </template>
        </el-table-column>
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
            <el-button type="primary" link @click="viewDetail(row.id)">
              详情
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="primary"
              link
              @click="payOrder(row)"
            >
              支付
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              @click="cancelOrder(row)"
            >
              取消
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="refundOrder(row)"
            >
              申请退票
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
        @size-change="loadOrders"
        @current-change="loadOrders"
        style="margin-top: 20px; justify-content: flex-end"
      />

      <el-empty
        v-if="orders.length === 0 && !loading"
        description="暂无订单数据"
      />
    </el-card>

    <el-dialog v-model="payDialogVisible" title="确认支付" width="400px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{
          currentOrder?.orderNo
        }}</el-descriptions-item>
        <el-descriptions-item label="支付金额">
          <span style="color: #f56c6c; font-size: 20px; font-weight: bold">
            ¥{{ currentOrder?.totalAmount }}
          </span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay" :loading="payLoading"
          >确认支付</el-button
        >
      </template>
    </el-dialog>

    <el-dialog v-model="refundDialogVisible" title="申请退票" width="400px">
      <el-form :model="refundForm" label-width="80px">
        <el-form-item label="退票原因">
          <el-input
            v-model="refundForm.refundReason"
            type="textarea"
            :rows="4"
            placeholder="请输入退票原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          @click="confirmRefund"
          :loading="refundLoading"
          >确认申请</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { getMyOrders, payOrder, cancelOrder, applyRefund } from "@/api/order";

const router = useRouter();

const activeTab = ref("");
const orders = ref([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const payDialogVisible = ref(false);
const currentOrder = ref(null);
const payLoading = ref(false);

const refundDialogVisible = ref(false);
const refundLoading = ref(false);
const refundForm = ref({
  refundReason: "",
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

const loadOrders = async () => {
  loading.value = true;
  try {
    const res = await getMyOrders({
      current: currentPage.value,
      size: pageSize.value,
      status: activeTab.value !== "" ? parseInt(activeTab.value) : null,
    });
    orders.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleTabChange = () => {
  currentPage.value = 1;
  loadOrders();
};

const viewDetail = (id) => {
  router.push(`/order/${id}`);
};

const payOrder = (row) => {
  currentOrder.value = row;
  payDialogVisible.value = true;
};

const confirmPay = async () => {
  payLoading.value = true;
  try {
    await payOrder(currentOrder.value.id);
    ElMessage.success("支付成功");
    payDialogVisible.value = false;
    loadOrders();
  } catch (error) {
    console.error(error);
  } finally {
    payLoading.value = false;
  }
};

const cancelOrder = async (row) => {
  try {
    await ElMessageBox.confirm("确定要取消该订单吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await cancelOrder(row.id);
    ElMessage.success("取消成功");
    loadOrders();
  } catch (error) {
    if (error !== "cancel") {
      console.error(error);
    }
  }
};

const refundOrder = (row) => {
  currentOrder.value = row;
  refundForm.value.refundReason = "";
  refundDialogVisible.value = true;
};

const confirmRefund = async () => {
  refundLoading.value = true;
  try {
    await applyRefund(currentOrder.value.id, refundForm.value);
    ElMessage.success("退票申请已提交");
    refundDialogVisible.value = false;
    loadOrders();
  } catch (error) {
    console.error(error);
  } finally {
    refundLoading.value = false;
  }
};

onMounted(() => {
  loadOrders();
});
</script>

<style scoped>
.order-list {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
