# 第十阶段验证指南 — 测试体系（覆盖率 ≥70%）

## 目标

- 后端单元测试 + Testcontainers 集成测试
- JaCoCo 聚合覆盖率门禁 **≥ 70%**（排除 DTO/Entity/Mapper/Controller）
- 合规测试用例 TC-COMP-001 ~ TC-COMP-006
- 前端 Vitest 单元测试 + CI 流水线

## 1. 后端测试执行

```bash
# 全量测试 + 覆盖率检查
mvn clean verify

# 仅运行单元测试（跳过 Docker 集成测试时）
mvn clean test -pl '!platform-bootstrap'
```

JaCoCo 聚合报告：`coverage-report/target/site/jacoco-aggregate/index.html`

## 2. 覆盖率门禁

父 POM 配置 `jacoco.minimum.coverage=0.70`，`mvn verify` 在聚合报告阶段校验行覆盖率。

排除项（不计入覆盖率）：
- `*Application`、`*AutoConfiguration`
- `dto`、`entity`、`mapper`、`enums`
- `interfaces/controller`

## 3. 合规测试用例（COMPLIANCE.md §8）

| 用例 | 描述 | 测试类 |
|------|------|--------|
| TC-COMP-001 | 跟进含「保证就业」被拒绝 | `ComplianceIntegrationTests` + `FollowApplicationServiceTest` |
| TC-COMP-002 | 课消 2 课时后阶段退费 | `RefundCalculationEngineTest.calculate_twoLessonsConsumed_stageRefund` |
| TC-COMP-003 | 冷静期全额退款 | `RefundCalculationEngineTest.calculate_coolingOffFullRefund` |
| TC-COMP-004 | 参数更新写审计日志 | `ComplianceIntegrationTests.tcComp004_configUpdateShouldCreateAuditLog` |
| TC-COMP-005 | 就业统计含免责声明 | `EmploymentStatisticsCalculatorTest` |
| TC-COMP-006 | 重复课消幂等确认收入 | `RevenueApplicationServiceTest.recognizeRevenue_idempotent` |

集成测试依赖 Docker（Testcontainers PostgreSQL），无 Docker 时自动跳过。

## 4. 测试分层

| 层级 | 位置 | 说明 |
|------|------|------|
| 单元测试 | 各模块 `src/test/java` | Mockito 隔离依赖 |
| 集成测试 | `platform-bootstrap/src/test` | `@SpringBootTest` + Testcontainers |
| 前端单测 | `web-ui/src/**/*.spec.ts` | Vitest + jsdom |

## 5. 前端测试

```bash
cd web-ui
npm ci
npm run test:unit
npm run build
```

覆盖：`utils/permission`、`stores/auth` 等核心逻辑。

## 6. CI 流水线

`.github/workflows/ci.yml`：
- **backend-test**：`mvn clean verify`，上传 JaCoCo 报告
- **frontend-test**：`npm run test:unit` + `npm run build`

## 7. 新增测试模块清单

| 模块 | 新增测试 |
|------|----------|
| admin-service | Config/Dict/Tenant/Compliance/AuditLog ApplicationService |
| platform-auth | Auth/Dept/Org ApplicationService |
| crm-service | Follow/LeadRecycle/LeadDomain ApplicationService |
| finance-service | Refund/Escrow/Payment ApplicationService |
| career-service | JobComplianceService |
| lms-service | CourseApplicationService |
| bi-service | MetricApplicationService, BiEventListener |
| notification-service | Notification/Todo ApplicationService |
| platform-common | GlobalExceptionHandler, PageResult, TenantContext |
| platform-bootstrap | ComplianceIntegrationTests |
| web-ui | permission.spec.ts, auth.spec.ts |

## 8. 验证清单

- [ ] `mvn clean verify` BUILD SUCCESS
- [ ] JaCoCo 行覆盖率 ≥ 70%
- [ ] 合规 6 项用例均有对应测试
- [ ] `npm run test:unit` 通过
- [ ] GitHub Actions CI 绿灯
