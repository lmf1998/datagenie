---
trigger: manual
alwaysApply: false
---
# resources目录规则

## 1. application.yml 主配置文件规则

**定位与职责**：项目的**公共基线配置**。仅包含所有环境共享的、不敏感的配置项。严禁在此文件中填写数据库密码、生产环境地址等敏感信息。

**核心规则**：

- 格式规范：
  - 必须使用 YAML 格式（`.yml`），禁止使用 `.properties`。
  - 缩进必须使用 **2 个空格**，严禁使用 Tab 键。
  - 键值对冒号 `:` 后必须跟一个空格。
  - 层级结构清晰，建议按 `server` -> `spring` -> `mybatis` -> `custom` 顺序排列。
- 禁止内容：
  - 禁止硬编码具体的数据库 URL、用户名、密码。
  - 禁止配置特定环境的 Nacos 地址或 Redis 集群地址（应放在环境配置文件中）。

## 2. 多环境配置文件（application-{env}.yml）

**定位与职责**：针对特定部署环境（开发、测试、预发、生产）的**差异化配置**。Spring Boot 会根据 `spring.profiles.active` 自动加载对应文件并覆盖主配置。

**环境命名规范**：

- `dev`：本地开发环境。
- `sit`：系统集成测试环境 (System Integration Test)。
- `uat`：用户验收测试环境 (User Acceptance Test)。
- `prod`：生产环境。

**核心规则**：

- **最小化原则**：仅包含与 `application.yml` 不同的配置项（覆盖模式）。不要重复复制所有配置。
- **敏感信息管理**：
  - **数据库**：必须包含完整的 `spring.datasource` 配置（URL, username, password, driver-class-name）。
  - **中间件**：Redis、RabbitMQ/RocketMQ、Elasticsearch 的连接信息及认证凭证。
  - **第三方接口**：外部系统调用的 AppKey/Secret。
- **资源隔离**：
  - 不同环境的线程池大小、连接池大小（HikariCP）应根据服务器配置差异化设置（prod > uat > sit/dev）。

## 3. MyBatis 配置规则

- 存放多表联合查询的sql语句

## 4. SQL脚本规则

- 目录路径：`src/main/resources/sql/`，按“环境+功能”拆分：
  - `init/`：库表初始化脚本（`{fileId}-{模块英文名称-kebab-case}-schema.sql`），如`01-product-holdings-schema.sql`；
  - `data/`：测试数据脚本（仅dev/sit环境，`{fileId}-{模块英文名称-kebab-case}-data.sql`）；
  - `migrate/`：版本升级脚本（按版本号命名，版本号和投产日期关联，如`V{yyyyMMdd}__add-customer-risk-field.sql`）；
  - `rollback/`: 回滚脚本,暂时不维护
- 脚本命名：需关联菜单模块表的模块英文名称，禁止无语义命名（如`sql/init/temp.sql`）。
- **占位文件**：若`init/`、`data/`、`migrate/`、`rollback/`目录为空，每个目录须放置`.gitkeep`占位文件。Git不追踪空目录，Maven Resources Plugin默认`includeEmptyDirs=false`跳过空目录，缺少占位文件会导致Jar中目录缺失、`spring.sql.init.schema-locations`解析时报FileNotFoundException。

## 5. 日志配置规则

​		**目录结构**：common-module模块下存放logback-common.xml, 业务微服务存放logback-spring.xml， 网关微服务存放logback-gateway.xml文件, 详细配置信息参考下面。

# 配置信息示例

## 通用模块

### 日志配置

