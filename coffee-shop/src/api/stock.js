import http from '@/utils/request'

export function getStockCategories() {
  return http.get('/admin/stock/category/list')
}

export function getStockList(params) {
  return http.get('/admin/stock/list', { params })
}

export function getStockDetail(id) {
  return http.get(`/admin/stock/detail/${id}`)
}

export function addStock(data) {
  return http.post('/admin/stock/add', data)
}

export function updateStock(data) {
  return http.post('/admin/stock/update', data)
}

export function deleteStock(id) {
  return http.post(`/admin/stock/delete/${id}`)
}

export function stockIn(data) {
  return http.post('/admin/stock/in', null, { params: data })
}

export function stockOut(data) {
  return http.post('/admin/stock/out', null, { params: data })
}

export function stockLoss(data) {
  return http.post('/admin/stock/loss', null, { params: data })
}

export function stockCheck(data) {
  return http.post('/admin/stock/check', null, { params: data })
}

export function getStockRecord(params) {
  return http.get('/admin/stock/records', { params })
}

export function getWarningList() {
  return http.get('/admin/stock/warning')
}

export function setWarning(materialId, safetyStock) {
  return http.post(`/admin/stock/warning/setting?materialId=${materialId}&safetyStock=${safetyStock}`)
}

export default {
  getStockCategories,
  getStockList,
  getStockDetail,
  addStock,
  updateStock,
  deleteStock,
  stockIn,
  stockOut,
  stockLoss,
  stockCheck,
  getStockRecord,
  getWarningList,
  setWarning
}
