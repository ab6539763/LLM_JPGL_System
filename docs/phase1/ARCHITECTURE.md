# 大模型技能培训平台 — 整体架构设计（第一阶段）

> 文档版本：v1.0.0 | 更新日期：2026-06-24

## 1. 架构愿景

本平台面向**大模型技能培训私营机构**，覆盖「线索获取 → 销售转化 → 报名成交 → 学员管理 → 教学交付 → 财务合规 → 就业服务 → 数据决策」完整闭环，内置教育培训监管合规能力。

### 1.1 核心设计原则

| 原则 | 说明 |
|------|------|
| DDD | 按业务域划分 Maven 模块，四层架构：interfaces / application / domain / infrastructure |
| 模块化单体 | 单进程部署，模块边界清晰，支持未来拆分微服务 |
| 事件驱动 | 跨域协作通过 RabbitMQ 领域事件 |
| 合规即产品 | 预付费分账、退费引擎、敏感词拦截、审计留痕为一级能力 |
| 多租户贯穿 | tenant_id + 校区数据权限全链路隔离 |
| 可观测性 | Micrometer + Prometheus + 结构化 JSON 日志 |

## 2. 架构选型：模块化单体 vs 微服务

### 2.1 决策结论

**采用「模块化单体 + 可选独立网关」架构。**

```
web-ui (Vue3)
    │ HTTPS
gateway (Spring Cloud Gateway)
    │
platform-bootstrap（模块化单体）
├── platform-common / platform-auth
├── crm / student / lms / finance / career / bi / notification / admin
    │
PostgreSQL · Redis · RabbitMQ · Elasticsearch(可选)
```

### 2.2 选型理由

| 维度 | 模块化单体 ✅ | 微服务 |
|------|-------------|--------|
| 团队规模 | 5~20 人敏捷团队 | 需独立运维 |
| 交付速度 | 单构建单部署 | 多服务联调成本高 |
| 事务一致性 | 本地事务 | 需 Saga/TCC |
| 合规审计 | 统一审计切面 | 分布式追踪要求高 |
| 演进 | 模块即微服务边界 | 初期过度设计 |

### 2.3 微服务演进触发条件

1. 单模块 QPS > 5000 且无法水平扩展单体
2. 团队按域拆分且发布节奏冲突
3. 某域需独立 SLA
4. 监管要求财务域物理隔离

## 3. 系统分层

```
展现层: web-ui · 驾驶舱大屏 · OpenAPI
接入层: gateway — JWT · 租户 · 限流 · 路由
接口层: REST Controller · DTO · 校验
应用层: 应用服务 · 事务编排 · 事件发布
领域层: 聚合根 · 实体 · 领域服务 · 领域事件
基础设施: MyBatis-Plus · RabbitMQ · Redis · Flowable
横切: platform-common — 多租户 · 审计 · Result<T>
```

## 4. 领域地图

```
营销域(CRM) ──order.paid──▶ 学员域(Student) ──分班──▶ 教务域(LMS)
     │                           │                      │ lesson.consumed
     ▼                           │                      ▼
财务域(Finance) ◀───────────────┘                 财务收入确认
     │                                                  │
     └──────────────────▶ 数据域(BI) ◀── 就业域(Career)
                              ▲
                        通知域(Notification)
```

## 5. 模块依赖规则

- `platform-common` 不依赖业务模块
- 业务模块禁止互相依赖（crm 不 import finance）
- 跨域仅通过 RabbitMQ 事件或 bootstrap 编排

## 6. 核心领域事件

| 事件 | 发布者 | 消费者 |
|------|--------|--------|
| order.paid | finance/crm | student, bi, notification |
| student.created | student | lms, bi |
| lesson.consumed | lms | finance, bi |
| revenue.recognized | finance | bi |
| refund.approved | finance | student, lms |
| course.completed | lms | career, bi |
| employment.recorded | career | bi |

## 7. 多租户

请求头 `X-Tenant-Id` → TenantContextFilter → MyBatis TenantLineHandler → DataScopeInterceptor

默认共享 Schema + tenant_id 行级隔离；大客户可选独立 Schema。

## 8. 部署

- 开发: Docker Compose（postgres + redis + rabbitmq + bootstrap + gateway + web-ui）
- 生产: K8s + Helm + 外部 RDS/Redis/MQ

## 9. API 规范

- 路径: `/api/v1/{domain}/...`
- 返回: `Result<T>{ code, message, data, traceId, timestamp }`
- 文档: SpringDoc `/swagger-ui.html`

## 10. 非功能性指标

| 指标 | 目标 |
|------|------|
| API P99 | < 500ms |
| 可用性 | 99.9% |
| 单测覆盖率 | ≥ 70% |
| 审计保留 | ≥ 3 年 |
