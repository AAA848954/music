import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import router from '@/router'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: '/api', // 开发走 Vite 代理
  timeout: 5000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
  }
})

// 响应拦截
service.interceptors.response.use(
  (response: AxiosResponse) => {
    if (response.status === 200) {
      return response
    } else {
      return Promise.reject(response)
    }
  },
  (error) => {
    if (error.response?.status) {
      switch (error.response.status) {
        case 401:
        case 403:
          setTimeout(() => {
            router.replace({
              path: '/',
              query: {
                redirect: router.currentRoute.value.fullPath
              }
            })
          }, 1000)
          break
        case 404:
          console.error('404 - 页面不存在')
          break
        default:
          console.error('请求错误：', error.response.status)
      }
    }
    return Promise.reject(error.response)
  }
)

// 封装请求
export function get<T = any> (url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
  return service.get(url, { params, ...config }).then(res => res.data)
}

export function post<T = any> (url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
  return service.post(url, data, config).then(res => res.data)
}

export function put<T = any> (url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
  return service.put(url, data, config).then(res => res.data)
}

export function deletes<T = any> (url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
  return service.delete(url, { data, ...config }).then(res => res.data)
}

export default service
