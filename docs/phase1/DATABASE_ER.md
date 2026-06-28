# 数据库 ER 设计（第一阶段）

> 数据库：PostgreSQL 16 | 字符集：UTF-8 | 时区：Asia/Shanghai  
> 所有业务表包含公共字段：`id`, `tenant_id`, `created_at`, `updated_at`, `created_by`, `updated_by`, `deleted`（逻辑删除 0/1）

---

## 1. ER 总览

```mermaid
erDiagram
    TENANT ||--o{ CAMPUS : has
    TENANT ||--o{ SYS_USER : has
    CAMPUS ||--o{ SYS_DEPT : has
    SYS_USER ||--o{ CRM_LEAD : owns
    CRM_LEAD ||--o| CRM_CUSTOMER : converts
    CRM_CUSTOMER ||--o{ CRM_OPPORTUNITY : has
    CRM_OPPORTUNITY ||--o| FIN_ORDER : generates
    FIN_ORDER ||--|| FIN_ESCROW_ACCOUNT : opens
    FIN_ORDER ||--o{ FIN_PAYMENT : has
    FIN_ORDER ||--o| STU_STUDENT : creates
    STU_STUDENT ||--o{ STU_CLASS_ENROLLMENT : enrolls
    LMS_CLASS ||--o{ STU_CLASS_ENROLLMENT : contains
    LMS_COURSE ||--o{ LMS_CLASS : defines
    LMS_CLASS ||--o{ LMS_SCHEDULE : schedules
    LMS_SCHEDULE ||--o{ LMS_ATTENDANCE : records
    LMS_ATTENDANCE ||--o| LMS_LESSON_CONSUMPTION : triggers
    LMS_LESSON_CONSUMPTION ||--o| FIN_REVENUE_RECORD : confirms
    FIN_ORDER ||--o{ FIN_REFUND_REQUEST : may_refund
    STU_STUDENT ||--o{ CAR_EMPLOYMENT_RECORD : employs
    LMS_COURSE ||--o{ LMS_COURSE_MODULE : contains
```

---

## 2. Schema: admin（平台管理）

### 2.1 admin.tenant（租户）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键 |
| tenant_code | VARCHAR(32) UNIQUE | 租户编码 |
| tenant_name | VARCHAR(128) | 机构名称 |
| isolation_level | VARCHAR(16) | SHARED_SCHEMA / DEDICATED_SCHEMA |
| status | SMALLINT | 0禁用 1启用 |
| license_expire_at | TIMESTAMP | 授权到期 |
| config_json | JSONB | 扩展配置 |

### 2.2 admin.campus（校区）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| tenant_id | BIGINT | 租户 |
| campus_code | VARCHAR(32) | 校区编码 |
| campus_name | VARCHAR(128) | 校区名称 |
| address | VARCHAR(256) | 地址 |
| status | SMALLINT | |

### 2.3 admin.sys_dict / admin.sys_dict_item（字典）

字典类型 + 字典项，支持租户级覆盖。

### 2.4 admin.sys_config（系统参数）

| 字段 | 类型 | 说明 |
|------|------|------|
| config_key | VARCHAR(64) | 如 lead.recycle.days |
| config_value | TEXT | 参数值 |
| scope | VARCHAR(16) | GLOBAL / TENANT |

### 2.5 admin.compliance_rule（合规规则）

| 字段 | 类型 | 说明 |
|------|------|------|
| rule_type | VARCHAR(32) | SENSITIVE_WORD / EMPLOYMENT_CLAIM / REFUND_POLICY |
| rule_content | JSONB | 规则内容 |
| enabled | BOOLEAN | |

### 2.6 admin.audit_log（操作审计）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| tenant_id | BIGINT | |
| operator_id | BIGINT | 操作人 |
| operator_name | VARCHAR(64) | |
| module | VARCHAR(32) | crm/finance/... |
| action | VARCHAR(64) | PRICE_CHANGE/REFUND/EXPORT/DELETE |
| target_type | VARCHAR(32) | 对象类型 |
| target_id | VARCHAR(64) | 对象ID |
| before_data | JSONB | 变更前 |
| after_data | JSONB | 变更后 |
| ip_address | VARCHAR(45) | |
| user_agent | VARCHAR(256) | |
| trace_id | VARCHAR(64) | |
| created_at | TIMESTAMP | 不可更新 |

---

## 3. Schema: auth（认证授权）

