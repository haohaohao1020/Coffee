import http from '@/utils/request'

export function getStoreInfo() {
  return http.get('/admin/store/info')
}

export function saveStoreInfo(data) {
  return http.post('/admin/store/info/save', data)
}

export function getStoreConfig() {
  return http.get('/admin/store/config')
}

export function saveStoreConfig(data) {
  return http.post('/admin/store/config/save', data)
}

export function getBusinessHours() {
  return http.get('/admin/store/hours')
}

export function saveBusinessHours(data) {
  return http.post('/admin/store/hours/save', data)
}

export function getFees() {
  return http.get('/admin/store/fees')
}

export function saveFees(data) {
  return http.post('/admin/store/fees/save', data)
}

export function getAnnouncement() {
  return http.get('/admin/store/announcement')
}

export function saveAnnouncement(data) {
  return http.post('/admin/store/announcement/save', data)
}

export default {
  getStoreInfo,
  saveStoreInfo,
  getStoreConfig,
  saveStoreConfig,
  getBusinessHours,
  saveBusinessHours,
  getFees,
  saveFees,
  getAnnouncement,
  saveAnnouncement
}
