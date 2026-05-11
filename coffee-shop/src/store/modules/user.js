import { defineStore } from 'pinia'
import { storage } from '@/utils/storage'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: storage.getToken() || '',
    userInfo: storage.getUserInfo() || null,
    roles: ['admin']
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '管理员'
  },
  
  actions: {
    login(token, userInfo) {
      this.token = token
      this.userInfo = userInfo
      storage.setToken(token)
      storage.setUserInfo(userInfo)
    },
    
    logout() {
      this.token = ''
      this.userInfo = null
      storage.clear()
    },
    
    updateUserInfo(info) {
      this.userInfo = { ...this.userInfo, ...info }
      storage.setUserInfo(this.userInfo)
    }
  }
})
