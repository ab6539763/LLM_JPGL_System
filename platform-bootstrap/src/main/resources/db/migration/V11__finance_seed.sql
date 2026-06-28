-- V11: 财务种子数据与权限

INSERT INTO finance.refund_policy (id, tenant_id, policy_name, policy_type, rules_json, course_id, effective_from, status, created_at, updated_at, deleted)
VALUES (
    30001, 1001, '大模型课程标准退费政策', 'BY_STAGE',
    '{
      "stages": [
        {"maxLessonPercent": 25, "refundRatio": 0.75},
        {"maxLessonPercent": 50, "refundRatio": 0.50},
        {"maxLessonPercent": 100, "refundRatio": 0.00}
      ],
      "deductionFee": 500,
      "coolingOffDays": 7,
      "coolingOffFullRefund": true
    }'::jsonb,
    20001, CURRENT_DATE, 1, NOW(), NOW(), 0
);

INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6401, 1001, 'finance:escrow:view',    '资金账户查询', 'API', 0, 50, 1, NOW(), NOW(), 0),
(6402, 1001, 'finance:revenue:list',   '收入确认列表', 'API', 0, 51, 1, NOW(), NOW(), 0),
(6403, 1001, 'finance:refund:calculate','退费试算',    'API', 0, 52, 1, NOW(), NOW(), 0),
(6404, 1001, 'finance:refund:apply',   '退费申请',     'API', 0, 53, 1, NOW(), NOW(), 0),
(6405, 1001, 'finance:refund:approve', '退费审批',     'API', 0, 54, 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7301, 1001, 3001, 6401), (7302, 1001, 3001, 6402), (7303, 1001, 3001, 6403),
(7304, 1001, 3001, 6404), (7305, 1001, 3001, 6405);
