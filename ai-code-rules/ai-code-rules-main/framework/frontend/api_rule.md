---
trigger: manual
alwaysApply: false
---
# api模块规范



## `index.ts`规范


- 规则：
    - 全局仅创建唯一的 Axios 实例，集中管理基础配置
    - 请求拦截器统一添加`Authorization`和`Content-Type`通用请求头
    - 响应拦截器统一处理认证错误和网络错误
      - 统一处理权限与认证类异常（如 token 过期、无访问权限等），触发异常时自动执行标准化处理逻辑（如跳转登录页、清空无效凭证）
      - 增加网络层面异常提示，覆盖请求超时、网络断开、服务器繁忙等场景，给出用户可理解的友好提示（如 “网络连接超时，请检查网络”，“系统繁忙，请稍后重试”）
    - 开发环境在拦截器中打印请求 / 响应日志，生产环境关闭，便于调试且不暴露敏感信息
- ✅ 正例：
  ```ts
  // /src/axios/index.ts
  import axios from 'axios';
  import {TOKEN} from "@/constants/LocalStorageConstant";
  import {useUserStore} from "@/stores/users";
  import router from '@/router';
  import {message} from "ant-design-vue";
  import {REQUEST_TIMEOUT, BUSINESS_CODE} from "@/utils/constant";
  
  const config = {
      timeout: REQUEST_TIMEOUT,
      baseURL: import.meta.env.VITE_API_BASE_PATH,
  };
  const _axios = axios.create(config);
  
  _axios.interceptors.request.use(
      (config) => {
          // NProgress.start();
          const token = localStorage.getItem(TOKEN);
          if (token) {
              config.headers["Authorization"] = token;
          }
          return config;
      },
      (error) => {
          return Promise.reject(error);
      }
  )
  
  _axios.interceptors.response.use(
      (response) => {
          // NProgress.done();
          if (response.data.code <= 0) {
              console.log(`code ${response.data.code}: ${response.data.message}`);
              if (response.data.code === BUSINESS_CODE.TOKEN_INVALID || response.data.code === BUSINESS_CODE.TOKEN_EXPIRED) {
                  useUserStore().clear();
                  router.go(0);
                  return Promise.reject("令牌失效/错误");
              }
          }
          return response;
      },
      (error) => {
          if (error.code === 'ECONNABORTED') {
              // 网络超时（包括前端主动超时、断网导致的超时）
              message.error({content: '请求超时，请稍后重试', class: 'ant-message-notice-custom', duration: 2});
          } else if (error.code === 'ERR_NETWORK') {
              // 纯网络异常（断网、DNS解析失败、网络链路中断等）
              message.error({content: '网络异常，请检查网络连接后重试', class: 'ant-message-notice-custom', duration: 2});
          }else if(error.code === 'ERR_BAD_RESPONSE'){
              // 服务器响应异常
              if(!document.querySelector('.ant-message-error')){
                  message.error({content: '系统繁忙，请稍后重试', class: 'ant-message-notice-custom', duration: 2});
              }
          }
          return Promise.reject(error);
      }
  )
  
  export default _axios;
  ```





## 特定接口规范


- 规则：
  - 配置：
  	- 接口文件顶部统一导入 axios 实例，禁止重复导入或使用不同 axios 实例
  	- URL 路径统一使用相对路径，避免硬编码
    - `SERVICE` 常量取自 Spec `基本信息.md` 中的「所属微服务英文标识」，并去掉`-service` 后缀
	- 命名：
    - 接口函数命名遵循「动词 + 名词」格式（如 `getUserList`、`createOrder`），语义化明确
    - 动词需统一规范：查询用`get/query`、新增用`create/add`、更新用`update/edit`、删除用`delete/remove`、提交用`submit`、确认用`confirm`
		- 名词使用驼峰命名，避免缩写（除非是行业通用缩写如`ID`/`API`），禁止拼音 / 中英文混用
		- 批量操作需在命名中体现，如`batchDeleteUsers`、`batchUpdateOrders`
	- 入参：
		- 入参统一使用`params`（GET 请求）/`data`（POST/PUT 请求）作为参数名，禁止零散传参
		- 接口函数需保留扩展能力，支持传入自定义配置（如`config`参数），覆盖全局配置
- ✅ 正例：
  ```ts
  // 特定接口模块
  const SERVICE = "system"; // 来自 system-service 去除 -service 后缀
  import axios from "@/axios/index";
  
  export function queryCards(params, config = {}) {
  	return axios({
  		url: `/${SERVICE}/systemManagement/orgManagement/query`,
  		method: "get"
      params: params,
      ...config // 支持自定义超时、取消令牌等
  	})
  }
  ```