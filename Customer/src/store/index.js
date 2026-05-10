import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const userInfo = ref(uni.getStorageSync('userInfo') || null)
  const cartList = ref(uni.getStorageSync('cartList') || [])
  const storeInfo = ref(null)
  const orderType = ref('eat')
  const currentOrder = ref(null)
  const couponList = ref([])
  const selectedCoupon = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  
  const cartTotal = computed(() => {
    return cartList.value.reduce((total, item) => total + item.quantity * item.price, 0)
  })
  
  const cartCount = computed(() => {
    return cartList.value.reduce((count, item) => count + item.quantity, 0)
  })

  function setToken(newToken) {
    token.value = newToken
    uni.setStorageSync('token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    uni.setStorageSync('userInfo', info)
  }

  function addToCart(item) {
    const existIndex = cartList.value.findIndex(c => c.cartId === item.cartId)
    if (existIndex > -1) {
      cartList.value[existIndex].quantity += item.quantity
    } else {
      cartList.value.push(item)
    }
    uni.setStorageSync('cartList', cartList.value)
  }

  function updateCartItem({ cartId, quantity }) {
    const index = cartList.value.findIndex(c => c.cartId === cartId)
    if (index > -1) {
      if (quantity <= 0) {
        cartList.value.splice(index, 1)
      } else {
        cartList.value[index].quantity = quantity
      }
      uni.setStorageSync('cartList', cartList.value)
    }
  }

  function removeCartItem(cartId) {
    cartList.value = cartList.value.filter(c => c.cartId !== cartId)
    uni.setStorageSync('cartList', cartList.value)
  }

  function clearCart() {
    cartList.value = []
    uni.removeStorageSync('cartList')
  }

  function setStoreInfo(info) {
    storeInfo.value = info
  }

  function setOrderType(type) {
    orderType.value = type
  }

  function setCurrentOrder(order) {
    currentOrder.value = order
  }

  function setCouponList(list) {
    couponList.value = list
  }

  function setSelectedCoupon(coupon) {
    selectedCoupon.value = coupon
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
  }

  function login(data) {
    setToken(data.token)
    setUserInfo(data.userInfo)
  }

  return {
    token,
    userInfo,
    cartList,
    storeInfo,
    orderType,
    currentOrder,
    couponList,
    selectedCoupon,
    isLoggedIn,
    cartTotal,
    cartCount,
    setToken,
    setUserInfo,
    addToCart,
    updateCartItem,
    removeCartItem,
    clearCart,
    setStoreInfo,
    setOrderType,
    setCurrentOrder,
    setCouponList,
    setSelectedCoupon,
    logout,
    login
  }
})
