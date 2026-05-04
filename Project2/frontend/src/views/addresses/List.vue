<template>
  <div class="addresses-page">
    <div class="container">
      <div class="page-header">
        <h2>收货地址管理</h2>
        <el-button type="primary" @click="showAddDialog">
          <el-icon><Plus /></el-icon>
          新增地址
        </el-button>
      </div>

      <div class="address-list" v-loading="loading">
        <el-empty v-if="addresses.length === 0" description="暂无收货地址" />

        <div v-else class="address-cards">
          <div
            v-for="address in addresses"
            :key="address.id"
            class="address-card"
            :class="{ 'is-default': address.is_default }"
          >
            <div class="address-header">
              <span class="receiver">{{ address.receiver_name }}</span>
              <span class="phone">{{ address.phone }}</span>
              <el-tag v-if="address.is_default" type="danger" size="small">默认</el-tag>
            </div>
            <div class="address-detail">
              {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}
            </div>
            <div class="address-actions">
              <el-button
                v-if="!address.is_default"
                type="text"
                size="small"
                @click="handleSetDefault(address.id)"
              >
                设为默认
              </el-button>
              <el-button type="text" size="small" @click="showEditDialog(address)">
                编辑
              </el-button>
              <el-button type="text" size="small" class="text-danger" @click="handleDelete(address.id)">
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="收货人" prop="receiver_name">
          <el-input v-model="form.receiver_name" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省市区" prop="province">
          <el-row :gutter="10">
            <el-col :span="8">
              <el-input v-model="form.province" placeholder="省" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="form.city" placeholder="市" />
            </el-col>
            <el-col :span="8">
              <el-input v-model="form.district" placeholder="区" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="2"
            placeholder="请输入详细地址"
          />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.is_default" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAddresses,
  createAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress
} from '@/api/address'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const addresses = ref([])

const form = reactive({
  receiver_name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  is_default: false
})

const rules = {
  receiver_name: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const dialogTitle = ref('新增地址')

const fetchAddresses = async () => {
  loading.value = true
  try {
    const res = await getAddresses()
    addresses.value = res.data
  } catch (error) {
    console.error('获取地址列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.receiver_name = ''
  form.phone = ''
  form.province = ''
  form.city = ''
  form.district = ''
  form.detail = ''
  form.is_default = false
  isEdit.value = false
  editId.value = null
}

const showAddDialog = () => {
  resetForm()
  dialogTitle.value = '新增地址'
  dialogVisible.value = true
}

const showEditDialog = (address) => {
  isEdit.value = true
  editId.value = address.id
  dialogTitle.value = '编辑地址'
  form.receiver_name = address.receiver_name
  form.phone = address.phone
  form.province = address.province
  form.city = address.city
  form.district = address.district
  form.detail = address.detail
  form.is_default = address.is_default
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateAddress(editId.value, form)
          ElMessage.success('更新成功')
        } else {
          await createAddress(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchAddresses()
      } catch (error) {
        console.error('保存地址失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleSetDefault = async (id) => {
  try {
    await setDefaultAddress(id)
    ElMessage.success('设置成功')
    fetchAddresses()
  } catch (error) {
    console.error('设置默认地址失败:', error)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(id)
    ElMessage.success('删除成功')
    fetchAddresses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除地址失败:', error)
    }
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style lang="scss" scoped>
.addresses-page {
  min-height: calc(100vh - 200px);
}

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

.address-list {
  background: white;
  border-radius: 12px;
  padding: 24px;
}

.address-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 16px;
}

.address-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s;
  position: relative;

  &:hover {
    border-color: #ff6b35;
    box-shadow: 0 2px 12px rgba(255, 107, 53, 0.15);
  }

  &.is-default {
    border-color: #ff6b35;
    background: linear-gradient(135deg, rgba(255, 107, 53, 0.05) 0%, rgba(255, 140, 90, 0.05) 100%);
  }
}

.address-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;

  .receiver {
    font-weight: bold;
    font-size: 16px;
    color: #333;
  }

  .phone {
    color: #666;
    font-size: 14px;
  }
}

.address-detail {
  font-size: 14px;
  color: #666;
  margin-bottom: 16px;
  line-height: 1.6;
}

.address-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;

  .el-button {
    padding: 0;
    margin: 0;
  }
}
</style>
