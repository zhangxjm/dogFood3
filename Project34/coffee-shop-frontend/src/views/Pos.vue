<template>
  <div class="pos-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="product-card">
          <template #header>
            <div class="card-header">
              <span>商品列表</span>
              <div class="category-tabs">
                <el-tabs v-model="activeCategory" @tab-change="handleCategoryChange">
                  <el-tab-pane label="全部" name="all"></el-tab-pane>
                  <el-tab-pane
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :name="category.id.toString()"
                  ></el-tab-pane>
                </el-tabs>
              </div>
            </div>
          </template>
          
          <el-row :gutter="15">
            <el-col :span="6" v-for="product in products" :key="product.id">
              <div class="product-item" @click="addProduct(product)">
                <div class="product-image">
                  <el-icon v-if="!product.image" :size="40"><Picture /></el-icon>
                  <img v-else :src="product.image" :alt="product.name" />
                </div>
                <div class="product-info">
                  <div class="product-name">{{ product.name }}</div>
                  <div class="product-price">¥{{ product.price }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="cart-card">
          <template #header>
            <div class="card-header">
              <span>购物车</span>
              <el-button type="danger" text @click="clearCart">清空</el-button>
            </div>
          </template>
          
          <div class="member-info" v-if="currentMember">
            <el-alert type="success" :closable="false">
              <template #title>
                <div class="member-info-content">
                  <el-icon><User /></el-icon>
                  <span>{{ currentMember.name }}</span>
                  <span class="member-phone">{{ currentMember.phone }}</span>
                  <el-button type="danger" text @click="removeMember">移除</el-button>
                </div>
              </template>
            </el-alert>
            <div class="member-balance">
              <span>余额: ¥{{ currentMember.balance }}</span>
              <span>积分: {{ currentMember.points }}</span>
            </div>
          </div>
          
          <el-input
            class="phone-input"
            placeholder="输入会员手机号"
            v-model="phoneInput"
            @keyup.enter="searchMember"
          >
            <template #append>
              <el-button @click="searchMember">查询</el-button>
            </template>
          </el-input>
          
          <div class="cart-items">
            <div class="cart-item" v-for="(item, index) in cartItems" :key="index">
              <div class="cart-item-info">
                <div class="cart-item-name">{{ item.productName }}</div>
                <div class="cart-item-price">¥{{ item.price }} × {{ item.quantity }}</div>
              </div>
              <div class="cart-item-actions">
                <el-button-group>
                  <el-button size="small" @click="decreaseQuantity(index)">-</el-button>
                  <el-button size="small" disabled>{{ item.quantity }}</el-button>
                  <el-button size="small" @click="increaseQuantity(index)">+</el-button>
                </el-button-group>
                <el-button type="danger" text size="small" @click="removeItem(index)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            <el-empty v-if="cartItems.length === 0" description="购物车为空" />
          </div>
          
          <div class="cart-summary">
            <div class="summary-row">
              <span>商品数量:</span>
              <span>{{ totalQuantity }} 件</span>
            </div>
            <div class="summary-row">
              <span>商品金额:</span>
              <span>¥{{ totalAmount }}</span>
            </div>
            <div class="summary-row" v-if="discountAmount > 0">
              <span>优惠金额:</span>
              <span class="discount">-¥{{ discountAmount }}</span>
            </div>
            <div class="summary-row total">
              <span>应付金额:</span>
              <span class="pay-amount">¥{{ payAmount }}</span>
            </div>
          </div>
          
          <div class="payment-actions">
            <el-button type="primary" size="large" @click="showPaymentDialog" :disabled="cartItems.length === 0">
              <el-icon><Money /></el-icon>
              收银结算
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="paymentDialogVisible" title="收银结算" width="500px" :close-on-click-modal="false">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ pendingOrder?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">{{ orderStatusText }}</el-descriptions-item>
        <el-descriptions-item label="商品金额">¥{{ totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="应付金额" :span="2">
          <span class="pay-amount-large">¥{{ payAmount }}</span>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <el-form label-width="100px">
        <el-form-item label="支付方式">
          <el-radio-group v-model="paymentMethod">
            <el-radio value="cash">现金</el-radio>
            <el-radio value="wechat">微信</el-radio>
            <el-radio value="alipay">支付宝</el-radio>
            <el-radio value="member" v-if="currentMember">会员余额</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="收款金额" v-if="paymentMethod === 'cash'">
          <el-input-number v-model="receivedAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="使用积分" v-if="currentMember && currentMember.points > 0">
          <el-switch v-model="usePoints" />
          <span class="points-info">(100积分=1元, 当前{{ currentMember.points }}积分)</span>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="paymentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPayment" :loading="paymentLoading">确认支付</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="receiptDialogVisible" title="打印小票" width="400px">
      <div class="receipt-content" ref="receiptContent">
        <div class="receipt-header">
          <h3>咖啡门店收银系统</h3>
          <p>------------------------</p>
        </div>
        <div class="receipt-info">
          <p>订单号: {{ pendingOrder?.orderNo }}</p>
          <p>时间: {{ pendingOrder?.payTime }}</p>
          <p>------------------------</p>
        </div>
        <div class="receipt-items">
          <div v-for="item in cartItems" :key="item.productId" class="receipt-item">
            <span>{{ item.productName }} × {{ item.quantity }}</span>
            <span>¥{{ item.price * item.quantity }}</span>
          </div>
        </div>
        <div class="receipt-total">
          <p>------------------------</p>
          <p>商品金额: ¥{{ totalAmount }}</p>
          <p v-if="discountAmount > 0">优惠金额: ¥{{ discountAmount }}</p>
          <p>应付金额: ¥{{ payAmount }}</p>
          <p>支付方式: {{ paymentMethodText }}</p>
        </div>
        <div class="receipt-footer">
          <p>------------------------</p>
          <p>谢谢惠顾，欢迎下次光临！</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="receiptDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="printReceipt">打印小票</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategories, getProducts, getProductsByCategory, createOrder, payOrder, getMemberByPhone, printReceipt as apiPrintReceipt } from '@/api'

const categories = ref([])
const products = ref([])
const activeCategory = ref('all')
const cartItems = ref([])
const phoneInput = ref('')
const currentMember = ref(null)
const paymentDialogVisible = ref(false)
const receiptDialogVisible = ref(false)
const pendingOrder = ref(null)
const paymentMethod = ref('cash')
const receivedAmount = ref(0)
const usePoints = ref(false)
const paymentLoading = ref(false)
const receiptContent = ref(null)

const totalQuantity = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0).toFixed(2)
})

