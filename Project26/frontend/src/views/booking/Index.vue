<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">预订确认</h1>
      </div>
      
      <div v-if="!bookingData" class="empty-state">
        <el-icon :size="60"><ShoppingCart /></el-icon>
        <p>暂无预订信息</p>
        <router-link to="/campsites">
          <el-button type="primary" class="mt-20">去预订营地</el-button>
        </router-link>
      </div>
      
      <el-row v-else :gutter="20">
        <el-col :span="16">
          <el-card class="mb-20">
            <template #header>
              <h3 style="margin: 0;">预订信息</h3>
            </template>
            
            <el-descriptions :column="2" border>
              <el-descriptions-item label="营地名称">{{ bookingData.campsite.name }}</el-descriptions-item>
              <el-descriptions-item label="营地地址">{{ bookingData.campsite.location }}</el-descriptions-item>
              <el-descriptions-item label="预订日期">{{ bookingData.session.date }}</el-descriptions-item>
              <el-descriptions-item label="预订时段">{{ bookingData.session.time_slot }}</el-descriptions-item>
              <el-descriptions-item label="预订数量">{{ bookingData.quantity }} 人</el-descriptions-item>
              <el-descriptions-item label="单价">¥{{ bookingData.session.price }}</el-descriptions-item>
            </el-descriptions>
          </el-card>
          
          <el-card>
            <template #header>
              <div class="flex flex-between">
                <h3 style="margin: 0;">联系人信息</h3>
              </div>
            </template>
            
            <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
              <el-form-item label="联系人姓名" prop="contact_name">
                <el-input v-model="form.contact_name" placeholder="请输入联系人姓名" />
              </el-form-item>
              <el-form-item label="联系电话" prop="contact_phone">
                <el-input v-model="form.contact_phone" placeholder="请输入联系电话" />
              </el-form-item>
              <el-form-item label="备注">
                <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="选填，可备注特殊要求" />
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card>
            <template #header>
              <h3 style="margin: 0;">订单汇总</h3>
            </template>
            
            <div class="mb-20">
              <div class="flex flex-between mb-10">
                <span class="text-gray">营地预订</span>
                <span>¥{{ bookingData.session.price }} × {{ bookingData.quantity }}</span>
              </div>
              <el-divider />
              <div class="flex flex-between">
                <span style="font-size: 16px; font-weight: 600;">应付总额</span>
                <span class="campsite-price" style="font-size: 24px;">¥{{ totalPrice }}</span>
              </div>
            </div>
            
            <el-button
              type="primary"
              size="large"
              :loading="submitting"
              style="width: 100%;"
              @click="handleSubmit"
            >
              提交订单
            </el-button>
            
            <div class="text-center mt-10 text-gray" style="font-size: 12px;">
              提交订单后请在30分钟内完成支付
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/api'
import Header from '@/components/Header.vue'
import { ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const bookingData = ref(null)
const totalPrice = computed(() => bookingData.value?.totalPrice || 0)

const form = ref({
  contact_name: '',
  contact_phone: '',
  remark: ''
})

const rules = {
  contact_name: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contact_phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

onMounted(() => {
  const data = sessionStorage.getItem('bookingData')
  if (data) {
    bookingData.value = JSON.parse(data)
  }
})

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const orderData = {
          items: [
            {
              item_type: 'session',
              session_id: bookingData.value.session.id,
              quantity: bookingData.value.quantity
            }
          ],
          contact_name: form.value.contact_name,
          contact_phone: form.value.contact_phone,
          remark: form.value.remark
        }
        
        const res = await api.orders.create(orderData)
        if (res.success) {
          ElMessage.success('订单创建成功')
          sessionStorage.removeItem('bookingData')
          router.push(`/orders/${res.data.id}`)
        }
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.text-gray {
  color: #909399;
}
</style>
