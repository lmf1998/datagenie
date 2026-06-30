---
trigger: manual
alwaysApply: false
---
## 数据库建表规范

### 1. 总体原则

-   表结构设计必须语义清晰、可扩展、可维护
-   所有字段必须有明确注释
-   避免冗余字段，优先保证数据一致性

### 2. 命名规范

#### 表名规范

-   小写 + 下划线（snake_case）
-   必须有业务语义

示例： biz_customer_info biz_order_detail sys_user

#### 字段命名规范

-   小写 + 下划线
-   使用完整单词

示例： customer_id mobile_no created_at

### 3. 主键规范

id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'

### 4. 字段类型规范

字符串：VARCHAR(N) 

数值：INT / BIGINT / DECIMAL(18,2) 

时间：DATETIME

日期：DATE

状态：TINYINT

禁止： FLOAT / DOUBLE / VARCHAR存时间

### 5. 索引规范

PRIMARY KEY (id) UNIQUE KEY uk_xxx (字段) KEY idx_xxx (字段)

### 6. 外键规范

禁止数据库外键，使用逻辑外键

### 7. AI约束

-   所有字段必须有注释
-   所有表必须有注释
-   严格遵循命名规范
-   **避免重复建表**：生成建表脚本前，必须先检查已有的建表脚本（`sql/init/`目录下的所有`.sql`文件），如果目标表已存在则跳过创建，避免重复定义导致冲突

### 8. H2数据库兼容性规范（开发环境）

开发环境使用H2内存数据库（MySQL兼容模式），需遵循以下规则确保SQL脚本兼容：

#### 8.1 约束名和索引名必须全局唯一

**问题**：MySQL中约束名是表级别的，但H2数据库的约束名和索引名是全局唯一的。

**错误示例**：
```sql
CREATE TABLE IF NOT EXISTS sys_role (
    ...
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`)
);

CREATE TABLE IF NOT EXISTS sys_group (
    ...
    UNIQUE KEY `uk_code` (`code`),    -- 错误：uk_code已存在
    KEY `idx_status` (`status`)        -- 错误：idx_status已存在
);
```

**正确示例**：
```sql
CREATE TABLE IF NOT EXISTS sys_role (
    ...
    UNIQUE KEY `uk_role_code` (`code`),
    KEY `idx_role_status` (`status`)
);

CREATE TABLE IF NOT EXISTS sys_group (
    ...
    UNIQUE KEY `uk_group_code` (`code`),
    KEY `idx_group_status` (`status`)
);
```

**命名规则**：`{约束类型}_{表名简写}_{字段名}`
- 唯一约束：`uk_{表名简写}_{字段名}`
- 普通索引：`idx_{表名简写}_{字段名}`
- 联合索引：`idx_{表名简写}_{字段1}_{字段2}`

#### 8.2 省略MySQL特有语法

**问题**：H2不支持MySQL特有的存储引擎和字符集语法。

**错误示例**：
```sql
CREATE TABLE IF NOT EXISTS sys_user (
    ...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

**正确示例**：
```sql
CREATE TABLE IF NOT EXISTS sys_user (
    ...
) COMMENT='用户表';
```

#### 8.3 单引号转义使用双单引号

**问题**：H2不支持反斜杠转义单引号（`\'`），需使用双单引号（`''`）。

**错误示例**：
```sql
INSERT INTO sys_data_rule (sql_fragment) VALUES ('org_code LIKE CONCAT(:orgCode, \'%\')');
```

**正确示例**：
```sql
INSERT INTO sys_data_rule (sql_fragment) VALUES ('org_code LIKE CONCAT(:orgCode, ''%'')');
```

#### 8.4 参数占位符使用冒号语法

**问题**：H2不支持MyBatis的`#{param}`语法，需使用`:param`格式。

**错误示例**：
```sql
INSERT INTO sys_data_rule (sql_fragment) VALUES ('org_code = #{orgCode}');
```

**正确示例**：
```sql
INSERT INTO sys_data_rule (sql_fragment) VALUES ('org_code = :orgCode');
```

#### 8.5 长字符串字段使用VARCHAR(255)

**问题**：菜单代号、权限编码等字段可能较长（如`customer-profile:customer-view:product-holdings:ppc-overview`），VARCHAR(50)不够用。

**建议**：
- 名称类字段：VARCHAR(50) ~ VARCHAR(100)
- 编码/代号类字段：VARCHAR(255)
- 描述/备注类字段：VARCHAR(255) 或 TEXT

**示例**：
```sql
CREATE TABLE IF NOT EXISTS sys_menu (
    `name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `code` VARCHAR(255) NOT NULL COMMENT '菜单代号，格式：{一级菜单}:{二级菜单}:{三级菜单}:{模块}',
    ...
);
```

#### 8.6 完整建表语句模板

```sql
CREATE TABLE IF NOT EXISTS `sys_example` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(100) NOT NULL COMMENT '名称',
    `code` VARCHAR(255) NOT NULL COMMENT '编码',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-启用 2-禁用',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_example_code` (`code`),
    KEY `idx_example_status` (`status`)
) COMMENT='示例表';
```
