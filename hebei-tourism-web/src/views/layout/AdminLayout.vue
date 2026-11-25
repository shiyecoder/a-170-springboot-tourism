<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-logo">
        <el-icon :size="22"><Monitor /></el-icon>
        <span v-show="!isCollapse">后台管理系统</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        background-color="#1a5276"
        text-color="rgba(255,255,255,0.75)"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/merchants">
          <el-icon><Shop /></el-icon>
          <span>商家审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/scenic">
          <el-icon><Place /></el-icon>
          <span>景点管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/news">
          <el-icon><Document /></el-icon>
          <span>资讯管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reviews">
          <el-icon><ChatDotSquare /></el-icon>
          <span>评价审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/complaints">
          <el-icon><Warning /></el-icon>
          <span>投诉处理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/messages">
          <el-icon><Bell /></el-icon>
          <span>消息通知</span>
          <span v-if="userStore.unreadCount" class="menu-badge">
            {{ userStore.unreadCount > 99 ? '99+' : userStore.unreadCount }}
          </span>
        </el-menu-item>
        <el-menu-item index="/admin/profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </aside>
    <div class="main-area">
      <header class="top-bar">
        <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
          <Fold v-if="!isCollapse" /><Expand v-else />
        </el-icon>
        <div class="top-bar-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="getImageUrl(userStore.userInfo.avatar)">
                {{ userStore.nickname?.charAt(0) }}
              </el-avatar>
              <span>{{ userStore.nickname }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="home">游客端首页</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="content-area">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { getImageUrl } from '@/utils'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

onMounted(() => {
  userStore.fetchUserInfo()
  userStore.fetchUnreadCount()
})

function handleCommand(cmd) {
  if (cmd === 'profile') router.push('/admin/profile')
  else if (cmd === 'home') router.push('/home')
  else if (cmd === 'logout') { userStore.logout(); router.push('/login') }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
}
.sidebar {
  width: auto;
  background: #1a5276;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
}
.sidebar-logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.el-menu {
  border-right: none;
  flex: 1;
}
.menu-badge {
  margin-left: auto;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  border-radius: 9px;
  background: #f56c6c;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  line-height: 18px;
  text-align: center;
  box-sizing: border-box;
}
.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.top-bar {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}
.top-bar-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}
.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f0f2f5;
}
</style>
