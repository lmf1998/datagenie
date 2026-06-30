---
trigger: manual
alwaysApply: false
---
# 前端工程框架

本文档定义一套通用的前端工程代码生成规则


## 业务模块（菜单）结构

### 菜单模块表-中文


| 序号 | 一级菜单   | 二级菜单     | 三级菜单         | 一级模块     | 二级模块                  | 所属微服务 | 备注                        |
| ---- | ---------- | ------------ | ---------------- | ------------ | ------------------------- | ---------- | --------------------------- |
| 1    | 客户检索   | 高级检索     | -                | -            | -                         | 单客微服务 |                             |
| 2    | 客户检索   | 检索配置     | -                | -            | -                         | 单客微服务 |                             |
| 3    | 单客画像   | 客户视图     | -                | 基础信息     | -                         | 单客微服务 |                             |
| 4    | 单客画像   | 客户视图     | -                | 客户KYC      | -                         | 单客微服务 |                             |
| 5    | 单客画像   | 客户视图     | -                | 产品持有     | PPC速览                   | 单客微服务 |                             |
| 6    | 单客画像   | 客户视图     | -                | 产品持有     | 资负概览                  | 单客微服务 |                             |
| 7    | 单客画像   | 客户视图     | -                | 产品持有     | 财富类产品持有明细        | 单客微服务 |                             |
| 8    | 单客画像   | 客户视图     | -                | 产品持有     | 资产类产品持有明细        | 单客微服务 |                             |
| 9    | 单客画像   | 客户视图     | -                | 特色客群     | 代发企业工资发放情况      | 单客微服务 |                             |
| 10   | 单客画像   | 客户视图     | -                | 特色客群     | 代发资金分析              | 单客微服务 |                             |
| 11   | 单客画像   | 客户视图     | -                | 特色客群     | 代发专属产品/活动命中速览 | 单客微服务 |                             |
| 12   | 单客画像   | 客户视图     | -                | 收益账单     | 我的收益                  | 单客微服务 |                             |
| 13   | 单客画像   | 客户视图     | -                | 收益账单     | 我的持有                  | 单客微服务 |                             |
| 14   | 单客画像   | 客户视图     | -                | 收益账单     | 资产分析                  | 单客微服务 |                             |
| 15   | 单客画像   | 客户视图     | -                | 收益账单     | 收益日历                  | 单客微服务 |                             |
| 16   | 单客画像   | 客户视图     | -                | 互动服务历史 | 权益活动情况              | 单客微服务 |                             |
| 17   | 单客画像   | 客户视图     | -                | 互动服务历史 | 联络详情                  | 单客微服务 |                             |
| 18   | 单客画像   | 客户视图     | -                | 互动服务历史 | 互动日记                  | 单客微服务 |                             |
| 19   | 单客画像   | 客户视图     | -                | 互动服务历史 | 管户/经办历史             | 单客微服务 |                             |
| 20   | 单客画像   | 客户视图     | -                | 风险合规     | 行内风险信息              | 单客微服务 |                             |
| 21   | 单客画像   | 客户视图     | -                | 风险合规     | 外部基本信息              | 单客微服务 |                             |
| 22   | 单客画像   | 客户视图     | -                | 风险合规     | 外部司法信息              | 单客微服务 |                             |
| 23   | 单客画像   | 客户视图     | -                | 客户价值     | 资产变动                  | 单客微服务 |                             |
| 24   | 单客画像   | 客户视图     | -                | 客户价值     | 营收贡献                  | 单客微服务 |                             |
| 25   | 单客画像   | 客户视图     | -                | 客户价值     | 产品偏好                  | 单客微服务 |                             |
| 26   | 单客画像   | 客户视图     | -                | 客户价值     | 渠道偏好                  | 单客微服务 |                             |
| 27   | 单客画像   | 客户视图     | -                | 客户价值     | 触达偏好                  | 单客微服务 |                             |
| 28   | 单客画像   | 客户视图     | -                | 智能营销助手 | -                         | 单客微服务 |                             |
| 29   | 单客画像   | 视图配置     | -                | -            | -                         | 单客微服务 |                             |
| 30   | 客群画像   | 财富业务     | 等级迁徙分析     | -            | -                         | 客群微服务 |                             |
| 31   | 客群画像   | 南京分行     | 价值客户十六宫格 | -            | -                         | 客群微服务 |                             |
| 32   | 指标库管理 | 指标信息维护 | -                | -            | -                         | 指标微服务 | 指标编辑/删除/新增/权限配置 |
| 33   | 指标库管理 | 指标信息查询 | -                | -            | -                         | 指标微服务 | 指标定义和规则信息          |
| 34   | 指标库管理 | 指标结果查询 | -                | -            | -                         | 指标微服务 | 指标跑批结果                |
| 35   | 指标库管理 | 指标体系维护 | -                | -            | -                         | 指标微服务 | 指标体系维护                |
| 36   | 指标库管理 | 指标下钻管理 | -                | -            | -                         | 指标微服务 |                             |
| 37   | 指标库管理 | 指标运营分析 | -                | -            | -                         | 指标微服务 |                             |
| 38   | 指标库管理 | 指标监测     | -                | -            | -                         | 指标微服务 |                             |
| 39   | 系统管理   | 角色管理     | -                | -            | -                         | 系统微服务 |                             |
| 40   | 系统管理   | 菜单管理     | -                | -            | -                         | 系统微服务 |                             |
| 41   | 系统管理   | 操作日志     | -                | -            | -                         | 系统微服务 |                             |
| 42   | 系统管理   | 用户管理     | -                | -            | -                         | 系统微服务 |                             |
| 43   | 系统管理   | 下载中心     | -                | -            | -                         | 系统微服务 |                             |
| 44   | 系统管理   | 消息代办     | -                | -            | -                         | 系统微服务 |                             |
| 45   | 系统管理   | 公告管理     | -                | -            | -                         | 系统微服务 |                             |
| 46   | 系统管理   | 对外服务     | -                | -            | -                         | 系统微服务 |                             |
| 47   | 系统管理   | 机构管理     | -                | -            | -                         | 系统微服务 |                             |