const discountAmount = computed(() => {
  let discount = 0
  if (currentMember.value) {
    if (currentMember.value.level >= 2) {
      discount += parseFloat(totalAmount.value) * 0.1
    }
    if (usePoints.value && currentMember.value.points > 0) {
      discount += currentMember.value.points / 100
    }
  }
  return discount.toFixed(2)
})

const payAmount = computed(() => {
  const total = parseFloat(totalAmount.value) - parseFloat(discountAmount.value)
  return Math.max(0, total).toFixed(2)
})

const orderStatusText = computed(() => {
  if (pendingOrder.value) {
    return pendingOrder.value.status === 1 ? '已支付' : '待支付'
  }
  return '待支付'
})

const paymentMethodText = computed(() => {
  const methods = {
    cash: '现金',
    wechat: '微信支付',
    alipay: '支付宝',
    member: '会员余额'
  }
  return methods[paymentMethod.value] || '未知'
})

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadProducts = async () => {
  try {
    if (activeCategory.value === 'all') {
      const res = await getProducts()
      products.value = res.data || []
    } else {
      const res = await getProductsByCategory(parseInt(activeCategory.value))
      products.value = res.data || []
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const handleCategoryChange = () => {
  loadProducts()
}

const addProduct = (product) => {
  const existingItem = cartItems.value.find(item => item.productId === product.id)
  if (existingItem) {
    existingItem.quantity++
  } else {
    cartItems.value.push({
      productId: product.id,
      productName: product.name,
      productImage: product.image,
      price: product.price,
      quantity: 1
    })
  }
}

const removeItem = (index) => {
  cartItems.value.splice(index, 1)
}

const increaseQuantity = (index) => {
  cartItems.value[index].quantity++
}

const decreaseQuantity = (index) => {
  if (cartItems.value[index].quantity > 1) {
    cartItems.value[index].quantity--
  } else {
    cartItems.value.splice(index, 1)
  }
}

const clearCart = () => {
  ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    cartItems.value = []
    currentMember.value = null
    phoneInput.value = ''
    usePoints.value = false
  }).catch(() => {})
}

const searchMember = async () => {
  if (!phoneInput.value.trim()) {
    ElMessage.warning('请输入会员手机号')
    return
  }
  try {
    const res = await getMemberByPhone(phoneInput.value)
    if (res.data) {
      currentMember.value = res.data
      ElMessage.success('会员信息已加载')
    } else {
      ElMessage.warning('未找到该会员')
    }
  } catch (error) {
    console.error('查询会员失败:', error)
  }
}

const removeMember = () => {
  currentMember.value = null
  phoneInput.value = ''
  usePoints.value = false
}

const showPaymentDialog = async () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('请先添加商品')
    return
  }
  
  try {
    const orderData = {
      memberId: currentMember.value?.id,
      items: cartItems.value,
      usePoints: usePoints.value
    }
    const res = await createOrder(orderData)
    pendingOrder.value = res.data.order
    receivedAmount.value = parseFloat(payAmount.value)
    paymentDialogVisible.value = true
  } catch (error) {
    console.error('创建订单失败:', error)
  }
}

