import _axios from '@/axios/index'
import type { R } from '@/types/common/response'

const SERVICE = 'v1'

/** 查询请求参数 */
export interface IQueryRequest {
  query: string
  userId?: number
}

/** 指标信息 */
export interface IIndicatorInfo {
  id: number
  indicatorCode: string
  indicatorName: string
  category: string
  description: string
  componentType: string
}

/** 查询历史 */
export interface IQueryHistory {
  id: number
  userId: number
  queryText: string
  intentResult: string
  sqlResult: string
  status: number
  errorMsg: string | null
  createTime: string
}

/** 意图信息 */
export interface IIntentInfo {
  entity: {
    type: string
    name: string
  }
  matchedMetrics: string[]
  tables: string[]
  outputFormat: string
}

/** SQL信息 */
export interface ISqlInfo {
  table: string
  sql: string
  valid: boolean
}

/** 组件信息 */
export interface IComponentInfo {
  type: string
  title: string
  data: unknown
}

/** 查询结果 */
export interface IQueryResult {
  intent: IIntentInfo
  sqls: ISqlInfo[]
  components: IComponentInfo[]
  query: string
  timestamp: string
}

/** 执行自然语言查询 */
export function executeQuery(data: IQueryRequest) {
  return _axios.post<R<IQueryResult>>(`/${SERVICE}/query/execute`, data)
}

/** 查询历史记录 */
export function getQueryHistory(params: { userId?: number; limit?: number }) {
  return _axios.get<R<IQueryHistory[]>>(`/${SERVICE}/query/history`, { params })
}

/** 获取可用指标列表 */
export function getAvailableIndicators() {
  return _axios.get<R<IIndicatorInfo[]>>(`/${SERVICE}/query/indicators`)
}