### 菜单模块表-英文

| 序号 | 一级菜单          | 二级菜单           | 三级菜单             | 一级模块            | 二级模块              | 所属微服务        |
| ---- | ----------------- | ------------------ | -------------------- | ------------------- | --------------------- | ----------------- |
| 1    | customer-search   | advanced-search    | -                    | -                   | -                     | customer-service  |
| 2    | customer-search   | search-config      | -                    | -                   | -                     | customer-service  |
| 3    | customer-profile  | customer-view      | -                    | basic-info          | -                     | customer-service  |
| 4    | customer-profile  | customer-view      | -                    | customer-kyc        | -                     | customer-service  |
| 5    | customer-profile  | customer-view      | -                    | product-holdings    | ppc-overview          | customer-service  |
| 6    | customer-profile  | customer-view      | -                    | product-holdings    | asset-liability       | customer-service  |
| 7    | customer-profile  | customer-view      | -                    | product-holdings    | wealth-details        | customer-service  |
| 8    | customer-profile  | customer-view      | -                    | product-holdings    | asset-details         | customer-service  |
| 9    | customer-profile  | customer-view      | -                    | special-group       | payroll-corporation   | customer-service  |
| 10   | customer-profile  | customer-view      | -                    | special-group       | payroll-capital       | customer-service  |
| 11   | customer-profile  | customer-view      | -                    | special-group       | payroll-hit           | customer-service  |
| 12   | customer-profile  | customer-view      | -                    | income-statement    | my-income             | customer-service  |
| 13   | customer-profile  | customer-view      | -                    | income-statement    | my-holdings           | customer-service  |
| 14   | customer-profile  | customer-view      | -                    | income-statement    | asset-analysis        | customer-service  |
| 15   | customer-profile  | customer-view      | -                    | income-statement    | income-calendar       | customer-service  |
| 16   | customer-profile  | customer-view      | -                    | interaction-history | benefit-activity      | customer-service  |
| 17   | customer-profile  | customer-view      | -                    | interaction-history | contact-details       | customer-service  |
| 18   | customer-profile  | customer-view      | -                    | interaction-history | interaction-diary     | customer-service  |
| 19   | customer-profile  | customer-view      | -                    | interaction-history | handler-history       | customer-service  |
| 20   | customer-profile  | customer-view      | -                    | risk-compliance     | internal-risk         | customer-service  |
| 21   | customer-profile  | customer-view      | -                    | risk-compliance     | external-basic        | customer-service  |
| 22   | customer-profile  | customer-view      | -                    | risk-compliance     | external-judicial     | customer-service  |
| 23   | customer-profile  | customer-view      | -                    | customer-value      | asset-change          | customer-service  |
| 24   | customer-profile  | customer-view      | -                    | customer-value      | revenue-contribution  | customer-service  |
| 25   | customer-profile  | customer-view      | -                    | customer-value      | product-preference    | customer-service  |
| 26   | customer-profile  | customer-view      | -                    | customer-value      | channel-preference    | customer-service  |
| 27   | customer-profile  | customer-view      | -                    | customer-value      | engagement-preference | customer-service  |
| 28   | customer-profile  | customer-view      | -                    | marketing-assistant | -                     | customer-service  |
| 29   | customer-profile  | view-config        | -                    | -                   | -                     | customer-service  |
| 30   | group-profile     | wealth-business    | tier-migration       | -                   | -                     | group-service     |
| 31   | group-profile     | nanjing-branch     | sixteen-box-analysis | -                   | -                     | group-service     |
| 32   | indicator-library | info-maintenance   | -                    | -                   | -                     | indicator-service |
| 33   | indicator-library | info-query         | -                    | -                   | -                     | indicator-service |
| 34   | indicator-library | result-query       | -                    | -                   | -                     | indicator-service |
| 35   | indicator-library | system-maintenance | -                    | -                   | -                     | indicator-service |
| 36   | indicator-library | drill-down         | -                    | -                   | -                     | indicator-service |
| 37   | indicator-library | operation-analysis | -                    | -                   | -                     | indicator-service |
| 38   | indicator-library | monitoring         | -                    | -                   | -                     | indicator-service |
| 39   | system-management | role-management    | -                    | -                   | -                     | system-service    |
| 40   | system-management | menu-management    | -                    | -                   | -                     | system-service    |
| 41   | system-management | operation-log      | -                    | -                   | -                     | system-service    |
| 42   | system-management | user-management    | -                    | -                   | -                     | system-service    |
| 43   | system-management | download-center    | -                    | -                   | -                     | system-service    |
| 44   | system-management | message-center     | -                    | -                   | -                     | system-service    |
| 45   | system-management | announcement       | -                    | -                   | -                     | system-service    |
| 46   | system-management | external-services  | -                    | -                   | -                     | system-service    |
| 47   | system-management | org-management     | -                    | -                   | -                     | system-service    |

