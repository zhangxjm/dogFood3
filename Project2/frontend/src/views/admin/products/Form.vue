<template>
  <div class="product-form-page">
    <div class="page-header">
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2>{{ isEdit ? "编辑商品" : "添加商品" }}</h2>
    </div>

    <el-card shadow="hover">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="product-form"
      >
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="商品分类" prop="category_id">
              <el-select
                v-model="form.category_id"
                placeholder="请选择分类"
                style="width: 100%"
              >
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="售价" prop="price">
              <el-input-number
                v-model="form.price"
                :min="0"
                :precision="2"
                :step="0.1"
                style="width: 100%"
                placeholder="请输入售价"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价" prop="original_price">
              <el-input-number
                v-model="form.original_price"
                :min="0"
                :precision="2"
                :step="0.1"
                style="width: 100%"
                placeholder="请输入原价"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number
                v-model="form.stock"
                :min="0"
                :step="1"
                style="width: 100%"
                placeholder="请输入库存"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品图片" prop="image">
          <el-upload
            class="image-uploader"
            :action="uploadAction"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <div v-if="form.image" class="image-preview">
              <img :src="form.image" alt="商品图片" />
              <div class="image-mask">
                <el-icon><Edit /></el-icon>
              </div>
            </div>
            <div v-else class="upload-placeholder">
              <el-icon :size="40"><Plus /></el-icon>
              <p>上传图片</p>
            </div>
          </el-upload>
          <div class="upload-tip">支持 jpg、png 格式，大小不超过 5MB</div>
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入商品描述"
          />
        </el-form-item>

        <el-form-item label="单位" prop="unit">
          <el-input
            v-model="form.unit"
            placeholder="例如：袋、盒、瓶"
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="商品标签">
          <el-checkbox v-model="form.is_hot" style="margin-right: 20px"
            >热销商品</el-checkbox
          >
          <el-checkbox v-model="form.is_new">新品上市</el-checkbox>
        </el-form-item>

        <el-form-item label="上架状态">
          <el-switch
            v-model="form.is_on_sale"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ isEdit ? "保存修改" : "添加商品" }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { getProduct, createProduct, updateProduct } from "@/api/product";
import { getCategories } from "@/api/category";
import { useUserStore } from "@/stores/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const formRef = ref(null);
const loading = ref(false);
const categories = ref([]);

const isEdit = computed(() => route.name === "AdminProductEdit");
const productId = computed(() => route.params.id);

const uploadAction = "/api/upload/image";
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`,
}));

const form = reactive({
  name: "",
  category_id: null,
  price: 0,
  original_price: null,
  stock: 0,
  image: "",
  description: "",
  unit: "件",
  is_hot: false,
  is_new: false,
  is_on_sale: true,
});

const rules = {
  name: [{ required: true, message: "请输入商品名称", trigger: "blur" }],
  category_id: [
    { required: true, message: "请选择商品分类", trigger: "change" },
  ],
  price: [{ required: true, message: "请输入售价", trigger: "blur" }],
  stock: [{ required: true, message: "请输入库存", trigger: "blur" }],
};

const fetchCategories = async () => {
  try {
    const res = await getCategories();
    categories.value = res.data;
  } catch (error) {
    console.error("获取分类列表失败:", error);
  }
};

const fetchProduct = async () => {
  if (!isEdit.value) return;
  try {
    const res = await getProduct(productId.value);
    const data = res.data;
    form.name = data.name;
    form.category_id = data.category_id;
    form.price = data.price;
    form.original_price = data.original_price;
    form.stock = data.stock;
    form.image = data.image;
    form.description = data.description || "";
    form.unit = data.unit || "件";
    form.is_hot = data.is_hot;
    form.is_new = data.is_new;
    form.is_on_sale = data.is_on_sale;
  } catch (error) {
    console.error("获取商品详情失败:", error);
  }
};

const beforeUpload = (file) => {
  const isImage = file.type === "image/jpeg" || file.type === "image/png";
  const isLt5M = file.size / 1024 / 1024 < 5;

  if (!isImage) {
    ElMessage.error("上传图片只能是 JPG 或 PNG 格式!");
    return false;
  }
  if (!isLt5M) {
    ElMessage.error("上传图片大小不能超过 5MB!");
    return false;
  }
  return true;
};

const handleUploadSuccess = (response) => {
  if (response && response.code === 200) {
    form.image = response.data.url;
    ElMessage.success("上传成功");
  } else {
    ElMessage.error("上传失败");
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        if (isEdit.value) {
          await updateProduct(productId.value, form);
          ElMessage.success("修改成功");
        } else {
          await createProduct(form);
          ElMessage.success("添加成功");
        }
        router.push("/admin/products");
      } catch (error) {
        console.error("保存失败:", error);
      } finally {
        loading.value = false;
      }
    }
  });
};

onMounted(() => {
  fetchCategories();
  fetchProduct();
});
</script>

<style lang="scss" scoped>
.product-form-page {
  .page-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }

  .product-form {
    max-width: 900px;
  }

  .image-uploader {
    :deep(.el-upload) {
      display: block;
    }

    .image-preview {
      position: relative;
      width: 200px;
      height: 200px;
      border: 1px dashed #d9d9d9;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      .image-mask {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        opacity: 0;
        transition: opacity 0.3s;
      }

      &:hover .image-mask {
        opacity: 1;
      }
    }

    .upload-placeholder {
      width: 200px;
      height: 200px;
      border: 1px dashed #d9d9d9;
      border-radius: 8px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #999;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        border-color: #ff6b35;
        color: #ff6b35;
      }

      p {
        margin: 8px 0 0 0;
        font-size: 14px;
      }
    }

    .upload-tip {
      margin-top: 8px;
      font-size: 12px;
      color: #999;
    }
  }
}
</style>
