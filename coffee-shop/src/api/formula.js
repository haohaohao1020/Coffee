import http from '@/utils/request'

export function getFormulaList(params) {
  return http.get('/formula/list', { params })
}

export function getFormulaDetail(id) {
  return http.get(`/formula/detail/${id}`)
}

export function addFormula(data) {
  return http.post('/formula/add', data)
}

export function updateFormula(data) {
  return http.post('/formula/update', data)
}

export function deleteFormula(id) {
  return http.post('/formula/delete', { id })
}

export function toggleFormulaStatus(id, status) {
  return http.post('/formula/status', { id, status })
}

export function getFormulaByGoods(goodsId) {
  return http.get(`/formula/goods/${goodsId}`)
}

export default {
  getFormulaList,
  getFormulaDetail,
  addFormula,
  updateFormula,
  deleteFormula,
  toggleFormulaStatus,
  getFormulaByGoods
}
