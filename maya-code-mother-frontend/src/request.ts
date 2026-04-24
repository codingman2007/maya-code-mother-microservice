import axios from 'axios'
import type { AxiosResponse } from 'axios'
import { message } from 'ant-design-vue'
import { API_BASE_URL } from '@/config/env'
// 避免 JSON 里 Long 先被转成不安全的 number（雪花 id 会丢精度）
import JSONbig from 'json-bigint'

const jsonBigParse = JSONbig({ storeAsString: true })

/** 未登录(40100)时不强制跳转登录页的接口：游客可浏览首页等 */
const UNAUTHORIZED_NO_REDIRECT_SUBSTRINGS = [
  'user/get/login',
  '/app/good/list/page/vo',
]

function shouldSkip401Redirect(response: AxiosResponse): boolean {
  const reqUrl = String(response.config?.url ?? '')
  const respUrl = String(
    (response.request && 'responseURL' in response.request
      ? (response.request as XMLHttpRequest).responseURL
      : '') ?? '',
  )
  const combined = `${reqUrl} ${respUrl}`
  return UNAUTHORIZED_NO_REDIRECT_SUBSTRINGS.some((s) => combined.includes(s))
}

// 创建 Axios 实例（大整数 Long 在 JSON 中按字符串解析，避免精度丢失）
const myAxios = axios.create({
  baseURL: API_BASE_URL,
  timeout: 60000,
  withCredentials: true,
  transformResponse: [
    (data: unknown) => {
      if (typeof data !== 'string' || data.length === 0) {
        return data
      }
      try {
        return jsonBigParse.parse(data)
      } catch {
        try {
          return JSON.parse(data) as unknown
        } catch {
          return data
        }
      }
    },
  ],
})

// 全局请求拦截器
myAxios.interceptors.request.use(
  function (config) {
    return config
  },
  function (error) {
    return Promise.reject(error)
  },
)

// 全局响应拦截器
myAxios.interceptors.response.use(
  function (response) {
    const { data } = response
    if (data?.code === 40100) {
      if (
        !shouldSkip401Redirect(response) &&
        !window.location.pathname.includes('/user/login')
      ) {
        message.warning('请先登录')
        window.location.href = `/user/login?redirect=${encodeURIComponent(window.location.href)}`
      }
    }
    return response
  },
  function (error) {
    return Promise.reject(error)
  },
)

export default myAxios
