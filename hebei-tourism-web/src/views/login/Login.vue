<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="bg-overlay"></div>
    </div>
    <div class="login-container">
      <div class="login-card">
        <div class="login-header">
          <el-icon :size="36" color="#1a5276"><Location /></el-icon>
          <h1>河北省文旅服务平台</h1>
          <p class="subtitle">Hebei Tourism Service Platform</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" size="large" :loading="loading" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
          <div class="login-footer">
            <router-link to="/forgot">忘记密码？</router-link>
            <router-link to="/register">没有账号？立即注册</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login } from '@/api/user'
import { useUserStore } from '@/store'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login(form)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.user)
    ElMessage.success('登录成功')
    const role = res.data.user.role
    if (role === 'ADMIN') router.push('/admin/dashboard')
    else if (role === 'MERCHANT') router.push('/merchant/dashboard')
    else router.push('/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #0c2340 0%, #1a5276 40%, #2980b9 100%);
}
.bg-overlay {
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.03'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}
.login-container {
  position: relative;
  z-index: 1;
}
.login-card {
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 48px 40px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}
.login-header {
  text-align: center;
  margin-bottom: 32px;
}
.login-header h1 {
  font-size: 24px;
  color: #1a5276;
  margin-top: 12px;
  font-weight: 700;
}
.subtitle {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
  letter-spacing: 1px;
}
.login-btn {
  width: 100%;
  font-size: 16px;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #1a5276, #2980b9);
  border: none;
}
.login-btn:hover {
  background: linear-gradient(135deg, #2980b9, #5dade2);
}
.login-footer {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}
.login-footer a {
  color: #2980b9;
}
.login-footer a:hover {
  color: #1a5276;
}
</style>