const confirmPayment = async () => {
  if (!pendingOrder.value) return
  
  paymentLoading.value = true
  try {
    const res = await payOrder(
      pendingOrder.value.id,
      paymentMethod.value,
      paymentMethod.value === 'cash' ? receivedAmount.value : 0
    )
    paymentDialogVisible.value = false
    pendingOrder.value = res.data.order
    
    receiptDialogVisible.value = true
    
    ElMessage.success('支付成功')
    
    cartItems.value = []
    currentMember.value = null
    phoneInput.value = ''
    usePoints.value = false
  } catch (error) {
    console.error('支付失败:', error)
  } finally {
    paymentLoading.value = false
  }
}

const printReceipt = async () => {
  if (!pendingOrder.value) return
  try {
    await apiPrintReceipt(pendingOrder.value.id)
    ElMessage.success('小票打印成功')
    receiptDialogVisible.value = false
  } catch (error) {
    console.error('打印小票失败:', error)
  }
}

watch(cartItems, () => {
  if (currentMember.value && currentMember.value.points > 0) {
    usePoints.value = false
  }
}, { deep: true })

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.pos-container {
  height: 100%;
}

.product-card, .cart-card {
  height: calc(100vh - 140px);
  overflow-y: auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-tabs {
  flex: 1;
  margin-left: 20px;
}

.product-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.product-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.product-image {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 10px;
}

.product-image img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
}

.member-info-content {
  display: flex;
  align-items: center;
  gap: 10px;
}

.member-phone {
  color: #909399;
}

.member-balance {
  display: flex;
  justify-content: space-between;
  padding: 10px 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-top: 10px;
}

.phone-input {
  margin: 15px 0;
}

.cart-items {
  flex: 1;
  overflow-y: auto;
  max-height: 300px;
}

.cart-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.cart-item-name {
  font-weight: 500;
  margin-bottom: 5px;
}

.cart-item-price {
  color: #909399;
  font-size: 14px;
}

.cart-summary {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.summary-row.total {
  padding-top: 10px;
  border-top: 1px dashed #dcdfe6;
  font-weight: bold;
  font-size: 16px;
}

.discount {
  color: #67c23a;
}

.pay-amount {
  color: #f56c6c;
  font-size: 18px;
}

.payment-actions {
  margin-top: 20px;
}

.payment-actions .el-button {
  width: 100%;
}

.pay-amount-large {
  font-size: 24px;
  color: #f56c6c;
  font-weight: bold;
}

.points-info {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

.receipt-content {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  padding: 10px;
  background-color: #fff;
  border: 1px dashed #dcdfe6;
}

.receipt-header h3 {
  text-align: center;
  margin: 0;
}

.receipt-header p,
.receipt-total p,
.receipt-footer p {
  text-align: center;
  margin: 5px 0;
}

.receipt-item {
  display: flex;
  justify-content: space-between;
  margin: 3px 0;
}
</style>