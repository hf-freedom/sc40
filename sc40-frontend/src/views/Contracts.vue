<template>
  <div class="page-container">
    <div class="page-header">
      <h2>合同管理</h2>
      <el-button type="primary" @click="showCreateDialog">创建合同</el-button>
    </div>

    <el-table :data="contracts" style="width: 100%" border>
      <el-table-column prop="id" label="合同ID" width="100" />
      <el-table-column prop="contractNo" label="合同编号" width="180" />
      <el-table-column prop="projectId" label="项目ID" width="100" />
      <el-table-column prop="supplierId" label="供应商ID" width="100" />
      <el-table-column prop="amount" label="合同金额" width="120">
        <template #default="scope">
          ¥{{ scope.row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="signDeadline" label="签署截止时间" width="180" />
      <el-table-column prop="signTime" label="签署时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.signTime">{{ scope.row.signTime }}</span>
          <span class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="拒签原因" min-width="150">
        <template #default="scope">
          <span v-if="scope.row.rejectReason">{{ scope.row.rejectReason }}</span>
          <span class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 'PENDING'"
            size="small"
            type="primary"
            @click="showSignDialog(scope.row)"
          >
            签署合同
          </el-button>
          <el-button
            v-if="scope.row.status === 'PENDING'"
            size="small"
            type="danger"
            @click="showRejectDialog(scope.row)"
          >
            拒签合同
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createDialogVisible" title="创建合同" width="400px">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="选择项目" required>
          <el-select v-model="createForm.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option
              v-for="project in awardedProjects"
              :key="project.id"
              :label="project.name"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="signDialogVisible" title="签署合同" width="500px">
      <el-form :model="signForm" label-width="100px">
        <el-form-item label="合同内容" required>
          <el-input v-model="signForm.content" type="textarea" :rows="6" placeholder="请输入合同内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="signDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSign">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialogVisible" title="拒签合同" width="400px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒签原因" required>
          <el-input v-model="rejectForm.reason" type="textarea" :rows="3" placeholder="请输入拒签原因" />
        </el-form-item>
        <el-form-item>
          <el-alert
            title="重要提示"
            type="warning"
            :closable="false"
            show-icon
          >
            拒签合同后，中标供应商的保证金将被没收，并被加入黑名单！
          </el-alert>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject">确定拒签</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { contractApi, projectApi } from '../api'

const contracts = ref([])
const awardedProjects = ref([])
const createDialogVisible = ref(false)
const signDialogVisible = ref(false)
const rejectDialogVisible = ref(false)

const createForm = reactive({
  projectId: null
})

const signForm = reactive({
  contractId: null,
  content: ''
})

const rejectForm = reactive({
  contractId: null,
  reason: ''
})

const getStatusType = (status) => {
  const statusMap = {
    PENDING: 'warning',
    SIGNED: 'success',
    REJECTED: 'danger',
    EXPIRED: 'info'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    PENDING: '待签署',
    SIGNED: '已签署',
    REJECTED: '已拒签',
    EXPIRED: '已过期'
  }
  return statusMap[status] || status
}

const loadData = async () => {
  try {
    const [projectsRes] = await Promise.all([
      projectApi.getAll()
    ])

    if (projectsRes.success) {
      awardedProjects.value = projectsRes.data.filter(p => p.status === 'AWARDED')
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadContracts = async () => {
  try {
    const res = await contractApi.getAll()
    if (res.success) {
      contracts.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载合同列表失败')
  }
}

const showCreateDialog = () => {
  createForm.projectId = null
  createDialogVisible.value = true
}

const handleCreate = async () => {
  if (!createForm.projectId) {
    ElMessage.warning('请选择项目')
    return
  }
  try {
    const res = await contractApi.create(createForm.projectId)
    if (res.success) {
      ElMessage.success('合同创建成功')
      createDialogVisible.value = false
      loadContracts()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('创建合同失败')
  }
}

const showSignDialog = (row) => {
  signForm.contractId = row.id
  signForm.content = ''
  signDialogVisible.value = true
}

const handleSign = async () => {
  if (!signForm.content) {
    ElMessage.warning('请输入合同内容')
    return
  }
  try {
    const res = await contractApi.sign(signForm.contractId, signForm.content)
    if (res.success) {
      ElMessage.success('合同签署成功，项目状态已更新为已签约')
      signDialogVisible.value = false
      loadContracts()
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('签署合同失败')
  }
}

const showRejectDialog = (row) => {
  rejectForm.contractId = row.id
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

const handleReject = async () => {
  if (!rejectForm.reason) {
    ElMessage.warning('请输入拒签原因')
    return
  }
  try {
    await ElMessageBox.confirm(
      '确定要拒签该合同吗？拒签后，中标供应商的保证金将被没收，并被加入黑名单！',
      '重要提示',
      {
        confirmButtonText: '确定拒签',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await contractApi.reject(rejectForm.contractId, rejectForm.reason)
    if (res.success) {
      ElMessage.success('合同已拒签，供应商保证金已没收并加入黑名单')
      rejectDialogVisible.value = false
      loadContracts()
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('拒签合同失败')
    }
  }
}

onMounted(() => {
  loadData()
  loadContracts()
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

.text-muted {
  color: #909399;
}
</style>