import http from '@/utils/request'

export function getStoreInfo() {
  return http.get('/store/info')
}

export default {
  getStoreInfo
}
