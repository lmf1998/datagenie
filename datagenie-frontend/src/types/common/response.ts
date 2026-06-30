/** 统一响应结构 */
export interface R<T = unknown> {
  code: number
  msg: string
  data: T
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  pageIndex: number
  pageSize: number
}
