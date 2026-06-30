---
trigger: manual
alwaysApply: false
---
### 6.7.6 test（测试层）生成规则

**测试框架**: Junit5

推荐：Junit5，Springboot默认依赖是Junit5，开箱即用；生态更好，几乎所有的Java测试库都针对Junit5进行兼容和优化

(1) 与main层镜像对齐，核心目录：

```
src/test/java/{基础包路径}/
├── controller/  	# Controller层测试（MockMvc）
├── service/     	# Service层测试（SpringBootTest）
├── mapper/      	# Mapper层测试（BaseMapper测试）
├── daas/    		# daas层测试
├── esc/     		# esc层测试
├── api/      		# api层测试
└── common/      	# 通用工具/常量测试

src/test/resources/
├── application-test.yml # 测试环境配置
└── sql/                # 测试专用SQL脚本

```

(2)测试类命名&规则

| 测试层级   | 类名格式                        | 测试框架                 | 核心要求                                                     |
| ---------- | ------------------------------- | ------------------------ | ------------------------------------------------------------ |
| Controller | `{目标类名}ControllerTest.java` | JUnit 5 + MockMvc        | 覆盖所有接口的请求参数校验、响应码、响应体结构；模拟权限/脱敏场景 |
| Service    | `{目标类名}ServiceTest.java`    | JUnit 5 + SpringBootTest | 覆盖业务逻辑分支（如异常场景、数据计算）；金融场景需校验脱敏/合规规则 |
| mapper     | `{目标类名}DbMapperTest.java`   | JUnit 5 + MyBatis-Plus   | 覆盖CRUD操作；校验Entity与表结构映射；禁止测试复杂SQL        |
| daas       | `{目标类名}DaasMapperTest.java` | JUnit 5 + Mockito        | 侧重对daas接口的调用逻辑模拟；无需连接真实数据中台环境       |
| esc        | `{目标类名}EscMapperTest.java`  | JUnit 5 + Mockito        | 模拟对 ESC接口的调用，确保报文序列化/反序列化逻辑及异常处理正确 |
| api        | `{目标类名}ClientTest.java`     | JUnit 5 + Mockito        | 重点测试 Feign 客户端的超时、重试、熔断降级配置以及错误响应处理 |

(3)测试报告生成规则

测试完成后，必须生成测试报告并放置在对应的spec目录下。

**报告存放路径**：
```
specs/{业务模块名称}/07测试报告/
├── {测试类名}-report.md    # 测试报告文件
└── coverage/              # 覆盖率报告（可选）
```

**测试报告模板**：

```markdown
# {测试类名} 测试报告

## 1. 测试概述

- **测试日期**: {YYYY-MM-DD}
- **测试人员**: AI Assistant
- **测试范围**: {测试的类/模块名称}
- **测试框架**: JUnit 5 + Mockito/MockMvc

## 2. 测试环境

- **JDK版本**: JDK 8
- **Spring Boot版本**: 2.7.x
- **测试环境**: H2内存数据库

## 3. 测试用例汇总

| 序号 | 测试方法 | 测试场景 | 测试结果 |
| ---- | -------- | -------- | -------- |
| 1    | testXxx_Success | 成功场景 | 通过 ✅ |
| 2    | testXxx_Exception | 异常场景 | 通过 ✅ |

## 4. 测试覆盖率

- **方法覆盖率**: {XX}%
- **行覆盖率**: {XX}%
- **分支覆盖率**: {XX}%

## 5. 测试详情

### 5.1 {方法名} 测试

#### 测试场景1：成功场景
- **输入**: {...}
- **预期输出**: {...}
- **实际结果**: 通过

#### 测试场景2：异常场景
- **输入**: {...}
- **预期输出**: 抛出异常
- **实际结果**: 通过

## 6. 问题与建议

| 序号 | 问题描述 | 严重程度 | 建议方案 |
| ---- | -------- | -------- | -------- |
| 1    | 无       | -        | -       |

## 7. 结论

本次测试共执行 {N} 个测试用例，全部通过，测试覆盖率达到 {XX}%。
```

(4)测试执行流程

1. **编写测试代码**：按照上述规则编写测试类
2. **执行测试**：运行 `mvn test -Dtest={测试类名}`
3. **生成报告**：根据测试结果生成Markdown格式的测试报告
4. **存放报告**：将报告保存到 `specs/{业务模块名称}/07测试报告/` 目录
5. **归档覆盖率**：可选生成并归档覆盖率报告