---
trigger: manual
alwaysApply: false
---
# 1. 文档说明
本文档定义一套通用的后端工程代码生成规则，核心基于菜单-模块层级结构分级生成代码，不绑定具体业务项目，仅需修改目标项目的「基础信息」、「微服务映射表」、「菜单模块表-中文」、「菜单模块表-英文」即可复用。规则覆盖工程目录结构、命名规范、不同复杂度页面的代码分层逻辑，保障工程结构化、可维护、可拓展。

# 2. 技术栈
| 配置项         | 说明| 备注|
|----------------|--------------------------------------|-------------------------------------------|
| 后端技术栈     | OpenJDK 1.8.0_392 + Spring Boot 2.7.18 + Spring Cloud 2021.0.8 + Spring Cloud Alibaba 2.2.7 + MyBatis-Plus 3.5.4 +H2 Database 2.1.214 + Knife4j 4.0.0 | 可按需修改版本，但需严格遵循版本兼容规则、信创要求|
| 中间件 | Redis7.0.15 + Nacos 2.2.4 +Sentinel 1.8.7 + Seata 1.6.1 + Gateway 3.1.8 + OpenFeign 3.1.8 + LoadBalancer 3.1.8 + TongWeb 7.0 | 可按需修改版本，但需严格遵循版本兼容规则、信创要求 |



# 3. 术语定义
| 术语              | 定义&示例                                                    |
| ----------------- | ------------------------------------------------------------ |
| 基础包路径        | 目标项目Java代码的根包路径，格式为 `{com/njcb/{微服务英文标识小写}`，如`retrieval-service`  -> `com/njcb/retrieval` |
| 末级菜单          | 菜单层级结构中最末端的节点（无下级菜单），如「客户视图」「高级检索」 |
| 一级模块/二级模块 | 末级菜单下的业务模块层级，一级模块为顶层模块，二级模块为一级模块的子模块（无则为“-”） |
| kebab-case格式    | 全小写，单词间用短横线分隔，如 `product-holdings`、`order-items` |
| PascalCase格式    | 大驼峰命名，首字母大写，单词间无分隔，如 `ProductHoldings`、`OrderItems` |


# 4. 页面复杂度分级通用判定
| 复杂度等级 | 通用判定条件                                 |
|------------|----------------------------------------------|
| 低         | 末级菜单下无一级模块、二级模块               |
| 中         | 末级菜单下**仅存在一级模块（所有模块均无二级模块）** |
| 高         | 末级菜单下**同时包含两类场景：①仅一级模块（无二级模块） ②一级模块+二级模块**，或仅包含「一级模块+二级模块」 |

# 5. 后端工程框架

## 5.1. 工程根目录结构
- 后端工程根目录命名：`{项目英文名称}-backend`（如 `customer-portrait-backend`）；

- 根目录下按微服务维度划分子目录，目录名与「微服务映射表」中“英文标识”完全一致（kebab-case）。

