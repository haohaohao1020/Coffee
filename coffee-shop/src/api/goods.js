import http from '@/utils/request'

export function getCategories() {
  return http.get('/admin/goods/category/list')
}

export function addCategory(data) {
  return http.post('/admin/goods/category/add', data)
}

export function updateCategory(data) {
  return http.post('/admin/goods/category/update', data)
}

export function deleteCategory(id) {
  return http.post(`/admin/goods/category/delete/${id}`)
}

export function getGoodsList(params) {
  return http.get('/admin/goods/list', { params })
}

export function getGoodsDetail(id) {
  return http.get(`/admin/goods/detail/${id}`)
}

export function addGoods(data) {
  return http.post('/admin/goods/add', data)
}

export function updateGoods(data) {
  return http.post('/admin/goods/update', data)
}

export function deleteGoods(id) {
  return http.post(`/admin/goods/delete/${id}`)
}

export function toggleGoods(id, status) {
  return http.post(`/admin/goods/toggle/${id}?status=${status}`)
}

export function getSpecList(goodsId) {
  return http.get('/admin/goods/spec/list', { params: { goodsId } })
}

export function saveSpec(goodsId, specs) {
  return http.post('/admin/goods/spec/save', specs, { params: { goodsId } })
}

export function deleteSpec(id) {
  return http.post(`/admin/goods/spec/delete/${id}`)
}

export function getToppingList(goodsId) {
  return http.get('/admin/goods/topping/list', { params: { goodsId } })
}

export function saveTopping(goodsId, toppings) {
  return http.post('/admin/goods/topping/save', toppings, { params: { goodsId } })
}

export function getHotGoods() {
  return http.get('/admin/dashboard/topGoods')
}

export function getNewGoods() {
  return http.get('/admin/goods/list', { params: { page: 1, size: 10 } })
}

export default {
  getCategories,
  addCategory,
  updateCategory,
  deleteCategory,
  getGoodsList,
  getGoodsDetail,
  addGoods,
  updateGoods,
  deleteGoods,
  toggleGoods,
  getSpecList,
  saveSpec,
  deleteSpec,
  getToppingList,
  saveTopping,
  getHotGoods,
  getNewGoods
}
