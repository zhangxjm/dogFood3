<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>宠物档案</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加宠物
          </el-button>
        </div>
      </template>

      <el-table :data="pets" v-loading="loading" stripe>
        <el-table-column prop="name" label="宠物名称" />
        <el-table-column prop="type" label="类型">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'dog' ? 'primary' : scope.row.type === 'cat' ? 'success' : 'warning'">
              {{ petTypeMap[scope.row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="breed" label="品种" />
        <el-table-column prop="gender" label="性别">
          <template #default="scope">
            <el-tag v-if="scope.row.gender === 'male'" type="primary">公</el-tag>
            <el-tag v-else-if="scope.row.gender === 'female'" type="danger">母</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="体重(kg)" />
        <el-table-column prop="isSterilized" label="是否绝育">
          <template #default="scope">
            <el-tag v-if="scope.row.isSterilized" type="success">是</el-tag>
            <el-tag v-else type="info">否</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="vaccineStatus" label="疫苗状态">
          <template #default="scope">
            <el-tag v-if="scope.row.vaccineStatus" type="success">已接种</el-tag>
            <el-tag v-else type="warning">未接种</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑宠物' : '添加宠物'"
      width="600px"
      @close="resetForm"
    >
      <el-form
        :model="petForm"
        :rules="rules"
        ref="petFormRef"
        label-width="100px"
      >
        <el-form-item label="宠物名称" prop="name">
          <el-input v-model="petForm.name" placeholder="请输入宠物名称" />
        </el-form-item>
        <el-form-item label="宠物类型" prop="type">
          <el-select v-model="petForm.type" placeholder="请选择宠物类型" style="width: 100%">
            <el-option label="狗" value="dog" />
            <el-option label="猫" value="cat" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="品种" prop="breed">
          <el-input v-model="petForm.breed" placeholder="请输入品种" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="petForm.gender">
            <el-radio value="male">公</el-radio>
            <el-radio value="female">母</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期" prop="birthday">
          <el-date-picker
            v-model="petForm.birthday"
            type="date"
            placeholder="请选择出生日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="体重(kg)" prop="weight">
          <el-input-number v-model="petForm.weight" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="是否绝育" prop="isSterilized">
          <el-switch
            v-model="petForm.isSterilized"
            :active-value="1"
            :inactive-value="0"
          />
        </el-form-item>
        <el-form-item label="疫苗状态" prop="vaccineStatus">
          <el-switch
            v-model="petForm.vaccineStatus"
            :active-value="1"
            :inactive-value="0"
            active-text="已接种"
            inactive-text="未接种"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="petForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { petApi } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const pets = ref([])
const petFormRef = ref(null)

const petForm = reactive({
  id: null,
  name: '',
  type: 'dog',
  breed: '',
  gender: 'male',
  birthday: null,
  weight: null,
  isSterilized: 0,
  vaccineStatus: 0,
  description: ''
})

const petTypeMap = {
  dog: '狗',
  cat: '猫',
  other: '其他'
}

const rules = {
  name: [{ required: true, message: '请输入宠物名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择宠物类型', trigger: 'change' }]
}

const fetchPets = async () => {
  loading.value = true
  try {
    let res
    if (userStore.isStaff) {
      res = await petApi.getList({ pageSize: 1000 })
      pets.value = res.data.list
    } else {
      res = await petApi.getMyPets()
      pets.value = res.data
    }
  } catch (error) {
    console.error('Fetch pets error:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(petForm, { ...row, birthday: row.birthday ? row.birthday.substring(0, 10) : null })
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该宠物吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await petApi.delete(row.id)
      ElMessage.success('删除成功')
      fetchPets()
    } catch (error) {
      console.error('Delete pet error:', error)
    }
  }).catch(() => {})
}

const resetForm = () => {
  Object.assign(petForm, {
    id: null,
    name: '',
    type: 'dog',
    breed: '',
    gender: 'male',
    birthday: null,
    weight: null,
    isSterilized: 0,
    vaccineStatus: 0,
    description: ''
  })
  if (petFormRef.value) {
    petFormRef.value.resetFields()
  }
}

const handleSubmit = async () => {
  if (!petFormRef.value) return
  await petFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await petApi.update(petForm.id, petForm)
          ElMessage.success('编辑成功')
        } else {
          await petApi.create(petForm)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchPets()
      } catch (error) {
        console.error('Submit pet error:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchPets()
})
</script>
