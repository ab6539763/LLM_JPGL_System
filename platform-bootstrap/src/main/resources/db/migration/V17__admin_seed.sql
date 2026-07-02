-- V17: Admin API 权限种子

INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6801, 1001, 'admin:tenant:view',      '查看当前租户', 'API', 0, 90, 1, NOW(), NOW(), 0),
(6802, 1001, 'admin:tenant:list',      '租户列表',     'API', 0, 91, 1, NOW(), NOW(), 0),
(6803, 1001, 'admin:dict:list',        '字典列表',     'API', 0, 92, 1, NOW(), NOW(), 0),
(6804, 1001, 'admin:dict:create',      '字典管理',     'API', 0, 93, 1, NOW(), NOW(), 0),
(6805, 1001, 'admin:config:list',      '参数列表',     'API', 0, 94, 1, NOW(), NOW(), 0),
(6806, 1001, 'admin:config:update',    '参数更新',     'API', 0, 95, 1, NOW(), NOW(), 0),
(6807, 1001, 'admin:compliance:list',  '合规规则列表', 'API', 0, 96, 1, NOW(), NOW(), 0),
(6808, 1001, 'admin:compliance:create','创建合规规则', 'API', 0, 97, 1, NOW(), NOW(), 0),
(6809, 1001, 'admin:compliance:update','更新合规规则', 'API', 0, 98, 1, NOW(), NOW(), 0),
(6810, 1001, 'admin:audit:list',       '审计日志查询', 'API', 0, 99, 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7601, 1001, 3001, 6801), (7602, 1001, 3001, 6802), (7603, 1001, 3001, 6803),
(7604, 1001, 3001, 6804), (7605, 1001, 3001, 6805), (7606, 1001, 3001, 6806),
(7607, 1001, 3001, 6807), (7608, 1001, 3001, 6808), (7609, 1001, 3001, 6809),
(7610, 1001, 3001, 6810);
