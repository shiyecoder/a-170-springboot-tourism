<template>
  <div class="admin-profile">
    <div class="page-card">
      <h2 class="page-title">个人中心</h2>
      <el-form :model="form" label-width="100px" style="max-width:600px">
        <el-form-item label="头像">
          <ImageUpload v-model="form.avatar" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input :value="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="saveProfile">保存修改</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <h3 style="margin-bottom:16px">修改密码</h3>
      <el-form :model="pwdForm" label-width="100px" style="max-width:600px">
        <el-form-item label="旧密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" :loading="pwdSaving" @click="savePwd">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, changePassword } from '@/api/user'
import { useUserStore } from '@/store'
import ImageUpload from '@/components/ImageUpload.vue'

const userStore = useUserStore()
const saving = ref(false)
const pwdSaving = ref(false)
const form = reactive({ username: '', nickname: '', phone: '', avatar: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

onMounted(async () => {
  const res = await getUserInfo()
  Object.assign(form, res.data)
})

async function saveProfile() {
  saving.value = true
  try {
    await updateUserInfo(form)
    ElMessage.success('保存成功')
    userStore.fetchUserInfo()
  } finally { saving.value = false }
}

async function savePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) return ElMessage.warning('请填写完整')
  if (pwdForm.newPassword.length < 6) return ElMessage.warning('新密码至少6位')
  pwdSaving.value = true
  try {
    await changePassword(pwdForm)
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } finally { pwdSaving.value = false }
}
</script>
