import http from '@/utils/request'

export function getCurrentActivity() {
  return http.get('/activity/current')
}

export default {
  getCurrentActivity
}
