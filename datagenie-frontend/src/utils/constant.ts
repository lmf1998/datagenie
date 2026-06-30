export const REQUEST_TIMEOUT = 10 * 60 * 1000

/** SessionStorage键 */
export enum SessionStorageKey {
  TOKEN = 'token',
  PRE_ROUTE = 'pre-route'
}

/** 业务响应码 */
export const BUSINESS_CODE = {
  SUCCESS: 200,
  FAIL: 500,
  TOKEN_EXPIRED: 401,
  TOKEN_INVALID: 401,
  NO_PERMISSION: 403
} as const
