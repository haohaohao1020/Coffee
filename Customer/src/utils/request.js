const BASE_URL = 'http://localhost:8080'

const handleResponse = (response) => {
	const { statusCode, data } = response
	if (statusCode === 200) {
		if (data && data.code !== undefined) {
			if (data.code === 200) {
				return data.data
			} else if (data.code === 401) {
				uni.removeStorageSync('token')
				uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
				setTimeout(() => {
					uni.navigateTo({ url: '/pages/mine/login' })
				}, 1000)
				return Promise.reject(data)
			} else {
				uni.showToast({ title: data.message || '请求失败', icon: 'none' })
				return Promise.reject(data)
			}
		}
		return data
	} else {
		uni.showToast({ title: `网络错误(${statusCode})`, icon: 'none' })
		return Promise.reject(response)
	}
}

const request = (options = {}) => {
	const { url, method = 'GET', data = {}, header = {}, showLoading = true } = options
	
	if (showLoading) {
		uni.showLoading({ title: '加载中...', mask: true })
	}
	
	const token = uni.getStorageSync('token')
	const requestHeader = {
		'Content-Type': 'application/json',
		...header
	}
	if (token) {
		requestHeader['Authorization'] = `Bearer ${token}`
	}
	
	return new Promise((resolve, reject) => {
		uni.request({
			url: BASE_URL + url,
			method,
			data,
			header: requestHeader,
			success: (res) => {
				if (showLoading) uni.hideLoading()
				try {
					const result = handleResponse(res)
					resolve(result)
				} catch (e) {
					reject(e)
				}
			},
			fail: (err) => {
				if (showLoading) uni.hideLoading()
				uni.showToast({ title: '网络连接失败', icon: 'none' })
				reject(err)
			}
		})
	})
}

export const http = {
	get(url, data = {}, options = {}) {
		return request({ url, method: 'GET', data, ...options })
	},
	post(url, data = {}, options = {}) {
		return request({ url, method: 'POST', data, ...options })
	},
	put(url, data = {}, options = {}) {
		return request({ url, method: 'PUT', data, ...options })
	},
	delete(url, data = {}, options = {}) {
		return request({ url, method: 'DELETE', data, ...options })
	}
}

export default http
