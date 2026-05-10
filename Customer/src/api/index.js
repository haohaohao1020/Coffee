import mockApi from '@/mock/mock'

const USE_MOCK = false

const api = {
	getStoreInfo() {
		if (USE_MOCK) return this._mockWrapper(mockApi.getStoreInfo())
		return this.$http.get('/store/info')
	},
	getCategories() {
		if (USE_MOCK) return this._mockWrapper(mockApi.getCategories())
		return this.$http.get('/goods/categories')
	},
	getGoodsList(params) {
		if (USE_MOCK) return this._mockWrapper(mockApi.getGoodsList(params))
		return this.$http.get('/goods/list', params)
	},
	getGoodsDetail(id) {
		if (USE_MOCK) return this._mockWrapper(mockApi.getGoodsDetail(id))
		return this.$http.get(`/goods/detail/${id}`)
	},
	getHotGoods() {
		if (USE_MOCK) return this._mockWrapper(mockApi.getHotGoods())
		return this.$http.get('/goods/hot')
	},
	getNewGoods() {
		if (USE_MOCK) return this._mockWrapper(mockApi.getNewGoods())
		return this.$http.get('/goods/new')
	},
	getCoupons(params) {
		if (USE_MOCK) return this._mockWrapper(mockApi.getCoupons(params))
		return this.$http.get('/coupon/list', params)
	},
	getAvailableCoupons(amount) {
		if (USE_MOCK) return this._mockWrapper(mockApi.getAvailableCoupons(amount))
		return this.$http.get('/coupon/available', { amount })
	},
	getOrders(params) {
		if (USE_MOCK) return this._mockWrapper(mockApi.getOrders(params))
		return this.$http.get('/order/list', params)
	},
	getOrderDetail(id) {
		if (USE_MOCK) return this._mockWrapper(mockApi.getOrderDetail(id))
		return this.$http.get(`/order/detail/${id}`)
	},
	createOrder(data) {
		if (USE_MOCK) return this._mockWrapper(mockApi.createOrder(data))
		return this.$http.post('/order/create', data)
	},
	cancelOrder(id) {
		if (USE_MOCK) return this._mockWrapper(mockApi.cancelOrder(id))
		return this.$http.post('/order/cancel', { id })
	},
	payOrder(id, method) {
		if (USE_MOCK) return this._mockWrapper(mockApi.payOrder(id, method))
		return this.$http.post('/order/pay', { id, method })
	},
	applyRefund(id, reason) {
		if (USE_MOCK) return this._mockWrapper(mockApi.applyRefund(id, reason))
		return this.$http.post('/order/refund', { id, reason })
	},
	login(phone, code) {
		if (USE_MOCK) return this._mockWrapper(mockApi.login(phone, code))
		return this.$http.post('/user/login', { phone, code })
	},
	getUserInfo() {
		if (USE_MOCK) return this._mockWrapper(mockApi.getUserInfo())
		return this.$http.get('/user/info')
	},
	logout() {
		if (USE_MOCK) return this._mockWrapper(mockApi.logout())
		return this.$http.post('/user/logout')
	},
	getActivity() {
		if (USE_MOCK) return this._mockWrapper(mockApi.getActivity())
		return this.$http.get('/activity/current')
	},
	sendCode(phone) {
		if (USE_MOCK) return this._mockWrapper(mockApi.sendCode(phone))
		return this.$http.post('/user/sendCode', { phone })
	},
	_mockWrapper(promise) {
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
}

export default api
