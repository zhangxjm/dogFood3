<template>
  <el-card>
    <template #header>
      <span>取件出库</span>
    </template>
    
    <el-form :inline="true" style="margin-bottom: 30px">
      <el-form-item label="取件码">
        <el-input v-model="pickupCode" placeholder="请输入取件码" @keyup.enter="searchPackage" style="width: 250px">
          <template #append>
            <el-button type="primary" @click="searchPackage" :loading="searching">查询</el-button>
          </template>
        </el-input>
      </el-form-item>
    </el-form>

    <el-divider v-if="packageInfo" />

    <div v-if="packageInfo">
      <el-alert title="找到快递，请确认信息后完成取件" type="success" show-icon style="margin-bottom: 20px" />
      
      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="快递单号">{{ packageInfo.trackingNumber }}</el-descriptions-item>
        <el-descriptions-item label="取件码">{{ packageInfo.pickupCode }}</el-descriptions-item>
        <el-descriptions-item label="收件人">{{ packageInfo.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ packageInfo.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="快递公司">{{ packageInfo.expressCompany }}</el-descriptions-item>
        <el-descriptions-item label="重量">{{ packageInfo.weight }} kg</el-descriptions-item>
        <el-descriptions-item label="入库时间" :span="2">
          {{ packageInfo.inTime ? new Date(packageInfo.inTime).toLocaleString('zh-CN') : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="收件人地址" :span="2">{{ packageInfo.receiverAddress }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">取件人信息</el-divider>
      
      <el-form :model="pickupForm" :rules="rules" ref="formRef" label-width="120px" style="max-width: 500px">
        <el-form-item label="取件人姓名" prop="pickupPersonName">
          <el-input v-model="pickupForm.pickupPersonName" placeholder="请输入取件人姓名" />
        </el-form-item>
        <el-form-item label="取件人电话" prop="pickupPersonPhone">
          <el-input v-model="pickupForm.pickupPersonPhone" placeholder="请输入取件人电话" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="pickupForm.idCardNumber" placeholder="请输入身份证号(可选)" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="pickupLoading" @click="confirmPickup">
            确认取件
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-empty v-else-if="!searching && pickupCode" description="未找到该取件码对应的快递" />
  </el-card>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getPackageByCode, pickup } from '../api'

const pickupCode = ref('')
const searching = ref(false)
const pickupLoading = ref(false)
const packageInfo = ref(null)
const formRef = ref(null)

const pickupForm = reactive({
  pickupPersonName: '',
  pickupPersonPhone: '',
  idCardNumber: ''
})

const rules = {
  pickupPersonName: [{ required: true, message: '请输入取件人姓名', trigger: 'blur' }],
  pickupPersonPhone: [{ required: true, message: '请输入取件人电话', trigger: 'blur' }]
}

const searchPackage = async () => {
  if (!pickupCode.value.trim()) {
    ElMessage.warning('请输入取件码')
    return
  }
  searching.value = true
  packageInfo.value = null
  try {
    const res = await getPackageByCode(pickupCode.value.trim())
    if (res.data) {
      packageInfo.value = res.data
    } else {
      ElMessage.warning('未找到该取件码对应的快递')
    }
  } catch (error) {
    console.error(error)
  } finally {
    searching.value = false
  }
}

const confirmPickup = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  pickupLoading.value = true
  try {
    await pickup(
      packageInfo.value.pickupCode,
      pickupForm.pickupPersonName,
      pickupForm.pickupPersonPhone,
      pickupForm.idCardNumber
    )
    ElMessage.success('取件成功！')
    packageInfo.value = null
    pickupCode.value = ''
    formRef.value.resetFields()
  } catch (error) {
    console.error(error)
  } finally {
    pickupLoading.value = false
  }
}
</script>