- 后端工程根目录参考[微服务映射表](#微服务映射表)，[菜单模块表-中文](#菜单模块表-中文), [菜单模块表-英文](#菜单模块表-英文), 推荐目录结构如下:

  ```
  {项目英文名称}-backend/                # 如customer-portrait-backend
  ├── pom.xml                                     # 根父工程
  │
  ├── common-api/                                 # feign api微服务接口调用层
  │   ├── pom.xml                                 
  │   ├── {微服务1标识}-api/                      # {微服务1名称} API 模块 额。e.g.customer-api
  │   │   ├── src/main/java/{基础包路径}.api/ # customer-service -> com.njcb.customer.api
  │   │   │   ├── client/                         # Feign 客户端接口
  │   │   │   └── dto/                            # 服务间传输对象 (DTO)
  │   │   └── pom.xml
  │   ├── {微服务2标识}-api/                      # {微服务2名称} API 模块，结构同{微服务1标识}-api
  │   ├── {微服务3标识}-api/                      # {微服务3名称} API 模块，结构同{微服务1标识}-api
  │   └── {微服务4标识}-api/                      # {微服务4名称} API 模块，结构同{微服务1标识}-api
  │
  ├── {微服务1标识}-service/                      # {微服务1名称}微服务实现
  │   ├── src/
  │   │   ├── main/
  │   │   │   ├── java/{基础包路径}/
  │   │   │   │   ├── controller/                 # 控制层
  │   │   │   │   ├── service/                    # 业务逻辑层
  │   │   │   │   │   ├── impl/                   # 业务实现
  │   │   │   │   │   └── [接口定义]
  │   │   │   │   ├── mapper/                   	# 数据库访问层
  │   │   │   │   ├── convert/                    # 对象转换 (MapStruct)
  │   │   │   │   ├── model/
  │   │   │   │   │   ├── entity/                 # 数据库实体
  │   │   │   │   │   ├── dto/
  │   │   │   │   │   │   ├── request/            # 前端入参
  │   │   │   │   │   │   ├── aggregate/          # 多表聚合结果
  │   │   │   │   │   │   ├── daas/               # DAAS 交互对象
  │   │   │   │   │   │   └── esc/                # ESC 交互对象
  │   │   │   │   │   └── vo/                     # 视图对象,返回给前端
  │   │   │   │   ├── common/
  │   │   │   │   │   ├── util/
  │   │   │   │   │   ├── annotation/
  │   │   │   │   │   └── config/
  │   │   │   │   └── {微服务1标识PascalCase}ServiceApplication.java
  │   │   │   └── resources/
  │   │   │       ├── application.yml
  │   │   │       ├── application-dev.yml
  │   │   │       ├── application-sit.yml
  │   │   │       ├── application-uat.yml
  │   │   │       ├── application-prod.yml
  │   │   │       ├── log/
  │   │   │       │   └── logback-spring.xml
  │   │   │       ├── mybatis/
  │   │   │       │   └── mapper/
  │   │   │       └── sql/
  │   │   │       ├── init/
  │   │   │       ├── data/
  │   │   │       ├── migrate/
  │   │   │       └── rollback/
  │   │   └── test/
  │   │       ├── java/{基础包路径}/
  │   │       │   ├── controller/
  │   │       │   ├── service/
  │   │       │   ├── mapper/
  │   │       │   ├── daas/
  │   │       │   ├── esc/
  │   │       │   ├── common/
  │   │       │   └── {微服务1标识PascalCase}ServiceApplicationTests.java
  │   │       └── resources/
  │   │           ├── application.yml
  │   │           ├── application-test.yml
  │   │           ├── mybatis/
  │   │           │   └── mapper/
  │   │           ├── log/
  │   │           │   └── logback-test.xml
  │   │           └── sql/
  │   │           ├── init/
  │   │           ├── data/
  │   │           ├── migrate/
  │   │           └── rollback/
  │   └── pom.xml
  │
  ├── {微服务2标识}-service/                      # {微服务2名称}服务实现 (结构同{微服务1标识}-service)
  ├── {微服务3标识}-service/                      # {微服务3名称}服务实现 (结构同{微服务1标识}-service)
  ├── {微服务4标识}-service/                      # {微服务4名称}服务实现 (结构同{微服务1标识}-service)
  │
  ├── common-module/                              # 通用公共模块
  │   ├── src/
  │   │   ├── main/
  │   │   │   ├── java/{基础包路径}/
  │   │   │   │   ├── constant/                   # 全局常量
  │   │   │   │   │   ├── global/                 # 全局通用常量（跨微服务/全工程复用）
  │   │   │   │   │   │   ├── GlobalConstant.java # 全局基础常量（如分页、编码、超时）
  │   │   │   │   │   │   └── BusinessTypeConstant.java # 全局业务类型常量
  │   │   │   │   │   └── framework/              # 框架级常量（如框架配置、第三方组件）
  │   │   │   │   │       ├── MyBatisConstant.java
  │   │   │   │   │       ├── SecurityConstant.java
  │   │   │   │   │       └── FeignConstant.java
  │   │   │   │   ├── enums/                      # 业务枚举
  │   │   │   │   ├── exception/                  # 全局异常
  │   │   │   │   ├── util/                       # 通用工具
  │   │   │   │   ├── config/                     # 通用配置
  │   │   │   │   ├── manager/                    # 访问外部数据的manager, 包含DaasManager和EscManager
  │   │   │   │   ├── log/                        # 日志处理
  │   │   │   │   └── result/                     # 统一返回
  │   │   │   └── resources/
  │   │   │       └── log/
  │   │   │           └── logback-common.xml      # 业务微服务的日志配置文件
  │   │   └── test/
  │   └── pom.xml
  │
  ├── gateway-service/                            # 网关服务
  │   ├── src/
  │   │   ├── main/
  │   │   │   ├── java/{基础包路径}/
  │   │   │   │   ├── GatewayServiceApplication.java
  │   │   │   │   ├── config/                     # 配置类
  │   │   │   │   ├── filter/                     # 过滤器
  │   │   │   │   └── handler/                    # 处理器
  │   │   │   └── resources/
  │   │   │       ├── application.yml
  │   │   │       ├── application-dev.yml
  │   │   │       ├── application-sit.yml
  │   │   │       ├── application-uat.yml
  │   │   │       ├── application-prod.yml
  │   │   │       └── log/
  │   │   │   	    ├── logback-common.xml     	# gateway日志配置文件             
  │   │   │           └── logback-gateway.xml     # gateway日志配置文件
  │   │   └── test/
  │   │       ├── application.yml
  │   │       ├── application-test.yml
  │   │       └── log/
  │   │           └── logback-test.xml
  │   └── pom.xml
  │
  └── README.md
  ```
  
  

## 5.2 微服务目录命名规则

(1) 微服务目录名严格采用 **kebab-case** 命名法，与文档中“微服务名称表”中“英文标识”完全一致；
(2) 示例：检索微服务→`retrieval-service`

## 5.3 Java包路径生成规则

| 层级/文件             | 生成规则                                                     |
| --------------------- | ------------------------------------------------------------ |
| `src/`                | 微服务目录下的核心源码目录，分为`main/`（主代码）和`test/`（测试代码）两个平级子目录 |
| `src/main/java/`      | 业务代码根目录，仅存放Java业务逻辑代码，不包含配置文件       |
| `src/main/resources/` | 主环境资源目录，存放配置文件、SQL脚本、静态资源等非代码类资源 |
| `src/test/`           | 测试代码/资源目录，与`main/`平齐，结构与`main/`镜像（如`test/java/`对应`main/java/`） |
| `pom.xml`             | 必选文件，Maven依赖配置文件                                  |
| `README.md`           | 必选文件，微服务说明文档，默认生成空模板                     |

### 5.3.1 基础包路径规则
- 固定格式：`src/main/java` 下基础包路径为 `com/njcb/{微服务英文标识小写}`；
  - 示例1：`customer-service`→`com/njcb/customer`。
  - 示例2：  `group-service`→`com/njcb/group`。

### 5.3.2 启动类通用规则
- 位置：基础包路径根目录（如 `com/njcb/customer/CustomerServiceApplication.java`）；
- 命名：`{微服务英文标识PascalCase}Application.java`（微服务英文标识转PascalCase，如 `retrieval-service`→`RetrievalServiceApplication`）；
- 核心注解：默认包含框架启动注解（如Spring Boot的`@SpringBootApplication`）。