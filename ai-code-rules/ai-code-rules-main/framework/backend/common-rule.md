---
trigger: manual
alwaysApply: false
---
# Common 模块通用规则

## 一、模块定位

**职责**: 项目基础设施层，提供跨模块共享的通用能力、标准规范及技术组件封装  
**原则**: 高内聚低耦合，一次定义全局复用，不含任何业务逻辑

## 二、目录结构

```
common-module/
└── src/main/java/com/njcb/common/
    ├── constant/          # 全局常量 (global/ + framework/)
    ├── enums/             # 业务枚举 (实现BaseEnum)
    ├── exception/         # 全局异常 (BizException + GlobalExceptionHandler)
    ├── util/              # 通用工具类 (集成Hutool)
    ├── config/            # 通用配置 (Jackson/ Knife4j/ CORS等)
    ├── manager/           # 访问外部数据的manager, 包含DaasManager和EscManager
    ├── log/               # 日志处理 (TraceId/ OperateLog/ LogContext)
    └── result/            # 统一返回 (Result<T> + ResultCode)
```

## 三、统一响应规范

### 3.1 响应结构
```java
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;
}
```

### 3.2 状态码枚举
```java
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "参数校验失败"),
    UNAUTHORIZED(401, "用户认证失败或者token过期"),
    FORBIDDEN(403, "用户没有相关权限"),
    NOT_FOUND(404, "请求资源不存在"),
    SYSTEM_ERROR(500, "服务器内部错误"),
    BIZ_ERROR(501, "业务处理异常");
    
    private final Integer code;
    private final String message;
}
```

### 3.3 分页返回
```java
public class PageResult<T> {
    private List<T> records;
    private Long total;
    private Integer pageIndex;
    private Integer pageSize;
}
// 返回: Result<PageResult<UserDTO>>
```

## 四、枚举处理规范

### 4.1 实现BaseEnum接口
```java
public interface BaseEnum {
    Integer getCode();
    String getDescription();
    
    static <T extends BaseEnum> T getByCode(Class<T> enumClass, Integer code) {
        for (T t : enumClass.getEnumConstants()) {
            if (t.getCode().equals(code)) return t;
        }
        return null;
    }
}
```

### 4.2 枚举示例
```java
@Getter
public enum EmploymentStatusEnum implements BaseEnum {
    ON_DUTY(1, "在岗人员"),
    LEFT(2, "已离职");
    
    private final Integer code;
    private final String description;
}
```

### 4.3 序列化规则
- **入参**: 前端传code，后端通过`getByCode()`转枚举对象
- **出参**: Jackson序列化器自动转对象结构 `{code: 1, description: "在岗人员"}`
- **配置**: JacksonConfig中注册BaseEnumSerializer

## 五、时间处理规范

### 5.1 格式约定
- **LocalDateTime**: `yyyy-MM-dd HH:mm:ss`
- **LocalDate**: `yyyy-MM-dd`
- **禁止**: 使用时间戳(long)

### 5.2 全局配置
```java
@Configuration
public class JacksonConfig {
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer() {
        return builder -> {
            builder.serializerByType(LocalDateTime.class,
                new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            builder.deserializerByType(LocalDateTime.class,
                new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            builder.serializerByType(LocalDate.class,
                new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        };
    }
}
```

### 5.3 使用规则
- **获取时间**: `LocalDateTimeUtil.now()` / `LocalDateTimeUtil.today()` (Hutool)
- **系统字段**: createTime/updateTime禁止参与业务入参，由系统自动维护
- **严格模式**: 格式不符直接返回400，不做隐式兼容

## 六、异常处理规范

### 6.1 业务异常
```java
public class BizException extends RuntimeException {
    private final Integer code;
    private final String message;
    
    public BizException(ResultCode errorCodeEnum) {
        super(errorCodeEnum.getMessage());
        this.code = errorCodeEnum.getCode();
        this.message = errorCodeEnum.getMessage();
    }
}
```

### 6.2 全局异常处理器
```java
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BizException.class)
    public Result<?> handleBizException(BizException e) {
        log.error("业务异常：{}", e);
        return Result.error(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统未知异常：", e);
        return Result.error(ResultCode.BIZ_ERROR);
    }
}
```

### 6.3 使用场景
```java
// Service层抛异常
if (user == null) {
    throw new BizException(ResultCode.NOT_FOUND);
}

// Controller正常返回
@PostMapping("/user")
public Result<Void> createUser(@RequestBody UserDTO dto) {
    userService.create(dto);
    return Result.success();
}
```

## 七、常量与工具规范

### 7.1 常量分类
- **global/**: 全局通用常量 (分页/编码/超时)
- **framework/**: 框架级常量 (MyBatis/Security/Feign)
- **规则**: 枚举优先于常量 (状态/类型用枚举，数值/字符串用常量)

### 7.2 工具类规范
- **路径**: `com/njcb/common/util/` 平铺，禁止子目录
- **命名**: `{语义}Utils.java` (必须复数Utils)
- **依赖**: 集成hutool-all，避免重复造轮子
- **原则**: 封装工具类需人工介入，禁止AI自动抽离

## 八、配置类规范

### 8.1 设计原则
- **场景分离**: 全局共享→common-module，特有配置→微服务模块
- **无业务逻辑**: 仅负责Bean装配，严禁业务判断
- **扁平化**: 平铺在config目录，禁止子目录

### 8.2 命名规则
- **格式**: `{功能语义}Config.java`
- **示例**: `JacksonConfig` ✅ | `CommonConfig` ❌

## 九、日志处理规范

### 9.1 目录结构
```
common-module/
└── com/njcb/common/log/
    ├── OperateLog.java          # 操作日志注解
    ├── OperateLogAspect.java    # 操作日志切面
    ├── TraceIdFilter.java       # TraceId过滤器
    ├── LogContext.java          # MDC上下文管理
    └── LogConfig.java           # 日志自动装配
```

### 9.2 完整规范
**详细日志规范请参见**: `log-rule.md`

包含以下内容:
- 日志框架与目录结构
- 日志级别规范(ERROR/WARN/INFO/DEBUG)
- 日志格式规范(app.log/operate.log/access.log)
- TraceId链路追踪机制
- 日志配置规范(logback-common.xml/logback-spring.xml)
- 日志滚动策略
- 最佳实践与环境差异
