<template>
  <div class="page-container">
    <div class="page-header">
      <h2>评标管理</h2>
      <el-button type="primary" @click="showAwardDialog">确定中标</el-button>
    </div>

    <el-form :inline="true" class="search-form">
      <el-form-item label="选择项目">
        <el-select v-model="selectedProjectId" placeholder="请选择项目" style="width: 300px" @change="handleProjectChange">
          <el-option
            v-for="project in projects"
            :key="project.id"
            :label="project.name"
            :value="project.id"
          />
        </el-select>
      </el-form-item>
    </el-form>

    <el-table v-if="selectedProjectId" :data="tenders" style="width: 100%" border>
      <el-table-column prop="id" label="投标ID" width="100" />
      <el-table-column prop="supplierId" label="供应商ID" width="100" />
      <el-table-column prop="tenderFile" label="投标文件" min-width="200" />
      <el-table-column prop="quotedPrice" label="报价" width="120">
        <template #default="scope">
          ¥{{ scope.row.quotedPrice }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="平均得分" width="100">
        <template #default="scope">
          {{ getAverageScore(scope.row.id) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 'TENDER_SUBMITTED'"
            size="small"
            type="primary"
            @click="showEvaluateDialog(scope.row)"
          >
            评分
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-divider />

    <h3>中标候选人排序（按综合得分从高到低）</h3>
    <el-table v-if="sortedTenders.length > 0" :data="sortedTenders" style="width: 100%" border>
      <el-table-column prop="id" label="投标ID" width="100" />
      <el-table-column prop="supplierId" label="供应商ID" width="100" />
      <el-table-column prop="quotedPrice" label="报价" width="120">
        <template #default="scope">
          ¥{{ scope.row.quotedPrice }}
        </template>
      </el-table-column>
      <el-table-column label="综合得分" width="100">
        <template #default="scope">
          {{ getAverageScore(scope.row.id) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="evaluateDialogVisible" title="评委评分" width="500px">
      <el-form :model="evaluateForm" label-width="100px">
        <el-form-item label="评委姓名" required>
          <el-input v-model="evaluateForm.judgeName" placeholder="请输入评委姓名" />
        </el-form-item>
        <el-form-item label="价格分" required>
          <el-slider v-model="evaluateForm.priceScore" :min="0" :max="100" :step="1" />
          <span style="margin-left: 20px; font-weight: bold;">{{ evaluateForm.priceScore }}</span>
        </el-form-item>
        <el-form-item label="技术分" required>
          <el-slider v-model="evaluateForm.techScore" :min="0" :max="100" :step="1" />
          <span style="margin-left: 20px; font-weight: bold;">{{ evaluateForm.techScore }}</span>
        </el-form-item>
        <el-form-item label="商务分" required>
          <el-slider v-model="evaluateForm.businessScore" :min="0" :max="100" :step="1" />
          <span style="margin-left: 20px; font-weight: bold;">{{ evaluateForm.businessScore }}</span>
        </el-form-item>
        <el-form-item label="综合得分">
          <el-tag type="primary" size="large">
            {{ calculateTotalScore() }}
          </el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEvaluate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="awardDialogVisible" title="确定中标" width="400px">
      <el-form :model="awardForm" label-width="100px">
        <el-form-item label="选择项目" required>
          <el-select v-model="awardForm.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option
              v-for="project in projects"
              :key="project.id"
              :label="project.name"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="awardDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAward">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { evaluationApi, awardApi, projectApi, tenderApi } from '../api'

const projects = ref([])
const tenders = ref([])
const sortedTenders = ref([])
const evaluations = ref([])
const selectedProjectId = ref(null)
const evaluateDialogVisible = ref(false)
const awardDialogVisible = ref(false)

const evaluateForm = reactive({
  tenderId: null,
  judgeName: '',
  priceScore: 80,
  techScore: 80,
  businessScore: 80
})

const awardForm = reactive({
  projectId: null
})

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

const calculateTotalScore = () => {
  if (selectedProjectId.value) {
    const project = projects.value.find(p => p.id === selectedProjectId.value)
    if (project && project.evaluationRule) {
      const rule = project.evaluationRule
      const weightedPrice = evaluateForm.priceScore * rule.priceWeight / 100
      const weightedTech = evaluateForm.techScore * rule.techWeight / 100
      const weightedBusiness = evaluateForm.businessScore * rule.businessWeight / 100
      return (weightedPrice + weightedTech + weightedBusiness).toFixed(2)
    }
  }
  return '-'
}

const getAverageScore = (tenderId) => {
  const tenderEvals = evaluations.value.filter(e => e.tenderId === tenderId)
  if (tenderEvals.length === 0) return '-'
  const total = tenderEvals.reduce((sum, e) => sum + parseFloat(e.totalScore || 0), 0)
  return (total / tenderEvals.length).toFixed(2)
}

const loadProjects = async () => {
  try {
    const res = await projectApi.getAll()
    if (res.success) {
      projects.value = res.data.filter(p => p.status === 'EVALUATION' || p.status === 'AWARDED')
    }
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

const handleProjectChange = async (projectId) => {
  try {
    const [tendersRes, sortedRes, evalsRes] = await Promise.all([
      tenderApi.getByProject(projectId),
      evaluationApi.getSortedTenders(projectId).catch(() => ({ data: [] })),
      evaluationApi.getByProject(projectId).catch(() => ({ data: [] }))
    ])

    if (tendersRes.success) {
      tenders.value = tendersRes.data
    }
    if (sortedRes.success) {
      sortedTenders.value = sortedRes.data
    }
    if (evalsRes.success) {
      evaluations.value = evalsRes.data
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const showEvaluateDialog = (row) => {
  evaluateForm.tenderId = row.id
  evaluateForm.judgeName = ''
  evaluateForm.priceScore = 80
  evaluateForm.techScore = 80
  evaluateForm.businessScore = 80
  evaluateDialogVisible.value = true
}

const handleEvaluate = async () => {
  if (!evaluateForm.judgeName) {
    ElMessage.warning('请输入评委姓名')
    return
  }
  try {
    const res = await evaluationApi.evaluate({
      tenderId: evaluateForm.tenderId,
      judgeName: evaluateForm.judgeName,
      priceScore: evaluateForm.priceScore,
      techScore: evaluateForm.techScore,
      businessScore: evaluateForm.businessScore
    })
    if (res.success) {
      ElMessage.success('评分完成')
      evaluateDialogVisible.value = false
      if (selectedProjectId.value) {
        handleProjectChange(selectedProjectId.value)
      }
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('评分失败')
  }
}

const showAwardDialog = () => {
  awardForm.projectId = selectedProjectId.value || null
  awardDialogVisible.value = true
}

const handleAward = async () => {
  if (!awardForm.projectId) {
    ElMessage.warning('请选择项目')
    return
  }
  try {
    await ElMessageBox.confirm('确定要确定中标结果吗？未中标供应商的保证金将自动退还。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await awardApi.award(awardForm.projectId)
    if (res.success) {
      ElMessage.success('中标结果已确定')
      awardDialogVisible.value = false
      loadProjects()
      if (selectedProjectId.value) {
        handleProjectChange(selectedProjectId.value)
      }
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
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

.search-form {
  margin-bottom: 20px;
}

h3 {
  margin-bottom: 15px;
}
</style>