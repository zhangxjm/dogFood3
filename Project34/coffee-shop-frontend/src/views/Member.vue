<template>
  <div class="member-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会员管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增会员
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="会员姓名">
          <el-input v-model="searchForm.name" placeholder="请输入会员姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号码" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="memberList" style="width: 100%" v-loading="loading">
        <el-table-column prop="memberNo" label="会员编号" width="180"></el-table-column>
        <el-table-column prop="name" label="姓名" width="100"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="130"></el-table-column>
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="scope">
            {{ scope.row.gender === 1 ? '男' : scope.row.gender === 2 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="level" label="等级" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.level >= 2 ? 'success' : 'primary'">
              {{ scope.row.level === 1 ? '普通会员' : 'VIP会员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额" width="100">
          <template #default="scope">
            <span class="balance">¥{{ scope.row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100"></el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" text size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="success" text size="small" @click="handleRecharge(scope.row)">充值</el-button>
            <el-button type="danger" text size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
            <el-radio :value="0">未知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
            v-model="form.birthday"
            type="date"
            placeholder="选择生日"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-radio-group v-model="form.level">
            <el-radio :value="1">普通会员</el-radio>
            <el-radio :value="2">VIP会员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="rechargeDialogVisible" title="会员充值" width="400px">
      <el-descriptions :column="1" border v-if="currentMember">
        <el-descriptions-item label="会员姓名">{{ currentMember.name }}</el-descriptions-item>
        <el-descriptions-item label="会员卡号">{{ currentMember.memberNo }}</el-descriptions-item>
        <el-descriptions-item label="当前余额">
          <span class="balance">¥{{ currentMember.balance }}</span>
        </el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 20px">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRecharge" :loading="rechargeLoading">确认充值</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getMembers, saveMember, deleteMember, rechargeMember } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const rechargeLoading = ref(false)
const dialogVisible = ref(false)
const rechargeDialogVisible = ref(false)
const memberList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const formRef = ref<FormInstance>()
const currentMember = ref(null)
const rechargeAmount = ref(0)

const searchForm = reactive({
  name: '',
  phone: ''
})

const form = reactive({
  id: null,
  name: '',
  phone: '',
  gender: 0,
  birthday: null,
  level: 1,
  remark: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const dialogTitle = computed(() => (form.id ? '编辑会员' : '新增会员'))

const loadMembers = async () => {
  loading.value = true
  try {
    const res = await getMembers()
    let list = res.data || []
    if (searchForm.name) {
      list = list.filter(item => item.name.includes(searchForm.name))
    }
    if (searchForm.phone) {
      list = list.filter(item => item.phone.includes(searchForm.phone))
    }
    total.value = list.length
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    memberList.value = list.slice(start, end)
  } catch (error) {
    console.error('加载会员失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadMembers()
}

const handleReset = () => {
  searchForm.name = ''
  searchForm.phone = ''
  currentPage.value = 1
  loadMembers()
}

const handleAdd = () => {
  form.id = null
  form.name = ''
  form.phone = ''
  form.gender = 0
  form.birthday = null
  form.level = 1
  form.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.id = row.id
  form.name = row.name
  form.phone = row.phone
  form.gender = row.gender
  form.birthday = row.birthday
  form.level = row.level
  form.remark = row.remark
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该会员吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteMember(row.id)
      ElMessage.success('删除成功')
      loadMembers()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await saveMember(form)
        ElMessage.success(form.id ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        loadMembers()
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleRecharge = (row) => {
  currentMember.value = row
  rechargeAmount.value = 0
  rechargeDialogVisible.value = true
}

const confirmRecharge = async () => {
  if (rechargeAmount.value <= 0) {
    ElMessage.warning('请输入充值金额')
    return
  }
  rechargeLoading.value = true
  try {
    await rechargeMember(currentMember.value.id, rechargeAmount.value)
    ElMessage.success('充值成功')
    rechargeDialogVisible.value = false
    loadMembers()
  } catch (error) {
    console.error('充值失败:', error)
  } finally {
    rechargeLoading.value = false
  }
}

onMounted(() => {
  loadMembers()
})
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.balance {
  color: #67c23a;
  font-weight: bold;
}
</style>