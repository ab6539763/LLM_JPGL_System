# 大模型技能培训平台（AI Training Platform）

面向大模型（AI）技能培训私营机构的**全生命周期综合管理平台**，覆盖线索获取、销售转化、报名成交、学员管理、教学交付、财务合规、就业服务与数据决策完整闭环。

## 技术栈

- **后端**：JDK 21、Spring Boot 3.3、模块化单体、PostgreSQL、Redis、RabbitMQ、MyBatis-Plus、Flowable
- **前端**：Vue3、TypeScript、Element Plus、ECharts
- **部署**：Docker Compose（开发）、Kubernetes + Helm（生产）

## 项目结构

```
├── platform-common      # 通用基础设施
├── platform-auth        # 认证授权
├── crm-service          # CRM/SCRM
├── student-service      # 学员管理
├── lms-service          # 教务/LMS
├── finance-service      # 财务合规
├── career-service       # 就业服务
├── bi-service           # 数据看板
├── notification-service # 通知服务
├── admin-service        # 系统管理
├── gateway              # API 网关
├── platform-bootstrap   # 应用启动入口
└── web-ui               # 前端管理平台
```

## 架构决策

采用 **模块化单体（Modular Monolith）** 架构：单进程部署降低复杂度，Maven 模块保持清晰领域边界，通过 RabbitMQ 领域事件解耦，支持未来按需拆分为微服务。

## 文档

| 文档 | 路径 |
|------|------|
| 整体架构设计 | [docs/phase1/ARCHITECTURE.md](docs/phase1/ARCHITECTURE.md) |
| 业务流程 | [docs/phase1/BUSINESS_FLOW.md](docs/phase1/BUSINESS_FLOW.md) |
| 数据库 ER | [docs/phase1/DATABASE_ER.md](docs/phase1/DATABASE_ER.md) |
| 技术选型 | [docs/phase1/TECH_STACK.md](docs/phase1/TECH_STACK.md) |
| 合规设计 | [docs/phase1/COMPLIANCE.md](docs/phase1/COMPLIANCE.md) |
| 目录结构 | [docs/phase1/PROJECT_STRUCTURE.md](docs/phase1/PROJECT_STRUCTURE.md) |
| 第四阶段验证 | [docs/phase4/VERIFICATION.md](docs/phase4/VERIFICATION.md) |
| 第五阶段验证 | [docs/phase5/VERIFICATION.md](docs/phase5/VERIFICATION.md) |
| 第六阶段验证 | [docs/phase6/VERIFICATION.md](docs/phase6/VERIFICATION.md) |
| 第七阶段验证 | [docs/phase7/VERIFICATION.md](docs/phase7/VERIFICATION.md) |
| 第八阶段验证 | [docs/phase8/VERIFICATION.md](docs/phase8/VERIFICATION.md) |
| 第九阶段验证 | [docs/phase9/VERIFICATION.md](docs/phase9/VERIFICATION.md) |
| 第十阶段验证 | [docs/phase10/VERIFICATION.md](docs/phase10/VERIFICATION.md) |
| 第十一阶段验证 | [docs/phase11/VERIFICATION.md](docs/phase11/VERIFICATION.md) |

## 交付阶段

| 阶段 | 状态 | 内容 |
|------|------|------|
| 第一阶段 | ✅ 完成 | 架构设计、ER、目录结构 |
| 第二阶段 | ✅ 完成 | 基础框架（common、auth、Flyway、可启动） |
| 第三阶段 | ✅ 完成 | CRM/SCRM（线索→商机→成交 + 事件） |
| 第四阶段 | ✅ 完成 | 学员服务 + LMS 教务（排课、考勤课消、作业测评） |
| 第五阶段 | ✅ 完成 | 财务合规（资金分账、课消收入确认、退费引擎） |
| 第六阶段 | ✅ 完成 | 就业服务 + 通知 + 领域事件闭环 |
| 第七阶段 | ✅ 完成 | BI 数据看板（事件事实表 + KPI 快照） |
| 第八阶段 | ✅ 完成 | Admin 系统管理 + API Gateway |
| 第九阶段 | ✅ 完成 | Vue3 前端管理平台 + 经营驾驶舱 |
| 第十阶段 | ✅ 完成 | 测试体系（JaCoCo ≥70%、合规用例、CI、Vitest） |
| 第十一阶段 | ✅ 完成 | 部署（Docker Compose 全栈、Helm Chart、CI/CD） |

## 快速启动

```bash
# 1. 启动依赖（或使用本地 PostgreSQL + Redis）
docker compose up -d

# 2. 编译安装
mvn clean install -DskipTests

# 3. 启动后端（两个终端）
mvn spring-boot:run -pl platform-bootstrap -Dspring-boot.run.profiles=dev   # :8081
mvn spring-boot:run -pl gateway                                              # :8080

# 4. 启动前端（另开终端）
cd web-ui && npm install && npm run dev   # http://localhost:5173

# 5. API 登录测试（curl）
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"tenantCode":"demo","username":"admin","password":"Admin@123456"}'
```

默认账号：`demo` / `admin` / `Admin@123456`

- 前端管理平台：http://localhost:5173
- API 文档：http://localhost:8081/swagger-ui.html

前端开发服务器将 `/api` 代理至 Gateway `http://localhost:8080`。

## 测试（第十阶段）

```bash
# 后端：单元测试 + JaCoCo 覆盖率门禁（application/domain ≥ 70%）
mvn clean verify

# 聚合报告：coverage-report/target/site/jacoco-aggregate/index.html

# 前端
cd web-ui && npm ci && npm run test:unit && npm run build
```

CI 流水线见 `.github/workflows/ci.yml`（后端 `mvn verify` + 前端 Vitest/build）。

## 部署（第十一阶段）

### 一键全栈（推荐演示/集成验证）

```bash
cp .env.example .env   # 可选
docker compose -f deploy/docker/docker-compose.yml up -d --build
# 访问 http://localhost:8088
```

### 开发模式（仅基础设施）

```bash
docker compose up -d   # PostgreSQL + Redis + RabbitMQ
mvn spring-boot:run -pl platform-bootstrap -Dspring-boot.run.profiles=dev
mvn spring-boot:run -pl gateway
cd web-ui && npm run dev
```

### Kubernetes（Helm）

```bash
helm upgrade --install atp deploy/helm/ai-training-platform \
  --set jwt.secret="your-secret" \
  --set database.host=<postgres-host>
```

详见 [docs/phase11/VERIFICATION.md](docs/phase11/VERIFICATION.md)。

## 本阶段验证方式（第一阶段）

```bash
# 1. 验证 Maven 多模块结构可解析
mvn -q validate

# 2. 验证目录完整性
find . -name 'pom.xml' | wc -l   # 应输出 13（根 + 12 模块）

# 3. 审阅设计文档
ls docs/phase1/
```

## 许可证

私有项目，未经授权禁止使用。
