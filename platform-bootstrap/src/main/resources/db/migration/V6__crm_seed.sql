-- V6: CRM 种子数据与权限

-- 示例渠道
INSERT INTO crm.channel (id, tenant_id, channel_code, channel_name, cost_model, unit_cost, status, created_at, updated_at, deleted)
VALUES
(10001, 1001, 'douyin', '抖音广告', 'CPC', 15.00, 1, NOW(), NOW(), 0),
(10002, 1001, 'baidu', '百度推广', 'CPC', 20.00, 1, NOW(), NOW(), 0),
(10003, 1001, 'referral', '老学员转介绍', 'FIXED', 0, 1, NOW(), NOW(), 0);

-- CRM API 权限
INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6101, 1001, 'crm:channel:list',   '渠道列表', 'API', 0, 10, 1, NOW(), NOW(), 0),
(6102, 1001, 'crm:channel:create', '创建渠道', 'API', 0, 11, 1, NOW(), NOW(), 0),
(6103, 1001, 'crm:lead:list',      '线索列表', 'API', 0, 12, 1, NOW(), NOW(), 0),
(6104, 1001, 'crm:lead:create',    '创建线索', 'API', 0, 13, 1, NOW(), NOW(), 0),
(6105, 1001, 'crm:lead:assign',    '分配线索', 'API', 0, 14, 1, NOW(), NOW(), 0),
(6106, 1001, 'crm:lead:follow',    '跟进线索', 'API', 0, 15, 1, NOW(), NOW(), 0),
(6107, 1001, 'crm:lead:convert',   '转化线索', 'API', 0, 16, 1, NOW(), NOW(), 0),
(6108, 1001, 'crm:opportunity:list',   '商机列表', 'API', 0, 17, 1, NOW(), NOW(), 0),
(6109, 1001, 'crm:opportunity:update', '更新商机', 'API', 0, 18, 1, NOW(), NOW(), 0),
(6110, 1001, 'crm:order:create',   '创建报名单', 'API', 0, 19, 1, NOW(), NOW(), 0),
(6111, 1001, 'crm:order:pay',      '确认成交', 'API', 0, 20, 1, NOW(), NOW(), 0),
(6112, 1001, 'crm:scrm:create',    'SCRM触点', 'API', 0, 21, 1, NOW(), NOW(), 0);

-- 超级管理员绑定 CRM 权限
INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7101, 1001, 3001, 6101),
(7102, 1001, 3001, 6102),
(7103, 1001, 3001, 6103),
(7104, 1001, 3001, 6104),
(7105, 1001, 3001, 6105),
(7106, 1001, 3001, 6106),
(7107, 1001, 3001, 6107),
(7108, 1001, 3001, 6108),
(7109, 1001, 3001, 6109),
(7110, 1001, 3001, 6110),
(7111, 1001, 3001, 6111),
(7112, 1001, 3001, 6112);
