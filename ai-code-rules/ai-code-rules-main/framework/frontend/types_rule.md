---
trigger: manual
alwaysApply: false
---
# types模块规范

## `bussiness`目录文件编写规范

### 类型定义规范

- 规则：
	- 复杂类型必须抽离为`interface`/`type`，禁止内联复杂类型
	- 接口命名使用`I`前缀（如`IUserInfo`），类型别名使用`T`前缀（如`TResponse`）
- ❌ 反例：
  ```ts
  // 禁止内联复杂类型
  export const getUser = async (id: number): Promise<{code: number, message: string, data: any}> => { ... }
  ```
- ✅ 正例：
  ```ts
  // /src/types/common/response.ts
  // 类型定义
  export interface IResponse<T = any> {
    code: number
    message: string
    data: T
  }
  ```
  ```ts
  // 业务逻辑
  import type { IResponse } from '@/types/common/response'
  export const getUser = async (id: number): Promise<IResponse<IUserInfo>> => { ... }
  ```

### 类型安全规范

- 规则：
	- 禁止使用`any`类型，必须使用`unknown` + 类型守卫替代
	- 禁止使用`as`强制类型转换，仅在类型100%确定时使用
- ✅ 正例：
  ```ts
  // 类型守卫
  function isUserInfo(data: unknown): data is IUserInfo {
    return typeof data === 'object' && data !== null && 'id' in data && 'name' in data
  }
  
  // 使用unknown + 类型守卫
  const fetchData = async (): Promise<IUserInfo> => {
    const res = await _axios.get('/user')
    const data = res.data as unknown
    if (!isUserInfo(data)) {
      throw new Error('数据类型错误')
    }
    return data
  }
  ```
  
### 枚举与常量规范

- 规则：
	- 业务常量必须使用`enum`或`const`定义，禁止硬编码字符串/数字
- ✅ 正例：
  ```ts
  // 类型定义
  export enum UserStatus {
    Active = 1,     // 启用状态
    Inactive = 0,   // 未启用状态
    Forbidden = -1  // 禁用状态
  }
  ```
  ```ts
  // 业务逻辑
  if (user.status === UserStatus.Active) { 
    ...
  }
  ```
- ❌ 反例：
  ```ts
  // 禁止直接使用魔法数字，无法直观理解数字含义
  if (user.status === 1) { ... } 
  
  // 同理，禁止硬编码字符串
  if (order.type === 'paid') { ... } // 错误示例
  ```

## `common`目录文件列表

### `response.ts`

```ts
export interface R<T> {
    msg: string;
    code: number;
    data: T;
}
export interface PageResult<T> {
    totalRecordNum: number;
    totalPageNum: number;
    pageSize: number;
    currentPageSize: number;
    pageNum: number;
    records: T[];
}
```

## `auth.ts`

```ts
export interface UserInfo {
    id: string;
    username: string;
    isLocked: boolean;
    email: string;
    permissions: string[];
    nickname: string;
    avatar: string | null;
    createTime: string;
    updateTime: string;
}
```

## `sockjs.d.ts`

```ts
declare module 'sockjs-client/dist/sockjs.min.js' {
    import Client from 'sockjs-client';
    export default Client;
}
```

