-- V14: 就业/通知种子数据与权限

INSERT INTO career.company (id, tenant_id, company_name, industry, contact_person, contact_phone, status, created_at, updated_at, deleted)
VALUES (40001, 1001, '智云科技有限公司', '互联网/AI', '张HR', '13900001111', 1, NOW(), NOW(), 0);

INSERT INTO career.job_posting (id, tenant_id, company_id, job_title, job_description, location, employment_type, status, published_at, created_at, updated_at, deleted)
VALUES (40101, 1001, 40001, '大模型应用工程师', '负责企业级大模型应用开发与 Prompt 优化，要求熟悉 RAG 与 Agent 框架。', '北京', 'FULL_TIME', 'OPEN', NOW(), NOW(), NOW(), 0);

INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6501, 1001, 'career:company:list',    '企业列表',   'API', 0, 60, 1, NOW(), NOW(), 0),
(6502, 1001, 'career:company:create',  '创建企业',   'API', 0, 61, 1, NOW(), NOW(), 0),
(6503, 1001, 'career:job:list',        '岗位列表',   'API', 0, 62, 1, NOW(), NOW(), 0),
(6504, 1001, 'career:job:create',      '发布岗位',   'API', 0, 63, 1, NOW(), NOW(), 0),
(6505, 1001, 'career:application:apply','投递岗位',  'API', 0, 64, 1, NOW(), NOW(), 0),
(6506, 1001, 'career:application:manage','管理投递', 'API', 0, 65, 1, NOW(), NOW(), 0),
(6507, 1001, 'career:employment:record','就业登记',  'API', 0, 66, 1, NOW(), NOW(), 0),
(6508, 1001, 'career:employment:verify','核实就业',  'API', 0, 67, 1, NOW(), NOW(), 0),
(6509, 1001, 'career:stat:view',       '就业统计',   'API', 0, 68, 1, NOW(), NOW(), 0),
(6510, 1001, 'career:stat:generate',   '生成统计',   'API', 0, 69, 1, NOW(), NOW(), 0),
(6601, 1001, 'notification:message:list', '消息列表', 'API', 0, 70, 1, NOW(), NOW(), 0),
(6602, 1001, 'notification:message:read','标记已读', 'API', 0, 71, 1, NOW(), NOW(), 0),
(6603, 1001, 'notification:todo:list',  '待办列表', 'API', 0, 72, 1, NOW(), NOW(), 0),
(6604, 1001, 'notification:todo:done',  '完成待办', 'API', 0, 73, 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7401, 1001, 3001, 6501), (7402, 1001, 3001, 6502), (7403, 1001, 3001, 6503),
(7404, 1001, 3001, 6504), (7405, 1001, 3001, 6505), (7406, 1001, 3001, 6506),
(7407, 1001, 3001, 6507), (7408, 1001, 3001, 6508), (7409, 1001, 3001, 6509),
(7410, 1001, 3001, 6510), (7411, 1001, 3001, 6601), (7412, 1001, 3001, 6602),
(7413, 1001, 3001, 6603), (7414, 1001, 3001, 6604);