## 术语定义（统一口径，避免歧义）

| 术语              | 定义&示例                                                    |
| ----------------- | ------------------------------------------------------------ |
| 基础包路径        | 目标项目web代码的根包路径                                    |
| 末级菜单          | 菜单层级结构中最末端的节点（无下级菜单），如「客户检索」「高级检索」，「高级检索」为末级菜单 |
| 一级模块/二级模块 | 末级菜单下的业务模块层级，一级模块为顶层模块，二级模块为一级模块的子模块（无则为“-”） |
| kebab-case格式    | 全小写，单词间用短横线分隔，如 `product-holdings`、`order-items` |
| PascalCase格式    | 大驼峰命名，首字母大写，单词间无分隔，如 `ProductHoldings`、`OrderItems` |

## 页面复杂度分级通用判定

| 复杂度等级 | 通用判定条件                                                 | 示例（客户画像）                                             |
| ---------- | ------------------------------------------------------------ | ------------------------------------------------------------ |
| 低         | 末级菜单下无一级模块、二级模块                               | 客户检索-高级检索（无模块）                                  |
| 中         | 末级菜单下**仅存在一级模块（所有模块均无二级模块）**         | 一级菜单A-二级菜单B-一级模块C（仅一级模块）                  |
| 高         | 末级菜单下**同时包含两类场景：①仅一级模块（无二级模块） ②一级模块+二级模块**，或仅包含「一级模块+二级模块」 | 客户视图（同时有基础信息/客户KYC（仅一级）、产品持有+PPC速览（一级+二级））；<br>客户视图-产品持有（仅一级+二级模块） |


## 环境与依赖规范（强制）

- 技术栈：
  
  ```js
  {
      "dependencies": {
          "@ant-design/icons-vue": "7.0.1",
          "@antv/g6": "5.1.0",
          "@fortawesome/fontawesome-svg-core": "7.2.0",
          "@fortawesome/free-brands-svg-icons": "7.2.0",
          "@fortawesome/free-regular-svg-icons": "7.2.0",
          "@fortawesome/free-solid-svg-icons": "7.2.0",
          "@fortawesome/vue-fontawesome": "3.1.3",
          "@vueuse/core": "11.3.0",
          "@vueuse/head": "2.0.0",
          "ant-design-vue": "4.2.6",
          "axios": "1.13.6",
          "bowser": "2.14.1",
          "dayjs": "1.11.20",
          "dompurify": "3.3.3",
          "downloadjs": "1.4.7",
          "echarts": "5.6.0",
          "http-status-codes": "2.3.0",
          "lodash": "4.17.23",
          "mobile-detect": "1.4.5",
          "nprogress": "0.2.0",
          "pinia": "2.3.1",
          "vue": "3.5.30",
          "vue-router": "4.6.4",
          "vue-virtual-scroller": "2.0.0-beta.10",
          "vue3-lazyload": "0.3.8",
      },
      "devDependencies": {
          "@eslint/js": "9.39.4",
          "@tailwindcss/aspect-ratio": "0.4.2",
          "@tailwindcss/container-queries": "0.1.1",
          "@tsconfig/node20": "20.1.9",
          "@types/jsdom": "21.1.7",
          "@types/lodash": "4.17.23",
          "@types/node": "20.19.37",
          "@types/nprogress": "0.2.3",
          "@vitejs/plugin-vue": "5.2.4",
          "@vitest/coverage-v8": "3.2.4",
          "@vitest/eslint-plugin": "1.6.12",
          "@vitest/ui": "3.2.4",
          "@vue/eslint-config-typescript": "14.7.0",
          "@vue/test-utils": "2.4.6",
          "@vue/tsconfig": "0.5.1",
          "autoprefixer": "10.4.27",
          "eslint": "9.39.4",
          "eslint-config-prettier": "10.1.8",
          "eslint-plugin-vue": "9.32.0",
          "globals": "15.15.0",
          "jiti": "2.6.1",
          "jsdom": "24.1.3",
          "npm-run-all2": "7.0.2",
          "postcss": "8.5.8",
          "prettier": "3.8.1",
          "rollup-plugin-visualizer": "5.14.0",
          "sass": "1.98.0",
          "tailwindcss": "3.4.19",
          "typescript": "5.4.5",
          "typescript-eslint": "8.57.0",
          "vite": "6.4.1",
          "vite-plugin-compression": "0.5.1",
          "vite-plugin-remove-console": "2.2.0",
          "vite-plugin-vue-devtools": "7.7.9",
          "vitest": "3.2.4",
          "vue-eslint-parser": "9.4.3",
          "vue-tsc": "2.2.12"
      }
  }
  ```
  
