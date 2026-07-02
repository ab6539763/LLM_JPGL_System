# 第一阶段验证清单

## 1. 结构验证

```bash
# Maven 多模块解析
mvn validate

# 模块数量（根 pom + 12 子模块）
find . -name 'pom.xml' | wc -l

# DDD 四层目录
find . -path '*/src/main/java/*/interfaces' -type d | wc -l  # 应为 12
```

## 2. 文档完整性

- [x] ARCHITECTURE.md — 架构设计与选型
- [x] BUSINESS_FLOW.md — 全生命周期流程
- [x] DATABASE_ER.md — 数据库 ER（10 个 Schema）
- [x] TECH_STACK.md — 技术选型
- [x] COMPLIANCE.md — 合规方案（5 项红线）
- [x] PROJECT_STRUCTURE.md — 目录说明

## 3. 设计一致性检查

| 检查项 | 状态 |
|--------|------|
| 领域事件覆盖主链路 | order.paid → student.created → lesson.consumed → revenue.recognized |
| ER 表与业务流程对应 | 线索/学员/课消/分账/退费/审计 |
| 合规表设计齐全 | compliance_rule, audit_log, escrow_account |
| 模块依赖无环 | common ← auth ← *-service ← bootstrap |

## 4. 下一阶段入口

第二阶段将实现：
- platform-common：Result<T>、异常、多租户、审计
- platform-auth：JWT + RBAC
- Flyway V1~V3 迁移脚本
- PlatformApplication 可启动
