<template>
  <div class="checkout-page">
    <div class="container">
      <h2 class="page-title">确认订单</h2>
      
      <div v-if="loading" class="loading-state">
        <el-skeleton :rows="8" animated />
      </div>
      
      <div v-else class="checkout-content">
        <div class="address-section">
          <h3 class="section-title">
            <el-icon><Location /></el-icon>
            收货地址
          </h3>
          
          <div v-if="addresses.length === 0" class="no-address">
            <p>暂无收货地址</p>
            <el-button type="primary" @click="showAddressDialog = true">
              添加地址
            </el-button>
          </div>
          
          <div v-else class="address-list">
            <div
              v-for="address in addresses"
              :key="address.id"
              class="address-item"
              :class="{ active: selectedAddressId === address.id }"
              @click="selectedAddressId = address.id"
            >
              <div class="address-info">
                <span class="name">{{ address.name }}</span>
                <span class="phone">{{ address.phone }}</span>
                <el-tag v-if="address.is_default" type="primary" size="small">默认</el-tag>
              </div>
              <div class="address-detail">{{ address.full_address || address.province + address.city + address.district + address.detail }}</div>
            </div>
          </div>
        </div>
        
        <div class="goods-section">
          <h3 class="section-title">
            <el-icon><Goods /></el-icon>
            商品清单
          </h3>
          
          <div class="goods-list">
            <div
              v-for="item in cartItems"
              :key="item.id"
              class="goods-item"
            >
              <div class="goods-image">
                <img :src="item.product_image || '/placeholder.png'" :alt="item.product_name" />
              </div>
              <div class="goods-info">
                <h4 class="goods-name">{{ item.product_name }}</h4>
                <div class="goods-meta">
                  <span class="price">¥{{ item.product_price }}</span>
                  <span class="quantity">x{{ item.quantity }}</span>
                </div>
              </div>
              <div class="goods-subtotal">
                ¥{{ (item.product_price * item.quantity).toFixed(2) }}
              </div>
            </div>
          </div>
        </div>
        
        <div class="summary-section">
          <div class="summary-row">
            <span class="label">商品数量：</span>
            <span class="value">{{ totalCount }} 件</span>
          </div>
          <div class="summary-row">
            <span class="label">商品金额：</span>
            <span class="value">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <div class="summary-row">
            <span class="label">运费：</span>
            <span class="value">¥0.00</span>
          </div>
          <div class="summary-row total-row">
            <span class="label">应付金额：</span>
            <span class="value total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          
          <el-input
            v-model="remark"
            type="textarea"
            placeholder="订单备注（选填）"
            :rows="2"
            class="remark-input"
          />
          
          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            :loading="submitting"
            @click="handleSubmit"
          >
            提交订单
          </el-button>
        </div>
      </div>
      
      <el-dialog
        v-model="showAddressDialog"
        title="添加收货地址"
        width="500px"
      >
        <el-form
          ref="addressFormRef"
          :model="addressForm"
          :rules="addressRules"
          label-width="80px"
        >
          <el-form-item label="收货人" prop="name">
            <el-input v-model="addressForm.name" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="省份" prop="province">
            <el-input v-model="addressForm.province" placeholder="请输入省份" />
          </el-form-item>
          <el-form-item label="城市" prop="city">
            <el-input v-model="addressForm.city" placeholder="请输入城市" />
          </el-form-item>
          <el-form-item label="区县" prop="district">
            <el-input v-model="addressForm.district" placeholder="请输入区县" />
          </el-form-item>
          <el-form-item label="详细地址" prop="detail">
            <el-input v-model="addressForm.detail" type="textarea" placeholder="请输入详细地址" :rows="2" />
          </el-form-item>
          <el-form-item label="默认地址">
            <el-checkbox v-model="addressForm.is_default">设为默认地址</el-checkbox>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showAddressDialog = false">取消</el-button>
          <el-button type="primary" :loading="addressSubmitting" @click="handleAddAddress">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCart } from '@/api/cart'
