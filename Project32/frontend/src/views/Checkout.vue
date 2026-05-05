<template>
  <div class="checkout-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <h2 class="page-title">确认订单</h2>
        <el-row :gutter="30">
          <el-col :span="16">
            <el-card class="address-card" v-if="selectedAddress">
              <template #header>
                <span class="card-title">
                  <el-icon><Location /></el-icon>
                  收货地址
                </span>
              </template>
              <div class="selected-address">
                <div class="address-header">
                  <span class="name">{{ selectedAddress.name }}</span>
                  <span class="phone">{{ selectedAddress.phone }}</span>
                  <el-tag v-if="selectedAddress.is_default" type="success" size="small">默认</el-tag>
                </div>
                <div class="address-detail">{{ selectedAddress.full_address }}</div>
              </div>
            </el-card>

            <el-card v-else>
              <template #header>
                <span class="card-title">
                  <el-icon><Location /></el-icon>
                  收货地址
                </span>
              </template>
              <el-empty description="请选择收货地址">
                <template #description>
                  <p>您还没有选择收货地址</p>
                  <el-button type="primary" @click="showAddressSelector = true">选择地址</el-button>
                </template>
              </el-empty>
            </el-card>

            <el-card class="goods-card mt-20">
              <template #header>
                <span class="card-title">
                  <el-icon><ShoppingCart /></el-icon>
                  商品清单
                </span>
              </template>
              <div class="goods-list">
                <div v-for="item in cartStore.selectedItems" :key="item.id" class="goods-item">
                  <img
                    :src="item.product.image || 'https://picsum.photos/80/80'"
                    :alt="item.product.name"
                    class="goods-image"
                  />
                  <div class="goods-info">
                    <div class="goods-name">{{ item.product.name }}</div>
                    <div class="goods-price">¥{{ item.product.price }}</div>
                  </div>
                  <div class="goods-quantity">x {{ item.quantity }}</div>
                  <div class="goods-subtotal">¥{{ item.subtotal }}</div>
                </div>
              </div>
            </el-card>

            <el-card class="remark-card mt-20">
              <template #header>
                <span class="card-title">
                  <el-icon><Edit /></el-icon>
                  订单备注
                </span>
              </template>
              <el-input
                v-model="orderForm.remark"
                type="textarea"
                :rows="3"
                placeholder="选填，可以告诉卖家您的特殊需求"
              />
            </el-card>
          </el-col>

          <el-col :span="8">
            <el-card class="summary-card">
              <template #header>
                <span class="card-title">订单汇总</span>
              </template>
              <div class="summary-list">
                <div class="summary-item">
                  <span class="label">商品件数</span>
                  <span class="value">{{ cartStore.selectedCount }} 件</span>
                </div>
                <div class="summary-item">
                  <span class="label">商品金额</span>
                  <span class="value">¥{{ cartStore.selectedTotalPrice.toFixed(2) }}</span>
                </div>
                <div class="summary-item">
                  <span class="label">运费</span>
                  <span class="value">¥0.00</span>
                </div>
                <div class="summary-item total">
                  <span class="label">应付金额</span>
                  <span class="value">¥{{ cartStore.selectedTotalPrice.toFixed(2) }}</span>
                </div>
              </div>
              <el-button
                type="primary"
                size="large"
                class="submit-btn"
                :loading="submitting"
                :disabled="!selectedAddress || cartStore.selectedCount === 0"
                @click="handleSubmitOrder"
              >
                提交订单
              </el-button>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-main>

    <el-dialog v-model="showAddressSelector" title="选择收货地址" width="600px">
      <div class="address-selector">
        <div
          v-for="address in addresses"
          :key="address.id"
          class="address-option"
          :class="{ active: selectedAddress?.id === address.id }"
          @click="selectAddress(address)"
        >
          <div class="address-header">
            <span class="name">{{ address.name }}</span>
            <span class="phone">{{ address.phone }}</span>
            <el-tag v-if="address.is_default" type="success" size="small">默认</el-tag>
          </div>
          <div class="address-detail">{{ address.full_address }}</div>
        </div>
        <el-empty v-if="addresses.length === 0" description="暂无收货地址">
          <template #description>
            <p>您还没有添加收货地址</p>
            <el-button type="primary" @click="goToAddAddress">添加地址</el-button>
          </template>
        </el-empty>
      </div>
      <template #footer>
        <el-button @click="showAddressSelector = false">取消</el-button>
        <el-button type="primary" @click="confirmAddress">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { useCartStore } from '@/stores/cart'
