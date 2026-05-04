import { createStore } from 'vuex'
import request from '../utils/request'

const store = createStore({
    state: {
        token: uni.getStorageSync('token') || '',
        userInfo: uni.getStorageSync('userInfo') || null,
        memberInfo: uni.getStorageSync('memberInfo') || null
    },
    
    mutations: {
        SET_TOKEN(state, token) {
            state.token = token
            if (token) {
                uni.setStorageSync('token', token)
            } else {
                uni.removeStorageSync('token')
            }
        },
        
        SET_USER_INFO(state, userInfo) {
            state.userInfo = userInfo
            if (userInfo) {
                uni.setStorageSync('userInfo', userInfo)
            } else {
                uni.removeStorageSync('userInfo')
            }
        },
        
        SET_MEMBER_INFO(state, memberInfo) {
            state.memberInfo = memberInfo
            if (memberInfo) {
                uni.setStorageSync('memberInfo', memberInfo)
            } else {
                uni.removeStorageSync('memberInfo')
            }
        },
        
        LOGOUT(state) {
            state.token = ''
            state.userInfo = null
            state.memberInfo = null
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            uni.removeStorageSync('memberInfo')
        }
    },
    
    actions: {
        // 登录
        async login({ commit, dispatch }, credentials) {
            const res = await request.post('/api/auth/login', credentials)
            if (res.code === 200) {
                const { token, user, member } = res.data
                commit('SET_TOKEN', token)
                commit('SET_USER_INFO', user)
                commit('SET_MEMBER_INFO', member)
                return res
            }
            throw res
        },
        
        // 注册
        async register({ commit }, data) {
            const res = await request.post('/api/auth/register', data)
            if (res.code === 200) {
                const { token, user } = res.data
                commit('SET_TOKEN', token)
                commit('SET_USER_INFO', user)
                return res
            }
            throw res
        },
        
        // 退出登录
        async logout({ commit }) {
            try {
                await request.post('/api/auth/logout')
            } catch (e) {
                console.log('退出登录请求失败，但已清除本地状态')
            }
            commit('LOGOUT')
            return true
        },
        
        // 获取用户信息
        async getUserInfo({ commit, state }) {
            if (!state.token) {
                throw new Error('未登录')
            }
            
            const res = await request.get('/api/auth/profile')
            if (res.code === 200) {
                const { user, member } = res.data
                commit('SET_USER_INFO', user)
                commit('SET_MEMBER_INFO', member)
                return res
            }
            throw res
        }
    },
    
    getters: {
        isLoggedIn: (state) => !!state.token,
        isAdmin: (state) => state.userInfo?.role === 'admin',
        token: (state) => state.token,
        userInfo: (state) => state.userInfo,
        memberInfo: (state) => state.memberInfo
    }
})

export default store
