<template>
  <div class="cart-page">
    <div class="container">
      <h2 class="page-title">我的购物车</h2>
      
      <div v-if="loading" class="loading-state">
        <el-skeleton :rows="5" animated />
      </div>
      
      <div v-else-if="cartItems.length > 0" class="cart-content">
        <div class="cart-list">
          <div
            v-for="item in cartItems"
            :key="item.id"
            class="cart-item"
          >
            <div class="item-image">
              <img :src="item.product_image || '/placeholder.png'" :alt="item.product_name" />
            </div>
            
            <div class="item-info">
              <h4 class="item-name">{{ item.product_name }}</h4>
              <div class="item-price">¥{{ item.product_price }}/{{ item.product_unit }}</div>
              
              <div class="item-actions">
                <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  size="small"
                  @change="handleQuantityChange(item)"
                />
                
                <el-button type="danger" text @click="handleRemove(item.id)">
                  删除
                </el-button>
              </div>
            </div>
            
            <div class="item-subtotal">
              <span class="subtotal-label">小计</span>
              <span class="subtotal-price">¥{{ (item.product_price * item.quantity).toFixed(2) }}</span>
            </div>
          </div>
        </div>
        
        <div class="cart-summary">
          <div class="summary-row">
            <span class="label">商品数量：</span>
            <span class="value">{{ totalCount }} 件</span>
          </div>
          <div class="summary-row total-row">
            <span class="label">合计：</span>
            <span class="value total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          
          <el-button
            type="primary"
            size="large"
            class="checkout-btn"
            @click="handleCheckout"
          >
            去结算
          </el-button>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <el-empty description="购物车是空的">
          <el-button type="primary" @click="$router.push('/')">
            去逛逛
          </el-button>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCart, updateCart, removeFromCart } from '@/api/cart'

const router = useRouter()

const loading = ref(false)
const cartItems = ref([])

const totalCount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.product_price * item.quantity, 0)
})

const fetchCart = async () => {
  loading.value = true
  try {
    const res = await getCart()
    cartItems.value = res.data
  } catch (error) {
    console.error('获取购物车失败:', error)
  } finally {
    loading.value = false
  }
}

const handleQuantityChange = async (item) => {
  try {
    await updateCart(item.id, { quantity: item.quantity })
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('更新失败')
  }
}

const handleRemove = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await removeFromCart(id)
    ElMessage.success('删除成功')
    fetchCart()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleCheckout = () => {
  const selectedCartIds = cartItems.value.map(item => item.id)
  router.push({
    name: 'Checkout',
    query: { cartIds: selectedCartIds.join(',') }
  })
}

onMounted(() => {
  fetchCart()
})
</script>

<style lang="scss" scoped>
.cart-page {
  padding-bottom: 40px;
}

.page-title {
  font-size: 24px;
  margin: 0 0 20px 0;
  color: #333;
}

.cart-content {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 20px;
}

.cart-list {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.cart-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.item-image {
  width: 100px;
  height: 100px;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  
  img {
    max-width: 100%;
    max-height: 100%;
    object-fit: cover;
  }
}

.item-info {
  flex: 1;
  
  .item-name {
    margin: 0 0 8px 0;
    font-size: 16px;
    color: #333;
    cursor: pointer;
    
    &:hover {
      color: #ff6b35;
    }
  }
  
  .item-price {
    font-size: 16px;
    font-weight: bold;
    color: #ff6b35;
    margin-bottom: 12px;
  }
  
  .item-actions {
    display: flex;
    align-items: center;
    gap: 16px;
  }
}

.item-subtotal {
  text-align: right;
  flex-shrink: 0;
  min-width: 120px;
  
  .subtotal-label {
    display: block;
    font-size: 12px;
    color: #999;
    margin-bottom: 4px;
  }
  
  .subtotal-price {
    font-size: 18px;
    font-weight: bold;
    color: #ff6b35;
  }
}

.cart-summary {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  height: fit-content;
  position: sticky;
  top: 20px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  
  .label {
    color: #666;
  }
  
  .value {
    color: #333;
  }
  
  &.total-row {
    padding-top: 12px;
    border-top: 1px solid #f0f0f0;
    margin-bottom: 20px;
    
    .label {
      font-size: 16px;
    }
    
    .total-price {
      font-size: 24px;
      font-weight: bold;
      color: #ff6b35;
    }
  }
}

.checkout-btn {
  width: 100%;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
  border: none;
  
  &:hover {
    opacity: 0.9;
  }
}

.loading-state {
  background: white;
  border-radius: 12px;
  padding: 20px;
}

.empty-state {
  background: white;
  border-radius: 12px;
  padding: 60px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
</style>
