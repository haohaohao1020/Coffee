import http from '@/utils/request'

export function getStockList(params) {
  return http.get('/stock/list', { params })
}

export function getStockDetail(id) {
  return http.get(`/stock/detail/${id}`)
}

export function addStock(data) {
  return http.post('/stock/add', data)
}

export function updateStock(data) {
  return http.post('/stock/update', data)
}

export function deleteStock(id) {
  return http.post('/stock/delete', { id })
}

export function stockIn(data) {
  return http.post('/stock/in', data)
}

export function stockOut(data) {
  return http.post('/stock/out', data)
}

export function getStockRecord(params) {
  return http.get('/stock/record', { params })
}

export function getWarningList() {
  return http.get('/stock/warning')
}

export default {
  getStockList,
  getStockDetail,
  addStock,
  updateStock,
  deleteStock,
  stockIn,
  stockOut,
  getStockRecord,
  getWarningList
}
