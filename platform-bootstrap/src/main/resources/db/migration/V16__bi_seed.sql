-- V16: BI 指标定义种子与权限

INSERT INTO bi.metric_definition (id, tenant_id, metric_code, metric_name, formula, dimensions, status, created_at, updated_at, deleted) VALUES
(50001, 1001, 'CAC', '获客成本', '渠道成本 / 新增线索数', '["channel"]', 1, NOW(), NOW(), 0),
(50002, 1001, 'LEAD_CONVERSION_RATE', '线索转化率', '成交订单数 / 线索总数', '["channel","campus"]', 1, NOW(), NOW(), 0),
(50003, 1001, 'COMPLETION_RATE', '完课率', '结业学员数 / 在读学员数', '["course"]', 1, NOW(), NOW(), 0),
(50004, 1001, 'REFUND_RATE', '退费率', '退费订单数 / 成交订单数', '["course"]', 1, NOW(), NOW(), 0),
(50005, 1001, 'EMPLOYMENT_RATE', '就业率', '已核实就业人数 / 结业人数（合规口径）', '["course"]', 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6701, 1001, 'bi:dashboard:view',    'BI 驾驶舱',   'API', 0, 80, 1, NOW(), NOW(), 0),
(6702, 1001, 'bi:metric:list',       '指标列表',    'API', 0, 81, 1, NOW(), NOW(), 0),
(6703, 1001, 'bi:metric:snapshot',   '指标快照',    'API', 0, 82, 1, NOW(), NOW(), 0),
(6704, 1001, 'bi:snapshot:generate', '生成快照',    'API', 0, 83, 1, NOW(), NOW(), 0),
(6705, 1001, 'bi:event:list',        '事件明细',    'API', 0, 84, 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7501, 1001, 3001, 6701), (7502, 1001, 3001, 6702), (7503, 1001, 3001, 6703),
(7504, 1001, 3001, 6704), (7505, 1001, 3001, 6705);
