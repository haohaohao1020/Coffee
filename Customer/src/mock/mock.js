const storeInfo = {
	id: 1,
	name: '咖啡时光旗舰店',
	logo: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=elegant%20coffee%20shop%20logo%20minimalist%20design%20warm%20brown%20colors&image_size=square',
	businessHours: '08:00 - 22:00',
	address: '北京市朝阳区建国路88号万达广场1层',
	phone: '400-888-8888',
	announcement: '欢迎光临咖啡时光！本店新品上市，第二杯半价~ 到店扫码点单更优惠。'
}

const categories = [
	{ id: 1, name: '热销推荐', icon: '🔥', sort: 0 },
	{ id: 2, name: '经典咖啡', icon: '☕', sort: 1 },
	{ id: 3, name: '特调咖啡', icon: '✨', sort: 2 },
	{ id: 4, name: '新鲜奶饮', icon: '🥛', sort: 3 },
	{ id: 5, name: '精选甜品', icon: '🍰', sort: 4 },
	{ id: 6, name: '美味小食', icon: '🥐', sort: 5 }
]

const goodsList = [
	{
		id: 1,
		name: '美式咖啡',
		categoryId: 2,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20americano%20coffee%20in%20paper%20cup%20professional%20food%20photography&image_size=square',
		price: 18,
		originalPrice: 25,
		description: '经典美式，醇香浓郁',
		sales: 1256,
		stock: 999,
		isHot: true,
		isNew: false,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 4 }
			],
			temperature: [
				{ name: '热饮' },
				{ name: '冰饮' }
			],
			sweetness: [
				{ name: '无糖' },
				{ name: '少糖' },
				{ name: '半糖' },
				{ name: '全糖' }
			]
		},
		toppings: [
			{ id: 1, name: '浓缩咖啡', price: 5 },
			{ id: 2, name: '奶盖', price: 6 }
		]
	},
	{
		id: 2,
		name: '拿铁咖啡',
		categoryId: 2,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square',
		price: 25,
		originalPrice: 32,
		description: '丝滑拿铁，奶香浓郁',
		sales: 2341,
		stock: 999,
		isHot: true,
		isNew: false,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 5 }
			],
			temperature: [
				{ name: '热饮' },
				{ name: '冰饮' }
			],
			sweetness: [
				{ name: '无糖' },
				{ name: '少糖' },
				{ name: '半糖' },
				{ name: '全糖' }
			],
			ice: [
				{ name: '去冰' },
				{ name: '少冰' },
				{ name: '正常冰' }
			]
		},
		toppings: [
			{ id: 1, name: '浓缩咖啡', price: 5 },
			{ id: 2, name: '奶盖', price: 6 },
			{ id: 3, name: '榛果糖浆', price: 3 }
		]
	},
	{
		id: 3,
		name: '焦糖玛奇朵',
		categoryId: 3,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=caramel%20macchiato%20coffee%20with%20caramel%20drizzle%20professional%20photo&image_size=square',
		price: 32,
		originalPrice: 38,
		description: '香甜焦糖，层次丰富',
		sales: 892,
		stock: 999,
		isHot: true,
		isNew: true,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 6 }
			],
			temperature: [
				{ name: '热饮' },
				{ name: '冰饮' }
			],
			sweetness: [
				{ name: '无糖' },
				{ name: '少糖' },
				{ name: '半糖' },
				{ name: '全糖' }
			]
		},
		toppings: [
			{ id: 1, name: '额外焦糖', price: 3 }
		]
	},
	{
		id: 4,
		name: '燕麦拿铁',
		categoryId: 4,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=oat%20milk%20latte%20coffee%20vegan%20healthy%20beverage%20professional&image_size=square',
		price: 28,
		originalPrice: 35,
		description: '健康燕麦，自然醇香',
		sales: 567,
		stock: 999,
		isHot: false,
		isNew: true,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 5 }
			],
			temperature: [
				{ name: '热饮' },
				{ name: '冰饮' }
			],
			sweetness: [
				{ name: '无糖' },
				{ name: '少糖' },
				{ name: '半糖' }
			]
		},
		toppings: []
	},
	{
		id: 5,
		name: '提拉米苏',
		categoryId: 5,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20tiramisu%20cake%20slice%20with%20cocoa%20powder%20dessert%20photography&image_size=square',
		price: 35,
		originalPrice: 42,
		description: '经典意式甜品，入口即化',
		sales: 423,
		stock: 50,
		isHot: true,
		isNew: false,
		status: 1,
		specs: {},
		toppings: []
	},
	{
		id: 6,
		name: '芝士蛋糕',
		categoryId: 5,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=creamy%20cheesecake%20slice%20with%20fresh%20strawberries%20dessert&image_size=square',
		price: 28,
		originalPrice: 35,
		description: '浓郁芝士，细腻绵密',
		sales: 312,
		stock: 0,
		isHot: false,
		isNew: false,
		status: 0,
		specs: {},
		toppings: []
	},
	{
		id: 7,
		name: '可颂面包',
		categoryId: 6,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20golden%20croissant%20buttery%20flaky%20pastry%20bakery&image_size=square',
		price: 15,
		originalPrice: 18,
		description: '外酥里嫩，黄油香浓',
		sales: 678,
		stock: 100,
		isHot: true,
		isNew: false,
		status: 1,
		specs: {},
		toppings: []
	},
	{
		id: 8,
		name: '冰美式',
		categoryId: 2,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano%20coffee%20with%20ice%20cubes%20refreshing%20summer%20drink&image_size=square',
		price: 20,
		originalPrice: 26,
		description: '清爽冰美式，提神醒脑',
		sales: 1543,
		stock: 999,
		isHot: true,
		isNew: false,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 4 }
			],
			ice: [
				{ name: '少冰' },
				{ name: '正常冰' },
				{ name: '多冰' }
			]
		},
		toppings: [
			{ id: 1, name: '浓缩咖啡', price: 5 }
		]
	},
	{
		id: 9,
		name: '抹茶拿铁',
		categoryId: 3,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=matcha%20green%20tea%20latte%20in%20glass%20cup%20healthy%20beverage&image_size=square',
		price: 26,
		originalPrice: 32,
		description: '日式抹茶，清新回甘',
		sales: 789,
		stock: 999,
		isHot: false,
		isNew: true,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 5 }
			],
			temperature: [
				{ name: '热饮' },
				{ name: '冰饮' }
			],
			sweetness: [
				{ name: '无糖' },
				{ name: '少糖' },
				{ name: '半糖' },
				{ name: '全糖' }
			]
		},
		toppings: [
			{ id: 2, name: '奶盖', price: 6 }
		]
	},
	{
		id: 10,
		name: '芒果奶昔',
		categoryId: 4,
		image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20mango%20smoothie%20milkshake%20with%20mango%20slices%20summer%20drink&image_size=square',
		price: 22,
		originalPrice: 28,
		description: '新鲜芒果，甜蜜爽口',
		sales: 456,
		stock: 999,
		isHot: false,
		isNew: true,
		status: 1,
		specs: {
			cupSize: [
				{ name: '中杯', price: 0 },
				{ name: '大杯', price: 4 }
			],
			ice: [
				{ name: '少冰' },
				{ name: '正常冰' },
				{ name: '多冰' }
			]
		},
		toppings: []
	}
]

