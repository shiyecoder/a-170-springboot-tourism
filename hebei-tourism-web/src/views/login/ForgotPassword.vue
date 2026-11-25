<template>
  <div class="forgot-page">
    <div class="login-bg"><div class="bg-overlay"></div></div>
    <div class="forgot-container">
      <div class="forgot-card">
        <div class="forgot-header">
          <el-icon :size="36" color="#1a5276"><Location /></el-icon>
          <h1>找回密码</h1>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入注册时的用户名" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入注册时的手机号" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="form.newPassword" type="password" placeholder="请输入新密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="handleReset">
              重置密码
            </el-button>
          </el-form-item>
          <div class="forgot-footer">
            <router-link to="/login">返回登录</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { resetPassword } from '@/api/user'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', phone: '', newPassword: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' },
                { min: 6, message: '密码至少6位', trigger: 'blur' }]
}

async function handleReset() {
  await formRef.value.validate()
  loading.value = true
  try {
    await resetPassword(form)
    ElMessage.success('密码重置成功')
    router.push('/login')
  } finally { loading.value = false }
}
</script>

<style scoped>
.forgot-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #0c2340, #1a5276, #2980b9);
}
.bg-overlay {
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none'%3E%3Cg fill='%23ffffff' fill-opacity='0.03'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}
.forgot-container { position: relative; z-index: 1; }
.forgot-card {
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 40px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}
.forgot-header { text-align: center; margin-bottom: 24px; }
.forgot-header h1 { font-size: 22px; color: #1a5276; margin-top: 8px; }
.submit-btn {
  width: 100%;
  background: linear-gradient(135deg, #1a5276, #2980b9);
  border: none;
}
.forgot-footer { text-align: center; font-size: 13px; }
.forgot-footer a { color: #2980b9; }
</style>
