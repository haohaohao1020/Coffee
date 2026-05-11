import http from '@/utils/request'

export function getSalesTrend(params) {
  return http.get('/statistics/sales/trend', { params })
}

export function getSalesOverview(params) {
  return http.get('/statistics/sales/overview', { params })
}

export function getGoodsRanking(params) {
  return http.get('/statistics/goods/ranking', { params })
}

export function getCategorySales(params) {
  return http.get('/statistics/category/sales', { params })
}

export function getMemberStats(params) {
  return http.get('/statistics/member', { params })
}

export function getStockConsume(params) {
  return http.get('/statistics/stock/consume', { params })
}

export function exportData(type, params) {
  return http.get(`/statistics/export/${type}`, { params, responseType: 'blob' })
}

export default {
  getSalesTrend,
  getSalesOverview,
  getGoodsRanking,
  getCategorySales,
  getMemberStats,
  getStockConsume,
  exportData
}