### 3.1 auth.sys_user（用户）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| tenant_id | BIGINT | |
| username | VARCHAR(64) | 登录名 |
| password_hash | VARCHAR(128) | BCrypt |
| real_name | VARCHAR(64) | 姓名 |
| mobile | VARCHAR(20) | |
| email | VARCHAR(128) | |
| campus_id | BIGINT | 主校区 |
| dept_id | BIGINT | 部门 |
| status | SMALLINT | |
| last_login_at | TIMESTAMP | |

### 3.2 auth.sys_role / auth.sys_permission / auth.sys_user_role / auth.sys_role_permission

标准 RBAC 四表。

### 3.3 auth.sys_dept（组织架构）

树形结构：`parent_id`, `dept_path`, `sort_order`。

### 3.4 auth.data_scope_rule（数据权限）

| 字段 | 类型 | 说明 |
|------|------|------|
| role_id | BIGINT | |
| scope_type | VARCHAR(16) | ALL/CAMPUS/DEPT/SELF/CUSTOM |
| scope_value | JSONB | 自定义范围 |

---

## 4. Schema: crm（营销销售）

### 4.1 crm.channel（渠道）

| 字段 | 类型 | 说明 |
|------|------|------|
| channel_code | VARCHAR(32) | |
| channel_name | VARCHAR(64) | 抖音/百度/转介绍 |
| cost_model | VARCHAR(16) | CPC/CPA/FIXED |
| unit_cost | DECIMAL(12,2) | 单位成本 |

### 4.2 crm.channel_cost（渠道成本录入）

| 字段 | 类型 | 说明 |
|------|------|------|
| channel_id | BIGINT | |
| cost_date | DATE | |
| amount | DECIMAL(12,2) | |
| impression_count | INT | 展示量 |
| click_count | INT | 点击量 |

### 4.3 crm.lead（线索）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| lead_no | VARCHAR(32) UNIQUE | 线索编号 |
| channel_id | BIGINT | 来源渠道 |
| name | VARCHAR(64) | 姓名 |
| mobile | VARCHAR(20) | 手机号（加密存储） |
| mobile_hash | VARCHAR(64) | 防撞单哈希 |
| intended_course_id | BIGINT | 意向课程 |
| owner_id | BIGINT | 跟进人 NULL=公海 |
| pool_type | VARCHAR(16) | PUBLIC/PRIVATE |
| status | VARCHAR(16) | NEW/ASSIGNED/FOLLOWING/CONVERTED/INVALID/MERGED |
| last_follow_at | TIMESTAMP | |
| next_follow_at | TIMESTAMP | |
| recycle_at | TIMESTAMP | 公海回收时间 |
| utm_source | VARCHAR(64) | 广告归因 |
| utm_campaign | VARCHAR(64) | |
| duplicate_of | BIGINT | 合并主线索 |

### 4.4 crm.follow_record（跟进记录）

| 字段 | 类型 | 说明 |
|------|------|------|
| lead_id | BIGINT | |
| follow_type | VARCHAR(16) | CALL/WECHAT/VISIT/MEETING |
| content | TEXT | 跟进内容 |
| next_action | VARCHAR(128) | |
| follower_id | BIGINT | |

### 4.5 crm.customer（客户）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| lead_id | BIGINT | 来源线索 |
| name | VARCHAR(64) | |
| mobile | VARCHAR(20) | |
| tags | JSONB | 标签 |
| profile | JSONB | 画像 |

### 4.6 crm.opportunity（商机）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| customer_id | BIGINT | |
| stage | VARCHAR(16) | S1~S5 |
| expected_amount | DECIMAL(12,2) | |
| course_id | BIGINT | 意向课程 |
| owner_id | BIGINT | |
| win_probability | INT | 赢率% |
| expected_close_date | DATE | |

### 4.7 crm.enrollment_order（报名单）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| order_no | VARCHAR(32) | |
| opportunity_id | BIGINT | |
| customer_id | BIGINT | |
| course_id | BIGINT | |
| original_price | DECIMAL(12,2) | |
| discount_amount | DECIMAL(12,2) | |
| payable_amount | DECIMAL(12,2) | |
| discount_approval_id | VARCHAR(64) | Flowable 流程ID |
| contract_id | BIGINT | |
| status | VARCHAR(16) | DRAFT/PENDING_PAY/PAID/CANCELLED |

### 4.8 crm.contract（合同）

