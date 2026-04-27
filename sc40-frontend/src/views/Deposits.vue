<template>
  <div class="page-container">
    <div class="page-header">
      <h2>保证金管理</h2>
      <el-button type="primary" @click="loadDeposits">刷新</el-button>
    </div>

    <el-table :data="deposits" style="width: 100%" border>
      <el-table-column prop="id" label="订单ID" width="100" />
      <el-table-column prop="projectId" label="项目ID" width="100" />
      <el-table-column prop="tenderId" label="投标ID" width="100" />
      <el-table-column prop="supplierId" label="供应商ID" width="100" />
      <el-table-column prop="amount" label="保证金金额" width="120">
        <template #default="scope">
          ¥{{ scope.row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column prop="payTime" label="缴纳时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.payTime">{{ scope.row.payTime }}</span>
          <span class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="refundTime" label="退还时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.refundTime">{{ scope.row.refundTime }}</span>
          <span class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="refundReason" label="退还原因" min-width="150">
        <template #default="scope">
          <span v-if="scope.row.refundReason">{{ scope.row.refundReason }}</span>
          <span class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 'PENDING'"
            size="small"
            type="primary"
            @click="handlePay(scope.row)"
          >
            缴纳
          </el-button>
          <el-button
            v-if="scope.row.status === 'PAID'"
            size="small"
            type="success"
            @click="showRefundDialog(scope.row)"
          >
            退还
          </el-button>
          <el-button
            v-if="scope.row.status === 'PAID'"
            size="small"
            type="danger"
            @click="handleForfeit(scope.row)"
          >
            没收
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="refundDialogVisible" title="退还保证金" width="400px">
      <el-form :model="refundForm" label-width="100px">
        <el-form-item label="退还原因">
          <el-input v-model="refundForm.reason" type="textarea" :rows="3" placeholder="请输入退还原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRefund">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { depositApi } from '../api'

const deposits = ref([])
const refundDialogVisible = ref(false)

const refundForm = reactive({
  depositId: null,
  reason: ''
})

const getStatusType = (status) => {
  const statusMap = {
    PENDING: 'warning',
    PAID: 'primary',
    REFUNDED: 'success',
    FORFEITED: 'danger'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    PENDING: '待缴纳',
    PAID: '已缴纳',
    REFUNDED: '已退还',
    FORFEITED: '已没收'
  }
  return statusMap[status] || status
}

const loadDeposits = async () => {
  try {
    const res = await depositApi.getAll()
    if (res.success) {
      deposits.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载保证金列表失败')
  }
}

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm('确定要缴纳该保证金吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await depositApi.pay(row.id)
    if (res.success) {
      ElMessage.success('保证金缴纳成功')
      loadDeposits()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const showRefundDialog = (row) => {
  refundForm.depositId = row.id
  refundForm.reason = ''
  refundDialogVisible.value = true
}

const handleRefund = async () => {
  try {
    const res = await depositApi.refund(refundForm.depositId, refundForm.reason || '保证金退还')
    if (res.success) {
      ElMessage.success('保证金退还成功')
      refundDialogVisible.value = false
      loadDeposits()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleForfeit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要没收该保证金吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await depositApi.forfeit(row.id)
    if (res.success) {
      ElMessage.success('保证金已没收')
      loadDeposits()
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
  loadDeposits()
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