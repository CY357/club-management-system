import axios from 'axios'
import { Message } from 'element-ui'
import { getToken, clearAuth } from './auth'

/**
 * Axios 实例
 * - 请求拦截：自动注入 Authorization: Bearer {token}
 * - 响应拦截：统一解包 Result，业务码非 200 统一提示，401 清理登录态并回到登录页
 */
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

/**
 * 登录态失效：清理本地缓存并整页跳转，避免与路由守卫形成循环
 */
function redirectToLogin() {
  clearAuth()
  if (window.location.pathname !== '/login') {
    window.location.replace('/login')
  }
}

service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 文件下载等非 JSON 响应直接返回原始数据
    if (!res || typeof res.code === 'undefined') {
      return response.data
    }
    if (res.code === 200) {
      return res.data
    }
    Message.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const status = error.response ? error.response.status : 0
    const data = error.response ? error.response.data : null
    if (status === 401) {
      Message.error('登录状态已失效，请重新登录')
      redirectToLogin()
    } else if (status === 403) {
      Message.error((data && data.message) || '没有访问该功能的权限')
    } else if (data && data.message) {
      Message.error(data.message)
    } else if (status === 0) {
      Message.error('无法连接服务器，请确认后端服务已启动')
    } else {
      Message.error('请求出错（HTTP ' + status + '）')
    }
    return Promise.reject(error)
  }
)

export default service
