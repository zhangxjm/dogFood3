<template>
  <div class="attraction-list">
    <el-row :gutter="20">
      <el-col :span="24">
        <h2 class="page-title">热门景点</h2>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="8" v-for="attraction in attractions" :key="attraction.id">
        <el-card
          class="attraction-card"
          shadow="hover"
          @click="goToDetail(attraction.id)"
        >
          <el-image
            :src="
              attraction.image ||
              'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=scenic%20spot%20mountains%20landscape&image_size=landscape_16_9'
            "
            fit="cover"
            class="card-image"
          />
          <div class="card-content">
            <h3 class="attraction-name">{{ attraction.name }}</h3>
            <p class="attraction-address">
              <el-icon><Location /></el-icon>
              {{ attraction.address }}
            </p>
            <p class="attraction-time">
              <el-icon><Clock /></el-icon>
              开放时间：{{ attraction.openTime }}
            </p>
            <div class="card-footer">
              <el-button
                type="primary"
                size="small"
                @click.stop="goToDetail(attraction.id)"
              >
                查看详情
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="attractions.length === 0" description="暂无景点数据" />
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { getAttractionList } from "@/api/attraction";

const router = useRouter();
const attractions = ref([]);

const loadAttractions = async () => {
  try {
    const res = await getAttractionList();
    attractions.value = res.data;
  } catch (error) {
    console.error(error);
  }
};

const goToDetail = (id) => {
  router.push(`/attraction/${id}`);
};

onMounted(() => {
  loadAttractions();
});
</script>

<style scoped>
.attraction-list {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 20px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
}

.attraction-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;
}

.attraction-card:hover {
  transform: translateY(-5px);
}

.card-image {
  width: 100%;
  height: 200px;
  border-radius: 4px;
}

.card-content {
  padding: 15px 5px 0;
}

.attraction-name {
  font-size: 18px;
  color: #303133;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.attraction-address,
.attraction-time {
  color: #909399;
  font-size: 14px;
  margin: 5px 0;
  display: flex;
  align-items: center;
  gap: 5px;
}

.card-footer {
  margin-top: 15px;
  text-align: right;
}
</style>
