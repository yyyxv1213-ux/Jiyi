import type { ApiResponse } from '@/types/api'
import { ERR, TOKEN_KEY } from '@/types/constants'

/**
 * 接口地址。
 * h5 走 vite 的 /api 代理，打包后同源部署也不用改；
 * 小程序没有代理，只能写完整地址，开发时记得在开发者工具里勾上"不校验合法域名"。
 */
let baseUrl = ''
// #ifdef H5
baseUrl = '/api'
// #endif
// #ifndef H5
baseUrl = 'http://localhost:8080/api'
// #endif
const BASE_URL = baseUrl

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  /** 传字符串就是自定义 loading 文案，传 true 用默认文案，不传就不显示 */
  loading?: boolean | string
}

let redirecting = false

export function getToken(): string {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function apiBaseUrl(): string {
  return BASE_URL
}

/**
 * 登录态失效的处理。
 * 加个 redirecting 锁，不然并发请求同时 401 会连跳好几次登录页。
 */
function jumpToLogin() {
  if (redirecting) {
    return
  }
  redirecting = true
  uni.removeStorageSync(TOKEN_KEY)
  setTimeout(() => {
    redirecting = false
  }, 1500)
  uni.reLaunch({ url: '/pages/login/login' })
}

function buildHeader(): Record<string, string> {
  const header: Record<string, string> = {
    'Content-Type': 'application/json'
  }
  const token = getToken()
  if (token) {
    header.Authorization = `Bearer ${token}`
  }
  return header
}

export function request<T>(options: RequestOptions): Promise<T> {
  const needLoading = !!options.loading
  if (needLoading) {
    uni.showLoading({
      title: typeof options.loading === 'string' ? options.loading : '加载中',
      mask: true
    })
  }

  return new Promise<T>((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      timeout: 15000,
      header: buildHeader(),
      success: (res) => {
        const body = res.data as ApiResponse<T>

        if (res.statusCode === 401 || (body && body.code === ERR.UNAUTHORIZED)) {
          jumpToLogin()
          reject(new Error('登录过期'))
          return
        }
        if (!body || typeof body.code !== 'number') {
          uni.showToast({ title: '服务返回的数据不太对', icon: 'none' })
          reject(new Error('bad response'))
          return
        }
        if (body.code === 0) {
          resolve(body.data)
          return
        }
        // 业务失败统一弹后端的 message，文案是后端写好的，这块不用前端再翻译一遍
        uni.showToast({
          title: body.message || '操作没成功',
          icon: 'none',
          duration: 2200
        })
        reject(new Error(body.message || 'request failed'))
      },
      fail: (err) => {
        uni.showToast({ title: '网络不太行，稍后再试', icon: 'none' })
        reject(err)
      },
      complete: () => {
        if (needLoading) {
          uni.hideLoading()
        }
      }
    })
  })
}

export const get = <T>(url: string, data?: any) => request<T>({ url, method: 'GET', data })

export const post = <T>(url: string, data?: any, loading?: boolean | string) =>
  request<T>({ url, method: 'POST', data, loading })

export const put = <T>(url: string, data?: any, loading?: boolean | string) =>
  request<T>({ url, method: 'PUT', data, loading })

export const del = <T>(url: string, data?: any) => request<T>({ url, method: 'DELETE', data })
