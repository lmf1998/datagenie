import _axios from '@/axios/index'
import type { R } from '@/types/common/response'
import type { ILoginParams, ILoginResult } from '@/types/auth'

const SERVICE = 'v1'

/** 用户登录 */
export function login(data: ILoginParams) {
  return _axios.post<R<ILoginResult>>(`/${SERVICE}/auth/login`, data)
}

/** 用户登出 */
export function logout() {
  return _axios.post<R<void>>(`/${SERVICE}/auth/logout`)
}
