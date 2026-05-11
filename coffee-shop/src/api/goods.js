import http from '@/utils/request'

export function getCategories() {
  return http.get('/goods/categories')
}

export function getGoodsList(params) {
  return http.get('/goods/list', params)
}

export function getGoodsDetail(id) {
  return http.get(`/goods/detail/${id}`)
}

export function getHotGoods() {
  return http.get('/goods/hot')
}

export function getNewGoods() {
  return http.get('/goods/new')
}

export default {
  getCategories,
  getGoodsList,
  getGoodsDetail,
  getHotGoods,
  getNewGoods
}
