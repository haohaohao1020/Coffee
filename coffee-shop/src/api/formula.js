import http from '@/utils/request'

export function getFormulaList(params) {
  return http.get('/admin/formula/list', { params })
}

export function getFormulaDetail(id) {
  return http.get(`/admin/formula/detail/${id}`)
}

export function addFormula(data) {
  return http.post('/admin/formula/add', data)
}

export function updateFormula(data) {
  return http.post('/admin/formula/update', data)
}

export function deleteFormula(id) {
  return http.post(`/admin/formula/delete/${id}`)
}

export function toggleFormulaStatus(id, status) {
  return http.post(`/admin/formula/status?${id}=${status}`)
}

export function getFormulaByGoods(goodsId) {
  return http.get(`/admin/formula/byGoods/${goodsId}`)
}

export function batchSaveFormula(goodsId, formulas) {
  return http.post(`/admin/formula/batchSave/${goodsId}`, formulas)
}

export default {
  getFormulaList,
  getFormulaDetail,
  addFormula,
  updateFormula,
  deleteFormula,
  toggleFormulaStatus,
  getFormulaByGoods,
  batchSaveFormula
}