**logback-common.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<included>

    <!-- ================== 公共属性定义 ================== -->

    <!-- 日志根目录 -->
    <property name="LOG_HOME"
              value="../logs/${ENV}/${APP_NAME}"/>

    <!-- 日志格式 -->
    <property name="LOG_PATTERN"
              value="%d{yyyy-MM-dd HH:mm:ss.SSS} | traceId=%X{traceId} | %-5level | %logger{36} | %msg%n"/>


    <!-- ================== 控制台日志 ================== -->

    <appender name="CONSOLE"
              class="ch.qos.logback.core.ConsoleAppender">

        <encoder charset="UTF-8">
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>

    </appender>


    <!-- ================== 运行日志 app.log ================== -->

    <appender name="APP_FILE"
              class="ch.qos.logback.core.rolling.RollingFileAppender">

        <file>${LOG_HOME}/app.log</file>

        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">

            <fileNamePattern>
                ${LOG_HOME}/history/app.%d{yyyy-MM-dd}.%i.log
            </fileNamePattern>

            <maxFileSize>50MB</maxFileSize>

            <maxHistory>30</maxHistory>

        </rollingPolicy>

        <encoder charset="UTF-8">
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>

    </appender>


    <!-- ================== WARN日志 ================== -->

    <appender name="WARN_FILE"
              class="ch.qos.logback.core.rolling.RollingFileAppender">

        <file>${LOG_HOME}/warn.log</file>

        <filter class="ch.qos.logback.classic.filter.ThresholdFilter">
            <level>WARN</level>
        </filter>

        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">

            <fileNamePattern>
                ${LOG_HOME}/history/warn.%d{yyyy-MM-dd}.log
            </fileNamePattern>

            <maxHistory>30</maxHistory>

        </rollingPolicy>

        <encoder charset="UTF-8">
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>

    </appender>


    <!-- ================== ERROR日志 ================== -->

    <appender name="ERROR_FILE"
              class="ch.qos.logback.core.rolling.RollingFileAppender">

        <file>${LOG_HOME}/error.log</file>

        <filter class="ch.qos.logback.classic.filter.ThresholdFilter">
            <level>ERROR</level>
        </filter>

        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">

            <fileNamePattern>
                ${LOG_HOME}/history/error.%d{yyyy-MM-dd}.log
            </fileNamePattern>

            <maxHistory>30</maxHistory>

        </rollingPolicy>

        <encoder charset="UTF-8">
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>

    </appender>


    <!-- ================== 操作日志 operate.log ================== -->

    <appender name="OPERATE_FILE"
              class="ch.qos.logback.core.rolling.RollingFileAppender">

        <file>${LOG_HOME}/operate.log</file>

        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">

            <fileNamePattern>
                ${LOG_HOME}/history/operate.%d{yyyy-MM-dd}.log
            </fileNamePattern>

            <maxHistory>30</maxHistory>

        </rollingPolicy>

        <encoder charset="UTF-8">
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss} | %msg%n
            </pattern>
        </encoder>

    </appender>


    <!-- ================== 访问日志 access.log ================== -->

    <appender name="ACCESS_FILE"
              class="ch.qos.logback.core.rolling.RollingFileAppender">

        <file>${LOG_HOME}/access.log</file>

        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">

            <fileNamePattern>
                ${LOG_HOME}/history/access.%d{yyyy-MM-dd}.%i.log
            </fileNamePattern>

            <maxFileSize>50MB</maxFileSize>

            <maxHistory>30</maxHistory>

        </rollingPolicy>

        <encoder charset="UTF-8">
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} | %msg%n
            </pattern>
        </encoder>

    </appender>

</included>

```



## 业务微服务

### spring配置

主配置文件 application.yml

```yml
# 主配置文件 - 包含所有环境通用的配置
server:
  servlet:
    encoding:
      charset: UTF-8
      enabled: true
      force: true

spring:
  application:
    name: {微服务英文标识-kebab-case} # 如customer-service
  profiles:
    active: dev
  main:
    allow-circular-references: true

logging:
  config: classpath:log/logback-spring.xml

