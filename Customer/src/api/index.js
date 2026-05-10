import http from '@/utils/request'
import mockApi from '@/mock/mock'

const USE_MOCK = false

const api = {
	getStoreInfo() {
		if (USE_MOCK) return mockWrapper(mockApi.getStoreInfo())
		return http.get('/store/info')
	},
	getCategories() {
		if (USE_MOCK) return mockWrapper(mockApi.getCategories())
		return http.get('/goods/categories')
	},
	getGoodsList(params) {
		if (USE_MOCK) return mockWrapper(mockApi.getGoodsList(params))
		return http.get('/goods/list', params)
	},
	getGoodsDetail(id) {
		if (USE_MOCK) return mockWrapper(mockApi.getGoodsDetail(id))
		return http.get(`/goods/detail/${id}`)
	},
	getHotGoods() {
		if (USE_MOCK) return mockWrapper(mockApi.getHotGoods())
		return http.get('/goods/hot')
	},
	getNewGoods() {
		if (USE_MOCK) return mockWrapper(mockApi.getNewGoods())
		return http.get('/goods/new')
	},
	getCoupons(params) {
		if (USE_MOCK) return mockWrapper(mockApi.getCoupons(params))
		return http.get('/coupon/list', params)
	},
	getAvailableCoupons(amount) {
		if (USE_MOCK) return mockWrapper(mockApi.getAvailableCoupons(amount))
		return http.get('/coupon/available', { amount })
	},
	getOrders(params) {
		if (USE_MOCK) return mockWrapper(mockApi.getOrders(params))
		return http.get('/order/list', params)
	},
	getOrderDetail(id) {
		if (USE_MOCK) return mockWrapper(mockApi.getOrderDetail(id))
		return http.get(`/order/detail/${id}`)
	},
	createOrder(data) {
		if (USE_MOCK) return mockWrapper(mockApi.createOrder(data))
		return http.post('/order/create', data)
	},
	cancelOrder(id) {
		if (USE_MOCK) return mockWrapper(mockApi.cancelOrder(id))
		return http.post('/order/cancel', { id })
	},
	payOrder(id, method) {
		if (USE_MOCK) return mockWrapper(mockApi.payOrder(id, method))
		return http.post('/order/pay', { id, method })
	},
	applyRefund(id, reason) {
		if (USE_MOCK) return mockWrapper(mockApi.applyRefund(id, reason))
		return http.post('/order/refund', { id, reason })
	},
	login(phone, code) {
		if (USE_MOCK) return mockWrapper(mockApi.login(phone, code))
		return http.post('/user/login', { phone, code })
	},
	getUserInfo() {
		if (USE_MOCK) return mockWrapper(mockApi.getUserInfo())
		return http.get('/user/info')
	},
	logout() {
		if (USE_MOCK) return mockWrapper(mockApi.logout())
		return http.post('/user/logout')
	},
	getActivity() {
		if (USE_MOCK) return mockWrapper(mockApi.getActivity())
		return http.get('/activity/current')
	},
	sendCode(phone) {
		if (USE_MOCK) return mockWrapper(mockApi.sendCode(phone))
		return http.post('/user/sendCode', { phone })
	}
}

function mockWrapper(promise) {
	return new Promise((resolve, reject) => {
		uni.showLoading({ title: '加载中...', mask: true })
		promise.then(res => {
			uni.hideLoading()
			if (res.code === 200) {
				resolve(res.data)
			} else {
				uni.showToast({ title: res.message || '请求失败', icon: 'none' })
				reject(res)
			}
		}).catch(err => {
			uni.hideLoading()
			uni.showToast({ title: '网络错误', icon: 'none' })
			reject(err)
		})
	})
}

export default api
