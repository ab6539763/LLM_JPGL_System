# 技术选型说明（第一阶段）

## 1. 技术栈总览

| 层级 | 技术 | 版本 | 选型理由 |
|------|------|------|---------|
| 语言 | JDK | 21 | 虚拟线程提升 I/O 并发；LTS |
| 框架 | Spring Boot | 3.3.x | 生态成熟、原生支持虚拟线程 |
| 云原生 | Spring Cloud | 2023.0.x | Gateway 可独立部署，预留服务发现 |
| 构建 | Maven | 3.9+ | 国内团队熟悉度高，多模块 Monorepo |
| 数据库 | PostgreSQL | 16 | JSONB、Schema 隔离、事务可靠 |
| 缓存 | Redis | 7 | 会话、限流、幂等、热点缓存 |
| 消息 | RabbitMQ | 3.12+ | 可靠投递、延迟队列、管理界面 |
| ORM | MyBatis-Plus | 3.5.x | 多租户插件、灵活 SQL、国内文档丰富 |
| 迁移 | Flyway | 10.x | 版本化 SQL、CI 友好 |
| 安全 | Spring Security 6 + JWT | — | RBAC + 无状态 API |
| 文档 | SpringDoc OpenAPI 3 | 2.6 | Swagger UI 自动生成 |
| 工作流 | Flowable | 7.1 | 退费/优惠/合同审批 BPMN |
| 弹性 | Resilience4j | 2.2 | 限流熔断，与 Spring Boot 3 兼容 |
| 调度 | Spring Scheduler + XXL-Job | — | 轻量任务内置，分布式调度可选 |
| 搜索 | Elasticsearch | 8.x | 线索/学员全文检索（可选） |
| 可观测 | Micrometer + Prometheus + Grafana | — | 行业标准监控栈 |
| 前端 | Vue3 + TS + Element Plus + Vite | — | 国内生态、组件丰富 |
| 图表 | ECharts | 5.x | 漏斗图、驾驶舱大屏 |
| 测试 | JUnit5 + Mockito + Testcontainers | — | 单测+真实容器集成测 |
| 部署 | Docker Compose / K8s + Helm | — | 开发一键启动，生产弹性伸缩 |
| CI/CD | GitHub Actions | — | 构建→测试→镜像→部署 |

## 2. 模块化单体 vs 微服务（详述）

### 2.1 为何选模块化单体

本项目首期目标是**完整业务闭环 + 合规能力 + 可视化管理平台**，而非超高并发单域服务。教育培训机构典型规模：

- 租户数：1~50 校区
- 日活用户：50~500
- 核心瓶颈：业务流程打通与合规，非极致 QPS

模块化单体优势：

1. **跨域事务简单**：报名成交同时写订单+学员，本地 `@Transactional` 即可
2. **调试效率高**：单进程断点贯穿 CRM→Finance→Student
3. **部署成本低**：1~2 个 Pod 即可运行全平台
4. **模块即边界**：每个 `*-service` 是独立 Maven 模块，未来可拆

### 2.2 保留微服务能力

- `gateway` 独立模块，生产独立 Deployment
- RabbitMQ 事件总线，拆分后无需改造消息契约
- 各模块 package 独立，禁止跨模块 domain 层 import

## 3. JDK 21 虚拟线程

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

适用场景：通知发送、外部 API 调用、报表查询等 I/O 密集任务。

## 4. PostgreSQL Schema 策略

单库多 Schema 按域隔离：

- 便于 Flyway 分模块管理迁移脚本
- 支持跨 Schema 只读视图（BI 宽表）
- 未来可按 Schema 拆库

## 5. MyBatis-Plus 插件链

1. `TenantLineInnerInterceptor` — 多租户
2. `DataPermissionInterceptor` — 数据权限
3. `PaginationInnerInterceptor` — 分页
4. `OptimisticLockerInnerInterceptor` — 乐观锁

## 6. 前端技术选型

| 技术 | 用途 |
|------|------|
| Vue3 Composition API | 逻辑复用、TypeScript 友好 |
| Pinia | 状态管理（用户/租户/权限） |
| Vue Router | 动态路由+权限守卫 |
| Element Plus | 后台管理组件 |
| ECharts | 招生漏斗、驾驶舱 |
| Axios | HTTP 拦截器注入 JWT/租户头 |

## 7. 安全方案

- Access Token 2h + Refresh Token 7d
- 密码 BCrypt 加密
- 敏感接口限流（Redis + Resilience4j）
- CORS 白名单配置
- 生产 HTTPS 强制

## 8. 日志规范

```json
{
  "timestamp": "2026-06-24T10:00:00.000Z",
  "level": "INFO",
  "traceId": "abc123",
  "tenantId": "1001",
  "operatorId": "2001",
  "module": "finance",
  "action": "REFUND_APPROVE",
  "message": "退费审批通过",
  "duration_ms": 45
}
```

## 9. 验证方式

- 评审技术栈与团队技能匹配度
- 确认所有依赖版本在 parent pom 统一管理
- 第二阶段 `mvn dependency:tree` 无冲突
