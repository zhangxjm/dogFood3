<template>
  <div class="admin-products-page">
    <div class="page-header">
      <h2>商品管理</h2>
      <el-button type="primary" @click="$router.push('/admin/products/create')">
        <el-icon><Plus /></el-icon>
        添加商品
      </el-button>
    </div>

    <el-card shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="商品名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select
            v-model="searchForm.category_id"
            placeholder="全部分类"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.is_on_sale"
            placeholder="全部状态"
            clearable
            style="width: 120px"
          >
            <el-option label="上架中" :value="true" />
            <el-option label="已下架" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="products" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="image" label="图片" width="100">
          <template #default="{ row }">
            <el-image
              :src="row.image || '/placeholder.png'"
              :preview-src-list="[row.image || '/placeholder.png']"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
            />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="200" />
        <el-table-column prop="price" label="售价" width="100">
          <template #default="{ row }">
            <span style="color: #ff6b35; font-weight: bold"
              >¥{{ row.price }}</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="original_price" label="原价" width="100">
          <template #default="{ row }">
            <span
              v-if="row.original_price"
              style="text-decoration: line-through; color: #999"
              >¥{{ row.original_price }}</span
            >
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column prop="is_on_sale" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_on_sale ? 'success' : 'danger'" size="small">
              {{ row.is_on_sale ? "上架中" : "已下架" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="标签" width="100">
          <template #default="{ row }">
            <el-tag
              v-if="row.is_hot"
              type="danger"
              size="small"
              style="margin-right: 4px"
              >热</el-tag
            >
            <el-tag v-if="row.is_new" type="primary" size="small">新</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)"
              >编辑</el-button
            >
            <el-button
              type="warning"
              link
              size="small"
              @click="handleToggleSale(row)"
            >
              {{ row.is_on_sale ? "下架" : "上架" }}
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
              >删除</el-button
            >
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
          @size-change="fetchProducts"
          @current-change="fetchProducts"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { getProducts, updateProduct, deleteProduct } from "@/api/product";
import { getCategories } from "@/api/category";

const router = useRouter();
const loading = ref(false);
const products = ref([]);
const categories = ref([]);

const searchForm = reactive({
  keyword: "",
  category_id: null,
  is_on_sale: null,
});

const pagination = reactive({
  page: 1,
  page_size: 10,
  total: 0,
});

const fetchCategories = async () => {
  try {
    const res = await getCategories();
    categories.value = res.data;
  } catch (error) {
    console.error("获取分类列表失败:", error);
  }
};

const fetchProducts = async () => {
  loading.value = true;
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.page_size,
      ...searchForm,
    };
    const res = await getProducts(params);
    if (res.data.items) {
      products.value = res.data.items;
      pagination.total = res.data.total;
    } else {
      products.value = res.data;
      pagination.total = res.data.length;
    }
  } catch (error) {
    console.error("获取商品列表失败:", error);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pagination.page = 1;
  fetchProducts();
};

const handleReset = () => {
  searchForm.keyword = "";
  searchForm.category_id = null;
  searchForm.is_on_sale = null;
  pagination.page = 1;
  fetchProducts();
};

const handleEdit = (row) => {
  router.push(`/admin/products/${row.id}/edit`);
};

const handleToggleSale = async (row) => {
  try {
    const statusText = row.is_on_sale ? "下架" : "上架";
    await ElMessageBox.confirm(`确定要${statusText}该商品吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await updateProduct(row.id, { is_on_sale: !row.is_on_sale });
    ElMessage.success(`${statusText}成功`);
    fetchProducts();
  } catch (error) {
    if (error !== "cancel") {
      console.error("操作失败:", error);
    }
  }
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm("确定要删除该商品吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    await deleteProduct(row.id);
    ElMessage.success("删除成功");
    fetchProducts();
  } catch (error) {
    if (error !== "cancel") {
      console.error("删除失败:", error);
    }
  }
};

onMounted(() => {
  fetchCategories();
  fetchProducts();
});
</script>

<style lang="scss" scoped>
.admin-products-page {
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
