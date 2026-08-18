import { defineStore } from 'pinia'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { login as apiLogin, getMe } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    info: null
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    role: (s) => s.info?.role,
    name: (s) => s.info?.name
  },
  actions: {
    async login(payload) {
      const data = await apiLogin(payload)
      this.setSession(data)
      return data
    },
    setSession(data) {
      this.token = data.token
      setToken(data.token)
      this.info = { role: data.role, tenantId: data.tenantId, name: data.name }
    },
    async fetchMe() {
      const info = await getMe()
      this.info = info
      return info
    },
    logout() {
      removeToken()
      this.token = ''
      this.info = null
    }
  }
})
