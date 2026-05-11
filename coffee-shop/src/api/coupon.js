import http from '@/utils/request'

export function getCouponList(params) {
  return http.get('/coupon/list', params)
}

export function getAvailableCoupons(amount) {
  return http.get('/coupon/available', { amount })
}

export function calculateDiscount(couponId, amount) {
  return http.get('/coupon/calculate', { couponId, amount })
}

export default {
  getCouponList,
  getAvailableCoupons,
  calculateDiscount
}