const hotGoods = goodsList.filter(g => g.isHot && g.status === 1)
const newGoods = goodsList.filter(g => g.isNew && g.status === 1)

const coupons = [
	{
		id: 1,
		name: '新人专享券',
		type: 'discount',
		value: 10,
		minAmount: 30,
		description: '满30减10',
		startTime: '2026-05-01',
		endTime: '2026-12-31',
		status: 'available'
	},
	{
		id: 2,
		name: '满50减15',
		type: 'discount',
		value: 15,
		minAmount: 50,
		description: '满50减15',
		startTime: '2026-05-01',
		endTime: '2026-06-30',
		status: 'available'
	},
	{
		id: 3,
		name: '8折优惠券',
		type: 'percent',
		value: 0.8,
		minAmount: 20,
		description: '全场8折',
		startTime: '2026-05-01',
		endTime: '2026-05-31',
		status: 'available'
	}
]

const mockOrders = [
	{
		id: 'ORD20260508ABC12345',
		pickUpNo: '10123',
		status: 'completed',
		orderType: 'eat',
		totalAmount: 68,
		discountAmount: 10,
		payAmount: 58,
		payMethod: 'wechat',
		remark: '',
		createTime: '2026-05-08 10:30:00',
		items: [
			{
				name: '拿铁咖啡',
				specs: '大杯 热饮 半糖',
				price: 30,
				quantity: 2,
				image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square'
			}
		]
	},
	{
		id: 'ORD20260509DEF67890',
		pickUpNo: '14456',
		status: 'making',
		orderType: 'takeaway',
		totalAmount: 45,
		discountAmount: 0,
		payAmount: 45,
		payMethod: 'alipay',
		remark: '少糖少冰',
		createTime: '2026-05-09 14:20:00',
		items: [
			{
				name: '冰美式',
				specs: '大杯 少冰',
				price: 24,
				quantity: 1,
				image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iced%20americano%20coffee%20with%20ice%20cubes%20refreshing%20summer%20drink&image_size=square'
			},
			{
				name: '可颂面包',
				specs: '',
				price: 15,
				quantity: 1,
				image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20golden%20croissant%20buttery%20flaky%20pastry%20bakery&image_size=square'
			}
		]
	}
]