- 版本锁定: `package.json`版本锁定到小版本，或者将`package-lock.json`也交给git管理

## 项目结构规范

**需根据菜单模块表中的内容生成对应目录**

### 基础结构

```txt
{项目英文名称}-frontend/ # 如 `test-frontend`
├── public/
│   ├── favicon.ico # 网站图标
│   └── robots.txt # 搜索引擎爬取规则
├── src/
│   ├── assets/ # 静态资源
│   │   ├── css/
│   │   │   └── tailwindcss.css # tailwindcss样式文件
│   │   ├── fonts/
│   │   ├── images/
│   │   └── json/
│   ├── axios/
│   │   ├── api/
│   │   └── index.ts
│   ├── components/ # 通用组件
│   ├── store/ # 通用仓库
│   ├── types/ # 类型定义
│   ├── router/ # 路由定义
│   ├── utils/ # 工具函数
│   ├── pages/ # 页面组件
│   ├── App.vue
│   └── main.ts
├── .editorconfig
├── .env
├── .env.development
├── .env.sit
├── .env.production
├── .prettierrc.js
├── env.d.ts
├── eslint.config.ts
├── index.html
├── package.json
├── package-lock.json
├── postcss.config.js
├── tailwind.config.js
├── tsconfig.json
├── tsconfig.app.json
├── tsconfig.node.json
├── tsconfig.vitest.json
└── vite.config.ts
```


### 工程根目录规则

- 项目中文名称为“客户画像”，英文名称为“Customer Portrait”
- 前端工程根目录采用 **kebab-case**命名：`{项目英文名称}-frontend`（如 `ams-frontend`）


### pages目录创建规则

- 规则：
  - `pages` 目录创建在 `/src` 目录下
  - 目录/文件名严格采用 **kebab-case** 命名法，与【菜单模块表】中的英文标识强绑定，保障语义一致（e.g., 客户检索：`customer-search`）
  - 为【菜单模块表】中的每一级菜单都创建一个文件夹，每个文件夹内都有一个`index.vue`文件
  - 如果末级菜单内存在一级模块，则在末级菜单的文件夹内创建一级模块的`components`目录
  - 如果一级模块内没有二级模块，则一级模块表示为一个根据【菜单模块表】中的英文标识命名的vue文件（e.g., 基础信息 ：`/src/pages/customer-profile/customer-view/components/basic-info.vue`）
  - 如果一级模块内包含二级模块，则一级模块表示为一个根据【菜单模块表】中的英文标识命名的文件夹（e.g., 产品持有：`/src/pages/customer-profile/customer-view/components/product-holdings/`），其中包含一个`index.vue`和二级模块构成的`components`文件夹，每个二级模块表示为一个根据【菜单模块表】中的英文标识命名的vue文件（e.g., PPC 速览：`/src/pages/customer-profile/customer-view/components/product-holdings/components/ppc-overview.vue`）

- ✅ 正例1：
  ```txt
  ├── pages/
  │ 	├── customer-search/ # 客户检索【一级菜单】
  │ 	│   ├── index.vue
  │ 	│   ├── advanced-search/ # 高级检索【二级菜单】
  │   │   │   └── index.vue
  ```
-   ✅ 正例2：
	```txt
	├── pages/
	│   ├── customer-profile/ # 单客画像【一级菜单】
	│ 	│   ├── index.vue
	│ 	│   ├── customer-view # 客户视图【二级菜单】
	│   │   │   ├── index.vue 
	│   │   │   └── components/ 
	│   │   │       ├── basic-info.vue # 基础信息【一级模块】
	│   │   │       ├── customer-kyc.vue # 客户KYC【一级模块】
	```
- ✅ 正例3：
	```txt
	├── pages/
	│   ├── customer-profile/ # 单客画像【一级菜单】
	│ 	│   ├── index.vue
	│ 	│   ├── customer-view # 客户视图【二级菜单】
	│   │   │   ├── index.vue 
	│   │   │   └── components/ 
	│   │   │       ├── product-holdings/ # 产品持有【一级模块】
	│   │   │       │   ├── index.vue
	│   │   │       │   │   ├── components/
	│   │   │       │   │   │   ├── ppc-overview.vue # PPC速览【二级模块】
	│   │   │       │   │   │   ├── asset-liability.vue # 资产概况【二级模块】
	```



