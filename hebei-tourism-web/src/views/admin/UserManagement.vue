<template>
  <div class="user-management">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">用户管理</h2>
        <el-button v-if="isSuperAdmin" type="primary" @click="showAddDialog">新增用户</el-button>
      </div>
      <div class="search-bar">
        <el-select v-model="query.role" placeholder="角色" clearable style="width:120px" @change="loadData">
          <el-option label="游客" value="TOURIST" />
          <el-option label="商家" value="MERCHANT" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width:120px" @change="loadData">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索用户名/昵称" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="role" label="角色">
          <template #default="{ row }">{{ roleMap[row.role] }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="toggleStatus(row)" :active-text="'正常'" :inactive-text="'禁用'" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column v-if="isSuperAdmin" label="操作" min-width="150">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="showEditDialog(row)">修改</el-button>
            <el-button
              text
              type="danger"
              size="small"
              :disabled="row.username === 'admin'"
              @click="deleteUser(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改用户' : '新增用户'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="至少6位" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="游客" value="TOURIST" />
            <el-option label="商家" value="MERCHANT" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
            <el-option label="待审核" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, updateUserStatus, addManagedUser, updateManagedUser, deleteManagedUser } from '@/api/user'
import { formatDateTime } from '@/utils'
import { useUserStore } from '@/store'

const roleMap = { TOURIST: '游客', MERCHANT: '商家', ADMIN: '管理员' }
const list = ref([])
const total = ref(0)
const query = reactive({ role: '', status: null, keyword: '', pageNum: 1, pageSize: 10 })
const userStore = useUserStore()
const isSuperAdmin = computed(() => userStore.userInfo?.username === 'admin')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  phone: '',
  role: 'TOURIST',
  status: 1
})
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

onMounted(() => loadData())

async function loadData() {
  const res = await getUserList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, newStatus)
  ElMessage.success(newStatus ? '已启用' : '已禁用')
  loadData()
}

function resetForm() {
  form.id = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.phone = ''
  form.role = 'TOURIST'
  form.status = 1
}

function showAddDialog() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

function showEditDialog(row) {
  isEdit.value = true
  resetForm()
  form.id = row.id
  form.username = row.username
  form.nickname = row.nickname || ''
  form.phone = row.phone || ''
  form.role = row.role
  form.status = row.status
  dialogVisible.value = true
}

async function submitForm() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateManagedUser({
        id: form.id,
        nickname: form.nickname,
        phone: form.phone,
        role: form.role,
        status: form.status
      })
      ElMessage.success('修改成功')
    } else {
      await addManagedUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        phone: form.phone,
        role: form.role,
        status: form.status
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function deleteUser(row) {
  await ElMessageBox.confirm(`确认删除用户「${row.username}」吗？`, '删除确认', { type: 'warning' })
  await deleteManagedUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>
