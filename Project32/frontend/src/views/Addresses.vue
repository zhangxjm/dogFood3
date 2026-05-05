<template>
  <div class="addresses-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <div class="page-header">
          <h2 class="page-title">收货地址</h2>
          <el-button type="primary" @click="handleAddAddress">
            <el-icon><Plus /></el-icon>
            新增地址
          </el-button>
        </div>
        <div class="address-list">
          <el-card v-for="address in addresses" :key="address.id" class="address-card">
            <div class="address-info">
              <div class="address-header">
                <span class="name">{{ address.name }}</span>
                <span class="phone">{{ address.phone }}</span>
                <el-tag v-if="address.is_default" type="success" size="small">默认</el-tag>
              </div>
              <div class="address-detail">
                {{ address.full_address }}
              </div>
            </div>
            <div class="address-actions">
              <el-button type="text" size="small" @click="handleEditAddress(address)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                v-if="!address.is_default"
                type="text"
                size="small"
                @click="handleSetDefault(address)"
              >
                <el-icon><Star /></el-icon>
                设为默认
              </el-button>
              <el-button type="text" size="small" class="delete-btn" @click="handleDeleteAddress(address)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </el-card>
        </div>
        <el-empty v-if="addresses.length === 0" description="暂无收货地址">
          <template #description>
            <p>您还没有添加收货地址</p>
            <el-button type="primary" @click="handleAddAddress">添加地址</el-button>
          </template>
        </el-empty>
      </div>
    </el-main>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑地址' : '新增地址'"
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
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="addressForm.phone" placeholder="请输入联系电话" />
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
          <el-input
            v-model="addressForm.detail"
            type="textarea"
            :rows="2"
            placeholder="请输入详细地址"
          />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.is_default" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { getAddresses, createAddress, updateAddress, deleteAddress } from '@/api/address'

const addresses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const addressFormRef = ref(null)

const defaultForm = {
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  is_default: false
}

const addressForm = reactive({ ...defaultForm })

const addressRules = {
  name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

async function fetchAddresses() {
  try {
    addresses.value = await getAddresses()
  } catch (error) {
    console.error('获取地址列表失败:', error)
  }
}

function handleAddAddress() {
  isEdit.value = false
  Object.assign(addressForm, defaultForm)
  dialogVisible.value = true
}

function handleEditAddress(address) {
  isEdit.value = true
  Object.assign(addressForm, {
    id: address.id,
    name: address.name,
    phone: address.phone,
    province: address.province,
    city: address.city,
    district: address.district,
    detail: address.detail,
    is_default: address.is_default
  })
  dialogVisible.value = true
}

async function handleSetDefault(address) {
  try {
    const formData = { ...address, is_default: true }
    await updateAddress(address.id, formData)
    ElMessage.success('已设为默认地址')
    fetchAddresses()
  } catch (error) {
    console.error('设置默认地址失败:', error)
  }
}

async function handleDeleteAddress(address) {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(address.id)
    ElMessage.success('删除成功')
    fetchAddresses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除地址失败:', error)
    }
  }
}

async function handleSubmit() {
  const valid = await addressFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateAddress(addressForm.id, addressForm)
      ElMessage.success('编辑成功')
    } else {
      await createAddress(addressForm)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchAddresses()
  } catch (error) {
    console.error('提交地址失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.addresses-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  margin: 0;
}

.address-card {
  margin-bottom: 15px;
}

.address-info {
  margin-bottom: 15px;
}

.address-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.phone {
  color: #666;
}

.address-detail {
  color: #666;
  font-size: 14px;
}

.address-actions {
  padding-top: 15px;
  border-top: 1px solid #f5f5f5;
}

.delete-btn {
  color: #ff6b6b;
}
</style>
