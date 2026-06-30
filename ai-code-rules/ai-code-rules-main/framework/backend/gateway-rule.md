---
trigger: manual
alwaysApply: false
---
# Gateway 网关服务规则

## 一、技术栈
- **框架**: Spring Cloud Gateway (响应式) | **认证**: Sa-Token (reactor) | **注册/配置**: Nacos | **限流**: Sentinel
- **Web类型**: reactive (禁止使用 servlet)

## 二、路由配置

```yaml
spring.cloud.gateway.routes:
  - id: {service-name}
    uri: lb://{service-name}
    predicates: [Path=/api/v1/{module}/**]
    filters: [StripPrefix=3]  # 去除前3段: /api/v1/system/user → /user
```

## 三、全局过滤器链

**执行顺序**: `TraceGlobalFilter(-10) → AuthGlobalFilter(-1) → AccessLogFilter(100)`

### 3.1 TraceGlobalFilter - 链路追踪
- **生成**: UUID去横杠(32位)
- **透传**: 请求头/响应头 `X-Trace-Id`，属性 `exchange.attributes["traceId"]`

### 3.2 AuthGlobalFilter - 认证过滤

**白名单 (跳过认证)**:
```
/auth/login, /auth/logout, /health, /doc.html, /swagger-ui
```
- 匹配方式: `path.contains(excludePath)`
- 处理: 直接放行，不验证 Token

**黑名单 (直接拒绝)**:
```
无 (当前未配置黑名单)
```
- 如需配置: 在过滤器中添加黑名单检查逻辑
- 处理: 返回 403 Forbidden

**Token提取**: Header `satoken` → Cookie `satoken`

**用户信息透传**:
```
X-User-Id: {userId} | X-Username: {username} | X-Account: {account}
```

### 3.3 AccessLogFilter - 访问日志
- **格式**: `traceId={id} | ip={ip} | method={method} | path={path} | status={code} | cost={time}ms`
- **Logger**: `@Slf4j(topic = "access")`

## 四、跨域配置

```java
config.addAllowedOriginPattern("*");
config.setAllowedMethods(["GET", "POST", "PUT", "DELETE", "OPTIONS"]);
config.setAllowCredentials(true);  // 允许携带Cookie
config.setMaxAge(3600L);
```

## 五、全局异常处理

**实现**: `GlobalErrorHandler implements ErrorWebExceptionHandler`

**统一响应**:
```json
{"code": "401", "message": "用户认证失败", "path": "/api/v1/system/user", "timestamp": 1714377600000}
```

**状态码**: ResponseStatusException→对应状态码 | IllegalArgumentException→400 | 其他→500

## 六、关键配置

### 6.1 application.yml
```yaml
spring:
  main: {web-application-type: reactive}  # 必须
  cloud.nacos.config.import-check.enabled: false
```

### 6.2 依赖处理
```xml
<!-- Gateway不依赖common-module，直接声明所需依赖 -->

<!-- 响应式网关核心 -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>

<!-- Sa-Token Reactor版 (禁止使用Servlet版) -->
<dependency>
    <groupId>cn.dev33</groupId>
    <artifactId>sa-token-reactor-spring-boot-starter</artifactId>
</dependency>
<dependency>
    <groupId>cn.dev33</groupId>
    <artifactId>sa-token-redis-jackson</artifactId>
</dependency>

<!-- Redis (Sa-Token Redis集成需要) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>

<!-- 负载均衡 (lb:// 协议需要) -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-loadbalancer</artifactId>
</dependency>
```

## 七、开发规范

**必须遵守**:
- ✅ 使用响应式编程 (Mono/Flux)
- ✅ TraceId 透传到下游服务
- ✅ 用户信息通过 Header 透传 (X-User-Id, X-Username, X-Account)
- ✅ 统一错误响应格式

**禁止事项**:
- ❌ 禁止使用 Servlet API
- ❌ 禁止在过滤器中阻塞线程
- ❌ 禁止修改下游服务的响应体

## 八、日志配置

**文件**: `logback-gateway.xml`
- **access.log**: 访问日志 (按天滚动, 50MB限制, 保留30天)
- **不配置**: operate.log (网关不记录操作日志)

**Logger声明**: `@Slf4j(topic = "access")` (访问日志) | `@Slf4j` (应用日志)
