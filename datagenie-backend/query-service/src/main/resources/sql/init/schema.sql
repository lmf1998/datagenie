-- 问数服务数据库初始化脚本

-- 查询历史表
CREATE TABLE IF NOT EXISTS biz_query_history (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    query_text VARCHAR(500) NOT NULL COMMENT '查询内容',
    intent_result TEXT DEFAULT NULL COMMENT '意图解析结果(JSON)',
    sql_result TEXT DEFAULT NULL COMMENT 'SQL执行结果(JSON)',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-成功 0-失败',
    error_msg VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_query_history_user (user_id)
) COMMENT='查询历史表';

-- 指标配置表
CREATE TABLE IF NOT EXISTS biz_indicator_config (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    indicator_code VARCHAR(100) NOT NULL COMMENT '指标编码',
    indicator_name VARCHAR(200) NOT NULL COMMENT '指标名称',
    category VARCHAR(100) DEFAULT NULL COMMENT '指标分类',
    description VARCHAR(500) DEFAULT NULL COMMENT '指标描述',
    sql_template TEXT DEFAULT NULL COMMENT 'SQL模板',
    component_type VARCHAR(50) DEFAULT NULL COMMENT '展示组件类型',
    keywords VARCHAR(500) DEFAULT NULL COMMENT '关键词(逗号分隔)',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    create_by VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    update_time DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    update_by VARCHAR(64) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (id),
    UNIQUE KEY uk_indicator_code (indicator_code)
) COMMENT='指标配置表';

-- 模拟业务数据表 - 企业存款
CREATE TABLE IF NOT EXISTS biz_corp_deposit (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    corp_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    corp_id VARCHAR(50) NOT NULL COMMENT '企业编号',
    balance DECIMAL(18,2) DEFAULT 0 COMMENT '存款余额(万元)',
    daily_avg DECIMAL(18,2) DEFAULT 0 COMMENT '日均余额(万元)',
    deposit_count INT DEFAULT 0 COMMENT '存款笔数',
    branch_name VARCHAR(100) DEFAULT NULL COMMENT '归属支行',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) COMMENT='企业存款数据表';

-- 模拟业务数据表 - 企业贷款
CREATE TABLE IF NOT EXISTS biz_corp_loan (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    corp_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    corp_id VARCHAR(50) NOT NULL COMMENT '企业编号',
    loan_balance DECIMAL(18,2) DEFAULT 0 COMMENT '贷款余额(万元)',
    credit_limit DECIMAL(18,2) DEFAULT 0 COMMENT '授信额度(万元)',
    usage_rate DECIMAL(5,4) DEFAULT 0 COMMENT '授信使用率',
    loan_count INT DEFAULT 0 COMMENT '贷款笔数',
    branch_name VARCHAR(100) DEFAULT NULL COMMENT '归属支行',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) COMMENT='企业贷款数据表';

-- 模拟业务数据表 - 支行经营
CREATE TABLE IF NOT EXISTS biz_branch_kpi (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    branch_name VARCHAR(100) NOT NULL COMMENT '支行名称',
    deposit_target DECIMAL(18,2) DEFAULT 0 COMMENT '存款目标(万元)',
    deposit_actual DECIMAL(18,2) DEFAULT 0 COMMENT '存款实际(万元)',
    loan_target DECIMAL(18,2) DEFAULT 0 COMMENT '贷款目标(万元)',
    loan_actual DECIMAL(18,2) DEFAULT 0 COMMENT '贷款实际(万元)',
    customer_target INT DEFAULT 0 COMMENT '客群目标',
    customer_actual INT DEFAULT 0 COMMENT '客群实际',
    period VARCHAR(20) DEFAULT NULL COMMENT '考核周期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) COMMENT='支行KPI数据表';
