<template>
  <div class="page-container">
    <div class="page-header">
      <h2>项目管理</h2>
      <el-button type="primary" @click="showCreateDialog">新建项目</el-button>
    </div>

    <el-table :data="projects" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="项目名称" width="200" />
      <el-table-column prop="description" label="项目描述" min-width="200" />
      <el-table-column prop="budgetAmount" label="预算金额" width="120">
        <template #default="scope">
          ¥{{ scope.row.budgetAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="registrationStartTime" label="报名开始时间" width="180" />
      <el-table-column prop="registrationEndTime" label="报名结束时间" width="180" />
      <el-table-column prop="tenderDeadline" label="投标截止时间" width="180" />
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button
            size="small"
            type="primary"
            @click="handleStartRegistration(scope.row)"
            :disabled="scope.row.status !== 'DRAFT'"
          >
            开始报名
          </el-button>
          <el-button
            size="small"
            type="primary"
            @click="handleStartTender(scope.row)"
            :disabled="scope.row.status !== 'REGISTRATION'"
          >
            开始投标
          </el-button>
          <el-button
            size="small"
            type="primary"
            @click="handleStartEvaluation(scope.row)"
            :disabled="scope.row.status !== 'TENDER'"
          >
            开始评标
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createDialogVisible" title="新建项目" width="600px">
      <el-form :model="createForm" label-width="120px">
        <el-form-item label="项目名称" required>
          <el-input v-model="createForm.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
        </el-form-item>
        <el-form-item label="预算金额" required>
          <el-input-number v-model="createForm.budgetAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="报名开始时间" required>
          <el-date-picker
            v-model="createForm.registrationStartTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="报名结束时间" required>
          <el-date-picker
            v-model="createForm.registrationEndTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="投标截止时间" required>
          <el-date-picker
            v-model="createForm.tenderDeadline"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="价格分权重">
          <el-input-number v-model="createForm.evaluationRule.priceWeight" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="技术分权重">
          <el-input-number v-model="createForm.evaluationRule.techWeight" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="商务分权重">
          <el-input-number v-model="createForm.evaluationRule.businessWeight" :min="0" :max="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialogVisible" title="编辑项目" width="600px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="项目名称" required>
          <el-input v-model="editForm.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" placeholder="请输入项目描述" />
        </el-form-item>
        <el-form-item label="预算金额" required>
          <el-input-number v-model="editForm.budgetAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="报名开始时间" required>
          <el-date-picker
            v-model="editForm.registrationStartTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="报名结束时间" required>
          <el-date-picker
            v-model="editForm.registrationEndTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="投标截止时间" required>
          <el-date-picker
            v-model="editForm.tenderDeadline"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { projectApi } from '../api'

const projects = ref([])
const createDialogVisible = ref(false)
const editDialogVisible = ref(false)

const createForm = reactive({
  name: '',
  description: '',
  budgetAmount: 0,
  registrationStartTime: null,
  registrationEndTime: null,
  tenderDeadline: null,
  evaluationRule: {
    priceWeight: 60,
    techWeight: 25,
    businessWeight: 15
  }
})

const editForm = reactive({
  id: null,
  name: '',
  description: '',
  budgetAmount: 0,
  registrationStartTime: null,
  registrationEndTime: null,
  tenderDeadline: null
})

const getStatusType = (status) => {
  const statusMap = {
    DRAFT: 'info',
    REGISTRATION: 'primary',
    TENDER: 'warning',
    EVALUATION: 'danger',
    AWARDED: 'success',
    CONTRACT_SIGNED: 'success',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    DRAFT: '草稿',
    REGISTRATION: '报名中',
    TENDER: '投标中',
    EVALUATION: '评标中',
    AWARDED: '已中标',
    CONTRACT_SIGNED: '已签约',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return statusMap[status] || status
}

const loadProjects = async () => {
  try {
    const res = await projectApi.getAll()
    if (res.success) {
      projects.value = res.data
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

const showCreateDialog = () => {
  const now = new Date()
  const registrationEnd = new Date(now.getTime() + 2 * 24 * 60 * 60 * 1000)
  const tenderDeadline = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000)

  createForm.name = ''
  createForm.description = ''
  createForm.budgetAmount = 0
  createForm.registrationStartTime = now
  createForm.registrationEndTime = registrationEnd
  createForm.tenderDeadline = tenderDeadline
  createForm.evaluationRule = {
    priceWeight: 60,
    techWeight: 25,
    businessWeight: 15
  }
  createDialogVisible.value = true
}

const handleCreate = async () => {
  if (!createForm.name || !createForm.budgetAmount) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const res = await projectApi.create(createForm)
    if (res.success) {
      ElMessage.success('项目创建成功')
      createDialogVisible.value = false
      loadProjects()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('创建项目失败')
  }
}

const showEditDialog = (row) => {
  editForm.id = row.id
  editForm.name = row.name
  editForm.description = row.description
  editForm.budgetAmount = row.budgetAmount
  editForm.registrationStartTime = row.registrationStartTime
  editForm.registrationEndTime = row.registrationEndTime
  editForm.tenderDeadline = row.tenderDeadline
  editDialogVisible.value = true
}

const handleEdit = async () => {
  if (!editForm.name || !editForm.budgetAmount) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const res = await projectApi.update(editForm.id, editForm)
    if (res.success) {
      ElMessage.success('项目更新成功')
      editDialogVisible.value = false
      loadProjects()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('更新项目失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await projectApi.delete(row.id)
    if (res.success) {
      ElMessage.success('项目删除成功')
      loadProjects()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除项目失败')
    }
  }
}

const handleStartRegistration = async (row) => {
  try {
    const res = await projectApi.startRegistration(row.id)
    if (res.success) {
      ElMessage.success('已开始报名')
      loadProjects()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleStartTender = async (row) => {
  try {
    const res = await projectApi.startTender(row.id)
    if (res.success) {
      ElMessage.success('已开始投标')
      loadProjects()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleStartEvaluation = async (row) => {
  try {
    const res = await projectApi.startEvaluation(row.id)
    if (res.success) {
      ElMessage.success('已开始评标')
      loadProjects()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadProjects()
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
</style>