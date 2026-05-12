import http from '@/utils/request'

export function getDashboardStats() {
  return http.get('/admin/dashboard/stats')
}

export function getDashboardTrend() {
  return http.get('/admin/dashboard/trend')
}

export function getTopGoods() {
  return http.get('/admin/dashboard/topGoods')
}

export function getWarningList() {
  return http.get('/admin/dashboard/warning')
}

export function getCategoryStats() {
  return http.get('/admin/dashboard/categoryStats')
}

export function getSalesTrend(params) {
  return http.get('/admin/statistics/trend', { params })
}

export function getSalesOverview(params) {
  return http.get('/admin/statistics/sales', { params })
}

export function getGoodsRanking(params) {
  return http.get('/admin/statistics/goodsRank', { params })
}

export function getCategorySales(params) {
  return http.get('/admin/dashboard/categoryStats', { params })
}

export function getMemberStats(params) {
  return http.get('/admin/member/statistics', { params })
}

export function getMemberConsume(params) {
  return http.get('/admin/statistics/memberConsume', { params })
}

export function getStockConsume(params) {
  return http.get('/admin/statistics/materialConsume', { params })
}

export function exportData(type, params) {
  return http.get(`/admin/statistics/export/${type}`, { params, responseType: 'blob' })
}

export default {
  getDashboardStats,
  getDashboardTrend,
  getTopGoods,
  getWarningList,
  getCategoryStats,
  getSalesTrend,
  getSalesOverview,
  getGoodsRanking,
  getCategorySales,
  getMemberStats,
  getMemberConsume,
  getStockConsume,
  exportData
}
