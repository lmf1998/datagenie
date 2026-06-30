---
trigger: manual
alwaysApply: false
---

# Controller 层生成规范

## 一、职责定位

Controller 层仅负责请求接收、参数透传、响应封装，**不包含任何业务逻辑**，保证职责单一。

## 二、文件放置位置

### 2.1 基础规则

**根目录**：所有 Controller 类的根目录固定为 `{基础包路径}/controller`

**目录命名规范**：

- 菜单英文标识（kebab-case）转为目录名时，**必须移除短横线**，保留全小写字母
- 目录路径中各层级均需应用此规则：一级菜单、二级菜单、末级菜单前级等

**命名示例**：
- `system-management` → `systemmanagement`
- `customer-profile` → `customerprofile`
- `user-management` → `usermanagement`

### 2.2 判断流程

目录结构由**末级菜单的复杂度**决定，按照以下思维链判断：

```
1. 分析末级菜单结构 → 判断复杂度等级
2. 比较末级菜单前级菜单与一级菜单 → 决定目录层级
3. 生成最终目录路径和类名
```

### 2.3 复杂度等级判定表

| 复杂度 | 判定条件 | 目录路径规则 | 类名规则 |
| ------ | -------- | ------------ | -------- |
| **低** | 末级菜单下无一级/二级模块 | • 前级≠一级菜单：`{一级菜单}/{末级前级}`<br>• 前级=一级菜单：`{一级菜单}` | 末级菜单标识（Pascal）+ `Controller` |
| **中** | 末级菜单下仅含一级模块（无二级模块） | • 前级≠一级菜单：`{一级菜单}/{末级前级}`<br>• 前级=一级菜单：`{一级菜单}` | 末级菜单标识（Pascal）+ `Controller` |
| **高** | 末级菜单下含「一级模块 + 二级模块」 | • 前级≠一级菜单：`{一级菜单}/{末级菜单}`<br>• 前级=一级菜单：`{一级菜单}` | 一级模块标识（Pascal）+ `Controller` |

### 2.4 实际案例分析

#### 案例 1：高复杂度（含一级模块 + 二级模块）

**菜单结构**：

| 一级菜单 | 二级菜单 | 一级模块 | 二级模块 |
| -------- | -------- | -------- | -------- |
| customer-profile | customer-view | product-holdings | ppc-overview |

**分析过程**：

1. **判断复杂度**：末级菜单（`customer-view`）下包含「一级模块 + 二级模块」→ **高复杂度**
2. **比较菜单层级**：末级菜单前级（`customer-view`）≠ 一级菜单（`customer-profile`）
3. **应用规则**：`{一级菜单}/{末级菜单}` → `customerprofile/customerview`

**生成结果**：

```java
// 包路径
com.xxx.controller.customerprofile.customerview

// 类名（使用一级模块标识）
ProductHoldingsController

// 完整路径
com.xxx.controller.customerprofile.customerview.ProductHoldingsController
```



## 三、请求参数接收规则

### 3.1 基本数据类型

若参数为 Java 基本数据类型（如 `int`, `long`, `boolean`）或其包装类（`Integer`, `Long`, `Boolean`），**直接作为 Controller 方法的入参**。

**示例**：

```java
public Result<UserVO> getUserById(Long id)
```

### 3.2 引用对象类型

若参数为包含多个字段的业务对象，**必须定义独立的 DTO 类**作为方法入参，**严禁直接使用 Entity 或 VO 作为入参**。

- **命名规范**：DTO 类名遵循 `{业务场景}{操作类型}DTO` 格式

**示例**：

```java
public Result<PageResult<UserVO>> listUsers(@RequestBody UserQueryDTO queryDTO)
```

---

## 四、参数校验机制

### 4.1 注解驱动

所有入参（包括基本类型、包装类和 DTO 对象字段）必须在 DTO 类或方法参数上使用 **JSR-303** (`javax.validation` ) 标准注解进行校验

### 4.2 触发方式

在 Controller 方法参数前必须添加 `@Valid` 或 `@Validated` 注解以触发校验逻辑。

### 4.3 异常处理

校验失败抛出的 `MethodArgumentNotValidException` 或 `ConstraintViolationException` 应由**全局异常处理器**（Global Exception Handler）统一捕获并转换为标准的错误响应

---

## 五、业务逻辑调用与转换

### 5.1 Service 调用

- Controller 层仅负责调用对应的 Service 接口方法
- 将接收到的参数（基本类型或 DTO）**透传**给 Service 层
- **禁止**在 Controller 中进行任何业务逻辑判断、数据处理或数据库操作

### 5.2 禁止数据转换

- Controller 层**不再引入 MapStruct Mapper**
- Controller 层**不再执行任何 `toVO()` 转换操作**
- Service 层内部负责完成 `Entity/DTO → VO` 的转换，Controller 拿到的直接就是可展示的数据对象

---

## 六、统一响应封装

### 6.1 响应结构

#### 单条记录查询

```java
Result<UserDTO>
```

#### 分页查询

```java
Result<PageResult<UserDTO>>
```

