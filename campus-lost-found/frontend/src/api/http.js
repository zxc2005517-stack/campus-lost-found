import axios from 'axios'
import { ElMessage } from 'element-plus'

const TOKEN_KEY = 'lf_token'
const USER_KEY = 'lf_user'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

function clearAuthStorage() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code !== 200) {
        if (!response.config?.silent) {
          ElMessage.error(body.message || '操作失败')
        }
        return Promise.reject(new Error(body.message || '操作失败'))
      }
      return body.data
    }
    return body
  },
  (error) => {
    const status = error.response?.status
    const url = error.config?.url || ''
    const message =
      error.response?.data?.message ||
      (status ? '请求失败，请稍后重试' : '无法连接服务器，请确认后端服务已启动')
    const isLogin = url.includes('/auth/login') || url.includes('/auth/register')
    const isMe = url.includes('/auth/me')
    const silent = error.config?.silent

    if (status === 401) {
      if (isLogin || isMe) {
        if (isMe) clearAuthStorage()
        if (!silent) ElMessage.error(message)
      } else {
        clearAuthStorage()
        if (!silent) ElMessage.error('登录已失效，请重新登录')
        const current = window.location.pathname + window.location.search
        if (!current.startsWith('/login')) {
          window.location.href = `/login?redirect=${encodeURIComponent(current)}`
        }
      }
    } else if (!silent) {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  }
)

export default http
