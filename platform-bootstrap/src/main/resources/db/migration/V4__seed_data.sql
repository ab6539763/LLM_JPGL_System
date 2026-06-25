-- V4: 初始化种子数据（默认租户、管理员、角色权限、合规规则）

-- 默认租户 ID: 1001
INSERT INTO admin.tenant (id, tenant_code, tenant_name, isolation_level, status, tenant_id, created_at, updated_at, deleted)
VALUES (1001, 'demo', '演示培训机构', 'SHARED_SCHEMA', 1, 0, NOW(), NOW(), 0);

-- 默认校区
INSERT INTO admin.campus (id, tenant_id, campus_code, campus_name, address, status, created_at, updated_at, deleted)
VALUES (2001, 1001, 'HQ', '总部校区', '北京市海淀区中关村大街1号', 1, NOW(), NOW(), 0);

-- 超级管理员角色
INSERT INTO auth.sys_role (id, tenant_id, role_code, role_name, data_scope, sort_order, status, remark, created_at, updated_at, deleted)
VALUES (3001, 1001, 'SUPER_ADMIN', '超级管理员', 'ALL', 0, 1, '系统内置超级管理员', NOW(), NOW(), 0);

-- 管理员用户 admin / Admin@123456
INSERT INTO auth.sys_user (id, tenant_id, username, password_hash, real_name, mobile, campus_id, status, created_at, updated_at, deleted)
VALUES (4001, 1001, 'admin', '$2b$10$0lUDcSrPNknJ7oXstNPiFuwVp6DkrSY9IXjQBMNPmH1Uqdimv2YCi', '系统管理员', '13800000000', 2001, 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_user_role (id, tenant_id, user_id, role_id)
VALUES (5001, 1001, 4001, 3001);

-- 权限定义
INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6001, 1001, 'auth:user:list',   '用户列表', 'API', 0, 1, 1, NOW(), NOW(), 0),
(6002, 1001, 'auth:user:view',   '用户详情', 'API', 0, 2, 1, NOW(), NOW(), 0),
(6003, 1001, 'auth:user:create', '创建用户', 'API', 0, 3, 1, NOW(), NOW(), 0),
(6004, 1001, 'auth:dept:list',   '部门列表', 'API', 0, 4, 1, NOW(), NOW(), 0),
(6005, 1001, 'auth:dept:create', '创建部门', 'API', 0, 5, 1, NOW(), NOW(), 0),
(6006, 1001, 'auth:campus:list', '校区列表', 'API', 0, 6, 1, NOW(), NOW(), 0),
(6007, 1001, 'auth:campus:create','创建校区', 'API', 0, 7, 1, NOW(), NOW(), 0),
(6008, 1001, 'auth:role:list',   '角色列表', 'API', 0, 8, 1, NOW(), NOW(), 0),
(6009, 1001, 'auth:role:view',   '角色详情', 'API', 0, 9, 1, NOW(), NOW(), 0);

-- 超级管理员绑定全部权限
INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7001, 1001, 3001, 6001),
(7002, 1001, 3001, 6002),
(7003, 1001, 3001, 6003),
(7004, 1001, 3001, 6004),
(7005, 1001, 3001, 6005),
(7006, 1001, 3001, 6006),
(7007, 1001, 3001, 6007),
(7008, 1001, 3001, 6008),
(7009, 1001, 3001, 6009);

-- 默认根部门
INSERT INTO auth.sys_dept (id, tenant_id, parent_id, campus_id, dept_name, dept_path, sort_order, status, created_at, updated_at, deleted)
VALUES (8001, 1001, 0, 2001, '总部', '0/8001', 0, 1, NOW(), NOW(), 0);

-- 默认合规规则：敏感词拦截
INSERT INTO admin.compliance_rule (id, tenant_id, rule_type, rule_content, enabled, created_at, updated_at, deleted)
VALUES (9001, 1001, 'SENSITIVE_WORD',
    '{"words":["保证就业","包就业","100%就业","月薪过万","保底薪资","官方唯一指定"],"matchMode":"CONTAINS","action":"BLOCK","message":"内容包含违规承诺用语，请修改后重试"}'::jsonb,
    TRUE, NOW(), NOW(), 0);

-- 默认配置
INSERT INTO admin.sys_config (id, tenant_id, config_key, config_value, scope, created_at, updated_at, deleted)
VALUES (10001, 1001, 'lead.recycle.days', '7', 'TENANT', NOW(), NOW(), 0);
