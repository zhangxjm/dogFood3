<template>
  <div class="reservation-page">
    <el-card>
      <template #header>
        <span>座位预约</span>
      </template>
      
      <el-form :model="reservationForm" label-width="100px" style="max-width: 600px">
        <el-form-item label="选择楼层">
          <el-select v-model="selectedFloor" placeholder="请选择楼层" @change="handleFloorChange" style="width: 100%">
            <el-option
              v-for="floor in floors"
              :key="floor"
              :label="`${floor}楼`"
              :value="floor"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="选择区域">
          <el-select v-model="selectedArea" placeholder="请选择区域" @change="handleAreaChange" style="width: 100%">
            <el-option label="全部区域" value="" />
            <el-option
              v-for="area in areas"
              :key="area"
              :label="area"
              :value="area"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="选择座位">
          <el-select v-model="reservationForm.seatId" placeholder="请选择座位" style="width: 100%">
            <el-option
              v-for="seat in availableSeats"
              :key="seat.id"
              :label="`${seat.seatNumber} - ${seat.type === 'VIP' ? 'VIP座位' : '普通座位'}`"
              :value="seat.id"
              :disabled="seat.status !== 1"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="预约日期">
          <el-date-picker
            v-model="reservationForm.reservationDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="选择时段">
          <el-select v-model="reservationForm.slotId" placeholder="请选择时段" style="width: 100%">
            <el-option
              v-for="slot in timeSlots"
              :key="slot.id"
              :label="`${slot.slotName} (${slot.startTime} - ${slot.endTime})`"
              :value="slot.id"
              :disabled="slot.status !== 1"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input
            v-model="reservationForm.notes"
            type="textarea"
            placeholder="请输入备注（可选）"
            :rows="3"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            提交预约
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { seatApi } from '@/api/seat'
import { timeSlotApi } from '@/api/timeSlot'
import { reservationApi } from '@/api/reservation'

const loading = ref(false)
const seats = ref([])
const timeSlots = ref([])
const selectedFloor = ref(null)
const selectedArea = ref('')

const reservationForm = reactive({
  seatId: null,
  reservationDate: null,
  slotId: null,
  notes: ''
})

const floors = computed(() => {
  const floorSet = new Set(seats.value.map(s => s.floor))
  return Array.from(floorSet).sort((a, b) => a - b)
})

const areas = computed(() => {
  const areaSet = new Set()
  seats.value.forEach(s => {
    if (selectedFloor.value === null || s.floor === selectedFloor.value) {
      areaSet.add(s.area)
    }
  })
  return Array.from(areaSet)
})

const availableSeats = computed(() => {
  return seats.value.filter(s => {
    const floorMatch = selectedFloor.value === null || s.floor === selectedFloor.value
    const areaMatch = selectedArea.value === '' || s.area === selectedArea.value
    return floorMatch && areaMatch
  })
})

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const handleFloorChange = () => {
  selectedArea.value = ''
  reservationForm.seatId = null
}

const handleAreaChange = () => {
  reservationForm.seatId = null
}

const resetForm = () => {
  selectedFloor.value = null
  selectedArea.value = ''
  reservationForm.seatId = null
  reservationForm.reservationDate = null
  reservationForm.slotId = null
  reservationForm.notes = ''
}

const handleSubmit = async () => {
  if (!reservationForm.seatId) {
    ElMessage.warning('请选择座位')
    return
  }
  if (!reservationForm.reservationDate) {
    ElMessage.warning('请选择日期')
    return
  }
  if (!reservationForm.slotId) {
    ElMessage.warning('请选择时段')
    return
  }
  
  loading.value = true
  try {
    const res = await reservationApi.createReservation({
      seatId: reservationForm.seatId,
      reservationDate: reservationForm.reservationDate,
      slotId: reservationForm.slotId,
      notes: reservationForm.notes
    })
    
    if (res.data.code === 200) {
      ElMessage.success('预约成功，请等待审核')
      resetForm()
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (error) {
    ElMessage.error('预约失败')
  } finally {
    loading.value = false
  }
}

const loadData = async () => {
  try {
    const [seatRes, slotRes] = await Promise.all([
      seatApi.getAllSeats(),
      timeSlotApi.getAllTimeSlots()
    ])
    
    if (seatRes.data.code === 200) {
      seats.value = seatRes.data.data
    }
    if (slotRes.data.code === 200) {
      timeSlots.value = slotRes.data.data
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.reservation-page {
  .el-card {
    max-width: 800px;
  }
}
</style>
