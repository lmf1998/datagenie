/** 用户信息 */
export interface IUserInfo {
  id: number
  username: string
  displayName: string
  roles: string[]
}

/** 登录参数 */
export interface ILoginParams {
  username: string
  password: string
}

/** 登录响应 */
export interface ILoginResult {
  token: string
  userId: number
  username: string
  displayName: string
  roles: string[]
}
