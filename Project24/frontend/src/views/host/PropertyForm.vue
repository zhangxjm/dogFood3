<template>
  <div class="property-form">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item @click="router.push('/host/properties')">我的房源</el-breadcrumb-item>
      <el-breadcrumb-item>{{ isEdit ? '编辑房源' : '发布新房源' }}</el-breadcrumb-item>
    </el-breadcrumb>
    
    <el-card class="form-card">
      <el-form
        :model="formData"
        :rules="formRules"
        ref="formRef"
        label-width="120px"
      >
        <el-divider content-position="left">基本信息</el-divider>
        
        <el-form-item label="房源标题" prop="title">
          <el-input
            v-model="formData.title"
            placeholder="请输入房源标题"
            :maxlength="200"
          />
        </el-form-item>
        
        <el-form-item label="房源描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入房源详细描述"
          />
        </el-form-item>
        
        <el-form-item label="城市" prop="city">
          <el-input
            v-model="formData.city"
            placeholder="请输入城市名称"
          />
        </el-form-item>
        
        <el-form-item label="位置" prop="location">
          <el-input
            v-model="formData.location"
            placeholder="如：市中心、海滨区等"
          />
        </el-form-item>
        
        <el-form-item label="详细地址" prop="address">
          <el-input
            v-model="formData.address"
            placeholder="请输入详细地址"
          />
        </el-form-item>
        
        <el-divider content-position="left">房型信息</el-divider>
        
        <el-form-item label="房型" prop="property_type">
          <el-select v-model="formData.property_type" placeholder="请选择房型" style="width: 200px">
            <el-option label="公寓" value="公寓" />
            <el-option label="别墅" value="别墅" />
            <el-option label="民宿" value="民宿" />
            <el-option label="小屋" value="小屋" />
            <el-option label="酒店" value="酒店" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="卧室数量" prop="rooms">
          <el-input-number
            v-model="formData.rooms"
            :min="1"
            :max="20"
          />
        </el-form-item>
        
        <el-form-item label="卫生间数量" prop="bathrooms">
          <el-input-number
            v-model="formData.bathrooms"
            :min="1"
            :max="10"
          />
        </el-form-item>
        
        <el-form-item label="最大入住人数" prop="max_guests">
          <el-input-number
            v-model="formData.max_guests"
            :min="1"
            :max="30"
          />
        </el-form-item>
        
        <el-divider content-position="left">价格设置</el-divider>
        
        <el-form-item label="每晚价格" prop="price_per_night">
          <el-input-number
            v-model="formData.price_per_night"
            :min="1"
            :max="100000"
            :precision="0"
            style="width: 200px"
          />
          <span style="margin-left: 8px; color: #909399">元/晚</span>
        </el-form-item>
        
        <el-form-item label="清洁费" prop="cleaning_fee">
          <el-input-number
            v-model="formData.cleaning_fee"
            :min="0"
            :max="10000"
            :precision="0"
            style="width: 200px"
          />
          <span style="margin-left: 8px; color: #909399">元</span>
        </el-form-item>
        
        <el-divider content-position="left">房源设施</el-divider>
        
        <el-form-item label="设施选项">
          <el-checkbox-group v-model="formData.amenities">
            <el-checkbox label="WiFi">WiFi</el-checkbox>
            <el-checkbox label="空调">空调</el-checkbox>
            <el-checkbox label="洗衣机">洗衣机</el-checkbox>
            <el-checkbox label="厨房">厨房</el-checkbox>
            <el-checkbox label="电梯">电梯</el-checkbox>
            <el-checkbox label="停车位">停车位</el-checkbox>
            <el-checkbox label="泳池">泳池</el-checkbox>
            <el-checkbox label="花园">花园</el-checkbox>
            <el-checkbox label="早餐服务">早餐服务</el-checkbox>
            <el-checkbox label="投影设备">投影设备</el-checkbox>
            <el-checkbox label="工作区">工作区</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-divider content-position="left">房源图片</el-divider>
        
        <el-form-item label="上传图片">
          <el-upload
            class="image-uploader"
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :file-list="imageFileList"
            multiple
            :limit="10"
            accept="image/*"
            list-type="picture-card"
          >
            <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多可上传10张图片，第一张将作为主图</div>
        </el-form-item>
        
        <el-divider content-position="left">发布设置</el-divider>
        
        <el-form-item label="上架状态" prop="is_active">
          <el-switch
            v-model="formData.is_active"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading" size="large">
            {{ isEdit ? '保存修改' : '发布房源' }}
          </el-button>
          <el-button size="large" @click="router.push('/host/properties')">
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import hostApi from '../../api/host'
import propertiesApi from '../../api/properties'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const formRef = ref(null)
const imageFileList = ref([])

const formData = reactive({
  title: '',
  description: '',
  city: '',
  location: '',
  address: '',
  property_type: '公寓',
  rooms: 1,
  bathrooms: 1,
  max_guests: 2,
  price_per_night: 200,
  cleaning_fee: 0,
  amenities: [],
  is_active: true
})

const formRules = {
  title: [{ required: true, message: '请输入房源标题', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  property_type: [{ required: true, message: '请选择房型', trigger: 'change' }]
}

const handleImageChange = (file, fileList) => {
  imageFileList.value = fileList
}

const handleImageRemove = (file, fileList) => {
  imageFileList.value = fileList
}

const fetchProperty = async () => {
  if (!isEdit.value) return
  
  try {
    const response = await propertiesApi.getProperty(route.params.id)
    const data = response.data
    
    formData.title = data.title
    formData.description = data.description || ''
    formData.city = data.city
    formData.location = data.location
    formData.address = data.address || ''
    formData.property_type = data.property_type
    formData.rooms = data.rooms
    formData.bathrooms = data.bathrooms
    formData.max_guests = data.max_guests
    formData.price_per_night = data.price_per_night
    formData.cleaning_fee = data.cleaning_fee
    formData.amenities = data.amenities || []
    formData.is_active = data.is_active
  } catch (error) {
    console.error('获取房源信息失败:', error)
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const formDataToSend = new FormData()
        
        formDataToSend.append('title', formData.title)
        formDataToSend.append('description', formData.description)
        formDataToSend.append('city', formData.city)
        formDataToSend.append('location', formData.location)
        formDataToSend.append('address', formData.address)
        formDataToSend.append('property_type', formData.property_type)
        formDataToSend.append('rooms', formData.rooms)
        formDataToSend.append('bathrooms', formData.bathrooms)
        formDataToSend.append('max_guests', formData.max_guests)
        formDataToSend.append('price_per_night', formData.price_per_night)
        formDataToSend.append('cleaning_fee', formData.cleaning_fee)
        formDataToSend.append('amenities', formData.amenities.join(','))
        formDataToSend.append('is_active', formData.is_active)
        
        imageFileList.value.forEach((file, index) => {
          if (file.raw) {
            formDataToSend.append('images', file.raw)
          }
        })
        
        if (isEdit.value) {
          await hostApi.updateProperty(route.params.id, formDataToSend)
          ElMessage.success('保存成功')
        } else {
          await hostApi.createProperty(formDataToSend)
          ElMessage.success('发布成功')
        }
        
        router.push('/host/properties')
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchProperty()
})
</script>

<style scoped>
.property-form {
  max-width: 900px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.form-card {
  border-radius: 12px;
}

.image-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
  }
  
  :deep(.el-upload:hover) {
    border-color: var(--el-color-primary);
  }
  
  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 148px;
    height: 148px;
    text-align: center;
    line-height: 148px;
  }
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
</style>
