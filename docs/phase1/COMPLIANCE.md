# 合规设计方案（第一阶段）

> 依据：《中华人民共和国民办教育促进法》《校外培训行政处罚暂行办法》及相关广告合规要求  
> 设计原则：**合规能力产品化、规则可配置、全程可审计、违规可拦截**

---

## 1. 合规体系总览

```mermaid
flowchart TB
    subgraph Prevention["事前预防"]
        SW[敏感词库]
        CV[内容合规校验]
        CT[合同模板管控]
    end
    subgraph Control["事中控制"]
        EA[预付费资金分账]
        RE[退费规则引擎]
        WF[审批工作流]
        CP[冷静期控制]
    end
    subgraph Audit["事后审计"]
        AL[操作审计日志]
        CL[合规检查日志]
        RP[合规报表]
    end
    Prevention --> Control --> Audit
```

---

## 2. 预付费资金监管

### 2.1 业务背景

培训机构预收学费属于预付费资金，须按课消进度确认收入，保障学员退费权益。

### 2.2 三分账户模型

| 账户概念 | 字段 | 说明 |
|---------|------|------|
| 预收账户 | `total_prepaid` | 学员缴纳的全部费用 |
| 已课消账户 | `total_recognized` | 按实际上课进度确认的收入 |
| 可退余额 | `refundable_balance` | 可申请退还的剩余金额 |

**恒等式：**

```
refundable_balance = total_prepaid - total_recognized - non_refundable_deductions - total_refunded
```

### 2.3 课消驱动收入确认

```mermaid
sequenceDiagram
    participant LMS as 教务
    participant MQ as RabbitMQ
    participant FIN as 财务
    participant ESC as 资金账户

    LMS->>MQ: lesson.consumed
    MQ->>FIN: 消费事件
    FIN->>FIN: 幂等校验(idempotent_key)
    FIN->>ESC: 扣减预收概念/增加已课消
    FIN->>ESC: 写入 escrow_ledger 流水
    FIN->>FIN: 写入 revenue_record
    FIN->>MQ: revenue.recognized
```

### 2.4 强制规则

1. **禁止**在未课消情况下将全部预收确认为收入
2. 每笔课消必须有对应 `attendance` + `lesson_consumption` 记录
3. 资金流水 `escrow_ledger` **只增不改**，纠错通过冲正流水
4. 退费前必须冻结可退余额，防止重复退款

### 2.5 实现要点（后续阶段）

- `EscrowAccountDomainService.recognizeRevenue()`
- 乐观锁更新账户余额
- 本地消息表保证事件最终一致

---

## 3. 退费政策引擎

### 3.1 规则类型

| 类型 | 编码 | 计算逻辑 |
|------|------|---------|
| 按课时 | BY_LESSON | 可退 = 未消课时 × 课时单价 - 扣费 |
| 按比例 | BY_RATIO | 可退 = 预收 × 剩余比例 - 扣费 |
| 按阶段 | BY_STAGE | 根据已消课时百分比匹配阶梯退费率 |

### 3.2 计算流程

```mermaid
flowchart TD
    A[退费申请] --> B[加载适用政策]
    B --> C{冷静期内?}
    C -->|是| D[全额退款]
    C -->|否| E[按规则类型计算]
    E --> F[扣除固定手续费]
    F --> G[扣除已发教材/赠品费]
    G --> H[生成计算明细 JSON]
    H --> I{金额 > 可退余额?}
    I -->|是| J[取可退余额上限]
    I -->|否| K[输出最终金额]
    D --> L[提交审批]
    K --> L
```

### 3.3 计算明细结构

```json
{
  "policyId": 1,
  "policyType": "BY_STAGE",
  "totalPrepaid": 10000.00,
  "totalRecognized": 400.00,
  "consumedLessonPercent": 5,
  "stageRefundRatio": 0.75,
  "grossRefund": 7500.00,
  "deductionFee": 500.00,
  "materialFee": 200.00,
  "finalRefund": 6800.00,
  "refundableBalance": 9600.00,
  "coolingOffApplied": false
}
```

### 3.4 审批工作流（Flowable）

```
退费申请 → 班主任确认 → 财务审核 → 校长审批(金额>N) → 执行退款
```

- 改价、退费、大额退款必须走审批
- 审批过程全程写入 `audit_log`

---

## 4. 广告与话术合规

### 4.1 禁止内容（硬拦截 BLOCK）

| 类别 | 示例 | 处置 |
|------|------|------|
| 就业承诺 | 「保证就业」「包就业」「100%就业」 | 拦截保存 |
| 薪资承诺 | 「毕业月薪过万」「保底薪资8000」 | 拦截保存 |
| 虚假宣传 | 「官方唯一指定」「国家级认证（无依据）」 | 拦截保存 |
| 绝对化用语 | 「最好」「第一」「顶级」（广告法） | 警告或拦截 |

### 4.2 敏感词引擎设计

