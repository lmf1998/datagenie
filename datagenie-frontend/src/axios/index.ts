import axios from 'axios'
import { SessionStorageKey } from '@/utils/constant'
import { BUSINESS_CODE } from '@/utils/constant'
import { message } from 'ant-design-vue'
import type { R } from '@/types/common/response'

const config = {
  timeout: 10 * 60 * 1000,
  baseURL: import.meta.env.VITE_API_BASE_PATH
}

const _axios = axios.create(config)

/** 请求拦截器 */
_axios.interceptors.request.use(
  (config) => {
    const token = sessionStorage.getItem(SessionStorageKey.TOKEN)
    if (token) {
      config.headers['satoken'] = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

/** 响应拦截器 */
_axios.interceptors.response.use(
  (response) => {
    const res = response.data as R
    if (res.code !== BUSINESS_CODE.SUCCESS) {
      if (res.code === BUSINESS_CODE.TOKEN_EXPIRED || res.code === BUSINESS_CODE.TOKEN_INVALID) {
        sessionStorage.removeItem(SessionStorageKey.TOKEN)
        window.location.href = '/auth/login'
        return Promise.reject(new Error('令牌失效'))
      }
      message.error(res.msg || '操作失败')
      return Promise.reject(new Error(res.msg))
    }
    return response
  },
  (error) => {
    if (error.code === 'ECONNABORTED') {
      message.error({ content: '请求超时，请稍后重试', duration: 2 })
    } else if (error.code === 'ERR_NETWORK') {
      message.error({ content: '网络异常，请检查网络连接后重试', duration: 2 })
    } else if (error.code === 'ERR_BAD_RESPONSE') {
      message.error({ content: '系统繁忙，请稍后重试', duration: 2 })
    }
    return Promise.reject(error)
  }
)

export default _axios
