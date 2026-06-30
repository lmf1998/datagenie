---
trigger: manual
alwaysApply: false
---

# Service 层生成规范

## 一、职责定位

Service 层是微服务架构中的**核心业务逻辑处理层**，位于 Controller 层与数据访问层之间，负责封装业务逻辑、管理事务边界、处理数据转换，处理业务异常。

---

## 二、Service文件放置位置

### 2.1 基础规则

**根目录**：

- 接口位置：`{基础包路径}/service`
- 实现类位置：`{基础包路径}/service/impl`

**对齐要求**：`impl` 目录结构必须与接口目录完全对齐

**目录命名规范**：

- 菜单英文标识（kebab-case）转为目录名时，**必须移除短横线**，保留全小写字母
- 目录路径中各层级均需应用此规则：一级菜单、二级菜单、一级模块、二级模块等

**命名示例**：

- `system-management` → `systemmanagement`
- `customer-profile` → `customerprofile`
- `product-holdings` → `productholdings`

---

### 2.2 判断流程

目录结构由**末级菜单的复杂度**决定，按照以下思维链判断：

```
1. 分析末级菜单结构 → 判断复杂度等级
2. 比较末级菜单前级菜单与一级菜单 → 决定目录层级
3. 生成最终目录路径和类名
```

---

### 2.3 复杂度等级判定表

| 复杂度 | 判定条件 | 目录路径规则 | 类名规则 |
| ------ | -------- | ------------ | -------- |
| **低** | 末级菜单下无一级/二级模块 | • 前级≠一级菜单：`service/{一级菜单}/{末级前级}`<br>• 前级=一级菜单：`service/{一级菜单}` | 末级菜单标识（Pascal）+ `Service/ServiceImpl` |
| **中** | 末级菜单下仅含一级模块（无二级模块） | • 前级≠一级菜单：`service/{一级菜单}/{末级前级}`<br>• 前级=一级菜单：`service/{一级菜单}` | 一级模块标识（Pascal）+ `Service/ServiceImpl` |
| **高** | 末级菜单下含「一级模块 + 二级模块」 | • 前级≠一级菜单：`service/{一级菜单}/{一级模块}`<br>• 前级=一级菜单：`service/{一级菜单}/{一级模块}` | 二级模块标识（Pascal）+ `Service/ServiceImpl` |

---

### 2.4 实际案例分析

#### 案例 1：高复杂度（含一级模块 + 二级模块）

**菜单结构**：

| 一级菜单 | 二级菜单 | 一级模块 | 二级模块 |
| -------- | -------- | -------- | -------- |
| customer-profile | customer-view | product-holdings | ppc-overview |

**分析过程**：

1. **判断复杂度**：末级菜单（`customer-view`）下包含「一级模块 + 二级模块」→ **高复杂度**
2. **比较菜单层级**：末级菜单前级（`customer-view`）≠ 一级菜单（`customer-profile`）
3. **应用规则**：`service/{一级菜单}/{一级模块}` → `service/customerprofile/productholdings`

**生成结果**：

```java
// 接口包路径
com.xxx.service.customerprofile.productholdings

// 接口类名（使用二级模块标识）
PpcOverviewService

// 实现类包路径
com.xxx.service.customerprofile.productholdings.impl

// 实现类名
PpcOverviewServiceImpl
```



## 三、接口与实现规范

### 3.1 接口定义

**强制要求**：必须定义 Interface 接口，由 Impl 类实现

### 3.2 实现类定义

**注解规范**：实现类必须添加 `@Service` 注解

## 四、依赖管理规范

- 仅依赖 `Mapper`（dbMapper、escMapper、daasMapper）
- 或其他 `Service`

## 五、方法命名规范

| 类型 | 规则 | 示例 |
| :-------------- | :---------------------------- | :--------------------------- |
| **类名-接口**   | `业务名称` + `Service`        | `UserService`                |
| **类名-实现**   | `业务名称` + `ServiceImpl`    | `UserServiceImpl`            |
| **方法-查询**   | `get` / `find` / `query` 开头 | `getUserById`, `findList`    |
| **方法-新增**   | `create` / `save` 开头        | `createUser`, `saveOrder`    |
| **方法-更新**   | `update` / `modify` 开头      | `updateUser`, `modifyStatus` |
| **方法-删除**   | `delete` / `remove` 开头      | `deleteUser`, `removeById`   |
| **方法-分页**   | `listByPage` / `page` 开头    | `listUsersByPage`            |
| **变量-DTO**    | 小驼峰                        | `userDTO`, `createDTO`       |
| **变量-Entity** | 小驼峰                        | `userEntity`, `orderEntity`  |
| **变量-VO**     | 小驼峰                        | `userVO`, `detailVO`         |

---

## 六、数据转换规范

### 6.1 转换流程

```
Controller → 入参DTO → Service → Entity → Mapper → DB
DB → Entity → Service → 出参VO → Controller
```

### 6.2 工具选型

- **推荐**：`MapStruct`（编译时生成代码，类型安全，性能极高）

## 七、事务管理规范

### 7.1 事务注解

**推荐做法**：在类级别添加 `@Transactional`，统一管理事务

### 7.2 事务配置

