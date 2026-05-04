<template>
  <div class="attraction-detail">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/attraction' }"
        >景点列表</el-breadcrumb-item
      >
      <el-breadcrumb-item>{{ attraction.name }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-row :gutter="20">
      <el-col :span="14">
        <el-card>
          <el-image
            :src="
              attraction.image ||
              'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=scenic%20spot%20mountains%20landscape&image_size=landscape_16_9'
            "
            fit="cover"
            class="main-image"
          />
          <div class="detail-content">
            <h1 class="attraction-name">{{ attraction.name }}</h1>
            <div class="info-row">
              <span class="info-label">地址：</span>
              <span>{{ attraction.address }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">开放时间：</span>
              <span>{{ attraction.openTime }}</span>
            </div>
            <div class="description">
              <h3>景点介绍</h3>
              <p>{{ attraction.description }}</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="10">
        <el-card class="booking-card">
          <template #header>
            <span>门票预约</span>
          </template>

          <el-form :model="bookingForm" label-width="80px">
            <el-form-item label="门票类型">
              <el-select
                v-model="bookingForm.ticketTypeId"
                placeholder="请选择门票类型"
                style="width: 100%"
              >
                <el-option
                  v-for="ticket in ticketTypes"
                  :key="ticket.id"
                  :label="ticket.typeName"
                  :value="ticket.id"
                >
                  <span style="float: left">{{ ticket.typeName }}</span>
                  <span style="float: right; color: #f56c6c; font-weight: bold">
                    ¥{{ ticket.price }}
                  </span>
                </el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="游玩日期">
              <el-date-picker
                v-model="bookingForm.visitDate"
                type="date"
                placeholder="选择游玩日期"
                :disabled-date="disabledDate"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="购买数量">
              <el-input-number
                v-model="bookingForm.quantity"
                :min="1"
                :max="maxQuantity"
              />
            </el-form-item>

            <el-form-item label="游客姓名">
              <el-input
                v-model="bookingForm.visitorName"
                placeholder="请输入游客姓名"
              />
            </el-form-item>

            <el-form-item label="联系电话">
              <el-input
                v-model="bookingForm.visitorPhone"
                placeholder="请输入联系电话"
              />
            </el-form-item>

            <el-form-item label="身份证号">
              <el-input
                v-model="bookingForm.visitorIdCard"
                placeholder="请输入身份证号"
              />
            </el-form-item>

            <div class="price-summary" v-if="selectedTicket">
              <div class="price-row">
                <span>单价：</span>
                <span class="price">¥{{ selectedTicket.price }}</span>
              </div>
              <div class="price-row">
                <span>数量：</span>
                <span>{{ bookingForm.quantity }} 张</span>
              </div>
              <div class="price-row total">
                <span>合计：</span>
                <span class="price">¥{{ totalPrice }}</span>
              </div>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                style="width: 100%"
                @click="handleBooking"
                :loading="loading"
              >
                立即预约
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="notice-card" style="margin-top: 20px">
          <template #header>
            <span>温馨提示</span>
          </template>
          <ul>
            <li>请在游玩当天凭入园凭证码入园</li>
            <li>
              如需退票，请在游玩前{{ limitSetting?.cancelHours || 24 }}小时申请
            </li>
            <li>最多可提前{{ limitSetting?.advanceBookingDays || 7 }}天预约</li>
            <li>单次最多购买{{ limitSetting?.maxPerOrder || 10 }}张门票</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";
import { getAttractionDetail } from "@/api/attraction";
import { getTicketTypeList } from "@/api/ticketType";
import { getLimitSetting } from "@/api/limitSetting";
import { createOrder } from "@/api/order";
import { useUserStore } from "@/stores/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const attraction = ref({});
const ticketTypes = ref([]);
const limitSetting = ref({});
const loading = ref(false);

const bookingForm = ref({
  ticketTypeId: null,
  visitDate: null,
  quantity: 1,
  visitorName: "",
  visitorPhone: "",
  visitorIdCard: "",
});

const maxQuantity = computed(() => limitSetting.value?.maxPerOrder || 10);

const selectedTicket = computed(() => {
  return ticketTypes.value.find((t) => t.id === bookingForm.value.ticketTypeId);
});

const totalPrice = computed(() => {
  if (selectedTicket.value) {
    return (selectedTicket.value.price * bookingForm.value.quantity).toFixed(2);
  }
  return "0.00";
});

const disabledDate = (time) => {
  const today = dayjs().startOf("day");
  const maxDate = today.add(limitSetting.value?.advanceBookingDays || 7, "day");
  return time.getTime() < today.valueOf() || time.getTime() > maxDate.valueOf();
};

const loadData = async () => {
  const id = route.params.id;
  try {
    const [attractionRes, ticketRes, limitRes] = await Promise.all([
      getAttractionDetail(id),
      getTicketTypeList(id),
      getLimitSetting(id),
    ]);
    attraction.value = attractionRes.data;
    ticketTypes.value = ticketRes.data;
    limitSetting.value = limitRes.data;
  } catch (error) {
    console.error(error);
  }
};

const handleBooking = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning("请先登录");
    router.push("/login");
    return;
  }

  if (!bookingForm.value.ticketTypeId) {
    ElMessage.warning("请选择门票类型");
    return;
  }
  if (!bookingForm.value.visitDate) {
    ElMessage.warning("请选择游玩日期");
    return;
  }

  loading.value = true;
  try {
    const res = await createOrder({
      attractionId: route.params.id,
      ticketTypeId: bookingForm.value.ticketTypeId,
      visitDate: bookingForm.value.visitDate,
      quantity: bookingForm.value.quantity,
      visitorName: bookingForm.value.visitorName,
      visitorPhone: bookingForm.value.visitorPhone,
      visitorIdCard: bookingForm.value.visitorIdCard,
    });
    ElMessage.success("预约成功，请尽快支付");
    router.push(`/order/${res.data.orderId}`);
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.attraction-detail {
  max-width: 1200px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.main-image {
  width: 100%;
  height: 400px;
  border-radius: 4px;
}

.detail-content {
  padding: 20px 0;
}

.attraction-name {
  font-size: 28px;
  color: #303133;
  margin: 0 0 20px 0;
}

.info-row {
  color: #606266;
  margin: 10px 0;
  font-size: 15px;
}

.info-label {
  color: #909399;
}

.description {
  margin-top: 30px;
}

.description h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.description p {
  color: #606266;
  line-height: 1.8;
}

.booking-card {
  position: sticky;
  top: 20px;
}

.price-summary {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 15px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
  color: #606266;
}

.price-row.total {
  font-size: 16px;
  color: #303133;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}

.notice-card ul {
  margin: 0;
  padding-left: 20px;
}

.notice-card li {
  color: #606266;
  line-height: 2;
}
</style>
