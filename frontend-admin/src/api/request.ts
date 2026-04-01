import axios, { AxiosInstance, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      
      // 401 未登录
      if (res.code === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    
    return res.data
  },
  (error) => {
    let message = '网络错误，请检查网络连接'
    
    if (error.response) {
      // 服务器返回了错误响应
      const { status, data } = error.response
      if (data?.msg) {
        message = data.msg
      } else if (status === 400) {
        message = '请求参数错误'
      } else if (status === 401) {
        message = '未登录或登录已过期'
        localStorage.removeItem('token')
        router.push('/login')
      } else if (status === 403) {
        message = '没有权限执行此操作'
      } else if (status === 404) {
        message = '请求的资源不存在'
      } else if (status === 500) {
        message = data?.msg || '服务器内部错误'
      } else {
        message = `请求失败 (${status})`
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时，请稍后重试'
    } else if (error.message) {
      message = error.message
    }
    
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