import { getAddresses } from '@/api/address'
import { createOrder } from '@/api/order'

const router = useRouter()
const cartStore = useCartStore()

const addresses = ref([])
const selectedAddress = ref(null)
const tempSelectedAddress = ref(null)
const showAddressSelector = ref(false)
const submitting = ref(false)

const orderForm = reactive({
  remark: ''
})

async function fetchAddresses() {
  try {
    addresses.value = await getAddresses()
    const defaultAddress = addresses.value.find(a => a.is_default)
    if (defaultAddress) {
      selectedAddress.value = defaultAddress
    } else if (addresses.value.length > 0) {
      selectedAddress.value = addresses.value[0]
    }
  } catch (error) {
    console.error('获取地址列表失败:', error)
  }
}

function selectAddress(address) {
  tempSelectedAddress.value = address
}

function confirmAddress() {
  if (tempSelectedAddress.value) {
    selectedAddress.value = tempSelectedAddress.value
  }
  showAddressSelector.value = false
}

function goToAddAddress() {
  router.push('/addresses')
}

async function handleSubmitOrder() {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }

  if (cartStore.selectedCount === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }

  submitting.value = true
  try {
    const cart_item_ids = cartStore.selectedItems.map(item => item.id)
    const orderData = {
      address_id: selectedAddress.value.id,
      cart_item_ids: cart_item_ids,
      remark: orderForm.remark
    }
    const result = await createOrder(orderData)
    ElMessage.success('订单创建成功')
    await cartStore.fetchCart()
    router.push('/orders')
  } catch (error) {
    console.error('创建订单失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchAddresses()
  if (cartStore.cartItems.length === 0) {
    cartStore.fetchCart()
  }
})
</script>

<style scoped>
.checkout-page {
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

.card-title {
  font-size: 16px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.selected-address {
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.address-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.address-header .name {
  font-size: 16px;
  font-weight: bold;
}

.address-detail {
  color: #666;
}

.goods-list {
  max-height: 400px;
  overflow-y: auto;
}

.goods-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 0;
  border-bottom: 1px solid #f5f5f5;
}

.goods-item:last-child {
  border-bottom: none;
}

.goods-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.goods-info {
  flex: 1;
}

.goods-name {
  color: #333;
  margin-bottom: 8px;
}

.goods-price {
  color: #ff6b6b;
  font-weight: bold;
}

.goods-quantity {
  color: #666;
  margin-left: 20px;
}

.goods-subtotal {
  color: #ff6b6b;
  font-weight: bold;
  font-size: 16px;
  margin-left: 20px;
}

.summary-list {
  padding: 10px 0;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  color: #666;
}

.summary-item.total {
  padding-top: 15px;
  border-top: 1px solid #f5f5f5;
  color: #333;
  font-size: 16px;
}

.summary-item.total .value {
  color: #ff6b6b;
  font-size: 20px;
  font-weight: bold;
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
}

.address-selector {
  max-height: 400px;
  overflow-y: auto;
}

.address-option {
  padding: 15px;
  border: 2px solid #f5f5f5;
  border-radius: 4px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-option:hover {
  border-color: #409eff;
}

.address-option.active {
  border-color: #409eff;
  background-color: #ecf5ff;
}
</style>
