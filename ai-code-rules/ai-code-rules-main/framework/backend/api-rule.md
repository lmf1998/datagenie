---
trigger: manual
alwaysApply: false
---
## common-api模块规则

### 定位与职责

`apis` 模块是微服务架构中的**契约中心**，不包含任何业务逻辑实现（Service Impl）、数据库连接（Mapper）或启动类（Application）。

- **主要职责**：定义微服务对外的 RESTful 接口契约（Feign Clients）和服务间交互的数据传输对象（DTOs）。
- **使用者**：被其他微服务模块（如 `gateway-service`, `other-business-service`）作为 Maven 依赖引入，用于远程调用。

### 目录结构

AI 在生成文件时，必须严格遵循以下树状结构。假设当前生成的业务模块为 {business} (如 customer)。

```
{微服务英文标识-kebab-case}/  # 如customer-service
├── src/
    ├── main/
        └── java/
            └── {com.njcb.微服务英文标识}/ # 如com.njcb.customer
                ├── api/ 				# 微服务调用层，其他微服务通过feign调用
            	    ├── client/ 		# Feign客户端接口，定义远程调用接口 (如 CustomerClient)
            	    └── dto/ 			# 服务间传输对象，定义微服务间交互的DTO (如 CustomerDTO)
```

### 规则

- 必须遵循契约优先原则：先定义 API 接口与 DTO，再进行实现开发，所有远程调用必须基于 OpenFeign 接口生成，禁止在实现层反向定义接口。
- API 模块必须保持轻量级：严禁引入 `Spring Boot Starter Web`，仅允许引入 OpenFeign 与必要的序列化依赖（如 Jackson、Lombok），禁止引入任何运行时组件（如 Servlet、Filter）。
- API 模块必须为无状态：不得包含配置文件（如 application.yml）、静态资源或任何缓存与运行时状态，仅作为接口契约层存在。
- 必须遵循版本隔离原则：每个业务域独立为一个 API 子模块（如 `customer-api`、`group-api`），禁止跨模块直接依赖，公共能力必须下沉至 `common-module`。
- 所有 API 模块命名必须以 `-api` 结尾，例如 `customer-api`、`system-api`。
- 包命名必须全小写且语义清晰，仅允许使用如 `client`、`dto` 等规范命名，禁止使用短横线（-）、拼音或无语义缩写。
- Feign Client 类命名必须遵循 `{Business}Client` 格式，例如 `CustomerClient`、`UserClient`。
- DTO 类命名必须遵循 `{Business}{Domain}DTO` 格式，例如 `CustomerBaseDTO`、`UserInfoDTO`。
- 所有 Feign 接口必须定义在 `client` 包下，且必须为 interface，禁止编写实现类。
- Feign 接口必须在类级别添加 `@FeignClient(name = "${service.name}", path = "/api/v1/{business}")` 注解。
- Feign 接口方法必须使用 Spring MVC 注解（如 `@GetMapping`、`@PostMapping`、`@RequestBody`、`@RequestParam`）进行定义。
- 所有接口返回值必须统一为 `Result<T>`，其中 T 仅允许为基本类型、DTO 或 `List<DTO>`。
- 严禁接口返回 Entity、VO 或未约定的 Map 结构。
- 查询接口方法命名必须遵循 `query{Domain}s` 格式，返回类型为 `Result<List<{Domain}DTO>>`，入参为 `{Domain}QueryDTO`。
- 详情接口方法命名必须遵循 `get{Domain}ById` 格式，返回类型为 `Result<{Domain}DTO>`，入参为 id。
- 新增或更新接口方法命名必须遵循 `save{Domain}` 格式，返回类型为 `Result<Long>`，入参为 `{Domain}SaveDTO`。
- 所有 DTO 必须实现 `Serializable` 接口，并提供无参构造方法。
- DTO 必须使用 Lombok 注解（`@Data`、`@NoArgsConstructor`、`@AllArgsConstructor`）以减少样板代码。
- 所有入参 DTO 必须添加 JSR-303 校验注解（如 `@NotNull`、`@Size`、`@Pattern`），并在 Controller 层启用 `@Valid` 校验。
- 涉及敏感字段的 DTO 必须支持脱敏处理，严禁返回明文敏感信息（如手机号、身份证）。
- DTO 必须按职责分类为 `{Domain}DTO`（通用对象）、`{Domain}QueryDTO`（查询对象）、`{Domain}SaveDTO`（新增/更新对象）。
- DTO 中严禁编写业务逻辑方法或调用 Service、Mapper 等组件。
- DTO 不得依赖 Entity 或任何数据库模型对象。