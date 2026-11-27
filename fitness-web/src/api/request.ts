import axios, { type AxiosRequestConfig } from 'axios'
import { API_BASE_URL, REQUEST_TIMEOUT, TOKEN_KEY, USER_KEY } from '@/config'
import type { ApiResult } from './types'

/** 读取本地 token */
export function getToken(): string {
  return localStorage.getItem(TOKEN_KEY) || ''
}

/** 清理登录态 */
export function clearAuthStorage(): void {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

let redirecting = false

/** 401 时统一跳转登录页，避免同一时刻多次跳转 */
function redirectToLogin(): void {
  clearAuthStorage()
  if (redirecting) return
  redirecting = true
  const current = window.location.pathname + window.location.search
  const redirect = current && current !== '/login' ? `?redirect=${encodeURIComponent(current)}` : ''
  window.location.href = `/login${redirect}`
}

const service = axios.create({
  baseURL: API_BASE_URL,
  timeout: REQUEST_TIMEOUT
})

// 请求拦截：携带 Bearer Token
service.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一解包 {code,msg,data}，统一错误提示
service.interceptors.response.use(
  (response) => {
    const payload = response.data
    // 文件流直接返回（导出 / 模板下载）
    if (payload instanceof Blob) return payload
    if (payload && typeof payload === 'object' && 'code' in payload) {
      const result = payload as ApiResult
      if (result.code === 200 || result.code === 0) {
        return result.data
      }
      if (result.code === 401) {
        ElMessage.error(result.msg || '登录已过期，请重新登录')
        redirectToLogin()
        return Promise.reject(new Error(result.msg || '未登录'))
      }
      ElMessage.error(result.msg || '请求失败')
      return Promise.reject(new Error(result.msg || '请求失败'))
    }
    return payload
  },
  (error) => {
    const response = error?.response
    if (response) {
      const status: number = response.status
      if (status === 401) {
        ElMessage.error(response.data?.msg || '登录已过期，请重新登录')
        redirectToLogin()
        return Promise.reject(error)
      }
      const statusText: Record<number, string> = {
        403: '没有访问权限',
        404: '接口不存在，请检查后端服务版本',
        423: '账号已锁定，请 10 分钟后再试',
        429: '操作过于频繁，请稍后再试',
        500: '服务器内部错误'
      }
      ElMessage.error(response.data?.msg || statusText[status] || `请求失败（${status}）`)
    } else if (error?.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('网络异常，请确认后端服务已启动')
    }
    return Promise.reject(error)
  }
)

/** 通用请求方法（返回值已解包为 data） */
function request<T>(config: AxiosRequestConfig): Promise<T> {
  return service.request(config) as unknown as Promise<T>
}

export function get<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  return request<T>({ url, method: 'get', params })
}

export function post<T>(url: string, data?: unknown): Promise<T> {
  return request<T>({ url, method: 'post', data })
}

export function put<T>(url: string, data?: unknown): Promise<T> {
  return request<T>({ url, method: 'put', data })
}

export function del<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  return request<T>({ url, method: 'delete', params })
}

/** 文件上传（Excel 导入） */
export function upload<T>(url: string, file: File): Promise<T> {
  const formData = new FormData()
  formData.append('file', file)
  return request<T>({
    url,
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/** 文件下载（模板 / 导出），返回 Blob */
export async function download(url: string, params?: Record<string, unknown>): Promise<Blob> {
  const blob = await request<Blob>({ url, method: 'get', params, responseType: 'blob' })
  // 后端若以 JSON 返回业务错误（如无权限），转换为可读信息
  if (blob && blob.type && blob.type.includes('json')) {
    const text = await blob.text()
    try {
      const payload = JSON.parse(text) as ApiResult
      ElMessage.error(payload.msg || '下载失败')
      throw new Error(payload.msg || '下载失败')
    } catch (e) {
      if (e instanceof Error && e.message !== '下载失败') throw e
      throw new Error('下载失败')
    }
  }
  return blob
}

export default service
