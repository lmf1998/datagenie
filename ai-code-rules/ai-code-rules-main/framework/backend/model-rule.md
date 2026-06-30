---
trigger: manual
alwaysApply: false
---
# Model层规则

## 1. 目录结构

根目录：`{基础包路径}/model`（基础包路径格式：`com/njcb/{微服务英文标识小写}`）

```
{基础包路径}/model/
├── entity/        # 数据库单表实体（仅微服务内部流转）
├── dto/
│   ├── request/   # 前端入参（查询条件、表单提交）
│   ├── aggregate/ # 多表联合查询结果（仅微服务内部流转）
│   ├── daas/      # DAAS服务交互数据
│   └── esc/       # ESC服务交互数据
└── vo/            # 视图对象（返回前端，脱敏格式化）
```

## 2. 子目录规则

| 类型 | 路径规则 | 特点 |
|------|---------|------|
| entity | `{基础包路径}/model/entity/` | 扁平化，无子目录 |
| dto.request | `{基础包路径}/model/dto/request/` | 扁平化，无子目录 |
| dto.aggregate | `{基础包路径}/model/dto/aggregate/` | 扁平化，无子目录 |
| dto.daas | `{基础包路径}/model/dto/daas/` | 扁平化，无子目录 |
| dto.esc | `{基础包路径}/model/dto/esc/` | 扁平化，无子目录 |
| vo | `{基础包路径}/model/vo/` | 扁平化，无子目录 |

## 3. 类名命名规则

| 类型 | 命名模板 | 示例 |
|------|---------|------|
| entity | `{表英文标识Pascal}Entity.java` | `CustomerAssetInfoEntity.java` |
| dto.request | `{业务语义}Req.java` | `UserQueryReq.java` |
| dto.aggregate | `{业务语义}AggDTO.java` | `UserListAggDTO.java` |
| dto.daas | `{接口语义}Req.java`或者`{接口语义}Resp.java` | `AccountQueryReq.java` |
| dto.esc | `{接口语义}Req.java`或者`{接口语义}Resp.java` | `RiskCheckResp.java` |
| vo | `{业务语义}VO.java` | `UserListVO.java` |

## 4. 核心原则

### 分层隔离
- Entity：严格对应数据库单表，禁止返回前端
- DTO：内部业务数据载体，aggregate 用于多表查询结果
- VO：Controller层唯一出口，必须脱敏、格式化

### 转换强制
- 流出微服务前：Entity/DTO → VO
- 进入Service后：request DTO → Entity/aggregate DTO

### 作用域控制
- entity、aggregate、daas、esc 禁止在 Controller 层作为返回值
- request 禁止在 Service 层作为持久化对象
