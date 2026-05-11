import http from '@/utils/request'

export function login(data) {
  return http.post('/user/login', data)
}

export function sendCode(phone) {
  return http.post('/user/sendCode', { phone })
}

export function getUserInfo() {
  return http.get('/user/info')
}

export function logout() {
  return http.post('/user/logout')
}

export default {
  login,
  sendCode,
  getUserInfo,
  logout
}
