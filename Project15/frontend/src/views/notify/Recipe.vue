<template>
  <div class="page-container">
    <el-card class="page-header-card">
      <div class="header-content">
        <h2>每日食谱</h2>
        <el-button
          v-if="userStore.role !== 2"
          type="primary"
          @click="openDialog"
        >
          <el-icon><Plus /></el-icon>
          新增食谱
        </el-button>
      </div>
    </el-card>

    <el-card class="content-card" style="margin-top: 20px">
      <div class="recipe-date-selector">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="loadRecipe"
        />
      </div>

      <div class="recipe-container" v-if="currentRecipe">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="6">
            <div class="recipe-card breakfast">
              <div class="recipe-icon">
                <el-icon :size="32"><Sunrise /></el-icon>
              </div>
              <div class="recipe-title">早餐</div>
              <div class="recipe-content">
                {{ currentRecipe.breakfast || "暂无" }}
              </div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="recipe-card lunch">
              <div class="recipe-icon">
                <el-icon :size="32"><Sunny /></el-icon>
              </div>
              <div class="recipe-title">午餐</div>
              <div class="recipe-content">
                {{ currentRecipe.lunch || "暂无" }}
              </div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="recipe-card dinner">
              <div class="recipe-icon">
                <el-icon :size="32"><Sunset /></el-icon>
              </div>
              <div class="recipe-title">晚餐</div>
              <div class="recipe-content">
                {{ currentRecipe.dinner || "暂无" }}
              </div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="recipe-card snack">
              <div class="recipe-icon">
                <el-icon :size="32"><Cake /></el-icon>
              </div>
              <div class="recipe-title">点心</div>
              <div class="recipe-content">
                {{ currentRecipe.snack || "暂无" }}
              </div>
            </div>
          </el-col>
        </el-row>

        <el-card class="nutrition-card" style="margin-top: 20px">
          <template #header>
            <span>营养说明</span>
          </template>
          <p>{{ currentRecipe.nutrition || "暂无营养说明" }}</p>
        </el-card>
      </div>

      <el-empty v-else description="暂无当日食谱" />
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增食谱" width="600px">
      <el-form :model="recipeForm" label-width="100px">
        <el-form-item label="日期">
          <el-date-picker
            v-model="recipeForm.recipeDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="早餐">
          <el-input
            v-model="recipeForm.breakfast"
            placeholder="请输入早餐内容"
          />
        </el-form-item>
        <el-form-item label="午餐">
          <el-input v-model="recipeForm.lunch" placeholder="请输入午餐内容" />
        </el-form-item>
        <el-form-item label="晚餐">
          <el-input v-model="recipeForm.dinner" placeholder="请输入晚餐内容" />
        </el-form-item>
        <el-form-item label="点心">
          <el-input v-model="recipeForm.snack" placeholder="请输入点心内容" />
        </el-form-item>
        <el-form-item label="营养说明">
          <el-input
            v-model="recipeForm.nutrition"
            type="textarea"
            :rows="3"
            placeholder="请输入营养说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRecipe">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { ElMessage } from "element-plus";
import { Plus, Sunrise, Sunny, Sunset, Cake } from "@element-plus/icons-vue";
import { useUserStore } from "@/stores/user";
import dayjs from "dayjs";

const userStore = useUserStore();

const dialogVisible = ref(false);
const selectedDate = ref(dayjs().format("YYYY-MM-DD"));

const currentRecipe = ref({
  breakfast: "牛奶、鸡蛋、面包",
  lunch: "红烧肉、清炒西兰花、米饭、番茄蛋汤",
  dinner: "虾仁粥、小包子",
  snack: "苹果、香蕉",
  nutrition:
    "今日食谱营养均衡，包含丰富的蛋白质、维生素和碳水化合物，适合幼儿生长发育需求。早餐提供充足的能量，午餐搭配合理，晚餐清淡易消化，点心补充维生素。",
});

const recipeForm = reactive({
  recipeDate: "",
  breakfast: "",
  lunch: "",
  dinner: "",
  snack: "",
  nutrition: "",
});

const openDialog = () => {
  dialogVisible.value = true;
};

const loadRecipe = () => {
  console.log("加载食谱:", selectedDate.value);
};

const submitRecipe = () => {
  ElMessage.success("食谱保存成功");
  dialogVisible.value = false;
};
</script>

<style scoped>
.page-container {
  min-height: 100%;
}

.page-header-card {
  border-radius: 12px;
  border: none;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0;
  color: #2d3436;
  font-size: 20px;
}

.content-card {
  border-radius: 12px;
  border: none;
}

.recipe-date-selector {
  margin-bottom: 20px;
}

.recipe-container {
  padding: 10px 0;
}

.recipe-card {
  padding: 24px;
  border-radius: 16px;
  text-align: center;
  transition:
    transform 0.3s,
    box-shadow 0.3s;
  cursor: pointer;
}

.recipe-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.breakfast {
  background: linear-gradient(135deg, #a8edea, #fed6e3);
}

.lunch {
  background: linear-gradient(135deg, #ffecd2, #fcb69f);
}

.dinner {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.snack {
  background: linear-gradient(135deg, #f093fb, #f5576c);
  color: #fff;
}

.recipe-icon {
  margin-bottom: 12px;
  opacity: 0.9;
}

.recipe-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
}

.recipe-content {
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
}

.nutrition-card {
  border-radius: 12px;
}
</style>
