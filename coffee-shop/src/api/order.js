import http from '@/utils/request'

export function getOrderList(params) {
  return http.get('/order/list', params)
}

export function getOrderDetail(id) {
  return http.get(`/order/detail/${id}`)
}

export function createOrder(data) {
  return http.post('/order/create', data)
}

export function cancelOrder(data) {
  return http.post('/order/cancel', data)
}

export function payOrder(data) {
  return http.post('/order/pay', data)
}

export function applyRefund(data) {
  return http.post('/order/refund', data)
}

export default {
  getOrderList,
  getOrderDetail,
  createOrder,
  cancelOrder,
  payOrder,
  applyRefund
}
