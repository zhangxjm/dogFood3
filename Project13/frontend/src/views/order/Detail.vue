<template>
  <div class="order-detail">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/order' }">我的订单</el-breadcrumb-item>
      <el-breadcrumb-item>订单详情</el-breadcrumb-item>
    </el-breadcrumb>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>订单信息</span>
              <el-tag :type="getStatusType(order.status)" size="large">
                {{ getStatusText(order.status) }}
              </el-tag>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{
              order.orderNo
            }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{
              order.createTime
            }}</el-descriptions-item>
            <el-descriptions-item label="游玩日期">{{
              order.visitDate
            }}</el-descriptions-item>
            <el-descriptions-item label="购买数量"
              >{{ order.quantity }} 张</el-descriptions-item
            >
            <el-descriptions-item label="单价"
              >¥{{ order.unitPrice }}</el-descriptions-item
            >
            <el-descriptions-item label="总金额">
              <span style="color: #f56c6c; font-weight: bold"
                >¥{{ order.totalAmount }}</span
              >
            </el-descriptions-item>
            <el-descriptions-item label="游客姓名">{{
              order.visitorName || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{
              order.visitorPhone || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="身份证号" :span="2">
              {{ order.visitorIdCard || "-" }}
            </el-descriptions-item>
          </el-descriptions>

          <el-divider content-position="left">订单状态</el-divider>
          <el-descriptions :column="2">
            <el-descriptions-item label="支付时间">{{
              order.payTime || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="入园时间">{{
              order.enterTime || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="取消时间">{{
              order.cancelTime || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="退款时间">{{
              order.refundTime || "-"
            }}</el-descriptions-item>
            <el-descriptions-item label="退票原因" :span="2">
              {{ order.refundReason || "-" }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card v-if="order.voucherCode" class="voucher-card">
          <template #header>
            <span>入园凭证</span>
          </template>
          <div class="voucher-content">
            <div class="voucher-code">{{ order.voucherCode }}</div>
            <p class="voucher-tip">请在游玩当天出示此凭证码入园</p>
          </div>
        </el-card>

        <el-card style="margin-top: 20px">
          <template #header>
            <span>操作</span>
          </template>
          <div class="action-buttons">
            <el-button
              v-if="order.status === 0"
              type="primary"
              size="large"
              style="width: 100%"
              @click="handlePay"
            >
              立即支付
            </el-button>
            <el-button
              v-if="order.status === 0"
              type="info"
              size="large"
              style="width: 100%; margin-top: 10px"
              @click="handleCancel"
            >
              取消订单
            </el-button>
            <el-button
              v-if="order.status === 1"
              type="warning"
              size="large"
              style="width: 100%"
              @click="handleRefund"
            >
              申请退票
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="payDialogVisible" title="确认支付" width="400px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{
          order.orderNo
        }}</el-descriptions-item>
        <el-descriptions-item label="支付金额">
          <span style="color: #f56c6c; font-size: 20px; font-weight: bold">
            ¥{{ order.totalAmount }}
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
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  getOrderDetail,
  payOrder,
  cancelOrder,
  applyRefund,
} from "@/api/order";

const route = useRoute();
const router = useRouter();

const order = ref({});
const payDialogVisible = ref(false);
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

const loadOrder = async () => {
  try {
    const res = await getOrderDetail(route.params.id);
    order.value = res.data;
  } catch (error) {
    console.error(error);
    router.push("/order");
  }
};

const handlePay = () => {
  payDialogVisible.value = true;
};

const confirmPay = async () => {
  payLoading.value = true;
  try {
    await payOrder(order.value.id);
    ElMessage.success("支付成功");
    payDialogVisible.value = false;
    loadOrder();
  } catch (error) {
    console.error(error);
  } finally {
    payLoading.value = false;
  }
};

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm("确定要取消该订单吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await cancelOrder(order.value.id);
    ElMessage.success("取消成功");
    loadOrder();
  } catch (error) {
    if (error !== "cancel") {
      console.error(error);
    }
  }
};

const handleRefund = () => {
  refundForm.value.refundReason = "";
  refundDialogVisible.value = true;
};

const confirmRefund = async () => {
  refundLoading.value = true;
  try {
    await applyRefund(order.value.id, refundForm.value);
    ElMessage.success("退票申请已提交");
    refundDialogVisible.value = false;
    loadOrder();
  } catch (error) {
    console.error(error);
  } finally {
    refundLoading.value = false;
  }
};

onMounted(() => {
  loadOrder();
});
</script>

<style scoped>
.order-detail {
  max-width: 1200px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.voucher-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.voucher-card :deep(.el-card__header) {
  border-bottom-color: rgba(255, 255, 255, 0.2);
}

.voucher-content {
  text-align: center;
  padding: 20px 0;
}

.voucher-code {
  font-size: 36px;
  font-weight: bold;
  letter-spacing: 5px;
  margin-bottom: 15px;
}

.voucher-tip {
  font-size: 14px;
  opacity: 0.8;
}

.action-buttons {
  padding: 10px 0;
}
</style>
