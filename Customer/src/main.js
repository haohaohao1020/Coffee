import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import uviewPlus from 'uview-plus'
import utils from './utils/utils'
import http from './utils/request'
import api from './api/index'

export function createApp() {
  const app = createSSRApp(App)
  const pinia = createPinia()
  app.use(pinia)
  app.use(uviewPlus)
  app.config.globalProperties.$utils = utils
  app.config.globalProperties.$http = http
  app.config.globalProperties.$api = api
  return {
    app,
    pinia
  }
}
