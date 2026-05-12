import http from '@/utils/request'

export function getCouponList(params) {
  return http.get('/admin/coupon/list', { params })
}

export function getCouponDetail(id) {
  return http.get(`/admin/coupon/detail/${id}`)
}

export function addCoupon(data) {
  return http.post('/admin/coupon/add', data)
}

export function updateCoupon(data) {
  return http.post('/admin/coupon/update', data)
}

export function deleteCoupon(id) {
  return http.post(`/admin/coupon/delete/${id}`)
}

export function toggleCoupon(id, status) {
  return http.post(`/admin/coupon/toggle/${id}?status=${status}`)
}

export function issueCoupon(couponId, userId, remark) {
  return http.post(`/admin/coupon/issue?couponId=${couponId}&userId=${userId}&remark=${remark || ''}`)
}

export function getCouponRecords(params) {
  return http.get('/admin/coupon/records', { params })
}

export function getAvailableCoupons(amount) {
  return http.get('/coupon/available', { amount })
}

export function calculateDiscount(couponId, amount) {
  return http.get('/coupon/calculate', { couponId, amount })
}

export default {
  getCouponList,
  getCouponDetail,
  addCoupon,
  updateCoupon,
  deleteCoupon,
  toggleCoupon,
  issueCoupon,
  getCouponRecords,
  getAvailableCoupons,
  calculateDiscount
}
