<template>
  <el-card>
    <template #header>
      <span>快递入库登记</span>
    </template>
    <el-form :model="packageForm" :rules="rules" ref="formRef" label-width="120px" style="max-width: 600px">
      <el-form-item label="快递单号" prop="trackingNumber">
        <el-input v-model="packageForm.trackingNumber" placeholder="请输入快递单号" />
      </el-form-item>
      <el-form-item label="快递公司" prop="expressCompany">
        <el-select v-model="packageForm.expressCompany" placeholder="请选择快递公司" style="width: 100%">
          <el-option
            v-for="item in companies"
            :key="item"
            :label="item"
            :value="item"
          />
        </el-select>
      </el-form-item>
      <el-divider content-position="left">收件人信息</el-divider>
      <el-form-item label="收件人姓名" prop="receiverName">
        <el-input v-model="packageForm.receiverName" placeholder="请输入收件人姓名" />
      </el-form-item>
      <el-form-item label="收件人电话" prop="receiverPhone">
        <el-input v-model="packageForm.receiverPhone" placeholder="请输入收件人电话" />
      </el-form-item>
      <el-form-item label="收件人地址">
        <el-input v-model="packageForm.receiverAddress" type="textarea" placeholder="请输入收件人地址" />
      </el-form-item>
      <el-divider content-position="left">寄件人信息</el-divider>
      <el-form-item label="寄件人姓名">
        <el-input v-model="packageForm.senderName" placeholder="请输入寄件人姓名" />
      </el-form-item>
      <el-form-item label="寄件人电话">
        <el-input v-model="packageForm.senderPhone" placeholder="请输入寄件人电话" />
      </el-form-item>
      <el-form-item label="寄件人地址">
        <el-input v-model="packageForm.senderAddress" type="textarea" placeholder="请输入寄件人地址" />
      </el-form-item>
      <el-divider content-position="left">包裹信息</el-divider>
      <el-form-item label="包裹类型">
        <el-select v-model="packageForm.packageType" placeholder="请选择包裹类型" style="width: 100%">
          <el-option
            v-for="item in packageTypes"
            :key="item"
            :label="item"
            :value="item"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="重量(kg)" prop="weight">
        <el-input-number v-model="packageForm.weight" :min="0" :step="0.1" :precision="2" />
      </el-form-item>
      <el-form-item label="运费">
        <el-input v-model="calculatedFreight" disabled placeholder="请先选择快递公司和重量计算运费">
          <template #prepend>¥</template>
        </el-input>
        <el-button type="primary" style="margin-left: 10px" @click="calculateFreight">计算运费</el-button>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="packageForm.remark" type="textarea" placeholder="请输入备注" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="submitForm">确认入库</el-button>
        <el-button @click="resetForm">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { createPackage, calculateFreight as calcFreight, getCompanies } from '../api'

const formRef = ref(null)
const loading = ref(false)
const calculatedFreight = ref('')
const companies = ref([])
const packageTypes = ref([])

const packageForm = reactive({
  trackingNumber: '',
  expressCompany: '',
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  senderName: '',
  senderPhone: '',
  senderAddress: '',
  packageType: '普通',
  weight: 1,
  freight: 0,
  remark: ''
})

const rules = {
  trackingNumber: [{ required: true, message: '请输入快递单号', trigger: 'blur' }],
  expressCompany: [{ required: true, message: '请选择快递公司', trigger: 'change' }],
  receiverName: [{ required: true, message: '请输入收件人姓名', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入收件人电话', trigger: 'blur' }],
  weight: [{ required: true, message: '请输入重量', trigger: 'blur' }]
}

const loadCompanies = async () => {
  try {
    const res = await getCompanies()
    companies.value = res.data.companies
    packageTypes.value = res.data.packageTypes
  } catch (error) {
    console.error(error)
  }
}

const calculateFreight = async () => {
  if (!packageForm.expressCompany) {
    ElMessage.warning('请先选择快递公司')
    return
  }
  if (!packageForm.weight || packageForm.weight <= 0) {
    ElMessage.warning('请输入有效的重量')
    return
  }
  try {
    const res = await calcFreight(packageForm.expressCompany, packageForm.weight, packageForm.packageType)
    calculatedFreight.value = res.data
    packageForm.freight = res.data
  } catch (error) {
    console.error(error)
  }
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await createPackage(packageForm)
    ElMessage.success('入库成功')
    resetForm()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formRef.value.resetFields()
  calculatedFreight.value = ''
  packageForm.packageType = '普通'
  packageForm.weight = 1
  packageForm.freight = 0
}

onMounted(() => {
  loadCompanies()
})
</script>
