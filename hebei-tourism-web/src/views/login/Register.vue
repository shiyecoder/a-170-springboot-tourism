<template>
  <div class="register-page">
    <div class="login-bg">
      <div class="bg-overlay"></div>
    </div>
    <div class="register-container">
      <div class="register-card">
        <div class="register-header">
          <el-icon :size="36" color="#1a5276"><Location /></el-icon>
          <h1>用户注册</h1>
          <p class="subtitle">河北省文旅服务平台</p>
        </div>

        <el-tabs v-model="activeTab" class="role-tabs">
          <el-tab-pane label="游客注册" name="TOURIST" />
          <el-tab-pane label="商家入驻" name="MERCHANT" />
        </el-tabs>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPwd">
            <el-input v-model="form.confirmPwd" type="password" placeholder="请再次输入密码" show-password />
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>

          <!-- 商家额外字段 -->
          <template v-if="activeTab === 'MERCHANT'">
            <el-form-item label="店铺名称" prop="shopName">
              <el-input v-model="form.shopName" placeholder="请输入店铺名称" />
            </el-form-item>
            <el-form-item label="经营类型" prop="businessType">
              <el-select v-model="form.businessType" placeholder="请选择" style="width:100%">
                <el-option label="景点" value="SCENIC" />
                <el-option label="住宿" value="HOTEL" />
                <el-option label="餐饮" value="RESTAURANT" />
              </el-select>
            </el-form-item>
          </template>

          <el-form-item>
            <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">
              {{ activeTab === 'MERCHANT' ? '提交入驻申请' : '立即注册' }}
            </el-button>
          </el-form-item>
          <div class="register-footer">
            <router-link to="/login">已有账号？返回登录</router-link>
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
import { register } from '@/api/user'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const activeTab = ref('TOURIST')

const form = reactive({
  username: '', password: '', confirmPwd: '', nickname: '', phone: '',
  shopName: '', businessType: ''
})

const validateConfirmPwd = (rule, value, callback) => {
  if (value !== form.password) callback(new Error('两次输入密码不一致'))
  else callback()
}

const rules = reactive({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' },
             { min: 3, max: 20, message: '长度3-20个字符', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' },
             { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPwd: [{ required: true, message: '请确认密码', trigger: 'blur' },
               { validator: validateConfirmPwd, trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  businessType: [{ required: true, message: '请选择经营类型', trigger: 'change' }]
})

async function handleRegister() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = {
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      phone: form.phone,
      role: activeTab.value,
      shopName: form.shopName,
      businessType: form.businessType
    }
    await register(data)
    ElMessage.success(activeTab.value === 'MERCHANT' ? '入驻申请已提交，请等待审核' : '注册成功')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 40px 0;
}
.login-bg {
  position: fixed;
  inset: 0;
  background: linear-gradient(135deg, #0c2340 0%, #1a5276 40%, #2980b9 100%);
  z-index: 0;
}
.bg-overlay {
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.03'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}
.register-container {
  position: relative;
  z-index: 1;
}
.register-card {
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 40px 40px 32px;
  width: 460px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}
.register-header {
  text-align: center;
  margin-bottom: 16px;
}
.register-header h1 {
  font-size: 22px;
  color: #1a5276;
  margin-top: 8px;
}
.subtitle {
  color: #909399;
  font-size: 13px;
  margin-top: 2px;
}
.role-tabs { margin-bottom: 8px; }
.register-btn {
  width: 100%;
  font-size: 15px;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #1a5276, #2980b9);
  border: none;
}
.register-btn:hover {
  background: linear-gradient(135deg, #2980b9, #5dade2);
}
.register-footer {
  text-align: center;
  font-size: 13px;
}
.register-footer a { color: #2980b9; }
</style>
