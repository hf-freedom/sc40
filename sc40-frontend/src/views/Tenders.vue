<template>
  <div class="page-container">
    <div class="page-header">
      <h2>投标管理</h2>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="报名管理" name="registration">
        <div class="tab-description">
          <el-alert
            title="报名阶段说明"
            type="info"
            :closable="false"
            show-icon
          >
            <p>1. 项目状态为"报名中"时，供应商可以报名</p>
            <p>2. 报名成功后生成保证金缴纳单</p>
            <p>3. 供应商需在报名阶段完成保证金缴纳</p>
          </el-alert>
        </div>

        <el-form :inline="true" class="search-form">
          <el-form-item label="选择项目">
            <el-select v-model="registrationProjectId" placeholder="请选择报名中的项目" style="width: 300px" @change="loadRegistrationTenders">
              <el-option
                v-for="project in registrationProjects"
                :key="project.id"
                :label="project.name"
                :value="project.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="showRegisterDialog">供应商报名</el-button>
          </el-form-item>
        </el-form>

        <el-table v-if="registrationTenders.length > 0" :data="registrationTenders" style="width: 100%" border>
          <el-table-column prop="id" label="投标ID" width="100" />
          <el-table-column prop="supplierId" label="供应商ID" width="100" />
          <el-table-column prop="registrationTime" label="报名时间" width="180" />
          <el-table-column prop="depositOrderId" label="保证金订单ID" width="120" />
          <el-table-column label="保证金金额" width="120">
            <template #default="scope">
              ¥{{ getDepositAmount(scope.row.depositOrderId) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === 'REGISTERED'"
                size="small"
                type="primary"
                @click="handlePayDeposit(scope.row)"
              >
                缴纳保证金
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无报名记录" />
      </el-tab-pane>

      <el-tab-pane label="投标管理" name="tender">
        <div class="tab-description">
          <el-alert
            title="投标阶段说明"
            type="warning"
            :closable="false"
            show-icon
          >
            <p>1. 项目状态为"投标中"时，已缴纳保证金的供应商可以提交投标文件</p>
            <p>2. 未缴纳保证金不能提交投标文件</p>
            <p>3. 投标截止后不能再修改投标文件</p>
          </el-alert>
        </div>

        <el-form :inline="true" class="search-form">
          <el-form-item label="选择项目">
            <el-select v-model="tenderProjectId" placeholder="请选择投标中的项目" style="width: 300px" @change="loadTenderTenders">
              <el-option
                v-for="project in tenderProjects"
                :key="project.id"
                :label="project.name"
                :value="project.id"
              />
            </el-select>
          </el-form-item>
        </el-form>

        <el-table v-if="tenderTenders.length > 0" :data="tenderTenders" style="width: 100%" border>
          <el-table-column prop="id" label="投标ID" width="100" />
          <el-table-column prop="supplierId" label="供应商ID" width="100" />
          <el-table-column prop="tenderFile" label="投标文件" min-width="200">
            <template #default="scope">
              <span v-if="scope.row.tenderFile">{{ scope.row.tenderFile }}</span>
              <span v-else class="text-muted">未提交</span>
            </template>
          </el-table-column>
          <el-table-column prop="quotedPrice" label="报价" width="120">
            <template #default="scope">
              <span v-if="scope.row.quotedPrice">¥{{ scope.row.quotedPrice }}</span>
              <span v-else class="text-muted">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="250" fixed="right">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === 'DEPOSIT_PAID'"
                size="small"
                type="primary"
                @click="showSubmitDialog(scope.row)"
              >
                提交投标
              </el-button>
              <el-button
                v-if="scope.row.status === 'TENDER_SUBMITTED'"
                size="small"
                type="primary"
                @click="showUpdateDialog(scope.row)"
              >
                修改投标
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无投标记录" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="registerDialogVisible" title="供应商报名" width="500px">
      <el-form :model="registerForm" label-width="100px">
        <el-form-item label="选择项目" required>
          <el-select v-model="registerForm.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option
              v-for="project in registrationProjects"
              :key="project.id"
              :label="project.name"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择供应商" required>
          <el-select v-model="registerForm.supplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option
              v-for="supplier in availableSuppliers"
              :key="supplier.id"
              :label="`${supplier.name} (资质: ${supplier.qualification})`"
              :value="supplier.id"
              :disabled="supplier.blacklisted"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">确定报名</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="submitDialogVisible" title="提交投标文件" width="500px">
      <el-form :model="submitForm" label-width="100px">
        <el-form-item label="投标文件" required>
          <el-input v-model="submitForm.tenderFile" type="textarea" :rows="4" placeholder="请输入投标文件内容或文件路径" />
        </el-form-item>
        <el-form-item label="报价" required>
          <el-input-number v-model="submitForm.quotedPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="updateDialogVisible" title="修改投标文件" width="500px">
      <el-form :model="updateForm" label-width="100px">
        <el-form-item label="投标文件">
          <el-input v-model="updateForm.tenderFile" type="textarea" :rows="4" placeholder="请输入投标文件内容或文件路径" />
        </el-form-item>
        <el-form-item label="报价">
          <el-input-number v-model="updateForm.quotedPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="updateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate">确定修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { tenderApi, projectApi, supplierApi, depositApi } from '../api'

const activeTab = ref('registration')
const registrationProjectId = ref(null)
const tenderProjectId = ref(null)
const registrationTenders = ref([])
const tenderTenders = ref([])
const deposits = ref([])
const registerDialogVisible = ref(false)
const submitDialogVisible = ref(false)
const updateDialogVisible = ref(false)

const registerForm = reactive({
  projectId: null,
  supplierId: null
})

const submitForm = reactive({
  tenderId: null,
  tenderFile: '',
  quotedPrice: 0
})

const updateForm = reactive({
  tenderId: null,
  tenderFile: '',
  quotedPrice: 0
})

const registrationProjects = computed(() => {
  return projects.value.filter(p => p.status === 'REGISTRATION')
})

const tenderProjects = computed(() => {
  return projects.value.filter(p => p.status === 'TENDER')
})

const availableSuppliers = computed(() => {
  return suppliers.value
})

const projects = ref([])
const suppliers = ref([])

const getStatusType = (status) => {
  const statusMap = {
    REGISTERED: 'info',
    DEPOSIT_PAID: 'primary',
    TENDER_SUBMITTED: 'success',
    EVALUATED: 'warning',
    WON: 'success',
    LOST: 'danger',
    DISQUALIFIED: 'danger'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    REGISTERED: '已报名',
    DEPOSIT_PAID: '已缴保证金',
    TENDER_SUBMITTED: '已提交投标',
    EVALUATED: '已评标',
    WON: '已中标',
    LOST: '未中标',
    DISQUALIFIED: '已取消资格'
  }
  return statusMap[status] || status
}

const getDepositAmount = (depositOrderId) => {
  const deposit = deposits.value.find(d => d.id === depositOrderId)
  return deposit ? deposit.amount : '-'
}

const loadData = async () => {
  try {
    const [projectsRes, suppliersRes] = await Promise.all([
      projectApi.getAll(),
      supplierApi.getAll()
    ])

    if (projectsRes.success) {
      projects.value = projectsRes.data
    }
    if (suppliersRes.success) {
      suppliers.value = suppliersRes.data
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadRegistrationTenders = async () => {
  if (!registrationProjectId.value) {
    registrationTenders.value = []
    return
  }
  try {
    const [tendersRes, depositsRes] = await Promise.all([
      tenderApi.getByProject(registrationProjectId.value),
      depositApi.getByProject(registrationProjectId.value)
    ])

    if (tendersRes.success) {
      registrationTenders.value = tendersRes.data
    }
    if (depositsRes.success) {
      deposits.value = depositsRes.data
    }
  } catch (error) {
    ElMessage.error('加载报名记录失败')
  }
}

const loadTenderTenders = async () => {
  if (!tenderProjectId.value) {
    tenderTenders.value = []
    return
  }
  try {
    const res = await tenderApi.getByProject(tenderProjectId.value)
    if (res.success) {
      tenderTenders.value = res.data.filter(t => t.status === 'DEPOSIT_PAID' || t.status === 'TENDER_SUBMITTED')
    }
  } catch (error) {
    ElMessage.error('加载投标记录失败')
  }
}

const showRegisterDialog = () => {
  registerForm.projectId = registrationProjectId.value
  registerForm.supplierId = null
  registerDialogVisible.value = true
}

const handleRegister = async () => {
  if (!registerForm.projectId || !registerForm.supplierId) {
    ElMessage.warning('请选择项目和供应商')
    return
  }
  try {
    const res = await tenderApi.register(registerForm.projectId, registerForm.supplierId)
    if (res.success) {
      ElMessage.success('报名成功，请缴纳保证金')
      registerDialogVisible.value = false
      loadRegistrationTenders()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('报名失败')
  }
}

const handlePayDeposit = async (row) => {
  try {
    const deposit = deposits.value.find(d => d.id === row.depositOrderId)
    await ElMessageBox.confirm(
      `确定要缴纳保证金吗？金额: ¥${deposit?.amount || '未知'}`,
      '提示',
      {
        confirmButtonText: '确定缴纳',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await depositApi.pay(row.depositOrderId)
    if (res.success) {
      ElMessage.success('保证金缴纳成功')
      loadRegistrationTenders()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('缴纳保证金失败')
    }
  }
}

const showSubmitDialog = (row) => {
  submitForm.tenderId = row.id
  submitForm.tenderFile = ''
  submitForm.quotedPrice = 0
  submitDialogVisible.value = true
}

const handleSubmit = async () => {
  if (!submitForm.tenderFile || !submitForm.quotedPrice) {
    ElMessage.warning('请填写投标文件和报价')
    return
  }
  try {
    const res = await tenderApi.submit(submitForm.tenderId, submitForm.tenderFile, submitForm.quotedPrice)
    if (res.success) {
      ElMessage.success('投标文件提交成功')
      submitDialogVisible.value = false
      loadTenderTenders()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const showUpdateDialog = (row) => {
  updateForm.tenderId = row.id
  updateForm.tenderFile = row.tenderFile || ''
  updateForm.quotedPrice = row.quotedPrice || 0
  updateDialogVisible.value = true
}

const handleUpdate = async () => {
  try {
    const res = await tenderApi.update(updateForm.tenderId, updateForm.tenderFile, updateForm.quotedPrice)
    if (res.success) {
      ElMessage.success('投标文件修改成功')
      updateDialogVisible.value = false
      loadTenderTenders()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

watch(activeTab, (newVal) => {
  if (newVal === 'registration' && registrationProjects.value.length > 0) {
    registrationProjectId.value = registrationProjects.value[0].id
    loadRegistrationTenders()
  } else if (newVal === 'tender' && tenderProjects.value.length > 0) {
    tenderProjectId.value = tenderProjects.value[0].id
    loadTenderTenders()
  }
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 18px;
}

.tab-description {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 20px;
}

.text-muted {
  color: #909399;
}
</style>