const mockUserInfo = {
	id: 1,
	phone: '138****8888',
	nickname: '咖啡爱好者',
	avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20lover%20avatar%20portrait%20friendly%20warm%20smile&image_size=square',
	memberLevel: '金卡会员',
	memberLevelIcon: '🥇',
	points: 2580,
	totalSpent: 3680,
	joinDate: '2025-08-15'
}

const mockActivity = {
	id: 1,
	title: '开业大酬宾',
	content: '全场饮品买一送一！\n\n活动时间：5月1日-5月7日\n\n*本活动不与其他优惠同享',
	image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20shop%20grand%20opening%20promotion%20poster%20warm%20colors&image_size=landscape_16_9',
	startTime: '2026-05-01',
	endTime: '2026-05-07'
}

export const mockApi = {
	getStoreInfo: () => Promise.resolve({ code: 200, data: storeInfo }),
	getCategories: () => Promise.resolve({ code: 200, data: categories }),
	getGoodsList: (params = {}) => {
		let list = goodsList
		if (params.categoryId) {
			if (params.categoryId === 1) {
				list = hotGoods
			} else {
				list = list.filter(g => g.categoryId === params.categoryId)
			}
		}
		if (params.keyword) {
			list = list.filter(g => g.name.includes(params.keyword))
		}
		return Promise.resolve({ code: 200, data: list })
	},
	getGoodsDetail: (id) => {
		const goods = goodsList.find(g => g.id === id)
		return Promise.resolve({ code: 200, data: goods })
	},
	getHotGoods: () => Promise.resolve({ code: 200, data: hotGoods }),
	getNewGoods: () => Promise.resolve({ code: 200, data: newGoods }),
	getCoupons: (params = {}) => {
		let list = coupons
		if (params.status) {
			list = list.filter(c => c.status === params.status)
		}
		return Promise.resolve({ code: 200, data: list })
	},
	getAvailableCoupons: (amount) => {
		const available = coupons.filter(c => {
			return c.status === 'available' && amount >= c.minAmount
		})
		return Promise.resolve({ code: 200, data: available })
	},
	getOrders: (params = {}) => {
		let list = mockOrders
		if (params.status && params.status !== 'all') {
			list = list.filter(o => o.status === params.status)
		}
		return Promise.resolve({ code: 200, data: list })
	},
	getOrderDetail: (id) => {
		const order = mockOrders.find(o => o.id === id)
		return Promise.resolve({ code: 200, data: order || mockOrders[0] })
	},
	createOrder: (data) => {
		const now = new Date()
		const year = now.getFullYear()
		const month = String(now.getMonth() + 1).padStart(2, '0')
		const day = String(now.getDate()).padStart(2, '0')
		const random = Math.random().toString(36).substr(2, 8).toUpperCase()
		const hour = now.getHours()
		const randomPick = Math.floor(Math.random() * 900) + 100
		const order = {
			id: `${year}${month}${day}${random}`,
			pickUpNo: `${hour}${randomPick}`,
			status: 'pending',
			...data,
			createTime: new Date().toISOString()
		}
		return Promise.resolve({ code: 200, data: order })
	},
	cancelOrder: (id) => {
		return Promise.resolve({ code: 200, data: { success: true } })
	},
	payOrder: (id, method) => {
		return Promise.resolve({ code: 200, data: { success: true, pickUpNo: Math.floor(Math.random() * 900) + 100 } })
	},
	applyRefund: (id, reason) => {
		return Promise.resolve({ code: 200, data: { success: true } })
	},
	login: (phone, code) => {
		return Promise.resolve({
			code: 200,
			data: {
				token: 'mock_token_' + Date.now(),
				userInfo: mockUserInfo
			}
		})
	},
	getUserInfo: () => {
		return Promise.resolve({ code: 200, data: mockUserInfo })
	},
	logout: () => {
		return Promise.resolve({ code: 200, data: { success: true } })
	},
	getActivity: () => {
		return Promise.resolve({ code: 200, data: mockActivity })
	},
	sendCode: (phone) => {
		return Promise.resolve({ code: 200, data: { success: true } })
	}
}

export default mockApi
