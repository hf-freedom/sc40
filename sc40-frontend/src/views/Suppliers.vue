<template>
  <div class="page-container">
    <div class="page-header">
      <h2>供应商管理</h2>
      <el-button type="primary" @click="showCreateDialog">新建供应商</el-button>
    </div>

    <el-table :data="suppliers" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="供应商名称" width="200" />
      <el-table-column prop="creditCode" label="统一社会信用代码" width="180" />
      <el-table-column prop="contactPerson" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column prop="address" label="地址" min-width="200" />
      <el-table-column prop="qualification" label="资质等级" width="100">
        <template #default="scope">
          <el-tag>{{ scope.row.qualification }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="blacklisted" label="黑名单状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.blacklisted ? 'danger' : 'success'">
            {{ scope.row.blacklisted ? '已拉黑' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="depositAccountBalance" label="保证金账户余额" width="150">
        <template #default="scope">
          ¥{{ scope.row.depositAccountBalance }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="primary" @click="showTopupDialog(scope.row)">充值</el-button>
          <el-button
            v-if="!scope.row.blacklisted"
            size="small"
            type="danger"
            @click="showBlacklistDialog(scope.row)"
          >
            拉黑
          </el-button>
          <el-button
            v-else
            size="small"
            type="success"
            @click="handleRemoveFromBlacklist(scope.row)"
          >
            移出黑名单
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createDialogVisible" title="新建供应商" width="500px">
      <el-form :model="createForm" label-width="120px">
        <el-form-item label="供应商名称" required>
          <el-input v-model="createForm.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="统一社会信用代码" required>
          <el-input v-model="createForm.creditCode" placeholder="请输入统一社会信用代码" />
        </el-form-item>
        <el-form-item label="联系人" required>
          <el-input v-model="createForm.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="createForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="createForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="资质等级" required>
          <el-select v-model="createForm.qualification" placeholder="请选择资质等级" style="width: 100%">
            <el-option label="A级" value="A" />
            <el-option label="AA级" value="AA" />
            <el-option label="AAA级" value="AAA" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialogVisible" title="编辑供应商" width="500px">
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="供应商名称" required>
          <el-input v-model="editForm.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="统一社会信用代码" required>
          <el-input v-model="editForm.creditCode" placeholder="请输入统一社会信用代码" />
        </el-form-item>
        <el-form-item label="联系人" required>
          <el-input v-model="editForm.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="editForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="editForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="资质等级" required>
          <el-select v-model="editForm.qualification" placeholder="请选择资质等级" style="width: 100%">
            <el-option label="A级" value="A" />
            <el-option label="AA级" value="AA" />
            <el-option label="AAA级" value="AAA" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEdit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="topupDialogVisible" title="保证金充值" width="400px">
      <el-form :model="topupForm" label-width="100px">
        <el-form-item label="充值金额" required>
          <el-input-number v-model="topupForm.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="topupDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTopup">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="blacklistDialogVisible" title="加入黑名单" width="400px">
      <el-form :model="blacklistForm" label-width="100px">
        <el-form-item label="拉黑原因" required>
          <el-input v-model="blacklistForm.reason" type="textarea" :rows="3" placeholder="请输入拉黑原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="blacklistDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddToBlacklist">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { supplierApi } from '../api'

const suppliers = ref([])
const createDialogVisible = ref(false)
const editDialogVisible = ref(false)
const topupDialogVisible = ref(false)
const blacklistDialogVisible = ref(false)

const createForm = reactive({
  name: '',
  creditCode: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  qualification: ''
})

const editForm = reactive({
  id: null,
  name: '',
  creditCode: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  qualification: ''
})

const topupForm = reactive({
  supplierId: null,
  amount: 0
})

const blacklistForm = reactive({
  supplierId: null,
  reason: ''
})

const loadSuppliers = async () => {
  try {
    const res = await supplierApi.getAll()
    if (res.success) {
      suppliers.value = res.data
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('加载供应商列表失败')
  }
}

const showCreateDialog = () => {
  createForm.name = ''
  createForm.creditCode = ''
  createForm.contactPerson = ''
  createForm.contactPhone = ''
  createForm.address = ''
  createForm.qualification = ''
  createDialogVisible.value = true
}

const handleCreate = async () => {
  if (!createForm.name || !createForm.creditCode || !createForm.contactPerson || !createForm.contactPhone || !createForm.qualification) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const res = await supplierApi.create(createForm)
    if (res.success) {
      ElMessage.success('供应商创建成功')
      createDialogVisible.value = false
      loadSuppliers()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('创建供应商失败')
  }
}

const showEditDialog = (row) => {
  editForm.id = row.id
  editForm.name = row.name
  editForm.creditCode = row.creditCode
  editForm.contactPerson = row.contactPerson
  editForm.contactPhone = row.contactPhone
  editForm.address = row.address
  editForm.qualification = row.qualification
  editDialogVisible.value = true
}

const handleEdit = async () => {
  if (!editForm.name || !editForm.creditCode || !editForm.contactPerson || !editForm.contactPhone || !editForm.qualification) {
    ElMessage.warning('请填写必填项')
    return
  }
  try {
    const res = await supplierApi.update(editForm.id, editForm)
    if (res.success) {
      ElMessage.success('供应商更新成功')
      editDialogVisible.value = false
      loadSuppliers()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('更新供应商失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该供应商吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await supplierApi.delete(row.id)
    if (res.success) {
      ElMessage.success('供应商删除成功')
      loadSuppliers()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除供应商失败')
    }
  }
}

const showTopupDialog = (row) => {
  topupForm.supplierId = row.id
  topupForm.amount = 0
  topupDialogVisible.value = true
}

const handleTopup = async () => {
  if (topupForm.amount <= 0) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }
  try {
    const res = await supplierApi.topup(topupForm.supplierId, topupForm.amount)
    if (res.success) {
      ElMessage.success('充值成功')
      topupDialogVisible.value = false
      loadSuppliers()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('充值失败')
  }
}

const showBlacklistDialog = (row) => {
  blacklistForm.supplierId = row.id
  blacklistForm.reason = ''
  blacklistDialogVisible.value = true
}

const handleAddToBlacklist = async () => {
  if (!blacklistForm.reason) {
    ElMessage.warning('请输入拉黑原因')
    return
  }
  try {
    const res = await supplierApi.addToBlacklist(blacklistForm.supplierId, blacklistForm.reason)
    if (res.success) {
      ElMessage.success('已加入黑名单')
      blacklistDialogVisible.value = false
      loadSuppliers()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleRemoveFromBlacklist = async (row) => {
  try {
    await ElMessageBox.confirm('确定要将该供应商移出黑名单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await supplierApi.removeFromBlacklist(row.id)
    if (res.success) {
      ElMessage.success('已移出黑名单')
      loadSuppliers()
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
  loadSuppliers()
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