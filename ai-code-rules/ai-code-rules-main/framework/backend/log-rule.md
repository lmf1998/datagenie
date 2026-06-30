---
trigger: manual
alwaysApply: false
---
# 后端日志规则规范

## 一、日志框架

- **日志框架**: Logback
- **日志门面**: SLF4J
- **Lombok支持**: 使用 `@Slf4j` 注解自动生成logger实例

## 二、日志目录结构

```
logs/
└── {ENV}/                    # 环境目录 (dev/sit/prod)
    └── {APP_NAME}/           # 服务名称
        ├── app.log           # 应用运行日志
        ├── warn.log          # WARN级别日志
        ├── error.log         # ERROR级别日志
        ├── operate.log       # 操作日志
        ├── access.log        # 访问日志（仅Gateway）
        └── history/          # 历史日志归档
            ├── app.{date}.{index}.log
            ├── warn.{date}.log
            ├── error.{date}.log
            ├── operate.{date}.log
            └── access.{date}.{index}.log
```

## 三、日志级别规范

| 级别 | 使用场景 | 示例 |
|------|---------|------|
| **ERROR** | 系统异常、业务异常、不可恢复的错误 | 数据库连接失败、第三方服务调用失败 |
| **WARN** | 可恢复的异常、潜在风险、降级处理 | 参数校验失败、缓存未命中、重试操作 |
| **INFO** | 关键业务流程、状态变更、重要操作 | 用户登录、订单创建、配置更新 |
| **DEBUG** | 调试信息、详细执行过程（仅开发环境） | 方法入参出参、SQL执行细节 |

### 禁止事项
- ❌ 禁止在生产环境使用 `System.out.println()`
- ❌ 禁止在循环中打印大量 DEBUG 日志
- ❌ 禁止在 INFO 级别打印敏感信息（密码、token等）

## 四、日志格式规范

### 4.1 应用日志格式 (app.log/warn.log/error.log)

```
%d{yyyy-MM-dd HH:mm:ss.SSS} | traceId=%X{traceId} | %-5level | %logger{36} | %msg%n
```

**示例输出：**
```
2026-04-29 10:30:45.123 | traceId=a1b2c3d4e5f6 | INFO  | c.n.s.controller.UserController | 用户登录成功
```

### 4.2 操作日志格式 (operate.log)

```
%d{yyyy-MM-dd HH:mm:ss} | %msg%n
```

**消息格式：**
```
traceId={traceId} | service={serviceName} | module={模块} | action={操作} | user={操作人} | ip={IP} | method={HTTP方法} | url={请求URL} | cost={耗时}ms | params={参数}
```

**示例输出：**
```
2026-04-29 10:30:45 | traceId=a1b2c3d4e5f6 | service=system-service | module=用户管理 | action=新增 | user=admin | ip=192.168.1.100 | method=POST | url=/user | cost=125ms | params=UserDTO(id=null, name=张三)
```

### 4.3 访问日志格式 (access.log)

```
%d{yyyy-MM-dd HH:mm:ss.SSS} | %msg%n
```

**消息格式：**
```
traceId={traceId} | ip={IP} | method={HTTP方法} | path={请求路径} | status={状态码} | cost={耗时}ms
```

**示例输出：**
```
2026-04-29 10:30:45.123 | traceId=a1b2c3d4e5f6 | ip=192.168.1.100 | method=POST | path=/api/v1/system/user | status=200 | cost=135ms
```

## 五、TraceId 链路追踪

### 5.1 TraceId 生成规则

- **网关层**: `TraceGlobalFilter` 生成 TraceId
- **生成策略**: UUID 去除横杠（32位）
- **传递方式**: HTTP Header `X-Trace-Id`

### 5.2 TraceId 传递链路

```
前端请求 → Gateway (生成TraceId) → 下游微服务 (通过Header传递) → MDC (日志输出)
```

### 5.3 TraceId 使用规范

1. **Gateway层**: 
   - 从请求头获取 TraceId，不存在则生成
   - 添加到请求头传递给下游服务
   - 添加到响应头返回给前端

2. **微服务层**:
   - `TraceIdFilter` 从请求头获取 TraceId
   - 设置到 MDC 中供日志使用
   - 请求结束后清理 MDC 防止内存泄漏

