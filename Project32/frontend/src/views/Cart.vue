<template>
  <div class="cart-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <h2 class="page-title">我的购物车</h2>
        <el-card v-if="cartStore.cartItems.length > 0">
          <el-table :data="cartStore.cartItems" style="width: 100%">
            <el-table-column width="50">
              <template #default="scope">
                <el-checkbox
                  v-model="scope.row.selected"
                  @change="cartStore.toggleSelect(scope.row.id)"
                />
              </template>
            </el-table-column>
            <el-table-column label="商品信息" min-width="300">
              <template #default="scope">
                <div class="product-info-cell">
                  <img
                    :src="scope.row.product.image || 'https://picsum.photos/80/80'"
                    :alt="scope.row.product.name"
                    class="product-thumb"
                    @click="goProduct(scope.row.product.id)"
                  />
                  <div class="product-detail">
                    <div class="product-name" @click="goProduct(scope.row.product.id)">
                      {{ scope.row.product.name }}
                    </div>
                    <div class="product-price">¥{{ scope.row.product.price }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template #default="scope">
                <span class="price">¥{{ scope.row.product.price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="150">
              <template #default="scope">
                <el-input-number
                  v-model="scope.row.quantity"
                  :min="1"
                  :max="scope.row.product.stock"
                  size="small"
                  @change="handleQuantityChange(scope.row)"
                />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template #default="scope">
                <span class="subtotal">¥{{ scope.row.subtotal }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button
                  type="text"
                  size="small"
                  class="delete-btn"
                  @click="handleRemoveItem(scope.row.id)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="cart-footer">
            <div class="left-section">
              <el-checkbox
                :model-value="isAllSelected"
                :indeterminate="isIndeterminate"
                @change="handleSelectAll"
              >
                全选
              </el-checkbox>
              <el-button type="text" class="clear-btn" @click="handleClearSelected">
                删除选中
              </el-button>
            </div>
            <div class="right-section">
              <span class="total-text">
                已选 <span class="highlight">{{ cartStore.selectedCount }}</span> 件商品
              </span>
              <span class="total-text">
                合计：<span class="total-price">¥{{ cartStore.selectedTotalPrice.toFixed(2) }}</span>
              </span>
              <el-button
                type="primary"
                size="large"
                :disabled="cartStore.selectedCount === 0"
                @click="handleCheckout"
              >
                去结算
              </el-button>
            </div>
          </div>
        </el-card>

        <el-empty v-else description="购物车是空的">
          <template #description>
            <p>您的购物车还是空的</p>
            <el-button type="primary" @click="goShopping">去逛逛</el-button>
          </template>
        </el-empty>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { useCartStore } from '@/stores/cart'
import { removeCartItem } from '@/api/cart'

const router = useRouter()
const cartStore = useCartStore()

const isAllSelected = computed(() => {
  return cartStore.cartItems.length > 0 && cartStore.cartItems.every(item => item.selected)
})

const isIndeterminate = computed(() => {
  const selectedCount = cartStore.cartItems.filter(item => item.selected).length
  return selectedCount > 0 && selectedCount < cartStore.cartItems.length
})

async function handleQuantityChange(row) {
  try {
    await cartStore.updateItem(row.id, row.quantity)
  } catch (error) {
    console.error('更新数量失败:', error)
  }
}

async function handleRemoveItem(itemId) {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartStore.removeItem(itemId)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

function handleSelectAll(checked) {
  cartStore.toggleSelectAll(checked)
}

async function handleClearSelected() {
  if (cartStore.selectedCount === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }

  try {
    await ElMessageBox.confirm('确定要删除选中的商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    for (const item of cartStore.selectedItems) {
      await removeCartItem({ item_id: item.id })
    }
    await cartStore.fetchCart()
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

function handleCheckout() {
  if (cartStore.selectedCount === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  router.push('/checkout')
}

function goProduct(productId) {
  router.push(`/products/${productId}`)
}

function goShopping() {
  router.push('/products')
}

onMounted(() => {
  cartStore.fetchCart()
})
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
}

.product-info-cell {
  display: flex;
  align-items: center;
  gap: 15px;
}

.product-thumb {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
}

.product-detail {
  flex: 1;
}

.product-name {
  color: #333;
  cursor: pointer;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-name:hover {
  color: #409eff;
}

.product-price {
  color: #ff6b6b;
  font-weight: bold;
}

.price {
  color: #ff6b6b;
  font-weight: bold;
}

.subtotal {
  color: #ff6b6b;
  font-weight: bold;
  font-size: 16px;
}

.delete-btn {
  color: #ff6b6b;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  margin-top: 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.left-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.clear-btn {
  color: #ff6b6b;
}

.right-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-text {
  font-size: 14px;
  color: #666;
}

.highlight {
  color: #ff6b6b;
  font-weight: bold;
}

.total-price {
  font-size: 24px;
  color: #ff6b6b;
  font-weight: bold;
}
</style>
