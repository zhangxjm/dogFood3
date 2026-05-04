// API 基础地址
const BASE_URL = 'http://localhost:5000'

// 请求拦截器
const request = (options) => {
    return new Promise((resolve, reject) => {
        // 获取 token
        const token = uni.getStorageSync('token')
        
        // 构建请求头
        const header = {
            'Content-Type': 'application/json'
        }
        
        // 如果有 token，添加到请求头
        if (token) {
            header['Authorization'] = `Bearer ${token}`
        }
        
        // 显示加载中
        uni.showLoading({
            title: '加载中...',
            mask: true
        })
        
        // 发起请求
        uni.request({
            url: BASE_URL + options.url,
            method: options.method || 'GET',
            data: options.data || {},
            header: {
                ...header,
                ...options.header
            },
            success: (res) => {
                uni.hideLoading()
                
                // 处理响应
                if (res.statusCode === 200) {
                    const data = res.data
                    
                    // 检查业务状态码
                    if (data.code === 200) {
                        resolve(data)
                    } else if (data.code === 401) {
                        // 未授权，清除 token 并跳转到登录页
                        uni.removeStorageSync('token')
                        uni.removeStorageSync('userInfo')
                        uni.showToast({
                            title: '登录已过期，请重新登录',
                            icon: 'none'
                        })
                        setTimeout(() => {
                            uni.navigateTo({
                                url: '/pages/user/login'
                            })
                        }, 1500)
                        reject(data)
                    } else {
                        // 业务错误
                        uni.showToast({
                            title: data.error || data.message || '请求失败',
                            icon: 'none'
                        })
                        reject(data)
                    }
                } else if (res.statusCode === 401) {
                    // HTTP 401 未授权
                    uni.removeStorageSync('token')
                    uni.removeStorageSync('userInfo')
                    uni.showToast({
                        title: '登录已过期，请重新登录',
                        icon: 'none'
                    })
                    setTimeout(() => {
                        uni.navigateTo({
                            url: '/pages/user/login'
                        })
                    }, 1500)
                    reject(res)
                } else {
                    // HTTP 错误
                    uni.showToast({
                        title: `请求失败: ${res.statusCode}`,
                        icon: 'none'
                    })
                    reject(res)
                }
            },
            fail: (err) => {
                uni.hideLoading()
                console.error('请求失败:', err)
                uni.showToast({
                    title: '网络错误，请稍后重试',
                    icon: 'none'
                })
                reject(err)
            }
        })
    })
}

// 封装 GET 请求
const get = (url, data = {}) => {
    return request({
        url,
        method: 'GET',
        data
    })
}

// 封装 POST 请求
const post = (url, data = {}) => {
    return request({
        url,
        method: 'POST',
        data
    })
}

// 封装 PUT 请求
const put = (url, data = {}) => {
    return request({
        url,
        method: 'PUT',
        data
    })
}

// 封装 DELETE 请求
const del = (url, data = {}) => {
    return request({
        url,
        method: 'DELETE',
        data
    })
}

export default {
    request,
    get,
    post,
    put,
    del,
    BASE_URL
}
