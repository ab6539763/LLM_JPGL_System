# 全生命周期业务流程设计（第一阶段）

## 1. 主链路

```
获客 → 跟进 → 成交 → 学籍 → 教学 → 课消 → 收入 → 完课 → 就业 → 分析
 CRM    CRM   CRM/Fin Student  LMS   LMS/Fin Finance LMS  Career   BI
```

## 2. 端到端时序

```mermaid
sequenceDiagram
    participant CH as 渠道
    participant CRM as CRM
    participant FIN as 财务
    participant STU as 学员
    participant LMS as 教务
    participant CAR as 就业
    participant BI as BI
    participant MQ as RabbitMQ

    CH->>CRM: 线索接入
    CRM->>CRM: 公海/私海分配+跟进
    CRM->>FIN: 创建报名单
    FIN->>FIN: 收款(预收账户)
    FIN->>MQ: order.paid
    MQ->>STU: 创建学员档案
    STU->>LMS: 分班
    LMS->>LMS: 排课+考勤
    LMS->>MQ: lesson.consumed
    MQ->>FIN: 课消确认收入
    LMS->>MQ: course.completed
    MQ->>CAR: 就业服务
    CAR->>BI: 合规就业统计
```

## 3. 线索获取与分配

```mermaid
flowchart TD
    A[多渠道接入] --> B[渠道归因+成本]
    B --> C[线索池]
    C --> D{分配}
    D -->|自动| E[顾问私海]
    D -->|公海领取| E
    E --> F{SLA}
    F -->|超时| G[回收公海]
    F -->|正常| H[跟进记录]
    H --> I{防撞单}
    I -->|唯一| J[创建商机]
```

规则：同手机号同租户防撞单；N天未跟进回收公海（可配置）。

## 4. 销售漏斗

| 阶段 | 名称 | 说明 |
|------|------|------|
| S1 | 初步接触 | 首次有效沟通 |
| S2 | 需求确认 | 意向课程+预算 |
| S3 | 方案报价 | 出具报价 |
| S4 | 谈判磋商 | 超折扣走审批 |
| S5 | 签约成交 | 合同+支付 |

## 5. 资金三分账

```
缴费 10000 → 预收账户(ESCROW) 10000
课消 400   → 已课消(RECOGNIZED) +400
可退余额   → 预收 - 已课消 - 不可退费用 = 9600
```

## 6. 退费流程

```mermaid
flowchart TD
    A[申请退费] --> B[规则引擎计算]
    B --> C[提交审批 Flowable]
    C -->|通过| D[退款+更新账户]
    D --> E[学籍退学]
    E --> F[refund.approved]
```

## 7. 状态机

**线索:** NEW → ASSIGNED → FOLLOWING → CONVERTED | INVALID | MERGED

**学籍:** ENROLLED → STUDYING → SUSPENDED → COMPLETED | DROPPED | REFUNDED

**订单:** PENDING → PAID → PARTIAL_REFUNDED → FULL_REFUNDED

## 8. BI 核心指标

| 指标 | 口径 |
|------|------|
| CAC | 渠道成本/新增线索 |
| 线索转化率 | 成交/线索 |
| 完课率 | 完课/在读 |
| 退费率 | 退费/报名 |
| 就业率 | 已就业/结业(合规口径+免责) |

## 9. 验证方式

- 事件清单覆盖主链路无断点
- 状态机与 ER 实体对应
- 业务方确认漏斗与退费规则可配置
