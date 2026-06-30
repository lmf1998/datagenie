---
trigger: manual
alwaysApply: false
---
## pom配置

### 1. **根目录** `pom.xml` 

- **角色**：整个项目的"宪法"。
- **Packaging**：必须是 `pom`。
- 核心职责：
  - **`<modules>`**：声明直接子模块（`{business-name}-service`, `common-module`, `gateway-service`）。
  - **`<properties>`**：**统一所有技术栈版本**（Java 版本, Spring Boot Version, Spring Cloud Version, Alibaba Version, MyBatis-Plus Version 等）。
  - **`<dependencyManagement>`**：**最关键部分**。锁定所有第三方库的版本（Spring Boot Starter, Cloud, Nacos, Lombok, Hutool 等）。子模块引用这些依赖时**不需要写版本号**，确保全项目版本一致。
  - **`<build>`**：定义全局插件配置（compiler, resources, surefire）。
  - `<pluginManagement>`中spring-boot-maven-plugin须显式声明`<executions><execution><goals><goal>repackage</goal></goals></execution></executions>`。项目使用自定义父POM而非spring-boot-starter-parent，缺少该声明会导致repackage目标不绑定到package阶段，生成的Jar仅为几KB的空壳。

#### 1.1 **依赖版本清单**

以下依赖版本必须在根`pom.xml`的`<properties>`中定义：

| 依赖类别 | Maven坐标 | 版本属性 | 适用场景 |
| :--- | :--- | :--- | :--- |
| **Sa-Token** | `cn.dev33:sa-token-spring-boot-starter` | `${sa-token.version}` | 用户认证、Token管理 |
| **Sa-Token Redis** | `cn.dev33:sa-token-redis-jackson` | `${sa-token.version}` | Token持久化到Redis |
| **Redis** | `org.springframework.boot:spring-boot-starter-data-redis` | Spring Boot管理 | 用户缓存、会话存储 |
| **Security Crypto** | `org.springframework.security:spring-security-crypto` | `${spring-security.version}` | 密码加密(BCrypt) |
| **Hutool** | `cn.hutool:hutool-all` | `${hutool.version}` | 工具类库 |
| **MapStruct** | `org.mapstruct:mapstruct` | `${mapstruct.version}` | 对象转换 |
| **MyBatis-Plus** | `com.baomidou:mybatis-plus-boot-starter` | `${mybatis.plus.version}` | 数据库访问 |
| **Knife4j** | `com.github.xiaoymin:knife4j-openapi2-spring-boot-starter` | `${knife4j.version}` | 接口文档 |

**版本属性定义示例（根pom.xml的`<properties>`中）：**
```xml
<properties>
    <!-- 基础框架版本 -->
    <spring.boot.version>2.7.18</spring.boot.version>
    <spring.cloud.version>2021.0.8</spring.cloud.version>
    <spring.cloud.alibaba.version>2021.0.5.0</spring.cloud.alibaba.version>
    
    <!-- 安全认证相关 -->
    <sa-token.version>1.37.0</sa-token.version>
    <spring-security.version>5.7.11</spring-security.version>
    
    <!-- 工具类库 -->
    <hutool.version>5.8.27</hutool.version>
    <mapstruct.version>1.5.5.Final</mapstruct.version>
    <mybatis.plus.version>3.5.4</mybatis.plus.version>
    <knife4j.version>4.0.0</knife4j.version>
</properties>
```

#### 1.2 **依赖添加位置规则**

| 模块 | 可添加的依赖类型 |
| :--- | :--- |
| **common-module/pom.xml** | 通用基础设施依赖：Sa-Token、Redis、Security Crypto、Hutool、Lombok |
| **业务微服务/pom.xml** | 业务专属依赖：MyBatis-Plus、MapStruct、Knife4j、业务API模块 |

### 2. `common-api/pom.xml` **(及子模块** `customer-api` **等)**

- **角色**：微服务间的契约定义层。
- **Packaging**：父工程为 `pom`，子模块（如 `customer-api`）为 `jar`。
- 核心职责：
  - **`<parent>`**：继承根 POM。
  - **`<dependencies>`**：仅包含最基础的依赖（如 Lombok, Validation API）。**严禁**引入 Spring Web、MyBatis 等重量级依赖，确保 API 包轻量级，方便被其他服务引用。
  - **结构**：`common-api` 作为聚合父工程，管理 `customer-api`, `group-api` 等子模块。

### 3.  `common-module/pom.xml`

- **角色**：基础工具库。
- **Packaging**：`jar`。
- 核心职责：
  - **`<parent>`**：继承根 POM。
  - **`<dependencies>`**：引入通用依赖（Lombok, Hutool, Jackson, Servlet API 等）。**注意**：通常不包含 Spring Boot Web Starter，以保持轻量，除非需要自动配置类。
  - **被依赖**：其他所有模块（`{business-name}-service`, Gateway）都需要在它们的 POM 中依赖它。

### 4. `{business}-service/pom.xml`

- **角色**：完整业务运行单元。
- **Packaging**：`jar`。
- 核心职责：
  - **`<parent>`**：继承 `根目录/pom.xml`。
  - `<dependencies>`：
    - 依赖微服务调用api相关包 ：为了注入 Feign Client 或使用共享 DTO。
    - 依赖 `common-module`。
    - 依赖 Spring Boot Starters (Web)。
    - 依赖 Spring Cloud Starters (Nacos Discovery/Config, LoadBalancer)。
    - 依赖持久层 (MyBatis-Plus, Mysql)。
    - 依赖 Knife4j (文档)。
  - **`<build>`**：配置 `spring-boot-maven-plugin` 打包成可执行 Jar。子模块的`<plugins>`中声明plugin即可，版本和configuration从根POM的`<pluginManagement>`继承。

### 5. `gateway-service/pom.xml`

- **角色**：流量入口。
- **Packaging**：`jar`。
- 核心职责：
  - **`<parent>`**：继承根 POM 。
  - `<dependencies>`：
    - 依赖 `common-module` (用于统一返回结果 Result)。
    - 依赖 `spring-cloud-starter-gateway` (**严禁**依赖 `spring-boot-starter-web`，会冲突)。
    - 依赖 Nacos Discovery/Config。