import { getAddresses, createAddress } from '@/api/address'
import { createOrder } from '@/api/order'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const addressSubmitting = ref(false)
const showAddressDialog = ref(false)
const cartItems = ref([])
const addresses = ref([])
const selectedAddressId = ref(null)
const remark = ref('')

const addressFormRef = ref(null)
const addressForm = reactive({
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  is_default: false
})

const addressRules = {
  name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const cartIds = computed(() => {
  const ids = route.query.cartIds?.split(',').map(id => parseInt(id)).filter(id => !isNaN(id))
  return ids || []
})

const totalCount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.product_price * item.quantity, 0)
})

const fetchData = async () => {
  loading.value = true
  try {
    const [cartRes, addressRes] = await Promise.all([
      getCart(),
      getAddresses()
    ])
    
    if (cartIds.value.length > 0) {
      cartItems.value = cartRes.data.filter(item => cartIds.value.includes(item.id))
    } else {
      cartItems.value = cartRes.data
    }
    
    addresses.value = addressRes.data
    
    if (addresses.value.length > 0) {
      const defaultAddress = addresses.value.find(a => a.is_default)
      selectedAddressId.value = defaultAddress ? defaultAddress.id : addresses.value[0].id
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAddAddress = async () => {
  if (!addressFormRef.value) return
  
  await addressFormRef.value.validate(async (valid) => {
    if (valid) {
      addressSubmitting.value = true
      try {
        await createAddress(addressForm)
        ElMessage.success('添加成功')
        showAddressDialog.value = false
        
        Object.assign(addressForm, {
          name: '',
          phone: '',
          province: '',
          city: '',
          district: '',
          detail: '',
          is_default: false
        })
        
        fetchData()
      } catch (error) {
        console.error('添加地址失败:', error)
      } finally {
        addressSubmitting.value = false
      }
    }
  })
}

const handleSubmit = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车为空')
    return
  }
  
  submitting.value = true
  try {
    const cartItemIds = cartItems.value.map(item => item.id)
    
    const res = await createOrder({
      address_id: selectedAddressId.value,
      cart_ids: cartItemIds,
      remark: remark.value
    })
    
    ElMessage.success('下单成功')
    router.push({
      name: 'OrderDetail',
      params: { id: res.data.id }
    })
  } catch (error) {
    console.error('提交订单失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.checkout-page {
  padding-bottom: 40px;
}

.page-title {
  font-size: 24px;
  margin: 0 0 20px 0;
  color: #333;
}

.checkout-content {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 20px;
}

.section-title {
  font-size: 16px;
  margin: 0 0 16px 0;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.address-section, .goods-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.no-address {
  text-align: center;
  padding: 20px;
  color: #999;
  
  p {
    margin: 0 0 12px 0;
  }
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.address-item {
  padding: 16px;
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  
  &.active {
    border-color: #ff6b35;
    background: #fff9f5;
  }
  
  &:hover {
    border-color: #ff6b35;
  }
}

.address-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
  
  .name {
    font-weight: bold;
    color: #333;
  }
  
  .phone {
    color: #666;
  }
}

.address-detail {
  color: #666;
  font-size: 14px;
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.goods-item {
  display: flex;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.goods-image {
  width: 80px;
  height: 80px;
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

.goods-info {
  flex: 1;
  
  .goods-name {
    margin: 0 0 8px 0;
    font-size: 14px;
    color: #333;
  }
  
  .goods-meta {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .price {
      font-weight: bold;
      color: #ff6b35;
    }
    
    .quantity {
      color: #999;
    }
  }
}

.goods-subtotal {
  font-size: 16px;
  font-weight: bold;
  color: #ff6b35;
  align-self: center;
}

.summary-section {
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
      font-weight: bold;
    }
    
    .total-price {
      font-size: 24px;
      font-weight: bold;
      color: #ff6b35;
    }
  }
}

.remark-input {
  margin-bottom: 20px;
}

.submit-btn {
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
</style>