### axios目录创建规则

- 规则：
  - `axios`目录创建在`/src`目录下
  - 目录/文件名严格采用**kebab-case** 命名法，与【菜单模块表】中的英文标识强绑定（e.g., 客户检索：`customer-search`）
  - `axios`目录下包含`index.ts`文件和`api/`目录
  - `api`目录文件按照【菜单模块表】分层：
    - 对于低中复杂度页面（末级菜单下无二级模块）：
      - 如果存在三级菜单，api文件的路径可以表示为`/src/axios/api/{一级菜单}/{二级菜单}/{三级菜单}.ts`
      - 如果不存在三级菜单，api文件的路径可以表示为`/src/axios/api/{一级菜单}/{二级菜单}.ts`
    - 对于高复杂度页面（末级菜单下有二级模块）：
      - 如果存在三级菜单，api文件的路径可以表示为`/src/axios/api/{一级菜单}/{二级菜单}/{三级菜单}/{一级模块}.ts`
      - 如果不存在三级菜单，api文件的路径可以表示为`/src/axios/api/{一级菜单}/{二级菜单}/{一级模块}.ts`
  
- ✅ 正例1：低复杂度页面
  ```txt
  ├── axios/
  │ 	├── index.ts
  │ 	└── api/
  │ 	  	├── customer-search/ # 客户检索【一级菜单】
  │ 	  	│   ├── advanced-search.ts # 高级检索【二级菜单】
  │ 	  	│   └── search-config.ts # 检索配置【二级菜单】
  ```
  
- ✅ 正例2：高复杂度页面
  ```txt
  ├── axios/
  │ 	├── index.ts
  │ 	└── api/
  │ 	  	├── customer-profile/ # 单客画像【一级菜单】
  │ 	  	│ 	├── customer-view/ # 客户视图【二级菜单】
  │ 	  	│ 	│ 	├── basic-info.ts # 基础信息【一级模块】
  │ 	  	│ 	│ 	├── customer-kyc.ts # 客户KYC【一级模块】
  │ 	  	│ 	│ 	├── product-holdings.ts # 产品持有【一级模块（包含二级模块）】
  ```



### router目录创建规则

- 规则：
  - `router`目录创建在`/src`目录下
  - `router`目录内必须创建一个`index.ts`文件，以及`routes`文件夹
  - `routes`内的每个文件都对应着【菜单模块表】中的一个一级菜单，文件名严格采用**kebab-case** 命名法，与【菜单模块表】中的英文标识强绑定（e.g., 客户检索：`/src/router/routes/customer-search.ts`）


- ✅ 正例：

  ```txt
  ├── router/
  │ 	├── index.ts
  │ 	└── routes/
  │ 	  	├── customer-search.ts # 客户检索【一级菜单
  │ 	  	├── customer-profile.ts # 客户画像【一级菜单】
  │ 	  	├── ...
  ```



### store目录创建规则

- 规则：
  - `store`目录创建在`/src`目录下
  - `store`目录下单独创建一个`common.ts`文件，文件名采用**kebab-case** 命名，该文件内容不能抽象生成，由研发人员自己开发编写代码
  - 每个【菜单模块表】的一级菜单对应一个`.ts`文件，文件名严格采用 **kebab-case** 命名法，与【菜单模块表】中的英文标识绑定（e.g., 客户检索：`/src/store/customer-search.ts`）
  - 针对该目录下的所有源代码文件，需基于 `vitest` 框架编写单元测试，测试文件命名方式为`{domain}.test.ts`，且单元测试的代码覆盖率需达到 **80%** 及以上
  
- ✅ 正例：

```txt
├── store/
│ 	├── common.ts # 通用store
│ 	├── customer-search.ts # 客户检索【一级菜单】
│ 	├── customer-profile.ts # 客户画像【一级菜单】
│ 	├── ...
```



### assets目录创建规则

- 规则：
	- `assets`目录创建在`/src`目录下
	- 目录/文件名严格采用 **kebab-case** 命名法，文件名不能包含中文
	- `assets`目录下根据资源类型创建`css`、`fonts`、`json`、`images`目录
	- `images`目录按【菜单模块表】分层：
	  - 对于低复杂度页面（末级菜单下无模块）：
	    - 如果存在三级菜单，文件的路径可以表示为`/src/assets/images/{一级菜单}/{二级菜单}/{三级菜单}/test.png`
	    - 如果不存在三级菜单，文件的路径可以表示为`/src/assets/images/{一级菜单}/{二级菜单}/test.png`
	  - 对于中高复杂度页面（末级菜单下有模块）：
	    - 如果存在三级菜单，文件的路径可以表示为`/src/assets/images/{一级菜单}/{二级菜单}/{三级菜单}/{一级模块}/test.png`
	    - 如果不存在三级菜单，文件的路径可以表示为`/src/assets/images/{一级菜单}/{二级菜单}/{一级模块}/test.png`
	  - 文件夹名称与【菜单模块表】中的英文标识强绑定，保障语义一致（e.g., 客户检索：`customer-search`）
