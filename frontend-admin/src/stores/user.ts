import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, getUserInfo, logout } from '@/api/auth'
import type { UserInfo, LoginParams } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  // 登录
  async function doLogin(params: LoginParams) {
    const res = await login(params)
    token.value = res.accessToken
    localStorage.setItem('token', res.accessToken)
    return res
  }

  // 获取用户信息
  async function getUserInfoAction() {
    const res = await getUserInfo()
    userInfo.value = res
    return res
  }

  // 退出登录
  async function doLogout() {
    try {
      await logout()
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
    }
  }

  return {
    token,
    userInfo,
    login: doLogin,
    getUserInfo: getUserInfoAction,
    logout: doLogout
  }
})