| 字段 | 类型 | 说明 |
|------|------|------|
| contract_no | VARCHAR(32) | |
| template_id | BIGINT | |
| content_snapshot | TEXT | 签署时内容快照 |
| signed_at | TIMESTAMP | |
| cooling_off_end_at | TIMESTAMP | 冷静期截止 |
| e_sign_ref | VARCHAR(128) | 电子签引用 |

### 4.9 crm.scrm_touchpoint（SCRM 触点）

企微/社群互动记录：`touch_type`, `content`, `external_user_id`。

---

## 5. Schema: student（学员）

### 5.1 student.student（学员档案）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| student_no | VARCHAR(32) | 学号 |
| lead_id | BIGINT | |
| customer_id | BIGINT | |
| order_id | BIGINT | |
| name | VARCHAR(64) | |
| mobile | VARCHAR(20) | |
| campus_id | BIGINT | |
| enrollment_status | VARCHAR(16) | ENROLLED/STUDYING/SUSPENDED/COMPLETED/DROPPED/REFUNDED |
| enrolled_at | TIMESTAMP | |
| completed_at | TIMESTAMP | |

### 5.2 student.class_enrollment（班级学籍）

| 字段 | 类型 | 说明 |
|------|------|------|
| student_id | BIGINT | |
| class_id | BIGINT | |
| enroll_status | VARCHAR(16) | ACTIVE/COMPLETED/DROPPED |
| joined_at | TIMESTAMP | |

---

## 6. Schema: lms（教务）

### 6.1 lms.course（课程）

| 字段 | 类型 | 说明 |
|------|------|------|
| course_code | VARCHAR(32) | |
| course_name | VARCHAR(128) | 如「大模型应用开发实战」 |
| course_type | VARCHAR(16) | OFFLINE/ONLINE/HYBRID |
| total_lessons | INT | 总课时数 |
| total_hours | DECIMAL(8,2) | 总学时 |
| price | DECIMAL(12,2) | 标准价 |
| category | VARCHAR(32) | LLM/PROMPT/RAG/AGENT/FINETUNE |

### 6.2 lms.course_module（课程模块/知识点）

| 字段 | 类型 | 说明 |
|------|------|------|
| course_id | BIGINT | |
| module_name | VARCHAR(128) | 如 Prompt 工程 |
| sort_order | INT | |
| knowledge_points | JSONB | 知识点列表 |

### 6.3 lms.class（班级）

| 字段 | 类型 | 说明 |
|------|------|------|
| class_code | VARCHAR(32) | |
| class_name | VARCHAR(128) | |
| course_id | BIGINT | |
| teacher_id | BIGINT | 主讲 |
| campus_id | BIGINT | |
| max_students | INT | |
| start_date | DATE | |
| end_date | DATE | |
| status | VARCHAR(16) | PLANNING/ONGOING/COMPLETED |

### 6.4 lms.classroom（教室）

| 字段 | 类型 | 说明 |
|------|------|------|
| room_name | VARCHAR(64) | |
| capacity | INT | |
| campus_id | BIGINT | |

### 6.5 lms.schedule（排课）

| 字段 | 类型 | 说明 |
|------|------|------|
| class_id | BIGINT | |
| lesson_index | INT | 第几节课 |
| teacher_id | BIGINT | |
| classroom_id | BIGINT | |
| start_time | TIMESTAMP | |
| end_time | TIMESTAMP | |
| lesson_hours | DECIMAL(4,2) | 本节学时 |
| status | VARCHAR(16) | SCHEDULED/COMPLETED/CANCELLED |

### 6.6 lms.attendance（考勤）

| 字段 | 类型 | 说明 |
|------|------|------|
| schedule_id | BIGINT | |
| student_id | BIGINT | |
| status | VARCHAR(16) | PRESENT/ABSENT/LEAVE/LATE |
| check_in_at | TIMESTAMP | |

### 6.7 lms.lesson_consumption（课消记录）

| 字段 | 类型 | 说明 |
|------|------|------|
| student_id | BIGINT | |
| schedule_id | BIGINT | |
| lesson_index | INT | |
| consumed_hours | DECIMAL(4,2) | |
| consumed_amount | DECIMAL(12,2) | |
| finance_synced | BOOLEAN | 是否已同步财务 |
| idempotent_key | VARCHAR(64) UNIQUE | 幂等键 |

### 6.8 lms.assignment / lms.exam / lms.score（作业测评）

作业提交、考试成绩、学习进度统计。

### 6.9 lms.learning_behavior（在线学习行为）

