-- V9: 学员/LMS 种子数据与权限

-- 大模型课程体系
INSERT INTO lms.course (id, tenant_id, course_code, course_name, course_type, total_lessons, total_hours, price, category, status, created_at, updated_at, deleted)
VALUES (20001, 1001, 'LLM-DEV-001', '大模型应用开发实战', 'HYBRID', 48, 96, 19800, 'LLM', 1, NOW(), NOW(), 0);

INSERT INTO lms.course_module (id, tenant_id, course_id, module_name, sort_order, knowledge_points, created_at, updated_at, deleted) VALUES
(20101, 1001, 20001, 'Prompt 工程', 1, '["提示词设计","Few-shot","Chain-of-Thought"]', NOW(), NOW(), 0),
(20102, 1001, 20001, 'RAG 检索增强', 2, '["向量数据库","文档切分","检索策略"]', NOW(), NOW(), 0),
(20103, 1001, 20001, 'Agent 开发', 3, '["工具调用","多Agent协作","ReAct"]', NOW(), NOW(), 0),
(20104, 1001, 20001, '模型微调', 4, '["LoRA","数据集构建","评估指标"]', NOW(), NOW(), 0);

INSERT INTO lms.classroom (id, tenant_id, room_name, capacity, campus_id, status, created_at, updated_at, deleted)
VALUES (20201, 1001, 'A101', 40, 2001, 1, NOW(), NOW(), 0);

INSERT INTO lms.training_class (id, tenant_id, class_code, class_name, course_id, teacher_id, campus_id, max_students, current_students, start_date, end_date, status, created_at, updated_at, deleted)
VALUES (20301, 1001, 'LLM-2026-SPRING', '大模型开发春季班', 20001, 4001, 2001, 30, 0, '2026-03-01', '2026-08-31', 'PLANNING', NOW(), NOW(), 0);

-- 学员/LMS API 权限
INSERT INTO auth.sys_permission (id, tenant_id, perm_code, perm_name, perm_type, parent_id, sort_order, status, created_at, updated_at, deleted) VALUES
(6201, 1001, 'student:list',       '学员列表', 'API', 0, 30, 1, NOW(), NOW(), 0),
(6202, 1001, 'student:view',       '学员详情', 'API', 0, 31, 1, NOW(), NOW(), 0),
(6203, 1001, 'student:enroll',     '学员分班', 'API', 0, 32, 1, NOW(), NOW(), 0),
(6301, 1001, 'lms:course:list',    '课程列表', 'API', 0, 40, 1, NOW(), NOW(), 0),
(6302, 1001, 'lms:course:create',  '创建课程', 'API', 0, 41, 1, NOW(), NOW(), 0),
(6303, 1001, 'lms:class:list',     '班级列表', 'API', 0, 42, 1, NOW(), NOW(), 0),
(6304, 1001, 'lms:schedule:create','创建排课', 'API', 0, 43, 1, NOW(), NOW(), 0),
(6305, 1001, 'lms:attendance:mark','考勤点名', 'API', 0, 44, 1, NOW(), NOW(), 0),
(6306, 1001, 'lms:assignment:create','布置作业', 'API', 0, 45, 1, NOW(), NOW(), 0),
(6307, 1001, 'lms:exam:create',    '创建考试', 'API', 0, 46, 1, NOW(), NOW(), 0);

INSERT INTO auth.sys_role_permission (id, tenant_id, role_id, permission_id) VALUES
(7201, 1001, 3001, 6201), (7202, 1001, 3001, 6202), (7203, 1001, 3001, 6203),
(7204, 1001, 3001, 6301), (7205, 1001, 3001, 6302), (7206, 1001, 3001, 6303),
(7207, 1001, 3001, 6304), (7208, 1001, 3001, 6305), (7209, 1001, 3001, 6306),
(7210, 1001, 3001, 6307);
