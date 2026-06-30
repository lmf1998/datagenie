---
trigger: manual
alwaysApply: false
---
# store模块规范

- 规则：
  - 单一职责：
  	- 一个 Store 只负责管理一类业务域的状态（如用户 Store 仅管理用户相关状态）
  	- Store函数名为`use{Domain}Store`，如 `useUserStore`
  	- 单个 Store 状态字段不超过 20 个，超过时拆分细分 Store
  - 不可变设计：
  	- 禁止直接修改 Store 原始状态（如 `userStore.token = 'xxx'`），必须通过预设的 `action`修改；
  	- 复杂类型状态（对象 / 数组）修改时，需返回新引用（如使用扩展运算符 `{ ...state.user, name: 'new' }`、数组 `filter/map`），避免引用类型修改导致响应式失效；
  - 可预测性：状态变更逻辑清晰，输入相同参数时，输出结果必须一致（无随机 / 异步副作用未封装的情况）
  - 可测试性：所有核心逻辑（如计算属性、状态修改方法）均可独立单元测试，无耦合外部未注入的依赖
  - 类型安全：强制定义状态、入参、返回值的类型（如 TypeScript 接口），禁止任意`any`类型
  - 持久化规范：需要持久化的状态（如 `token`），统一在 `action` 中处理，禁止在组件中零散处理
	- 计算属性规范： 禁止在`state`中存储推导数据，所有需要计算的内容必须放在`getter`中（如`isLogin`可由`token`推导，避免冗余存储）
  - 异步处理规范： 异步逻辑仅允许在 `action` 中，禁止在 `getter` 中执行异步操作（如接口请求）
- ✅ 正例 (`src/stores/common.ts`)
  ```ts
  import { defineStore } from 'pinia'
  import {SessionStorageKey} from "@/utils/constants";
  
  export interface UserInfo {
    id: number
    name: string
    role: string[]
  }
  
  export interface UserState {
    userInfo: UserInfo | null // 用户信息
    token: string | null      // 登录令牌
    isLogin: boolean          // 登录状态
    loading: boolean          // 异步操作加载状态
  }
  
  export interface LoginParams {
    username: string
    password: string
  }
  
  // Store 定义（必须遵循固定结构）
  export const useUserStore = defineStore('user', {
    // 状态初始化（仅存储纯数据，无业务逻辑）
    state: (): UserState => ({
      userInfo: null,
      token: sessionStorage.getItem(SessionStorageKey.TOKEN) || null,
      isLogin: !!sessionStorage.getItem(SessionStorageKey.TOKEN),
      loading: false
    }),
  
    // 计算属性（仅基于 state 派生，无异步/修改操作）
    getters: {
      // 示例：判断是否为管理员
      isAdmin: (state): boolean => {
        return state.userInfo?.role.includes('admin') || false
      },
      // 示例：获取用户昵称（兜底）
      userName: (state): string => {
        return state.userInfo?.name || '未登录'
      }
    },
  
    // 行为方法（处理状态修改、异步逻辑）
    actions: {
      // 同步修改状态的方法（命名：set + 状态名）
      setToken(token: string | null): void {
        this.token = token
        this.isLogin = !!token
        // 持久化存储
        if (token) {
          sessionStorage.setItem(SessionStorageKey.TOKEN, token)
        } else {
          sessionStorage.removeItem(SessionStorageKey.TOKEN)
        }
      },
  
      // 异步业务方法（命名：动词 + 业务动作，如 login、logout）
      async login(params: LoginParams): Promise<boolean> {
        // 1. 前置：设置加载状态
        this.loading = true
        try {
          // 2. 核心逻辑：调用 API（依赖注入，便于测试）
          const res = await api.user.login(params)
          // 3. 状态更新
          this.setToken(res.token)
          this.userInfo = res.userInfo
          return true
        } catch (error) {
          // 4. 异常处理（必须捕获，禁止未处理的 Promise 错误）
          console.error('登录失败：', error)
          // 5. 状态回滚
          this.setToken(null)
          this.userInfo = null
          return false
        } finally {
          // 6. 后置：重置加载状态
          this.loading = false
        }
      },
  
      async logout(): Promise<void> {
        this.loading = true
        try {
          await api.user.logout()
        } catch (error) {
          console.error('登出失败：', error)
        } finally {
          // 无论成功失败，都清空状态
          this.setToken(null)
          this.userInfo = null
          this.loading = false
        }
      }
    }
  })
  ```
