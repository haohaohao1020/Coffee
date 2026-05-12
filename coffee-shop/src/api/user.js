import http from '@/utils/request'

export function login(data) {
  return http.post('/admin/employee/login', data)
}

export function sendCode(phone) {
  return http.post('/user/sendCode', { phone })
}

export function getUserInfo() {
  return http.get('/admin/employee/info')
}

export function getMenus() {
  return http.get('/admin/employee/menus')
}

export function logout() {
  return http.post('/admin/employee/logout')
}

export default {
  login,
  sendCode,
  getUserInfo,
  getMenus,
  logout
}
