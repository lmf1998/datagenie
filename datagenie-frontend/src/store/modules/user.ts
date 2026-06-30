import { defineStore } from 'pinia'
import { SessionStorageKey } from '@/utils/constant'
import { login as loginApi, logout as logoutApi } from '@/axios/api/auth'
import type { ILoginParams, IUserInfo, ILoginResult } from '@/types/auth'

export interface UserState {
  userInfo: IUserInfo | null
  token: string | null
  isLogin: boolean
  loading: boolean
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    userInfo: null,
    token: sessionStorage.getItem(SessionStorageKey.TOKEN) || null,
    isLogin: !!sessionStorage.getItem(SessionStorageKey.TOKEN),
    loading: false
  }),

  getters: {
    isAdmin: (state): boolean => {
      return state.userInfo?.roles.includes('admin') || false
    },
    userName: (state): string => {
      return state.userInfo?.displayName || '未登录'
    }
  },

  actions: {
    setToken(token: string | null): void {
      this.token = token
      this.isLogin = !!token
      if (token) {
        sessionStorage.setItem(SessionStorageKey.TOKEN, token)
      } else {
        sessionStorage.removeItem(SessionStorageKey.TOKEN)
      }
    },

    async login(params: ILoginParams): Promise<boolean> {
      this.loading = true
      try {
        const res = await loginApi(params)
        const data: ILoginResult = res.data.data
        this.setToken(data.token)
        this.userInfo = {
          id: data.userId,
          username: data.username,
          displayName: data.displayName,
          roles: data.roles
        }
        return true
      } catch (error) {
        console.error('登录失败：', error)
        this.setToken(null)
        this.userInfo = null
        return false
      } finally {
        this.loading = false
      }
    },

    async logout(): Promise<void> {
      this.loading = true
      try {
        await logoutApi()
      } catch (error) {
        console.error('登出失败：', error)
      } finally {
        this.setToken(null)
        this.userInfo = null
        this.loading = false
      }
    }
  }
})