- ✅ 正例：低复杂度页面
	```txt
    ├── assets/
    │   ├── css/
    │   ├── fonts/
    │       ├── json/
    │   └── images/
    │   │   ├── customer-search/ # 客户检索【一级菜单】
	│ 	│   │   ├── advanced-search/ # 高级检索【二级菜单】
	│ 	│   │   └── search-config/ # 检索配置【二级菜单】
	│ 	│   ├── ...
	```
	
- ✅ 正例：高复杂度页面
	```
    ├── assets/
    │   ├── css/
    │   ├── fonts/
    │   ├── json/
    │   └── images/
    │   │   ├── ...
    │   │   ├── customer-profile/ # 单客画像【一级菜单】
    │   │   │   ├── customer-view/ # 客户视图【二级菜单】
    │ 	│ 	│   │   ├── basic-info/ # 基础信息【一级模块】
    │ 	│ 	│ 	│   ├── customer-kyc/ # 客户KYC【一级模块】
    │ 	│ 	│ 	│   ├── product-holdings/ # 产品持有【一级模块】
	```

### types目录创建规则


- 规则：
  - `types`目录创建在`/src`目录下
  - 目录/文件名严格采用**kebab-case** 命名法，与【菜单模块表】中的英文标识强绑定（e.g., 客户检索：`customer-search`）
  - `types`目录下包含`common/`和`business`两个目录
  - `common/`目录下的文件不得随意生成
  - `business/` 目录文件按【菜单模块表】分层：
    - 对于低中复杂度页面（末级菜单下无二级模块）：
      - 如果存在三级菜单，types文件的路径可以表示为`/src/types/business/{一级菜单}/{二级菜单}/{三级菜单}.ts`
      - 如果不存在三级菜单，types文件的路径可以表示为`/src/types/business/{一级菜单}/{二级菜单}.ts`
    - 对于高复杂度页面（末级菜单下有二级模块）：
      - 如果存在三级菜单，types文件的路径可以表示为`/src/types/business/{一级菜单}/{二级菜单}/{三级菜单}/{一级模块}.ts`
      - 如果不存在三级菜单，types文件的路径可以表示为`/src/types/business/{一级菜单}/{二级菜单}/{一级模块}.ts`
  
- ✅ 正例1：低复杂度页面

  ```txt
  ├── types/
  │ 	├── common/
  │ 	└── business/
  │ 	  	├── customer-search/ # 客户检索【一级菜单】
  │ 	  	│   ├── advanced-search.ts # 高级检索【二级菜单】
  │ 	  	│   └── search-config.ts # 检索配置【二级菜单】
  ```

- ✅ 正例2：高复杂度页面
  ```txt
  ├── types/
  │ 	├── common/
  │ 	└── business/
  │ 	  	├── customer-profile/ # 单客画像【一级菜单】
  │ 	  	│ 	├── customer-view/ # 客户视图【二级菜单】
  │ 	  	│ 	│ 	├── basic-info.ts # 基础信息【一级模块】
  │ 	  	│ 	│ 	├── customer-kyc.ts # 客户KYC【一级模块】
  │ 	  	│ 	│ 	├── product-holdings.ts # 产品持有【一级模块（包含二级模块）】
  ```



### components目录创建规则

- `components`目录创建在`src`目录下
- 针对该目录下的所有源代码文件，需基于 `vitest` 框架编写单元测试，测试文件命名方式为`{domain}.spec.ts`，且单元测试的代码覆盖率需达到 **80%** 及以上
- 不得随意编写该目录下的具体文件



### utils目录创建规则

- `utils`目录创建在`src`目录下
- 针对该目录下的所有源代码文件，需基于 `vitest` 框架编写单元测试，测试文件命名方式为`{domain}.test.ts`，且单元测试的代码覆盖率需达到 **80%** 及以上
- 不得随意编写该目录下的具体文件



## 项目常规配置



### 代码风格与质量

#### EditorConfig(统一编辑器行为)

```
// .editorconfig
root = true

[*]
charset = utf-8
indent_style = space
indent_size = 4
end_of_line = lf
trim_trailing_whitespace = true
insert_final_newline = true
max_line_length = 100

[*.md]
trim_trailing_whitespace = false
```



#### Prettier(代码格式化)

```js
// .prettierrc.js
export default {
    useTabs: false, // 禁用Tab，统一用空格缩进
    tabWidth: 4, // 缩进4个空格
    endOfLine: 'lf', // 换行符用 LF
    printWidth: 100, // 每行代码最大字符数
    semi: true, // 语句末尾加分号
    singleQuote: true, // 字符串使用单引号(避免和HTML属性双引号冲突)
    trailingComma: 'es5', // 对象/数组加尾逗号，函数参数不加
    bracketSpacing: true, // 括号两内侧留空格
    bracketSameLine: true, // 标签闭合括号不换行
    arrowParens: 'avoid', // 箭头函数单个参数省略括号
    quoteProps: 'as-needed', // 对象属性仅在必要时加引号，(e.g., {name: 'xxx', 'user-name': 'xxx' })
    htmlWhitespaceSensitivity: 'css', // HTML空白符敏感度遵循CSS规则
    proseWrap: 'preserve', // Markdown文本保留手动换行
    singleAttributePerLine: false, // 多个属性不强制独占一行
    embeddedLanguageFormatting: 'auto', // 自动格式化嵌入在 HTML/MD 中的 JS/CSS 代码
};

```



