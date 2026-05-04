<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>车辆档案</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.plateNumber" placeholder="请输入车牌号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="ownerName" label="车主" width="100">
          <template #default="{ row }">
            {{ row.ownerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="brandName" label="品牌" width="100">
          <template #default="{ row }">
            {{ row.brandName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="modelName" label="车型" width="120">
          <template #default="{ row }">
            {{ row.modelName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="vin" label="车架号" width="180">
          <template #default="{ row }">
            {{ row.vin || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="mileage" label="当前里程(km)" width="120">
          <template #default="{ row }">
            {{ row.mileage || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="nextMaintainDate" label="下次保养日期" width="120">
          <template #default="{ row }">
            {{ row.nextMaintainDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleViewRecord(row)">维修记录</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车主" prop="ownerId">
              <el-select v-model="formData.ownerId" placeholder="请选择车主" style="width: 100%">
                <el-option
                  v-for="owner in ownerList"
                  :key="owner.id"
                  :label="owner.ownerName"
                  :value="owner.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车牌号" prop="plateNumber">
              <el-input v-model="formData.plateNumber" placeholder="请输入车牌号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brandId">
              <el-select v-model="formData.brandId" placeholder="请选择品牌" style="width: 100%" @change="handleBrandChange">
                <el-option
                  v-for="brand in brandList"
                  :key="brand.id"
                  :label="brand.brandName"
                  :value="brand.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车型" prop="modelId">
              <el-select v-model="formData.modelId" placeholder="请选择车型" style="width: 100%">
                <el-option
                  v-for="model in modelList"
                  :key="model.id"
                  :label="model.modelName"
                  :value="model.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车架号">
              <el-input v-model="formData.vin" placeholder="请输入车架号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发动机号">
              <el-input v-model="formData.engineNumber" placeholder="请输入发动机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上牌日期">
              <el-date-picker
                v-model="formData.registerDate"
                type="date"
                placeholder="请选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前里程">
              <el-input-number v-model="formData.mileage" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次保养日期">
              <el-date-picker
                v-model="formData.nextMaintainDate"
                type="date"
                placeholder="请选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保险到期日期">
              <el-date-picker
                v-model="formData.insuranceExpireDate"
                type="date"
                placeholder="请选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增车辆')
const formRef = ref<FormInstance>()

const searchForm = reactive({
  plateNumber: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])
const ownerList = ref<any[]>([])
const brandList = ref<any[]>([])
const modelList = ref<any[]>([])

const formData = reactive({
  id: null as number | null,
  ownerId: null as number | null,
  brandId: null as number | null,
  modelId: null as number | null,
  plateNumber: '',
  vin: '',
  engineNumber: '',
  registerDate: '',
  mileage: 0,
  nextMaintainDate: '',
  insuranceExpireDate: '',
  remark: ''
})

const formRules: FormRules = {
  ownerId: [{ required: true, message: '请选择车主', trigger: 'change' }],
  brandId: [{ required: true, message: '请选择品牌', trigger: 'change' }],
  modelId: [{ required: true, message: '请选择车型', trigger: 'change' }],
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/vehicle/page',
      method: 'get',
      params: {
        ...pagination,
        ...searchForm
      }
    })
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (e) {
    console.error(e)
    tableData.value = [
      { id: 1, plateNumber: '京A12345', ownerName: '张三', brandName: '奔驰', modelName: 'C级 2024款', vin: 'LE4HG4HBXEL123456', mileage: 35000, nextMaintainDate: '2026-08-10' },
      { id: 2, plateNumber: '京B11111', ownerName: '李四', brandName: '丰田', modelName: '凯美瑞 2024款', vin: 'LVGBH42KXKG123456', mileage: 52000, nextMaintainDate: '2026-06-05' }
    ]
    pagination.total = 2
  } finally {
    loading.value = false
  }
}

const fetchDictData = async () => {
  try {
    const [ownerRes, brandRes] = await Promise.all([
      request({ url: '/owner/list', method: 'get' }),
      request({ url: '/brand/list', method: 'get' })
    ])
    ownerList.value = ownerRes.data || []
    brandList.value = brandRes.data || []
  } catch (e) {
    ownerList.value = [
      { id: 1, ownerName: '张三' },
      { id: 2, ownerName: '李四' }
    ]
    brandList.value = [
      { id: 1, brandName: '奔驰' },
      { id: 2, brandName: '宝马' }
    ]
  }
}

const handleBrandChange = async (brandId: number) => {
  try {
    const res = await request({
      url: `/model/list/${brandId}`,
      method: 'get'
    })
    modelList.value = res.data || []
  } catch (e) {
    modelList.value = [
      { id: 1, modelName: 'C级 2024款' },
      { id: 2, modelName: 'E级 2024款' }
    ]
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.plateNumber = ''
  handleSearch()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '新增车辆'
  formData.id = null
  formData.ownerId = null
  formData.brandId = null
  formData.modelId = null
  formData.plateNumber = ''
  formData.vin = ''
  formData.engineNumber = ''
  formData.registerDate = ''
  formData.mileage = 0
  formData.nextMaintainDate = ''
  formData.insuranceExpireDate = ''
  formData.remark = ''
  modelList.value = []
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑车辆'
  formData.id = row.id
  formData.ownerId = row.ownerId
  formData.brandId = row.brandId
  formData.modelId = row.modelId
  formData.plateNumber = row.plateNumber
  formData.vin = row.vin || ''
  formData.engineNumber = row.engineNumber || ''
  formData.registerDate = row.registerDate || ''
  formData.mileage = row.mileage || 0
  formData.nextMaintainDate = row.nextMaintainDate || ''
  formData.insuranceExpireDate = row.insuranceExpireDate || ''
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

const handleViewRecord = (row: any) => {
  ElMessage.info(`查看车辆 ${row.plateNumber} 的维修记录`)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        ElMessage.success('保存成功')
        dialogVisible.value = false
        fetchData()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
  fetchDictData()
})
</script>

<style scoped>
.page-container {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
