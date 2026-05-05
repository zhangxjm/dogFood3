<template>
  <div class="members-page">
    <div class="page-header">
      <h2>会员管理</h2>
      <el-button type="primary" @click="dialogVisible = true; dialogType = 'add'">
        <el-icon><Plus /></el-icon>
        添加会员
      </el-button>
    </div>

    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="会员姓名/电话" 
            clearable 
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="searchForm.level" placeholder="全部" clearable style="width: 120px">
            <el-option label="普通会员" value="普通会员" />
            <el-option label="黄金会员" value="黄金会员" />
            <el-option label="钻石会员" value="钻石会员" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="激活" value="active" />
            <el-option label="冻结" value="frozen" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchMembers">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card>
      <el-table :data="members" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="会员信息" width="200">
          <template #default="{ row }">
            <div>
              <div style="font-weight: 500">{{ row.name }}</div>
              <div style="font-size: 12px; color: #909399">{{ row.phone }}</div>
              <el-tag v-if="row.level === '黄金会员'" type="warning" size="small" style="margin-top: 4px">
                {{ row.level }}
              </el-tag>
              <el-tag v-else-if="row.level === '钻石会员'" type="danger" size="small" style="margin-top: 4px">
                {{ row.level }}
              </el-tag>
              <el-tag v-else type="info" size="small" style="margin-top: 4px">
                {{ row.level }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="账户信息" width="200">
          <template #default="{ row }">
            <div>
              <div style="color: #67C23A; font-weight: 500">余额: ¥{{ row.balance.toFixed(2) }}</div>
              <div style="color: #409EFF; font-size: 12px; margin-top: 4px">积分: {{ row.points }}</div>
              <div style="color: #909399; font-size: 12px; margin-top: 4px">消费次数: {{ row.consumption_count || 0 }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'" size="small">
              {{ row.status === 'active' ? '激活' : '冻结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="注册时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-dropdown trigger="click">
              <el-button type="primary" link size="small">
                操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleRecharge(row)">
                    充值
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleEdit(row)">
                    编辑
                  </el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'active'" @click="handleToggleStatus(row, 'frozen')">
                    冻结
                  </el-dropdown-item>
                  <el-dropdown-item v-else @click="handleToggleStatus(row, 'active')">
                    激活
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleView(row)">
                    查看详情
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogType === 'add' ? '添加会员' : '编辑会员'" 
      width="500px"
    >
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="100px"
      >
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio label="male">男</el-radio>
            <el-radio label="female">女</el-radio>
            <el-radio label="other">保密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="等级" prop="level">
          <el-select v-model="form.level" placeholder="请选择会员等级" style="width: 100%">
            <el-option label="普通会员" value="普通会员" />
            <el-option label="黄金会员" value="黄金会员" />
            <el-option label="钻石会员" value="钻石会员" />
          </el-select>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
            v-model="form.birthday"
            type="date"
            placeholder="请选择生日"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="请输入备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rechargeDialogVisible" title="会员充值" width="400px">
      <el-form :model="rechargeForm" :rules="rechargeRules" ref="rechargeFormRef" label-width="80px">
        <el-form-item label="当前余额">
          <div style="font-size: 18px; font-weight: bold; color: #67C23A">
            ¥{{ currentMember?.balance?.toFixed(2) || '0.00' }}
          </div>
        </el-form-item>
        <el-form-item label="充值金额" prop="amount">
          <el-input-number 
            v-model="rechargeForm.amount" 
            :min="1" 
            :precision="2" 
            placeholder="请输入充值金额" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="赠送金额">
          <el-input-number 
            v-model="rechargeForm.gift_amount" 
            :min="0" 
            :precision="2" 
            placeholder="赠送金额" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="rechargeForm.notes" type="textarea" :rows="2" placeholder="请输入备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rechargeLoading" @click="handleRechargeSubmit">
          确认充值
        </el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="detailDialogVisible" 
      title="会员详情" 
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentMember">
        <el-descriptions-item label="姓名">{{ currentMember.name }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentMember.phone }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentMember.gender === 'male' ? '男' : currentMember.gender === 'female' ? '女' : '保密' }}</el-descriptions-item>
        <el-descriptions-item label="等级">
          <el-tag :type="currentMember.level === '钻石会员' ? 'danger' : currentMember.level === '黄金会员' ? 'warning' : 'info'">
            {{ currentMember.level }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账户余额">
          <span style="color: #67C23A; font-weight: bold">¥{{ currentMember.balance?.toFixed(2) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="积分">
          <span style="color: #409EFF; font-weight: bold">{{ currentMember.points }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="生日">{{ currentMember.birthday || '未设置' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentMember.status === 'active' ? 'success' : 'danger'">
            {{ currentMember.status === 'active' ? '激活' : '冻结' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ formatTime(currentMember.created_at) }}</el-descriptions-item>
        <el-descriptions-item label="最后更新">{{ formatTime(currentMember.updated_at) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentMember.notes || '无' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { memberApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const members = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const submitLoading = ref(false)
const formRef = ref(null)
const detailDialogVisible = ref(false)
const rechargeDialogVisible = ref(false)
const rechargeFormRef = ref(null)
const rechargeLoading = ref(false)
const currentMember = ref(null)

const searchForm = reactive({
  keyword: '',
  level: '',
  status: ''
})

const form = reactive({
  id: null,
  name: '',
  phone: '',
  gender: 'female',
  level: '普通会员',
  birthday: null,
  notes: ''
})

const rechargeForm = reactive({
  amount: 0,
  gift_amount: 0,
  notes: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  level: [{ required: true, message: '请选择会员等级', trigger: 'change' }]
}

const rechargeRules = {
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }]
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const fetchMembers = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.level) params.level = searchForm.level
    if (searchForm.status) params.status = searchForm.status
    
    const res = await memberApi.getAll(params)
    members.value = res.data
  } catch (error) {
    console.error('获取会员列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.level = ''
  searchForm.status = ''
  fetchMembers()
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  form.id = row.id
  form.name = row.name
  form.phone = row.phone
  form.gender = row.gender
  form.level = row.level
  form.birthday = row.birthday
  form.notes = row.notes
  dialogVisible.value = true
}

const handleRecharge = (row) => {
  currentMember.value = row
  rechargeForm.amount = 0
  rechargeForm.gift_amount = 0
  rechargeForm.notes = ''
  rechargeDialogVisible.value = true
}

const handleToggleStatus = async (row, status) => {
  try {
    await ElMessageBox.confirm(
      `确定要${status === 'active' ? '激活' : '冻结'}该会员吗？`,
      '提示',
      { type: 'warning' }
    )
    await memberApi.update(row.id, { status })
    ElMessage.success('操作成功')
    fetchMembers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleView = async (row) => {
  try {
    const res = await memberApi.getById(row.id)
    currentMember.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取会员详情失败:', error)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    if (dialogType.value === 'add') {
      await memberApi.create(form)
      ElMessage.success('添加成功')
    } else {
      await memberApi.update(form.id, form)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    fetchMembers()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleRechargeSubmit = async () => {
  const valid = await rechargeFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  rechargeLoading.value = true
  try {
    await memberApi.recharge(currentMember.value.id, {
      amount: rechargeForm.amount,
      gift_amount: rechargeForm.gift_amount,
      notes: rechargeForm.notes
    })
    ElMessage.success('充值成功')
    rechargeDialogVisible.value = false
    fetchMembers()
  } catch (error) {
    console.error('充值失败:', error)
  } finally {
    rechargeLoading.value = false
  }
}

onMounted(() => {
  fetchMembers()
})
</script>

<style scoped>
.members-page {
  width: 100%;
}
</style>