| 字段 | 类型 | 说明 |
|------|------|------|
| student_id | BIGINT | |
| resource_type | VARCHAR(16) | VIDEO/DOC/QUIZ |
| duration_seconds | INT | |
| progress_percent | INT | |

---

## 7. Schema: finance（财务合规）

### 7.1 finance.payment_order（支付单）

| 字段 | 类型 | 说明 |
|------|------|------|
| payment_no | VARCHAR(32) | |
| enrollment_order_id | BIGINT | |
| amount | DECIMAL(12,2) | |
| pay_method | VARCHAR(16) | WECHAT/ALIPAY/BANK/CASH |
| pay_status | VARCHAR(16) | PENDING/SUCCESS/FAILED |
| paid_at | TIMESTAMP | |
| transaction_ref | VARCHAR(128) | 第三方流水号 |

### 7.2 finance.escrow_account（预付费资金账户）

| 字段 | 类型 | 说明 |
|------|------|------|
| student_id | BIGINT | |
| order_id | BIGINT | |
| total_prepaid | DECIMAL(12,2) | 累计预收 |
| total_recognized | DECIMAL(12,2) | 累计已课消确认 |
| total_refunded | DECIMAL(12,2) | 累计已退 |
| refundable_balance | DECIMAL(12,2) | 可退余额 |
| account_status | VARCHAR(16) | ACTIVE/FROZEN/CLOSED |

### 7.3 finance.escrow_ledger（资金流水账）

| 字段 | 类型 | 说明 |
|------|------|------|
| account_id | BIGINT | |
| entry_type | VARCHAR(16) | PREPAID/RECOGNIZED/REFUND/DEDUCTION |
| amount | DECIMAL(12,2) | 正入负出 |
| balance_after | DECIMAL(12,2) | |
| ref_type | VARCHAR(32) | LESSON_CONSUMPTION/REFUND |
| ref_id | BIGINT | |
| remark | VARCHAR(256) | |

### 7.4 finance.revenue_record（收入确认）

| 字段 | 类型 | 说明 |
|------|------|------|
| consumption_id | BIGINT | 课消ID |
| student_id | BIGINT | |
| recognized_amount | DECIMAL(12,2) | |
| recognized_at | TIMESTAMP | |
| accounting_period | VARCHAR(8) | 202606 |

### 7.5 finance.refund_policy（退费规则）

| 字段 | 类型 | 说明 |
|------|------|------|
| policy_name | VARCHAR(64) | |
| policy_type | VARCHAR(16) | BY_LESSON/BY_RATIO/BY_STAGE |
| rules_json | JSONB | 规则明细 |
| course_id | BIGINT NULL | NULL=全局 |
| effective_from | DATE | |

**rules_json 示例（按阶段）：**

```json
{
  "stages": [
    {"maxLessonPercent": 25, "refundRatio": 0.75},
    {"maxLessonPercent": 50, "refundRatio": 0.50},
    {"maxLessonPercent": 100, "refundRatio": 0.00}
  ],
  "deductionFee": 500,
  "coolingOffDays": 7,
  "coolingOffFullRefund": true
}
```

### 7.6 finance.refund_request（退费申请）

| 字段 | 类型 | 说明 |
|------|------|------|
| refund_no | VARCHAR(32) | |
| student_id | BIGINT | |
| order_id | BIGINT | |
| apply_amount | DECIMAL(12,2) | 申请金额 |
| calculated_amount | DECIMAL(12,2) | 引擎计算金额 |
| approved_amount | DECIMAL(12,2) | 审批金额 |
| calculation_detail | JSONB | 计算明细 |
| status | VARCHAR(16) | DRAFT/PENDING/APPROVED/REJECTED/REFUNDED |
| workflow_instance_id | VARCHAR(64) | Flowable |
| applied_at | TIMESTAMP | |

### 7.7 finance.compliance_check_log（合规校验日志）

| 字段 | 类型 | 说明 |
|------|------|------|
| content_type | VARCHAR(16) | AD_COPY/FOLLOW_NOTE/JOB_DESC |
| content | TEXT | |
| hit_rules | JSONB | 命中规则 |
| action | VARCHAR(16) | BLOCK/WARN/LOG |
| operator_id | BIGINT | |

### 7.8 finance.invoice / finance.reconciliation（发票与对账）

标准财务辅助表。

---

## 8. Schema: career（就业）

### 8.1 career.company / career.job_posting（企业与岗位）

岗位信息禁止包含薪资承诺字段的合规校验。