3. **日志输出**:
   - 所有应用日志必须包含 traceId
   - 格式: `traceId=%X{traceId}`

## 六、日志分类与使用

### 6.1 应用日志 (app.log)

**用途**: 记录应用运行状态、业务流程、异常信息

**使用方式:**
```java
@Slf4j
public class UserService {
    
    public void createUser(UserDTO dto) {
        log.info("开始创建用户, account={}", dto.getAccount());
        try {
            // 业务逻辑
            log.info("用户创建成功, userId={}", userId);
        } catch (Exception e) {
            log.error("用户创建失败, account={}", dto.getAccount(), e);
            throw new BusinessException("用户创建失败");
        }
    }
}
```

### 6.2 操作日志 (operate.log)

**用途**: 记录用户的关键业务操作，用于审计和追溯

**使用方式:**
```java
@OperateLog(module = "用户管理", action = "新增", description = "新增用户")
@PostMapping("/user")
public Result<Void> createUser(@RequestBody UserDTO dto) {
    userService.createUser(dto);
    return Result.success();
}
```

**实现机制:**
- 通过 `@OperateLog` 注解标记需要记录操作的方法
- `OperateLogAspect` 切面自动记录操作信息
- 日志输出到独立的 `operate.log` 文件

### 6.3 访问日志 (access.log) - 仅Gateway

**用途**: 记录所有API访问信息，用于监控和性能分析

**实现机制:**
- `AccessLogFilter` 自动记录所有请求
- 包含: 请求方法、路径、状态码、耗时、IP、TraceId
- 日志输出到独立的 `access.log` 文件

## 七、日志配置规范

### 7.1 公共配置 (logback-common.xml)

公共日志配置 `logback-common.xml` 定义所有 appender（CONSOLE、文件输出、滚动策略等），各服务通过 `<include>` 引用。

- **普通微服务** (customer/group/indicator/system)：依赖 `common-module`，通过 `<include resource="log/logback-common.xml">` 引用 common-module 中的公共配置
- **Gateway 网关**：不依赖 `common-module`（响应式架构与 Servlet 模块冲突），需在自身 `src/main/resources/log/` 下维护一份独立的 `logback-common.xml`，内容与 common-module 中的保持一致

**包含组件:**
- CONSOLE: 控制台输出
- APP_FILE: 应用日志文件
- WARN_FILE: WARN级别日志
- ERROR_FILE: ERROR级别日志
- OPERATE_FILE: 操作日志文件
- ACCESS_FILE: 访问日志文件

### 7.2 服务配置

每个服务在自己的 `resources/log/` 目录下创建日志配置文件：

**普通服务: `logback-spring.xml`**
```xml
<configuration scan="true">
    <springProperty scope="context" name="APP_NAME" source="spring.application.name"/>
    <springProperty scope="context" name="ENV" source="spring.profiles.active"/>
    
    <include resource="log/logback-common.xml"/>
    
    <logger name="operate" level="INFO" additivity="false">
        <appender-ref ref="OPERATE_FILE"/>
    </logger>
    
    <logger name="com.njcb" level="INFO"/>
    
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="APP_FILE"/>
        <appender-ref ref="WARN_FILE"/>
        <appender-ref ref="ERROR_FILE"/>
    </root>
</configuration>
```

**Gateway服务: `logback-gateway.xml`**
```xml
<configuration scan="true">
    <springProperty scope="context" name="APP_NAME" source="spring.application.name"/>
    <springProperty scope="context" name="ENV" source="spring.profiles.active"/>
    
    <include resource="log/logback-common.xml"/>
    
    <logger name="access" level="INFO" additivity="false">
        <appender-ref ref="ACCESS_FILE"/>
    </logger>
    
    <logger name="com.njcb" level="INFO"/>
    
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="APP_FILE"/>
        <appender-ref ref="WARN_FILE"/>
        <appender-ref ref="ERROR_FILE"/>
    </root>
</configuration>
```

### 7.3 application.yml 配置

```yaml
logging:
  config: classpath:log/logback-spring.xml  # 或 logback-gateway.xml
```

## 八、日志滚动策略