```mermaid
flowchart LR
    A[用户输入内容] --> B[ComplianceService.check]
    B --> C[加载租户规则+全局规则]
    C --> D[AC自动机匹配]
    D --> E{命中级别}
    E -->|BLOCK| F[拒绝+记录日志]
    E -->|WARN| G[允许但标记+通知主管]
    E -->|PASS| H[正常保存]
```

### 4.3 适用场景

| 场景 | content_type | 校验时机 |
|------|-------------|---------|
| 销售跟进备注 | FOLLOW_NOTE | 保存前 |
| 广告投放文案 | AD_COPY | 发布前 |
| 课程宣传页 | COURSE_DESC | 发布前 |
| 就业岗位描述 | JOB_DESC | 发布前 |
| 就业统计展示 | EMPLOYMENT_STAT | 展示前 |

### 4.4 就业数据展示合规

**必须同时展示：**

1. 统计口径（如：「2025年10月至2026年3月结业学员中，已核实就业人数占比」）
2. 样本量（结业 N 人，就业 M 人）
3. 免责声明：

> 以上就业数据仅为本机构跟踪统计结果，不代表对未来就业的承诺。学员就业受个人能力、市场环境等多因素影响，本机构不保证任何学员的就业结果或薪资水平。

**禁止：**

- 展示未核实就业数据
- 将「实习」「面试」计入就业
- 无样本量只展示百分比

---

## 5. 合同与电子签

### 5.1 合同模板管理

- 模板版本化，签署时快照 `content_snapshot`
- 关键条款强制包含：退费政策引用、课程信息、费用明细、双方权利义务
- 禁止条款：就业保证、薪资承诺

### 5.2 消费者冷静期

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| cooling_off_days | 7 | 签约后冷静期天数 |
| cooling_off_full_refund | true | 冷静期内全额退款 |

**实现：**

- 合同签署时计算 `cooling_off_end_at`
- 退费引擎优先判断冷静期

### 5.3 电子签对接（预留）

- 字段 `e_sign_ref` 存储第三方签章平台引用
- 签署完成回调更新 `signed_at`

---

## 6. 全程操作审计

### 6.1 审计范围（强制 @Audited）

| 操作 | action 编码 | 记录内容 |
|------|------------|---------|
| 改价 | PRICE_CHANGE | 原价/新价/原因 |
| 退费 | REFUND_APPLY/APPROVE/EXECUTE | 金额/审批链 |
| 删除 | DELETE | 被删对象快照 |
| 导出 | DATA_EXPORT | 导出范围/条件/条数 |
| 权限变更 | PERM_CHANGE | 角色/权限 diff |
| 合规规则变更 | COMPLIANCE_RULE_CHANGE | 规则 diff |
| 资金调整 | ESCROW_ADJUST | 冲正流水 |

### 6.2 不可篡改设计

1. `audit_log` 表**无 UPDATE/DELETE 权限**（数据库级）
2. 应用层只提供 INSERT + 查询接口
3. 可选：定期归档到对象存储 + 哈希链校验

### 6.3 审计日志结构

```json
{
  "module": "finance",
  "action": "REFUND_APPROVE",
  "operatorId": 1001,
  "targetType": "RefundRequest",
  "targetId": "RF202606240001",
  "beforeData": {"status": "PENDING", "approvedAmount": null},
  "afterData": {"status": "APPROVED", "approvedAmount": 6800.00},
  "traceId": "abc123",
  "ipAddress": "10.0.0.1"
}
```

---

## 7. 合规配置管理

### 7.1 admin.compliance_rule 配置示例

**敏感词规则：**

```json
{
  "words": ["保证就业", "包就业", "100%就业", "月薪过万", "保底薪资"],
  "matchMode": "CONTAINS",
  "action": "BLOCK",
  "message": "内容包含违规就业承诺用语，请修改后重试"
}
```

**就业统计口径：**

```json
{
  "period": "ROLLING_6_MONTHS",
  "includeStatuses": ["FULL_TIME", "CONTRACT"],
  "requireVerified": true,
  "excludeIntern": true,
  "disclaimer": "（免责声明全文）"
}
```

---

## 8. 合规测试用例（第十阶段）

| 用例 | 输入 | 期望 |
|------|------|------|
| TC-COMP-001 | 跟进备注含「保证就业」 | 保存被拒绝 |
| TC-COMP-002 | 课消 2 课时后按阶段退费 | 金额符合规则 |
| TC-COMP-003 | 冷静期第 3 天退费 | 全额退款 |
| TC-COMP-004 | 改价操作 | audit_log 有记录 |
| TC-COMP-005 | 就业展示 | 含口径+免责 |
| TC-COMP-006 | 重复课消事件 | 幂等不重复确认收入 |

---

## 9. 验证方式

- 合规方案覆盖用户要求的 5 项监管红线
- 每项均有对应数据表 + 服务类 + 测试用例规划
- 与 DATABASE_ER.md 表结构一致
- 产品/法务评审确认敏感词库与免责声明
