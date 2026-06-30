---
trigger: manual
alwaysApply: false
---
# 前端通用编码规范

## 模块相关规范

### 模块导出规范

- 规则：优先使用**具名导出**，仅在默认导出语义明确时使用默认导出
- ❌ 反例：
  ```ts
  // /src/utils/date.ts
  export default {
    formatDate: (date) => { ... },
    parseDate: (str) => { ... }
  }
  ```
- ✅ 正例：
  ```ts
  // /src/utils/date.ts
  export function formatDate(date: Date): string { ... }
  export function parseDate(str: string): Date { ... }
  ```
  
### 路径别名规范

- 规则：必须在`vite.config.ts`中配置统一的路径别名，禁止使用相对路径`../`
- ❌ 反例：
  ```ts
  import { formatDate } from '../../utils/date' // 禁止多层相对路径
  ```
- ✅ 正例：
  ```ts
  // vite.config.ts
  import { resolve } from 'path'
  export default defineConfig({
    resolve: {
      alias: {
        '@': resolve(__dirname, 'src'),
        '@api': resolve(__dirname, 'src/axios/api'),
        '@components': resolve(__dirname, 'src/components')
      }
    }
  })
  ```



## 注释规范

- 规则：
  - 公共函数/组件必须写JSDoc注释，包含参数、返回值、功能描述
  - 复杂逻辑必须写行内注释，禁止无注释的"黑盒代码"
  - 无用代码直接删除，不得通过注释保留
  - 禁止无意义注释（如`// 声明变量`）
- ✅ 正例：
  ```ts
  /**
   * 格式化日期为指定格式
   * @param date 日期对象或字符串
   * @param format 格式化字符串，如YYYY-MM-DD
   * @returns 格式化后的日期字符串
   */
  export function formatDate(date: Date | string, format = 'YYYY-MM-DD'): string {
    // 处理日期字符串转换
    const targetDate = typeof date === 'string' ? new Date(date) : date
    // 核心格式化逻辑
    // ...
    return result
  }
  ```



## 前端安全规范

- 参数校验：
  - 调用后端业务接口必须执行严格的参数校验，包含类型校验、长度校验、值域校验及业务规则校验
  - 处理用户输入数据需做前置校验处理，针对`v-model.number`绑定值为`string|number`的特性，校验输入值为有效数字，避免非法数值进入业务流程
- 敏感信息脱敏：
  - 禁止控制台打印敏感信息，生产环境通过`vite-plugin-remove-console`插件仅保留`debug`（线上调试）、`warn`（风险提示）、`error`（异常排查）类日志输出，剔除`log`、`info`类非必要打印
  - 禁止通过前端缓存（`localStorage`/`sessionStorage`）存储完整敏感数据，仅可缓存脱敏后的数据或加密后的令牌。
	- 前端展示敏感金融数据必须脱敏：手机号（`138****1234`）、银行卡号（`6226****8888`）、身份证号（`110101********1234`）、交易金额（≥10万时隐藏末位，如`10****.00`）；
- XSS防护：
	- **仅**在Markdown 渲染等特殊场景下使用`v-html`，且必须通过`dompurify`库对渲染内容进行安全净化；常规场景统一采用`{{ }}`插值语法；在 JSP 等模板页面渐进式接入 Vue 时，则使用`v-text`以规避语法冲突
	- 生产环境页面需开启CSP（内容安全策略），限制脚本加载来源（仅允许官方域名）



## 错误处理规范

### 接口请求错误处理（强制）

- 异常捕捉： 
	- 所有异步业务请求必须在业务代码层通过 `try-catch` 显式捕获异常，禁止依赖全局捕捉
	- `catch` 块内需严格依据后端约定的响应码区分**请求成功**、**业务异常**（如参数错误、数据不存在）、**系统异常**三类场景，针对性执行业务提示、状态重置等操作
- 错误提示：
	- 避免通用提示掩盖具体问题，禁止仅打印日志不做实质处理
	- 业务接口报错时，前端需展示标准化提示（如 “交易处理中，请稍后重试”），禁止暴露后端原始报错信息（如“数据库连接失败”，“SQL语法错误”）
- 页面崩溃兜底：页面崩溃/白屏时，需展示金融业务友好的错误页（如“系统临时维护，请稍后访问”），并自动上报异常日志（仅包含非敏感信息）；


### 全局异常兜底处理（可选）

- 根据项目复杂度，评估是否开启全局异常捕获，避免设计过度或兜底缺失
- 配置 Vue 全局错误处理器，捕获组件渲染、生命周期、响应式等框架内部异常
- 全局监听未处理 Promise 与原生 JS 错误，实现多层兜底，形成“局部 try-catch + 框架异常捕获 + 全局原生错误监听”的多层兜底机制
- 接口、框架、原生等所有异常统一上报，包含错误类型、堆栈信息、浏览器版本、页面 URL、触发时间等信息，便于快速定位问题。



## 持久化规范

### LocalStorage

- 使用场景：长期留存的非敏感数据、用户主动设置的偏好配置、需跨会话保留的轻量业务草稿

- 具体示例：

  | 数据类型     | 键命名                | 值示例           |
  | ------------ | --------------------- | ---------------- |
  | 用户主题偏好 | `prefer-theme` | `"dark"` / `"light"` |
  | 表单草稿（未提交） | `order-draft` | `"{\"orderNo\":\"\",\"amount\":0,\"goods\":[]}"` |

### SessionStorage

- 使用场景：单次会话内有效、页面刷新保留但标签页关闭清空的临时数据、页面间临时传参

- 具体示例：

  | 数据类型     | 键命名                | 值示例           |
  | ------------ | --------------------- | ---------------- |
  | 用户令牌 | `token` | `"Bearer eyJhbGciOiJ****"` |
  | 跳转参数 | `pre-route` | `"/blog"` |