### 8.1 应用日志 (app.log)
- **触发条件**: 按天滚动 或 单文件达到 50MB
- **归档路径**: `history/app.{yyyy-MM-dd}.{index}.log`
- **保留天数**: 30天

### 8.2 级别日志 (warn.log/error.log)
- **触发条件**: 按天滚动
- **归档路径**: `history/{warn|error}.{yyyy-MM-dd}.log`
- **保留天数**: 30天

### 8.3 操作日志 (operate.log)
- **触发条件**: 按天滚动
- **归档路径**: `history/operate.{yyyy-MM-dd}.log`
- **保留天数**: 30天

### 8.4 访问日志 (access.log)
- **触发条件**: 按天滚动 或 单文件达到 50MB
- **归档路径**: `history/access.{yyyy-MM-dd}.{index}.log`
- **保留天数**: 30天

## 九、最佳实践

### 9.1 日志输出规范

✅ **推荐做法:**
```java
// 1. 使用占位符，避免字符串拼接
log.info("用户登录成功, userId={}, account={}", userId, account);

// 2. 异常日志必须包含异常堆栈
log.error("数据库操作失败, sql={}", sql, e);

// 3. 关键业务操作记录入参和出参
log.info("开始处理订单, orderId={}, userId={}", orderId, userId);
log.info("订单处理完成, orderId={}, result={}", orderId, result);

// 4. 使用合适的日志级别
log.warn("缓存未命中, key={}", key);
log.error("第三方服务调用失败, url={}", url, e);
```

❌ **禁止做法:**
```java
// 1. 禁止字符串拼接
log.info("用户登录成功, userId=" + userId + ", account=" + account);

// 2. 禁止吞掉异常
try {
    // ...
} catch (Exception e) {
    log.error("操作失败");  // 缺少异常堆栈
}

// 3. 禁止在循环中打印大量日志
for (User user : users) {
    log.debug("处理用户: {}", user);  // 数据量大时会刷屏
}

// 4. 禁止打印敏感信息
log.info("用户登录, password={}", password);  // 密码明文
```

### 9.2 性能优化

1. **DEBUG日志需要判断级别:**
```java
if (log.isDebugEnabled()) {
    log.debug("详细数据: {}", expensiveToString());
}
```

2. **避免在日志中执行复杂计算:**
```java
// ❌ 不好
log.debug("结果: {}", calculateComplexResult());

// ✅ 好
if (log.isDebugEnabled()) {
    String result = calculateComplexResult();
    log.debug("结果: {}", result);
}
```

### 9.3 异常处理日志

```java
// 业务异常 - 使用 WARN 级别
catch (BusinessException e) {
    log.warn("业务校验失败, reason={}", e.getMessage());
    throw e;
}

// 系统异常 - 使用 ERROR 级别，包含堆栈
catch (Exception e) {
    log.error("系统异常, method={}", methodName, e);
    throw new SystemException("系统异常");
}
```

## 十、环境差异

### 10.1 开发环境 (dev)
- 控制台输出: INFO 级别
- 日志文件: 完整记录
- 可开启 DEBUG 日志调试特定包

### 10.2 测试环境 (sit)
- 控制台输出: INFO 级别
- 日志文件: 完整记录
- 禁止 DEBUG 日志

### 10.3 生产环境 (prod)
- 控制台输出: WARN 级别（减少控制台输出）
- 日志文件: 完整记录
- 禁止 DEBUG 日志
- 关注 ERROR 和 WARN 日志告警

## 十一、依赖说明

### 12.1 必需依赖

```xml
<!-- Lombok (提供 @Slf4j 注解) -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <scope>provided</scope>
</dependency>
```

### 12.2 日志组件（由 common-module 提供）

以下组件由 `common-module` 提供，供普通微服务使用。**Gateway 网关不依赖 common-module**，通过自身的 `TraceGlobalFilter` 和 `AccessLogFilter` 实现 TraceId 和访问日志功能。

- `LogContext`: 日志上下文工具类，管理 TraceId、IP 等信息
- `TraceIdFilter`: TraceId 过滤器，从请求头获取 TraceId 并设置到 MDC
- `OperateLog`: 操作日志注解
- `OperateLogAspect`: 操作日志切面，自动记录操作信息
