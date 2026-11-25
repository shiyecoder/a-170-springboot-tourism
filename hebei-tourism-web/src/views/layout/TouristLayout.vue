<template>
  <div class="tourist-layout">
    <!-- 顶部导航 -->
    <header class="top-nav">
      <div class="nav-container">
        <div class="nav-left">
          <div class="logo" @click="$router.push('/home')">
            <el-icon :size="24"><Location /></el-icon>
            <span>河北文旅服务平台</span>
          </div>
          <nav class="nav-menu">
            <router-link to="/home" class="nav-item" :class="{ active: $route.path === '/home' }">首页</router-link>
            <router-link to="/scenic" class="nav-item" :class="{ active: $route.path.startsWith('/scenic') }">文旅资源</router-link>
            <router-link to="/news" class="nav-item" :class="{ active: $route.path.startsWith('/news') }">文旅资讯</router-link>
            <router-link to="/ai" class="nav-item" :class="{ active: $route.path === '/ai' }">AI助手</router-link>
          </nav>
        </div>
        <div class="nav-right">
          <template v-if="userStore.isLogin">
            <el-badge :value="userStore.unreadCount" :hidden="!userStore.unreadCount" :max="99">
              <el-icon :size="20" class="msg-icon" @click="$router.push('/my/messages')"><Bell /></el-icon>
            </el-badge>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="getImageUrl(userStore.userInfo.avatar)">
                  {{ userStore.nickname?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.nickname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="collections">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="plan">行程规划</el-dropdown-item>
                  <el-dropdown-item command="complaints">我的投诉</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>
    <!-- 内容区域 -->
    <main class="main-content">
      <router-view />
    </main>
    <!-- 底部 -->
    <footer class="footer">
      <p>© 2026 河北省文旅服务平台 · 基于SpringBoot+Vue与AIGC技术</p>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { getImageUrl } from '@/utils'

const router = useRouter()
const userStore = useUserStore()

onMounted(() => {
  if (userStore.isLogin) {
    userStore.fetchUserInfo()
    userStore.fetchUnreadCount()
  }
})

function handleCommand(cmd) {
  switch (cmd) {
    case 'profile': router.push('/my/profile'); break
    case 'orders': router.push('/my/orders'); break
    case 'collections': router.push('/my/collections'); break
    case 'plan': router.push('/my/plan'); break
    case 'complaints': router.push('/my/complaints'); break
    case 'logout':
      userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.tourist-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.top-nav {
  background: linear-gradient(135deg, #1a5276, #2980b9);
  box-shadow: 0 2px 12px rgba(0,0,0,0.15);
  position: sticky;
  top: 0;
  z-index: 100;
}
.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.nav-left {
  display: flex;
  align-items: center;
  gap: 40px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
}
.nav-menu {
  display: flex;
  gap: 8px;
}
.nav-item {
  color: rgba(255,255,255,0.85);
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 15px;
  transition: all 0.3s;
}
.nav-item:hover, .nav-item.active {
  color: #fff;
  background: rgba(255,255,255,0.15);
}
.nav-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.msg-icon {
  color: #fff;
  cursor: pointer;
  transition: transform 0.3s;
}
.msg-icon:hover { transform: scale(1.1); }
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.username {
  color: #fff;
  font-size: 14px;
}
.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 20px 24px;
}
.footer {
  background: #1a5276;
  color: rgba(255,255,255,0.7);
  text-align: center;
  padding: 20px;
  font-size: 13px;
}
</style>