mybatis-plus:
  mapper-locations: classpath:mybatis/mapper/*.xml
  type-aliases-package: com.njcb.system.model.entity
  configuration:
    map-underscore-to-camel-case: true
```

环境配置文件 application-{env}.yml

```yml
# 开发环境配置文件 - 包含开发环境特定的配置
# 端口分配规则: gateway固定8080，业务微服务从8081起按顺序递增(第1个8081,第2个8082...)
server:
  port: {port}
spring:
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:test;MODE=MYSQL;DB_CLOSE_ON_EXIT=TRUE
    username: sa
    password: ''
  sql:
    init:
      mode: always
      schema-locations: classpath:sql/init/*.sql
      data-locations: classpath:sql/data/*.sql
  h2:
    console:
      enabled: true
      path: /h2-console
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
      config:
        server-addr: localhost:8848
        import-check:
          enabled: false
  redis:
    host: localhost
    port: 6379
    password: ''
    database: 0

# Sa-Token 配置
sa-token:
  # Token名称，同时也是cookie名称
  token-name: satoken
  # Token有效期，单位秒，-1代表永不过期
  timeout: 2592000
  # Token活跃有效期，单位秒，-1代表永不过期
  active-timeout: -1
  # 是否允许同一账号多地同时登录
  is-concurrent: true
  # 在多人登录同一账号时，是否共用一个Token
  is-share: false
  # Token风格
  token-style: uuid
  # 是否输出操作日志
  is-log: false

knife4j:
  enable: true  # 开启接口文档
  setting:
    language: zh_cn # 文档使用中文语言
  basic:
    enable: false # 不需要登陆
```

### 日志配置

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration scan="true">

    <!-- 服务名 -->
    <springProperty scope="context"
                    name="APP_NAME"
                    source="spring.application.name"
                    defaultValue="system-service"/>

    <!-- 当前环境 -->
    <springProperty scope="context"
                    name="ENV"
                    source="spring.profiles.active"
                    defaultValue="dev"/>

    <!-- 引入公共日志配置 -->
    <include resource="log/logback-common.xml"/>

    <!-- ================== 操作日志Logger ================== -->

    <logger name="operate"
            level="INFO"
            additivity="false">
        <appender-ref ref="OPERATE_FILE"/>
    </logger>

    <!-- ================== 项目日志 ================== -->

    <logger name="com.njcb"
            level="INFO"/>

    <!-- ================== root日志 ================== -->

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="APP_FILE"/>
        <appender-ref ref="WARN_FILE"/>
        <appender-ref ref="ERROR_FILE"/>
    </root>
</configuration>

```

## 网关微服务

### spring配置

主配置文件

```yml
# 主配置文件 - 网关服务公共基线配置
server:
  encoding:
    charset: UTF-8
    enabled: true
    force: true

spring:
  application:
    name: gateway-service
  profiles:
    active: dev
  main:
    web-application-type: reactive
  cloud:
    nacos:
      config:
        import-check:
          enabled: false
    gateway:
      routes:
        - id: system-service
          uri: lb://system-service
          predicates:
            - Path=/api/v1/system/**
          filters:
            - StripPrefix=3
        - id: customer-service
          uri: lb://customer-service
          predicates:
            - Path=/api/v1/customer/**
          filters:
            - StripPrefix=3
        - id: group-service
          uri: lb://group-service
          predicates:
            - Path=/api/v1/group/**
          filters:
            - StripPrefix=3
        - id: indicator-service
          uri: lb://indicator-service
          predicates:
            - Path=/api/v1/indicator/**
          filters:
            - StripPrefix=3

logging:
  config: classpath:log/logback-gateway.xml
```

环境配置文件

```yml
server:
  port: 8080
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
      config:
        server-addr: localhost:8848
        import-check:
          enabled: false
    sentinel:
      transport:
        dashboard: localhost:8080
        port: 8719
  redis:
    host: localhost
    port: 6379
    password: ''
    database: 0

# Sa-Token 配置
sa-token:
  # Token名称，同时也是cookie名称
  token-name: satoken
  # Token有效期，单位秒，-1代表永不过期
  timeout: 2592000
  # Token活跃有效期，单位秒，-1代表永不过期
  active-timeout: -1
  # 是否允许同一账号多地同时登录
  is-concurrent: true
  # 在多人登录同一账号时，是否共用一个Token
  is-share: false
  # Token风格
  token-style: uuid
  # 是否输出操作日志
  is-log: false
```

### 日志配置

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration scan="true">

    <!-- 服务名 -->
    <springProperty scope="context"
                    name="APP_NAME"
                    source="spring.application.name"
                    defaultValue="gateway-service"/>

    <!-- 当前环境 -->
    <springProperty scope="context"
                    name="ENV"
                    source="spring.profiles.active"
                    defaultValue="dev"/>


    <!-- 引入公共日志配置 -->
    <include resource="log/logback-common.xml"/>



    <!-- ================== 访问日志Logger ================== -->

    <logger name="access"
            level="INFO"
            additivity="false">

        <appender-ref ref="ACCESS_FILE"/>

    </logger>

    <!-- ================== 项目日志 ================== -->

    <logger name="com.njcb"
            level="INFO"/>

    <!-- ================== root日志 ================== -->

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="APP_FILE"/>
        <appender-ref ref="WARN_FILE"/>
        <appender-ref ref="ERROR_FILE"/>
    </root>  


</configuration>

```
