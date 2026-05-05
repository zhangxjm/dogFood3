<template>
  <div class="create-appointment-page">
    <div class="page-header">
      <h2>新建预约</h2>
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <el-card>
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="120px"
        style="max-width: 600px"
      >
        <el-form-item label="是否会员" prop="isMember">
          <el-radio-group v-model="form.isMember">
            <el-radio :value="false">散客</el-radio>
            <el-radio :value="true">会员</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.isMember" label="会员信息" prop="memberPhone">
          <div style="display: flex; gap: 10px; align-items: flex-start">
            <el-autocomplete
              v-model="form.memberPhone"
              :fetch-suggestions="queryMembers"
              placeholder="请输入会员手机号搜索"
              style="width: 200px"
              @select="handleMemberSelect"
              clearable
            >
              <template #default="{ item }">
                <div style="display: flex; justify-content: space-between">
                  <span>{{ item.name }}</span>
                  <span style="color: #909399; font-size: 12px">{{ item.phone }}</span>
                </div>
              </template>
            </el-autocomplete>
            <el-button type="primary" link @click="handleSearchMember">
              搜索
            </el-button>
          </div>
          <div v-if="selectedMember" style="margin-top: 10px; padding: 10px; background: #f5f7fa; border-radius: 4px">
            <div style="font-weight: 500">{{ selectedMember.name }}</div>
            <div style="font-size: 12px; color: #909399; margin-top: 4px">
              <el-tag size="small" type="success">{{ selectedMember.level }}</el-tag>
              <span style="margin-left: 10px">余额: ¥{{ selectedMember.balance }}</span>
              <span style="margin-left: 10px">积分: {{ selectedMember.points }}</span>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="客户姓名" prop="customerName">
          <el-input v-model="form.customerName" placeholder="请输入客户姓名" style="width: 200px" />
        </el-form-item>

        <el-form-item label="联系电话" prop="customerPhone">
          <el-input v-model="form.customerPhone" placeholder="请输入联系电话" style="width: 200px" />
        </el-form-item>

        <el-form-item label="服务项目" prop="serviceId">
          <el-select v-model="form.serviceId" placeholder="请选择服务项目" style="width: 250px" @change="handleServiceChange">
            <el-option-group v-for="group in serviceGroups" :key="group.category" :label="group.label">
              <el-option 
                v-for="service in group.services" 
                :key="service.id" 
                :label="`${service.name} - ¥${service.price}`" 
                :value="service.id"
              />
            </el-option-group>
          </el-select>
          <div v-if="selectedService" style="margin-top: 10px; padding: 10px; background: #ecf5ff; border-radius: 4px">
            <div style="font-weight: 500; color: #409EFF">{{ selectedService.name }}</div>
            <div style="font-size: 12px; color: #909399; margin-top: 4px">
              价格: ¥{{ selectedService.price }} | 时长: {{ selectedService.duration }}分钟
            </div>
            <div v-if="selectedService.description" style="font-size: 12px; color: #909399; margin-top: 4px">
              描述: {{ selectedService.description }}
            </div>
          </div>
        </el-form-item>

        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker
            v-model="form.appointmentDate"
            type="date"
            placeholder="请选择预约日期"
            style="width: 200px"
            :disabled-date="disabledDate"
            @change="handleDateChange"
          />
        </el-form-item>

        <el-form-item label="选择技师" prop="technicianId">
          <el-select v-model="form.technicianId" placeholder="请选择技师" style="width: 200px" @change="handleTechnicianChange" :disabled="!form.appointmentDate">
            <el-option 
              v-for="tech in availableTechnicians" 
              :key="tech.id" 
              :label="tech.name" 
              :value="tech.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择时段" prop="scheduleId">
          <div style="display: flex; flex-wrap: wrap; gap: 10px">
            <el-radio-group v-model="form.scheduleId" @change="handleScheduleChange">
              <div v-for="slot in availableSlots" :key="slot.id" style="margin-bottom: 10px">
                <el-radio :value="slot.id" :disabled="slot.status === 'booked'">
                  <div style="display: flex; align-items: center; gap: 10px">
                    <span>{{ slot.start_time }} - {{ slot.end_time }}</span>
                    <el-tag v-if="slot.status === 'booked'" type="warning" size="small">已约</el-tag>
                    <el-tag v-else-if="slot.status === 'off'" type="info" size="small">休息</el-tag>
                  </div>
                </el-radio>
              </div>
            </el-radio-group>
          </div>
        </el-form-item>

        <el-form-item label="备注">
          <el-input 
            v-model="form.notes" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入备注（可选）" 
            style="width: 400px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            提交预约
          </el-button>
          <el-button @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { appointmentApi, serviceApi, technicianApi, scheduleApi, memberApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const submitLoading = ref(false)
const formRef = ref(null)
const selectedMember = ref(null)
const selectedService = ref(null)
const availableTechnicians = ref([])
const availableSlots = ref([])
const services = ref([])

const form = reactive({
  isMember: false,
  memberPhone: '',
  customerName: '',
  customerPhone: '',
  serviceId: null,
  appointmentDate: null,
  technicianId: null,
  scheduleId: null,
  notes: ''
})

const rules = {
  customerName: [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  customerPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  serviceId: [{ required: true, message: '请选择服务项目', trigger: 'change' }],
  appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  technicianId: [{ required: true, message: '请选择技师', trigger: 'change' }],
  scheduleId: [{ required: true, message: '请选择时段', trigger: 'change' }]
}

const serviceGroups = computed(() => {
  const categoryMap = {
    nail: { category: 'nail', label: '美甲服务', services: [] },
    eyelash: { category: 'eyelash', label: '美睫服务', services: [] },
    both: { category: 'both', label: '综合服务', services: [] }
  }
  
  services.value.forEach(service => {
    if (categoryMap[service.category]) {
      categoryMap[service.category].services.push(service)
    }
  })
  
  return Object.values(categoryMap).filter(group => group.services.length > 0)
})

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const fetchServices = async () => {
  try {
    const res = await serviceApi.getAll({ status: 'active' })
    services.value = res.data
  } catch (error) {
    console.error('获取服务列表失败:', error)
  }
}

const queryMembers = async (queryString, cb) => {
  try {
    const res = await memberApi.getAll({ keyword: queryString, status: 'active' })
    cb(res.data)
  } catch (error) {
    cb([])
  }
}

const handleMemberSelect = (item) => {
  selectedMember.value = item
  form.customerName = item.name
  form.customerPhone = item.phone
}

const handleSearchMember = async () => {
  if (!form.memberPhone) {
    ElMessage.warning('请输入会员手机号')
    return
  }
  try {
    const res = await memberApi.getByPhone(form.memberPhone)
    selectedMember.value = res.data
    form.customerName = res.data.name
    form.customerPhone = res.data.phone
  } catch (error) {
    ElMessage.error('未找到该会员')
  }
}

const handleServiceChange = (val) => {
  selectedService.value = services.value.find(s => s.id === val)
}

const handleDateChange = async () => {
  form.technicianId = null
  form.scheduleId = null
  availableSlots.value = []
  
  try {
    const date = dayjs(form.appointmentDate).format('YYYY-MM-DD')
    const res = await scheduleApi.getAll({ date, status: 'available' })
    
    const techMap = {}
    res.data.forEach(slot => {
      if (!techMap[slot.technician_id]) {
        techMap[slot.technician_id] = {
          id: slot.technician_id,
          name: slot.technician_name
        }
      }
    })
    availableTechnicians.value = Object.values(techMap)
  } catch (error) {
    console.error('获取可用技师失败:', error)
  }
}

const handleTechnicianChange = async () => {
  form.scheduleId = null
  if (!form.technicianId || !form.appointmentDate) return
  
  try {
    const date = dayjs(form.appointmentDate).format('YYYY-MM-DD')
    const res = await scheduleApi.getAll({ 
      technician_id: form.technicianId, 
      date 
    })
    availableSlots.value = res.data
  } catch (error) {
    console.error('获取可用时段失败:', error)
  }
}

const handleScheduleChange = (val) => {
  console.log('选择时段:', val)
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    const data = {
      member_id: form.isMember ? selectedMember.value?.id : null,
      customer_name: form.customerName,
      customer_phone: form.customerPhone,
      service_id: form.serviceId,
      technician_id: form.technicianId,
      schedule_id: form.scheduleId,
      notes: form.notes
    }
    
    await appointmentApi.create(data)
    ElMessage.success('预约创建成功')
    router.push('/appointments')
  } catch (error) {
    console.error('创建预约失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleReset = () => {
  formRef.value.resetFields()
  selectedMember.value = null
  selectedService.value = null
  availableTechnicians.value = []
  availableSlots.value = []
}

onMounted(() => {
  fetchServices()
})
</script>

<style scoped>
.create-appointment-page {
  width: 100%;
}
</style>