#### ESLint(代码质量检查)

```ts
// eslint.config.ts
import { globalIgnores } from 'eslint/config';
import { defineConfigWithVueTs, vueTsConfigs } from '@vue/eslint-config-typescript';
import pluginVue from 'eslint-plugin-vue';
import pluginVitest from '@vitest/eslint-plugin';
import skipFormatting from 'eslint-config-prettier/flat';

export default defineConfigWithVueTs(
    {
        name: 'app/files-to-lint',
        files: ['**/*.{vue,ts,mts,js,mjs}'],
    },

    globalIgnores(['**/report/**', '**/dist/**', '**/dist-ssr/**']),

    ...pluginVue.configs['flat/essential'],
    vueTsConfigs.recommended,

    {
        files: ['**/*.{vue,ts,mts,js,mjs}'],
        rules: {
            'vue/no-mutating-props': 'off',
            'vue/multi-word-component-names': 'off',
            '@typescript-eslint/no-unused-vars': [
                'warn', // 级别：警告（不会阻断构建，只提示）
                {
                    argsIgnorePattern: '^_$', // 忽略以 "_" 开头的参数
                    varsIgnorePattern: '^_$', // 忽略以 "_" 开头的变量
                },
            ],
        },
    },

    {
        ...pluginVitest.configs.recommended,
        files: ['src/**/__tests__/*', 'src/**/*.{spec,test}.ts'],
    },

    skipFormatting
);

```



#### TSConfig(代码类型检查)

```json
// tsconfig.json
{
    "files": [],
    "references": [
        {
            "path": "./tsconfig.node.json"
        },
        {
            "path": "./tsconfig.app.json"
        },
        {
            "path": "./tsconfig.vitest.json"
        }
    ]
}
```

```json
// tsconfig.app.json
{
    "extends": "@vue/tsconfig/tsconfig.dom.json",
    "include": ["env.d.ts", "src/**/*", "src/**/*.vue"],
    "exclude": ["src/**/__tests__/*"],
    "compilerOptions": {
        "composite": true,

        // 不开启数组/对象索引越界风险检查（避免误判）
        "noUncheckedIndexedAccess": false,

        // `vue-tsc --build` produces a .tsbuildinfo file for incremental type-checking.
        // Specified here to keep it out of the root directory.
        "tsBuildInfoFile": "./node_modules/.tmp/tsconfig.app.tsbuildinfo",

        // Path mapping for cleaner imports.
        "paths": {
            "@/*": ["./src/*"]
        }
    }
}

```

```json
// tsconfig.node.json
{
    "extends": "@tsconfig/node20/tsconfig.json",
    "include": [
        "vite.config.*",
        "vitest.config.*",
        "cypress.config.*",
        "nightwatch.conf.*",
        "playwright.config.*",
        "eslint.config.*"
    ],
    "compilerOptions": {
        "composite": true,

        // Most tools use transpilation instead of Node.js's native type-stripping.
        // Bundler mode provides a smoother developer experience.
        "module": "preserve",
        "moduleResolution": "Bundler",

        // Disable emitting output during `vue-tsc --build`, which is used for type-checking only.
        "noEmit": true,

        // `vue-tsc --build` produces a .tsbuildinfo file for incremental type-checking.
        // Specified here to keep it out of the root directory.
        "tsBuildInfoFile": "./node_modules/.tmp/tsconfig.node.tsbuildinfo",

        // Include Node.js types and avoid accidentally including other `@types/*` packages.
        "types": ["node"]
    }
}

```

```json
// tsconfig.vitest.json
{
    "extends": "./tsconfig.app.json",
    "exclude": [],
    "compilerOptions": {
        "composite": true,

        // `vue-tsc --build` produces a .tsbuildinfo file for incremental type-checking.
        // Specified here to keep it out of the root directory.
        "tsBuildInfoFile": "./node_modules/.tmp/tsconfig.vitest.tsbuildinfo",

        // Vitest runs in a different environment than the application code.
        // Adjust lib and types accordingly.
        "lib": [],
        "types": ["node", "jsdom"]
    }
}

```

```ts
// env.d.ts
/// <reference types="vite/client" />

interface ImportMetaEnv {
    readonly VITE_API_BASE_PATH: string;
    readonly VITE_API_TARGET: string;
}

interface ImportMeta {
    readonly env: ImportMetaEnv;
}

```





### Git 配置

#### `.gitattributes`

```txt
# 基础设置: 自动检测文本文件，使用 LF 换行符
* text=auto eol=lf
# 合并策略: 避免冲突
*.json merge=union
```

#### `.gitignore`

```txt
# Logs
logs
*.log
npm-debug.log*
yarn-debug.log*
yarn-error.log*
pnpm-debug.log*
lerna-debug.log*

node_modules
.DS_Store
dist
dist-ssr
*.local

# Editor directories and files
.idea
*.suo
*.ntvs*
*.njsproj
*.sln
*.sw?

*.tsbuildinfo

.eslintcache

# Vite
*.timestamp-*-*.mjs
.vite/

# Report
/report/build
/report/coverage
/report/test

```



### TailwindCSS配置

#### `/src/assets/css/tailwindcss.css`

```css
@tailwind base;
@tailwind components;
@tailwind utilities;

```

#### `postcss.config.js`

```js
export default {
    plugins: {
        tailwindcss: {},
        autoprefixer: {},
    },
};

```

#### `tailwind.config.js`

```js
import aspectRatio from '@tailwindcss/aspect-ratio';
import containerQueries from '@tailwindcss/container-queries';

/** @type {import('tailwindcss').Config} */
export default {
    content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
    theme: {
        extend: {},
    },
    plugins: [aspectRatio, containerQueries],
    // darkMode: 'class'
    darkMode: ['selector', '[data-theme="dark"]'],
};

