import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserInfo } from '@/api/user'
import { getUnreadCount } from '@/api/message'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const unreadCount = ref(0)

  const isLogin = computed(() => !!token.value)
  const role = computed(() => userInfo.value.role || '')
  const nickname = computed(() => userInfo.value.nickname || userInfo.value.username || '')

  function setToken(t) {
    token.value = t
    localStorage.setItem('token', t)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  async function fetchUserInfo() {
    try {
      const res = await getUserInfo()
      setUserInfo(res.data)
      return res.data
    } catch (e) {
      return null
    }
  }

  async function fetchUnreadCount() {
    try {
      const res = await getUnreadCount()
      unreadCount.value = res.data || 0
    } catch (e) {
      // ignore
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    unreadCount.value = 0
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token, userInfo, unreadCount,
    isLogin, role, nickname,
    setToken, setUserInfo, fetchUserInfo, fetchUnreadCount, logout
  }
})
