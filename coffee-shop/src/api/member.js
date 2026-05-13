import http from '@/utils/request'

export function getMemberList(params) {
  return http.get('/admin/member/list', { params })
}

export function getMemberDetail(id) {
  return http.get(`/admin/member/detail/${id}`)
}

export function addMember(data) {
  return http.post('/admin/member/add', data)
}

export function updateMember(data) {
  return http.post('/admin/member/update', data)
}

export function rechargeMember(userId, amount, bonusAmount, remark) {
  let url = `/admin/member/recharge?userId=${userId}&amount=${amount}&remark=${remark || ''}`
  if (bonusAmount) {
    url += `&bonusAmount=${bonusAmount}`
  }
  return http.post(url)
}

export function adjustPoints(userId, points, remark) {
  return http.post(`/admin/member/adjustPoints?userId=${userId}&points=${points}&remark=${remark || ''}`)
}

export function getMemberOrders(userId, page, size) {
  return http.get(`/admin/member/orders/${userId}`, { params: { page, size } })
}

export function getMemberStatistics() {
  return http.get('/admin/member/statistics')
}

export function getMemberLevels() {
  return http.get('/admin/member/levels')
}

export default {
  getMemberList,
  getMemberDetail,
  addMember,
  updateMember,
  rechargeMember,
  adjustPoints,
  getMemberOrders,
  getMemberStatistics,
  getMemberLevels
}