```



### 环境变量

#### `.env`

```
VITE_clientId = "ams-demo"
VITE_appName = "ams"
VITE_API_BASE_PATH=/api/v1
```

#### `.env.development`

```
VITE_API_TARGET = "http://localhost:8080/"
```


#### `.env.sit`

```
VITE_API_TARGET = "http://159.1.42.91:8080/"
```


#### `.env.production`

```
VITE_API_TARGET = "https://www.njcb.com.cn:8080/"
```

### 打包与测试

```ts
// vite.config.ts
import { fileURLToPath, URL } from 'node:url';

import { defineConfig, loadEnv } from 'vite';
import { configDefaults } from 'vitest/config';
import vue from '@vitejs/plugin-vue';
import viteCompression from 'vite-plugin-compression';
import { visualizer } from 'rollup-plugin-visualizer';
import removeConsole from 'vite-plugin-remove-console';
import vueDevTools from 'vite-plugin-vue-devtools';
import path from 'path';

// https://vitejs.dev/config/
export default defineConfig(({ command, mode }) => {
    console.info('command:', command);
    console.info('mode:', mode);

    const { VITE_API_TARGET, VITE_API_BASE_PATH } = loadEnv(mode, process.cwd());

    return {
        base: '/',
        server: {
            port: 8079,
            open: true,
            proxy: {
                [VITE_API_BASE_PATH]: {
                    ws: true,
                    secure: false,
                    target: VITE_API_TARGET,
                    changeOrigin: true,
                    maxBodySize: '140MB',
                },
            },
        },
        plugins: [
            vue(),
            vueDevTools(),
            removeConsole({
                includes: ['log', 'info'],
            }),
            visualizer({
                filename: new URL(`report/build/${mode}.html`, import.meta.url).pathname,
                // filename: path.resolve(__dirname, `build-report/${mode}.html`),
                gzipSize: true,
            }),
            viteCompression({
                algorithm: 'gzip', // 压缩算法，可选 'gzip' 或 'brotli'
                ext: '.gz', // 生成的压缩后缀
                threshold: 1024, // 仅压缩大于 1KB 的文件
                deleteOriginFile: false, // 是否删除原始文件（建议 false）
            }),
        ],
        resolve: {
            alias: {
                '@': fileURLToPath(new URL('./src', import.meta.url)),
                html2canvas: 'html2canvas-pro',
            },
        },
        css: {
            preprocessorOptions: {
                scss: {
                    api: 'modern-compiler', // or 'modern' 解决Legacy JS API is deprecated
                },
            },
        },
        build: {
            commonjsOptions: {
                transformMixedEsModules: true,
            },
        },
        test: {
            coverage: {
                enabled: true,
                all: true,
                reporter: ['html', 'text'],
                reportsDirectory: path.resolve(__dirname, 'report/coverage/'),
            },
            environment: 'jsdom',
            exclude: [...configDefaults.exclude, 'e2e/**'],
            reporters: ['verbose', 'html'], // 'default', 'verbose', 'dot',
            outputFile: {
                html: new URL('report/test/index.html', import.meta.url).pathname,
            },
            root: fileURLToPath(new URL('./', import.meta.url)),
        },
    };
});

```



### NPM命令

```json
// package.json
...
"scripts": {
    "dev": "vite --host",
    "preview": "vite preview",
    "type-check": "vue-tsc --build --force",
    "build-only": "vite build --mode production --emptyOutDir",
    "build": "run-s type-check lint \"build-only {@}\" --",
    "test:unit": "vitest --ui",
    "test:coverage": "vitest run --coverage",
    "lint": "eslint . --fix",
    "format": "prettier --write ."
},
...
```