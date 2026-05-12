import http from '@/utils/request'

export function getOrderList(params) {
  return http.get('/admin/order/list', { params })
}

export function getOrderDetail(id) {
  return http.get(`/admin/order/detail/${id}`)
}

export function createOrder(data) {
  return http.post('/order/create', data)
}

export function cancelOrder(data) {
  return http.post(`/admin/order/cancel?id=${data.id}&reason=${data.reason || ''}`)
}

export function payOrder(data) {
  return http.post('/order/pay', data)
}

export function applyRefund(data) {
  return http.post(`/admin/order/refund?id=${data.id}&reason=${data.reason || ''}`)
}

export function updateOrderStatus(id, status) {
  return http.post(`/admin/order/updateStatus?id=${id}&status=${status}`)
}

export function getOrderStatistics(params) {
  return http.get('/admin/order/statistics', { params })
}

export function getReceipt(id) {
  return http.get(`/admin/order/receipt/${id}`)
}

export default {
  getOrderList,
  getOrderDetail,
  createOrder,
  cancelOrder,
  payOrder,
  applyRefund,
  updateOrderStatus,
  getOrderStatistics,
  getReceipt
}
