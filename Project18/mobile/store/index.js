import { createStore } from 'vuex'

const store = createStore({
  state: {
    token: uni.getStorageSync('token') || '',
    userInfo: uni.getStorageSync('userInfo') || null,
    cart: uni.getStorageSync('cart') || [],
    currentCity: uni.getStorageSync('currentCity') || '北京'
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      uni.setStorageSync('token', token)
    },
    SET_USER_INFO(state, userInfo) {
      state.userInfo = userInfo
      uni.setStorageSync('userInfo', userInfo)
    },
    CLEAR_USER(state) {
      state.token = ''
      state.userInfo = null
      uni.removeStorageSync('token')
      uni.removeStorageSync('userInfo')
    },
    SET_CART(state, cart) {
      state.cart = cart
      uni.setStorageSync('cart', cart)
    },
    SET_CITY(state, city) {
      state.currentCity = city
      uni.setStorageSync('currentCity', city)
    }
  },
  actions: {
    setToken({ commit }, token) {
      commit('SET_TOKEN', token)
    },
    setUserInfo({ commit }, userInfo) {
      commit('SET_USER_INFO', userInfo)
    },
    logout({ commit }) {
      commit('CLEAR_USER')
    },
    setCart({ commit }, cart) {
      commit('SET_CART', cart)
    },
    setCity({ commit }, city) {
      commit('SET_CITY', city)
    }
  },
  getters: {
    isLoggedIn: state => !!state.token,
    userInfo: state => state.userInfo,
    token: state => state.token,
    cart: state => state.cart,
    currentCity: state => state.currentCity
  }
})

export default store
