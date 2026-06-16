import { defineStore } from 'pinia'

const ADMIN_ROLES = ['PROVINCE_ADMIN', 'CITY_ADMIN', 'CAMPUS_MANAGER']

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null')
  }),
  getters: {
    role: (state) => state.user?.role || '',
    isAdmin: (state) => ADMIN_ROLES.includes(state.user?.role),
    // 管理端首页 / 成员端首页
    homePath: (state) => (ADMIN_ROLES.includes(state.user?.role) ? '/admin/dashboard' : '/member/profile')
  },
  actions: {
    setLogin(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
    },
    setUser(user) {
      this.user = user
      localStorage.setItem('user', JSON.stringify(user))
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})
