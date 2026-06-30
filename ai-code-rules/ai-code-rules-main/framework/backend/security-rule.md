---
trigger: manual
alwaysApply: false
---
## 安全规范生成规则

### 认证与鉴权

- **设计原则**：最小权限原则。
- **规则**：
  - 强制所有 HTTP 请求默认拦截。
  - 必须支持基于 `token` 的无状态认证，且必须包含防重放机制。
  - 权限控制必须通过 RBAC模型，杜绝硬编码权限判断。

### 输入数据验证

- **设计原则**：零信任输入。
- **规则**：
  - controller层接受的请求参数需要校验。
  - 杜绝 SQL 拼接，所有数据库交互必须通过MyBatis-Plus的参数绑定机制。

### 数据安全与加密

- **设计原则**：传输加密与落盘脱敏。
- **规则**：
  - 所有敏感信息（手机号、身份证、密码）落表前必须通过进行加密。密码存储严禁明文或简单的加密算法。
  - 敏感字段在 API 响应（VO）时必须脱敏，脱敏方案基于自定义注解+Jackson序列化器实现。

### 异常与日志安全

- **设计原则**：屏蔽底层实现。
- **规则**：
  - 全局异常处理器必须屏蔽堆栈信息，仅返回通用的错误提示码。
  - 日志记录必须包含 TraceID，且严禁在日志中记录任何敏感信息。

### 脱敏方案

#### 1. 实现思路

定义敏感字段注解(注解信息包括type和enabled)。后端启动后，自动扫描所有 `*.entity.*`、`*.dto.*`、`*.vo.*` 包下的类，将**类名.属性名**，**脱敏信息**等作为一条规则写到脱敏规则表中。特别的，如果属性有自定义的敏感字段注解（如type=Mobile,enable=1），那么该属性需要脱敏，脱敏规则表中会体现这点。

扫描完成后，通过mybatis-plus读取脱敏规则表中需要脱敏的规则并加载进内存中的ConcurrentHashMap。ConcurrentHashMap中规则来源一共两种：一种是自定义敏感字段注解(enabled=1)，一种是人工在页面上启动脱敏的规则。

使用自定义的jackson序列化器进行脱敏，序列化时，判断**类名.属性**是否出现在上述concurrentHashMap中，如果存在，按照绑定的敏感字段类型进行脱敏操作。

#### 2. 实现代码

**定义脱敏类型枚举类**

目录路径：放到`common-module/src/main/java/com/njcb/common/enum`

```java
enum SensitiveType {
    PHONE, ID_CARD, BANK, NAME, EMAIL, ADDRESS
}
```

**创建脱敏注解**

目录路径：放到`common-module/src/main/java/com/njcb/common/annotation`

```java
/**
 * 敏感字段标记注解
 * 用于标记需要脱敏的字段，系统启动时会自动扫描并同步到配置表
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SensitiveField {
    /**
     * 脱敏类型
     */
    SensitiveType type();

    /**
     * 是否默认启用 (默认为 true)
     * 如果为 false，则写入数据库时 enabled=0，需人工开启
     */
    boolean enabled() default true;
}
```

**实现自定义化序列器**

目录路径：放到`common-module/src/main/java/com/njcb/common/util`

```java
@Component
public class SensitiveBeanSerializerModifier extends BeanSerializerModifier {

    @Override
    public List<BeanPropertyWriter> changeProperties(SerializationConfig config, 
                                                     BeanDescription beanDesc, 
                                                     List<BeanPropertyWriter> beanProperties) {
        
        String className = beanDesc.getBeanClass().getName();

        for (BeanPropertyWriter writer : beanProperties) {
            String fieldName = writer.getName();
            
            // 查询内存配置
            SensitiveType type = SensitiveConfigService.getType(className, fieldName);
            
            if (type != null) {
                // 如果配置了敏感类型，分配自定义的脱敏 Serializer
                writer.assignSerializer(new SensitiveJsonSerializer(type));
            }
        }
        return beanProperties;
    }
}

// 具体的脱敏序列化器
class SensitiveJsonSerializer extends JsonSerializer<String> {
    private final SensitiveType type;

    public SensitiveJsonSerializer(SensitiveType type) {
        this.type = type;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        // 执行脱敏
        String maskedValue = SensitiveUtils.desensitize(value, type);
        gen.writeString(maskedValue);
    }
}
```

**脱敏工具**

目录路径：放到`common-module/src/main/java/com/njcb/common/util`

```java
public class SensitiveUtils {
    public static String desensitize(String value, SensitiveType type) {
        if (value == null || value.isEmpty()) return value;
        
        switch (type) {
            case PHONE:
                // 13812345678 -> 138****5678
                return value.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            case ID_CARD:
                // 110101199001011234 -> 110101********1234
                return value.replaceAll("(\\d{6})\\d{8}(\\w{4})", "$1********$2");
            case BANK:
                // 6222021234567890123 -> 6222 **** **** 0123
                return value.replaceAll("(\\d{4})\\d{8}(\\d{4})", "$1 **** **** $2");
            case NAME:
                // 修改逻辑：保留第一个字，后面全部替换为 *
                if (value.length() <= 1) {
                    return value;
                }
                String firstName = value.substring(0, 1);
                // 生成 (长度-1) 个星号
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < value.length() - 1; i++) {
                    sb.append("*");
                }
                String stars = sb.toString();
                return firstName + stars;
            case EMAIL:
                // test@example.com -> t**t@example.com
                return value.replaceAll("(^.)[^@]*(@.*$)", "$1***$2");
            default:
                return value;
        }
    }
}
```

**启动后脱敏规则先同步到数据库表中，再加载到内存。**

目录路径：放到`customer-service/src/main/java/com/njcb/common/util`

伪代码如下：

```java
@Slf4j
@Component
public class SensitiveInitRunner implements CommandLineRunner {

    @Autowired
    private SensitiveFieldConfigMapper configMapper;

    // 内存缓存：key = "ClassName.fieldName", value = SensitiveType
    private static final ConcurrentHashMap<String, SensitiveType> CONFIG_CACHE = new ConcurrentHashMap<>();

    // 扫描的包路径前缀，可根据实际项目修改，或从配置文件读取
    private static final String[] SCAN_PACKAGES = {"com.xxx.dto", "com.xxx.vo"};

    @Override
    public void run(String... args) throws Exception {
        log.info(">>> 开始扫描敏感字段注解并同步配置...");
        
        // 1. 扫描所有带有 @Sensitive 注解的字段
        List<SensitiveFieldConfig> scannedConfigs = scanAnnotatedFields();
        
        if (scannedConfigs.isEmpty()) {
            log.info(">>> 未扫描到任何 @Sensitive 注解字段");
            return;
        }

        // 2. 批量同步到数据库 (Insert or Update)
        syncToDatabase(scannedConfigs);

        // 3. 重新加载到内存
        reloadConfigToMemory();

        log.info(">>> 敏感字段扫描与同步完成，共处理 {} 条规则", scannedConfigs.size());
    }
}
```

**人工编辑**

提供一个页面，加载脱敏规则表中全部规则。人工可以选中某个字段，勾选脱敏，点击保存后，同步到数据中，并添加到内存中的ConcurrenthashMap

