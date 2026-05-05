<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>滞留管理</span>
        <el-button-group>
          <el-button :type="activeTab === 'retention' ? 'primary' : 'default'" @click="switchTab('retention')">滞留预警</el-button>
          <el-button :type="activeTab === 'expired' ? 'primary' : 'default'" @click="switchTab('expired')">已过期</el-button>
        </el-button-group>
      </div>
    </template>
    
    <el-alert v-if="activeTab === 'retention'" type="warning" show-icon style="margin-bottom: 20px">
      <template #title>滞留预警快递</template>
      以下快递入库已超过 {{ warningDays }} 天，请及时提醒客户取件
    </el-alert>
    
    <el-alert v-else type="error" show-icon style="margin-bottom: 20px">
      <template #title>已过期快递</template>
      以下快递已超过保留期限，需按规定处理
    </el-alert>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="trackingNumber" label="快递单号" width="180" />
      <el-table-column prop="pickupCode" label="取件码" width="120" />
      <el-table-column prop="receiverName" label="收件人" width="100" />
      <el-table-column prop="receiverPhone" label="电话" width="120" />
      <el-table-column prop="expressCompany" label="快递公司" width="100" />
      <el-table-column prop="inTime" label="入库时间" width="160">
        <template #default="{ row }">
          {{ row.inTime ? formatTime(row.inTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="expireTime" label="过期时间" width="160">
        <template #default="{ row }">
          {{ row.expireTime ? formatTime(row.expireTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="滞留天数" width="100">
        <template #default="{ row }">
          <el-tag :type="getRetentionType(row.inTime)">
            {{ getRetentionDays(row.inTime) }} 天
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
          <el-button type="success" link @click="quickPickup(row)">快速取件</el-button>
          <el-button type="danger" link @click="markExpired(row)" v-if="activeTab === 'expired'">标记过期</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialogVisible" title="快递详情" width="600px">
    <el-descriptions :column="2" border v-if="currentPackage">
      <el-descriptions-item label="快递单号">{{ currentPackage.trackingNumber }}</el-descriptions-item>
      <el-descriptions-item label="取件码">{{ currentPackage.pickupCode }}</el-descriptions-item>
      <el-descriptions-item label="收件人">{{ currentPackage.receiverName }}</el-descriptions-item>
      <el-descriptions-item label="电话">{{ currentPackage.receiverPhone }}</el-descriptions-item>
      <el-descriptions-item label="收件人地址" :span="2">{{ currentPackage.receiverAddress }}</el-descriptions-item>
      <el-descriptions-item label="快递公司">{{ currentPackage.expressCompany }}</el-descriptions-item>
      <el-descriptions-item label="入库时间">{{ currentPackage.inTime ? formatTime(currentPackage.inTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="过期时间" :span="2">{{ currentPackage.expireTime ? formatTime(currentPackage.expireTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="滞留天数" :span="2">
        <el-tag :type="getRetentionType(currentPackage.inTime)" size="large">
          {{ getRetentionDays(currentPackage.inTime) }} 天
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>
  </el-dialog>

  <el-dialog v-model="pickupDialogVisible" title="快速取件" width="500px">
    <el-form :model="pickupForm" :rules="pickupRules" ref="pickupFormRef" label-width="100px">
      <el-form-item label="取件人姓名" prop="pickupPersonName">
        <el-input v-model="pickupForm.pickupPersonName" placeholder="请输入取件人姓名" />
      </el-form-item>
      <el-form-item label="取件人电话" prop="pickupPersonPhone">
        <el-input v-model="pickupForm.pickupPersonPhone" placeholder="请输入取件人电话" />
      </el-form-item>
      <el-form-item label="身份证号">
        <el-input v-model="pickupForm.idCardNumber" placeholder="请输入身份证号(可选)" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="pickupDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="pickupLoading" @click="confirmPickup">确认取件</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRetentionPackages, getExpiredPackages, getPackageById, pickup, markAsExpired } from '../api'

const loading = ref(false)
const tableData = ref([])
const activeTab = ref('retention')
const warningDays = ref(3)
const dialogVisible = ref(false)
const currentPackage = ref(null)
const pickupDialogVisible = ref(false)
const pickupLoading = ref(false)
const pickupFormRef = ref(null)

const pickupForm = reactive({
  pickupPersonName: '',
  pickupPersonPhone: '',
  idCardNumber: ''
})

const pickupRules = {
  pickupPersonName: [{ required: true, message: '请输入取件人姓名', trigger: 'blur' }],
  pickupPersonPhone: [{ required: true, message: '请输入取件人电话', trigger: 'blur' }]
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const getRetentionDays = (inTime) => {
  if (!inTime) return 0
  const days = Math.floor((Date.now() - new Date(inTime).getTime()) / (1000 * 60 * 60 * 24))
  return days
}

const getRetentionType = (inTime) => {
  const days = getRetentionDays(inTime)
  if (days >= 7) return 'danger'
  if (days >= 5) return 'warning'
  return 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'retention') {
      res = await getRetentionPackages(warningDays.value)
    } else {
      res = await getExpiredPackages()
    }
    tableData.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const switchTab = (tab) => {
  activeTab.value = tab
  loadData()
}

const viewDetail = async (row) => {
  try {
    const res = await getPackageById(row.id)
    currentPackage.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

const quickPickup = (row) => {
  currentPackage.value = row
  pickupForm.pickupPersonName = row.receiverName
  pickupForm.pickupPersonPhone = row.receiverPhone
  pickupForm.idCardNumber = ''
  pickupDialogVisible.value = true
}

const confirmPickup = async () => {
  const valid = await pickupFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  pickupLoading.value = true
  try {
    await pickup(
      currentPackage.value.pickupCode,
      pickupForm.pickupPersonName,
      pickupForm.pickupPersonPhone,
      pickupForm.idCardNumber
    )
    ElMessage.success('取件成功！')
    pickupDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  } finally {
    pickupLoading.value = false
  }
}

const markExpired = async (row) => {
  try {
    await ElMessageBox.confirm('确定要标记该快递为已过期吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await markAsExpired(row.id)
    ElMessage.success('标记成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>