### 8.2 career.job_application（投递记录）

| 字段 | 类型 | 说明 |
|------|------|------|
| student_id | BIGINT | |
| job_id | BIGINT | |
| status | VARCHAR(16) | APPLIED/INTERVIEWING/OFFERED/REJECTED |
| applied_at | TIMESTAMP | |

### 8.3 career.employment_record（就业登记）

| 字段 | 类型 | 说明 |
|------|------|------|
| student_id | BIGINT | |
| company_name | VARCHAR(128) | |
| position | VARCHAR(64) | |
| employment_type | VARCHAR(16) | FULL_TIME/INTERN/CONTRACT |
| employed_at | DATE | |
| verified | BOOLEAN | 是否核实 |
| verification_method | VARCHAR(32) | 合同/社保/offer |

### 8.4 career.employment_statistics（就业统计快照）

| 字段 | 类型 | 说明 |
|------|------|------|
| stat_period | VARCHAR(16) | 2026-Q2 |
| stat_scope | JSONB | 统计范围 |
| total_graduated | INT | 结业人数 |
| total_employed | INT | 就业人数 |
| employment_rate | DECIMAL(5,4) | 就业率 |
| stat_definition | TEXT | 统计口径说明 |
| disclaimer | TEXT | 免责声明 |

---

## 9. Schema: bi（数据分析）

### 9.1 bi.metric_definition（指标定义）

| 字段 | 类型 | 说明 |
|------|------|------|
| metric_code | VARCHAR(32) | CAC/CONVERSION_RATE/... |
| metric_name | VARCHAR(64) | |
| formula | TEXT | 计算公式 |
| dimensions | JSONB | 支持维度 |

### 9.2 bi.metric_snapshot（指标快照）

| 字段 | 类型 | 说明 |
|------|------|------|
| metric_code | VARCHAR(32) | |
| dimension_key | VARCHAR(128) | 如 campus:1:channel:dy |
| metric_value | DECIMAL(18,4) | |
| snapshot_date | DATE | |

### 9.3 bi.event_fact（事件事实表）

消费 RabbitMQ 事件的 OLAP 明细表。

---

## 10. Schema: notification（通知）

### 10.1 notification.message（消息）

| 字段 | 类型 | 说明 |
|------|------|------|
| receiver_id | BIGINT | |
| channel | VARCHAR(16) | IN_APP/SMS/WECHAT_WORK |
| title | VARCHAR(128) | |
| content | TEXT | |
| read_status | SMALLINT | |
| biz_type | VARCHAR(32) | |
| biz_id | BIGINT | |

### 10.2 notification.todo（待办）

| 字段 | 类型 | 说明 |
|------|------|------|
| assignee_id | BIGINT | |
| todo_type | VARCHAR(32) | FOLLOW_REMIND/REFUND_APPROVAL |
| due_at | TIMESTAMP | |
| status | VARCHAR(16) | PENDING/DONE |

---

## 11. 索引策略

| 表 | 索引 | 用途 |
|----|------|------|
| crm.lead | (tenant_id, mobile_hash) | 防撞单 |
| crm.lead | (tenant_id, owner_id, status) | 私海列表 |
| crm.lead | (tenant_id, pool_type, recycle_at) | 公海回收 |
| student.student | (tenant_id, order_id) UNIQUE | 订单→学员 |
| lms.lesson_consumption | idempotent_key UNIQUE | 课消幂等 |
| finance.escrow_account | (tenant_id, student_id) | 资金查询 |
| admin.audit_log | (tenant_id, created_at) | 审计查询 |

---

## 12. Flyway 迁移规划

```
platform-bootstrap/src/main/resources/db/migration/
├── V1__init_schemas.sql          # 创建 Schema
├── V2__admin_tables.sql
├── V3__auth_tables.sql
├── V4__crm_tables.sql
├── V5__student_tables.sql
├── V6__lms_tables.sql
├── V7__finance_tables.sql
├── V8__career_tables.sql
├── V9__bi_tables.sql
├── V10__notification_tables.sql
└── V11__seed_data.sql            # 初始字典/角色/合规规则
```

---

## 13. 验证方式

- ER 实体覆盖 BUSINESS_FLOW.md 全部业务对象
- 每个跨域事件有对应外键或 ref_id 关联
- 资金三分账字段在 escrow_account + escrow_ledger 闭环
- 合规相关表（audit_log, compliance_rule, compliance_check_log）齐全