其中 `PageResult<T>` 定义：

```java
public class PageResult<T> {
    private List<T> records;    // 数据列表
    private Long total;         // 总记录数
    private Integer pageIndex;  // 当前页码
    private Integer pageSize;   // 每页大小
}
```

### 6.2 响应规则

- **返回结构**：所有 Controller 方法的返回值必须包裹在统一的泛型结果类 `Result<T>` 中
- **成功响应**：业务执行成功时，调用 `Result.success(data)` 返回
- **HTTP 状态码**：正常情况下 HTTP 状态码应始终为 `200 OK`，具体的业务错误码包含在 `Result` 对象的 `code` 和 `msg` 字段中。仅在系统级异常时由全局异常处理器拦截异常并抛出

---

## 七、代码完整性要求

### 7.1 注释规范

- 每个方法必须有完整的 **JavaDoc 注释**，说明方法功能、参数、返回值
- 关键调用步骤必须添加单行注释说明

### 7.2 日志记录

所有接口方法必须包含关键步骤的日志记录：
- 请求开始
- 调用 Service
- 返回结果

---

## 八、接口文档规范

### 8.1 工具选型

Spring Boot 2.x 推荐 **Knife4j**（OpenAPI 3.0）

### 8.2 依赖集成

项目必须集成 Knife4j 依赖

### 8.3 注解使用规范

| 注解 | 使用位置 | 说明 |
| ---- | -------- | ---- |
| `@Api` | Controller 类 | 标注模块说明 |
| `@ApiOperation` | 方法 | 描述接口功能 |
| `@ApiModel` | DTO 类 | 标注模型说明 |
| `@ApiModelProperty` | DTO 字段 | 描述字段含义 |
| `@ApiParam` | 方法参数 | 标注参数说明 |
| `@ApiImplicitParam` | 非 DTO 参数 | 简单参数说明 |
| `@ApiIgnore` | 方法/类 | 不暴露的接口 |

---

## 九、代码生成模板示例

```java
@Api(tags = "用户管理", description = "用户相关操作接口")
@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * 根据 ID 获取用户详情
     *
     * @param id 用户 ID
     * @return 用户详情信息
     */
    @ApiOperation(value = "根据ID获取用户详情")
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(
            @ApiParam(value = "用户ID", required = true) 
            @PathVariable Long id) {
        // 1. 记录请求日志
        log.info("开始查询用户详情，ID: {}", id);
        
        // 2. 调用 Service 层（透传基本类型）
        UserVO userVO = userService.getById(id);
        
        // 3. 记录响应日志
        log.info("查询用户成功，用户名: {}", userVO.getUsername());
        
        // 4. 统一结果封装
        return Result.success(userVO);
    }

    /**
     * 创建新用户
     *
     * @param createDTO 用户创建信息
     * @return 新用户 ID
     */
    @ApiOperation(value = "创建新用户")
    @PostMapping
    public Result<Long> createUser(
            @ApiParam(value = "用户创建信息") 
            @RequestBody @Valid UserCreateDTO createDTO) {
        // 1. 记录请求日志
        log.info("开始创建用户，用户名: {}", createDTO.getUsername());
        
        // 2. 调用 Service 层（透传 DTO）
        Long newUserId = userService.create(createDTO);
        
        // 3. 记录响应日志
        log.info("用户创建成功，ID: {}", newUserId);
        
        // 4. 统一结果封装
        return Result.success(newUserId);
    }

    /**
     * 分页查询用户列表
     *
     * @param queryDTO 查询条件
     * @return 分页用户列表
     */
    @ApiOperation(value = "分页查询用户列表")
    @PostMapping("/page")
    public Result<PageResult<UserVO>> listUsers(
            @ApiParam(value = "查询条件") 
            @RequestBody @Valid UserQueryDTO queryDTO) {
        // 1. 记录请求日志
        log.info("开始分页查询用户，页码: {}, 每页大小: {}", queryDTO.getPageIndex(), queryDTO.getPageSize());
        
        // 2. 调用 Service 层（透传 DTO）
        PageResult<UserVO> pageResult = userService.listByPage(queryDTO);
        
        // 3. 记录响应日志
        log.info("分页查询用户成功，总记录数: {}", pageResult.getTotal());
        
        // 4. 统一结果封装
        return Result.success(pageResult);
    }
}
```

---

## 十、注意事项

1. **时间处理**：严格遵循 [时间处理规范](./时间处理规范.md)，DTO 中使用 `LocalDateTime` / `LocalDate`，由全局 Jackson 配置统一序列化/反序列化
2. **响应格式**：严格遵循 [统一响应类规范](./统一响应类规范.md)，分页查询使用 `Result<PageResult<T>>` 结构
3. **职责边界**：Controller 层仅负责接收、透传、封装，**严禁包含业务逻辑**
4. **参数校验**：使用 `@Valid` + JSR-303注解，由全局异常处理器统一处理校验失败
5. **日志记录**：关键步骤必须记录日志，便于问题排查和性能监控
6. **目录命名**：所有目录名必须移除短横线，使用全小写字母
