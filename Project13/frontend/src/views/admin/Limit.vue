<template>
  <div class="admin-limit">
    <el-card>
      <template #header>
        <span>限流设置</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="景点">
          <el-select
            v-model="searchForm.attractionId"
            placeholder="全部景点"
            clearable
            style="width: 200px"
            @change="loadLimitSetting"
          >
            <el-option
              v-for="item in attractions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <el-divider />

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="150px"
        style="max-width: 600px"
      >
        <el-form-item label="景点名称">
          <el-input :value="selectedAttractionName" disabled />
        </el-form-item>
        <el-form-item label="每日门票配额" prop="dailyQuota">
          <el-input-number
            v-model="form.dailyQuota"
            :min="1"
            :max="999999"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">张/天</span>
        </el-form-item>
        <el-form-item label="单次最大购买数量" prop="maxPerOrder">
          <el-input-number
            v-model="form.maxPerOrder"
            :min="1"
            :max="100"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">张</span>
        </el-form-item>
        <el-form-item label="提前预约天数" prop="advanceBookingDays">
          <el-input-number
            v-model="form.advanceBookingDays"
            :min="1"
            :max="365"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">天</span>
        </el-form-item>
        <el-form-item label="退票截止时间" prop="cancelHours">
          <el-input-number
            v-model="form.cancelHours"
            :min="0"
            :max="168"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">小时（游玩前）</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitLoading"
            >保存设置</el-button
          >
        </el-form-item>
      </el-form>

      <el-divider content-position="left">每日配额使用情况</el-divider>

      <el-table
        :data="dailyQuotaList"
        style="width: 100%"
        v-loading="quotaLoading"
      >
        <el-table-column prop="date" label="日期" width="150" />
        <el-table-column prop="totalQuota" label="总配额" width="120">
          <template #default="{ row }"> {{ row.totalQuota }} 张 </template>
        </el-table-column>
        <el-table-column prop="usedQuota" label="已使用" width="120">
          <template #default="{ row }"> {{ row.usedQuota }} 张 </template>
        </el-table-column>
        <el-table-column label="剩余" width="120">
          <template #default="{ row }">
            {{ row.totalQuota - row.usedQuota }} 张
          </template>
        </el-table-column>
        <el-table-column label="使用进度" min-width="300">
          <template #default="{ row }">
            <el-progress
              :percentage="getPercentage(row)"
              :color="getProgressColor(row)"
              :stroke-width="20"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { getAttractionList } from "@/api/attraction";
import {
  getLimitSetting,
  updateLimitSetting,
  getDailyQuotaList,
} from "@/api/limitSetting";

const attractions = ref([]);
const dailyQuotaList = ref([]);
const quotaLoading = ref(false);
const submitLoading = ref(false);
const formRef = ref();

const searchForm = reactive({
  attractionId: null,
});

const form = reactive({
  id: null,
  attractionId: null,
  dailyQuota: 10000,
  maxPerOrder: 10,
  advanceBookingDays: 7,
  cancelHours: 24,
});

const selectedAttractionName = computed(() => {
  const attraction = attractions.value.find(
    (a) => a.id === searchForm.attractionId,
  );
  return attraction?.name || "请选择景点";
});

const rules = {
  dailyQuota: [
    { required: true, message: "请输入每日门票配额", trigger: "blur" },
  ],
  maxPerOrder: [
    { required: true, message: "请输入单次最大购买数量", trigger: "blur" },
  ],
  advanceBookingDays: [
    { required: true, message: "请输入提前预约天数", trigger: "blur" },
  ],
  cancelHours: [
    { required: true, message: "请输入退票截止时间", trigger: "blur" },
  ],
};

const getPercentage = (row) => {
  if (row.totalQuota === 0) return 0;
  return Math.round((row.usedQuota / row.totalQuota) * 100);
};

const getProgressColor = (row) => {
  const percentage = getPercentage(row);
  if (percentage >= 90) return "#f56c6c";
  if (percentage >= 70) return "#e6a23c";
  return "#67c23a";
};

const loadAttractions = async () => {
  try {
    const res = await getAttractionList();
    attractions.value = res.data;
    if (res.data.length > 0) {
      searchForm.attractionId = res.data[0].id;
      loadLimitSetting();
    }
  } catch (error) {
    console.error(error);
  }
};

const loadLimitSetting = async () => {
  if (!searchForm.attractionId) return;

  try {
    const res = await getLimitSetting(searchForm.attractionId);
    if (res.data) {
      Object.assign(form, res.data);
    } else {
      Object.assign(form, {
        id: null,
        attractionId: searchForm.attractionId,
        dailyQuota: 10000,
        maxPerOrder: 10,
        advanceBookingDays: 7,
        cancelHours: 24,
      });
    }
    loadDailyQuotaList();
  } catch (error) {
    console.error(error);
  }
};

const loadDailyQuotaList = async () => {
  if (!searchForm.attractionId) return;

  quotaLoading.value = true;
  try {
    const res = await getDailyQuotaList({
      attractionId: searchForm.attractionId,
    });
    dailyQuotaList.value = res.data;
  } catch (error) {
    console.error(error);
  } finally {
    quotaLoading.value = false;
  }
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        if (!searchForm.attractionId) {
          ElMessage.warning("请选择景点");
          return;
        }
        form.attractionId = searchForm.attractionId;
        await updateLimitSetting(form);
        ElMessage.success("保存成功");
      } catch (error) {
        console.error(error);
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

onMounted(() => {
  loadAttractions();
});
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}
</style>