**回滚策略**：
- 必须显式配置 `rollbackFor = Exception.class`
- 确保非 `RuntimeException` 也能触发回滚

**传播行为**：

- 默认：`Propagation.REQUIRED`（支持当前事务，无则新建）

## 八、异常处理规范

- 应捕获并转换为**自定义业务异常**
- 由全局异常处理器统一捕获和处理

## 九、代码完整性要求

### 9.1 注释规范

- 每个方法必须有完整的 **JavaDoc 注释**，说明方法功能、参数、返回值
- 关键业务逻辑步骤必须添加单行注释说明
- 复杂的条件判断、算法逻辑必须添加详细注释

### 9.2 日志记录

所有业务方法必须包含关键步骤的日志记录：
- 方法开始
- 关键业务逻辑
- 方法结束
- 异常捕获点

---

## 十、代码生成模板示例

```java
/**
 * 用户管理服务实现
 */
@Service
@Transactional(rollbackFor = Exception.class)
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserConverter userConverter;

    /**
     * 构造器注入
     */
    public UserServiceImpl(UserMapper userMapper, UserConverter userConverter) {
        this.userMapper = userMapper;
        this.userConverter = userConverter;
    }

    /**
     * 创建用户
     *
     * @param createDTO 用户创建信息
     * @return 用户详情
     */
    @Override
    public UserVO createUser(UserCreateDTO createDTO) {
        log.info("开始创建用户，用户名: {}", createDTO.getUsername());

        // 1. 校验唯一性字段
        Long codeCount = userMapper.countByUsername(createDTO.getUsername());
        if (codeCount > 0) {
            throw new BizException(ResultCode.CONFLICT.getCode(), "用户名已存在");
        }

        // 2. DTO 转 Entity
        UserEntity userEntity = userConverter.dtoToEntity(createDTO);

        // 3. 补充业务字段
        userEntity.setPassword(encryptPassword(createDTO.getPassword()));
        userEntity.setCreateTime(LocalDateTimeUtil.now());
        userEntity.setStatus(UserStatus.ACTIVE);

        // 4. 持久化
        userMapper.insert(userEntity);
        log.info("用户创建成功，ID: {}", userEntity.getId());

        // 5. Entity 转 VO
        return userConverter.entityToVo(userEntity);
    }

    /**
     * 根据 ID 获取用户详情
     *
     * @param id 用户 ID
     * @return 用户详情，不存在返回 null
     */
    @Override
    public UserVO getUserById(Long id) {
        log.info("开始查询用户详情，ID: {}", id);

        // 1. 查询数据库
        UserEntity entity = userMapper.selectById(id);

        // 2. 数据不存在处理
        if (entity == null) {
            log.warn("查询用户详情失败，用户不存在，ID: {}", id);
            return null;
        }

        // 3. Entity 转 VO
        log.info("查询用户成功，用户名: {}", entity.getUsername());
        return userConverter.entityToVo(entity);
    }

    /**
     * 分页查询用户列表
     *
     * @param queryDTO 查询条件
     * @return 分页用户列表
     */
    @Override
    public PageResult<UserVO> listByPage(UserQueryDTO queryDTO) {
        log.info("开始分页查询用户，页码: {}, 每页大小: {}", 
                queryDTO.getPageIndex(), queryDTO.getPageSize());

        // 1. 构建查询条件
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getUsername())) {
            wrapper.like(UserEntity::getUsername, queryDTO.getUsername());
        }
        wrapper.orderByDesc(UserEntity::getCreateTime);

        // 2. 执行分页查询
        Page<UserEntity> page = new Page<>(queryDTO.getPageIndex(), queryDTO.getPageSize());
        Page<UserEntity> resultPage = userMapper.selectPage(page, wrapper);

        // 3. 数据转换
        List<UserVO> voList = userConverter.entitiesToVos(resultPage.getRecords());

        // 4. 构建分页结果（无数据时返回空列表）
        PageResult<UserVO> pageResult = new PageResult<>(
                voList,
                resultPage.getTotal(),
                queryDTO.getPageIndex(),
                queryDTO.getPageSize()
        );

        log.info("分页查询用户成功，总记录数: {}", pageResult.getTotal());
        return pageResult;
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        // 使用 BCrypt 加密
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }
}
```

---

## 十一、注意事项

1. **职责单一**：Service 层专注业务逻辑，不涉及 HTTP 请求处理
2. **事务管理**：合理控制事务边界，必须配置 `rollbackFor = Exception.class`
3. **异常处理**：查询不存在返回 null，唯一性冲突返回 409，分页永远返回空列表
4. **数据转换**：使用 MapStruct，禁止 BeanUtils.copyProperties
5. **时间处理**：使用 Hutool 的 `LocalDateTimeUtil.now()`，遵循时间处理规范
6. **日志记录**：关键步骤必须记录日志，便于问题排查
7. **依赖注入**：使用构造器注入，禁止字段注入
8. **目录命名**：所有目录名必须移除短横线，使用全小写字母
9. **代码完整**：禁止 TODO 注释，必须生成可运行的完整代码
10. **接口实现**：必须定义 Interface 接口，实现类添加 `@Service` 注解
