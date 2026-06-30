---
trigger: manual
alwaysApply: false
---
# Mapper层规范

## 1. 目录结构

```
{微服务英文标识-kebab-case}/
├── src/main/java/{基础包路径}/
│   ├── mapper/    # 数据库CRUD（与Entity对应）
└── src/main/resources/
    └── mybatis/
        └── mapper/  # Mapper XML文件（复杂SQL场景）
```

## 2. Mapper 接口规范

### 2.1 基本规则

| 场景 | 目录路径 | 命名规则 | 核心约束 |
|------|---------|---------|---------|
| mapper接口 | `{基础包路径}/mapper/` | `{表名Pascal}Mapper.java` | 必须继承BaseMapper<T> |
| Mapper XML | `src/main/resources/mybatis/mapper/` | `{表名Pascal}Mapper.xml` | 仅用于复杂SQL，扁平化无子目录 |

### 2.2 核心约束

- 所有 Mapper 接口必须继承 `BaseMapper<T>`
- 方法参数必须使用 `@Param` 注解
- 复杂查询在 XML 中实现，禁止使用注解 SQL

## 3. Entity 规范

### 3.1 必须遵守

- 一个 Entity 对应一个 Mapper 接口
- 禁止在 Entity 中添加其他表的字段
- 禁止创建"复合 Entity"
- 禁止跨微服务在 Mapper 层直接联表

### 3.2 常用注解

```java
@TableName("table_name")
public class XxxEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("column_name")
    private String fieldName;
}
```

## 4. XML 文件规范

### 4.1 基本结构

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.njcb.xxx.dbMapper.XxxMapper">

    <resultMap id="BaseResultMap" type="com.njcb.xxx.model.entity.XxxEntity">
        <id column="ID" property="id"/>
        <result column="COLUMN_NAME" property="fieldName"/>
    </resultMap>

</mapper>
```

### 4.2 动态 SQL 示例

```xml
<select id="selectByCondition" resultMap="BaseResultMap">
    SELECT ID, COLUMN_NAME, CREATE_TIME, UPDATE_TIME
    FROM table_name
    <where>
        <if test="name != null and name != ''">
            AND name LIKE CONCAT('%', #{name}, '%')
        </if>
        <if test="status != null">
            AND status = #{status}
        </if>
    </where>
</select>
```

## 5. 查询策略

### 5.1 单表查询

- 优先使用 BaseMapper 内置方法
- 简单条件使用 Wrapper 构建
- 复杂查询在 XML 中编写

### 5.2 多表查询

**策略选择原则：**

- **XML JOIN查询**：适用于同库同实例的两表或多表关联查询。通过数据库引擎原生 JOIN 执行，配合索引可实现最优性能；且能在数据库层面完成 `LIMIT/OFFSET` 分页，保证分页数据的准确性与一致性。推荐用于绝大多数常规业务场景。
  
- **Service分步查询**：适用于跨微服务、跨数据源关联，或关联条件包含极度复杂的动态业务逻辑。通过 Service 层先获取主表分页数据，再通过批量查询（如 `IN` 查询）获取关联数据并在内存中组装。适用于无法通过原生 SQL 高效解决的场景。

## 6. 批量操作

```xml
<insert id="batchInsert">
    INSERT INTO table_name (col1, col2) VALUES
    <foreach collection="list" item="item" separator=",">
        (#{item.col1}, #{item.col2})
    </foreach>
</insert>
```

## 7. 安全规范

- **必须使用 `#{}` 参数化查询，禁止字符串拼接**
- 排序字段需进行白名单校验
- 防止 SQL 注入攻击

## 8. 性能优化

- 避免 SELECT *，明确指定字段
- 大数据量查询必须分页
- 批量操作使用批量方法，禁止循环调用