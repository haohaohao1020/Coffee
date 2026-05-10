const formatPrice = (price) => {
	return Number(price).toFixed(2)
}

const formatTime = (date) => {
	const d = new Date(date)
	const year = d.getFullYear()
	const month = String(d.getMonth() + 1).padStart(2, '0')
	const day = String(d.getDate()).padStart(2, '0')
	const hour = String(d.getHours()).padStart(2, '0')
	const minute = String(d.getMinutes()).padStart(2, '0')
	return `${year}-${month}-${day} ${hour}:${minute}`
}

const formatDate = (date) => {
	const d = new Date(date)
	const year = d.getFullYear()
	const month = String(d.getMonth() + 1).padStart(2, '0')
	const day = String(d.getDate()).padStart(2, '0')
	return `${year}-${month}-${day}`
}

const generateOrderNo = () => {
	const now = new Date()
	const year = now.getFullYear()
	const month = String(now.getMonth() + 1).padStart(2, '0')
	const day = String(now.getDate()).padStart(2, '0')
	const random = Math.random().toString(36).substr(2, 8).toUpperCase()
	return `${year}${month}${day}${random}`
}

const generatePickUpNo = () => {
	const now = new Date()
	const hour = now.getHours()
	const minute = String(now.getMinutes()).padStart(2, '0')
	const random = Math.floor(Math.random() * 900) + 100
	return `${hour}${random}`
}

const debounce = (fn, delay = 300) => {
	let timer = null
	return function(...args) {
		if (timer) clearTimeout(timer)
		timer = setTimeout(() => {
			fn.apply(this, args)
		}, delay)
	}
}

const throttle = (fn, delay = 300) => {
	let lastTime = 0
	return function(...args) {
		const now = Date.now()
		if (now - lastTime > delay) {
			fn.apply(this, args)
			lastTime = now
		}
	}
}

const showToast = (title, icon = 'none', duration = 2000) => {
	uni.showToast({ title, icon, duration })
}

const showModal = (content, title = '提示') => {
	return new Promise((resolve) => {
		uni.showModal({
			title,
			content,
			success: (res) => {
				resolve(res.confirm)
			}
		})
	})
}

const getStatusBarHeight = () => {
	const systemInfo = uni.getSystemInfoSync()
	return systemInfo.statusBarHeight || 20
}

const getNavigationBarHeight = () => {
	const systemInfo = uni.getSystemInfoSync()
	const isIos = systemInfo.platform === 'ios'
	return isIos ? 44 : 48
}

const loadCart = () => {
	const cartList = uni.getStorageSync('cartList')
	if (cartList) {
		return cartList
	}
	return []
}

const saveCart = (cartList) => {
	uni.setStorageSync('cartList', cartList)
}

export default {
	formatPrice,
	formatTime,
	formatDate,
	generateOrderNo,
	generatePickUpNo,
	debounce,
	throttle,
	showToast,
	showModal,
	getStatusBarHeight,
	getNavigationBarHeight,
	loadCart,
	saveCart
}
