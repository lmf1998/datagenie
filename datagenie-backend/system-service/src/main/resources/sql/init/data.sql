-- 初始数据

-- 默认管理员角色
INSERT INTO sys_role (role_code, role_name, description, status) VALUES ('admin', '管理员', '系统管理员，拥有全部权限', 1);
INSERT INTO sys_role (role_code, role_name, description, status) VALUES ('user', '普通用户', '普通用户，拥有基本查询权限', 1);

-- 默认管理员用户（密码: admin123，BCrypt加密）
INSERT INTO sys_user (username, password_hash, display_name, status) VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 1);

-- 管理员角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 默认指标配置
INSERT INTO biz_indicator_config (indicator_code, indicator_name, category, description, component_type, status) VALUES ('corp_deposit_detail', '企业存款详情', '存款', '查询企业存款余额、日均等指标', 'table', 1);
INSERT INTO biz_indicator_config (indicator_code, indicator_name, category, description, component_type, status) VALUES ('corp_loan_detail', '企业贷款详情', '贷款', '查询企业贷款余额、授信使用率等指标', 'table', 1);
INSERT INTO biz_indicator_config (indicator_code, indicator_name, category, description, component_type, status) VALUES ('corp_payroll_detail', '企业代发详情', '代发', '查询企业代发金额、人数等指标', 'table', 1);
INSERT INTO biz_indicator_config (indicator_code, indicator_name, category, description, component_type, status) VALUES ('corp_settle_detail', '企业结算详情', '结算', '查询企业结算量、结算金额等指标', 'table', 1);
INSERT INTO biz_indicator_config (indicator_code, indicator_name, category, description, component_type, status) VALUES ('corp_cooperation_overview', '企业合作概览', '综合', '查询企业在行内综合合作情况', 'card_group', 1);
INSERT INTO biz_indicator_config (indicator_code, indicator_name, category, description, component_type, status) VALUES ('branch_kpi_overview', '支行经营概览', '经营', '查询支行KPI指标完成情况', 'card_group', 1);
