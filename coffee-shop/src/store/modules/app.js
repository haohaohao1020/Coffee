import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: false,
    device: 'desktop'
  }),
  
  getters: {
    sidebarWidth: (state) => state.sidebarCollapsed ? '64px' : '200px'
  },
  
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    
    setCollapsed(value) {
      this.sidebarCollapsed = value
    }
  }
})
