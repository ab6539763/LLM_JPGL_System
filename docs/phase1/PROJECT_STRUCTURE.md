# 项目目录结构说明（第一阶段）

```
ai-training-platform/                          # Monorepo 根目录
├── pom.xml                                    # 父 POM，统一依赖版本管理
├── README.md                                  # 项目说明
├── .gitignore
│
├── docs/                                      # 设计文档
│   ├── phase1/
│   │   ├── ARCHITECTURE.md                    # 整体架构设计
│   │   ├── BUSINESS_FLOW.md                   # 全生命周期业务流程
│   │   ├── DATABASE_ER.md                     # 数据库 ER 设计
│   │   ├── TECH_STACK.md                      # 技术选型说明
│   │   ├── COMPLIANCE.md                      # 合规设计方案
│   │   └── PROJECT_STRUCTURE.md               # 本文件
│   └── diagrams/                              # 架构图源文件
│
├── platform-common/                           # 通用基础设施模块
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/aitrain/platform/common/
│       │   ├── interfaces/                    # 全局异常处理、过滤器
│       │   ├── application/                   # 通用应用服务
│       │   ├── domain/                        # 通用领域对象、事件基类
│       │   └── infrastructure/                # 多租户、审计、Redis、MQ 配置
│       └── test/java/
│
├── platform-auth/                             # 认证授权模块
│   ├── pom.xml
│   └── src/main/java/com/aitrain/platform/auth/
│       ├── interfaces/                        # 登录、用户、角色 API
│       ├── application/                       # AuthApplicationService
│       ├── domain/                            # User, Role, Permission 聚合
│       └── infrastructure/                    # JWT、Security 配置、仓储
│
├── crm-service/                               # CRM/SCRM 模块
│   └── src/main/java/com/aitrain/platform/crm/
│       ├── interfaces/                        # 线索、商机、报名 API
│       ├── application/                       # LeadAppService, OrderAppService
│       ├── domain/                            # Lead, Opportunity, EnrollmentOrder
│       └── infrastructure/                    # 仓储、事件发布、渠道对接
│
├── student-service/                           # 学员服务模块
│   └── src/main/java/com/aitrain/platform/student/
│       ├── interfaces/
│       ├── application/
│       ├── domain/                            # Student, ClassEnrollment
│       └── infrastructure/
│
├── lms-service/                               # 教务/LMS 模块
│   └── src/main/java/com/aitrain/platform/lms/
│       ├── interfaces/
│       ├── application/
│       ├── domain/                            # Course, Schedule, LessonConsumption
│       └── infrastructure/
│
├── finance-service/                           # 财务合规模块
│   └── src/main/java/com/aitrain/platform/finance/
│       ├── interfaces/
│       ├── application/
│       ├── domain/                            # EscrowAccount, RefundPolicy
│       └── infrastructure/                    # Flowable 退费流程、合规引擎
│
├── career-service/                            # 就业服务模块
│   └── src/main/java/com/aitrain/platform/career/
│       ├── interfaces/
│       ├── application/
│       ├── domain/
│       └── infrastructure/
│
├── bi-service/                                # 数据分析模块
│   └── src/main/java/com/aitrain/platform/bi/
│       ├── interfaces/
│       ├── application/
│       ├── domain/
│       └── infrastructure/
│
├── notification-service/                      # 通知服务模块
│   └── src/main/java/com/aitrain/platform/notification/
│       ├── interfaces/
│       ├── application/
│       ├── domain/
│       └── infrastructure/
│
├── admin-service/                             # 系统管理模块
│   └── src/main/java/com/aitrain/platform/admin/
│       ├── interfaces/
│       ├── application/
│       ├── domain/
│       └── infrastructure/
│
├── gateway/                                   # API 网关（可独立部署）
│   └── src/main/java/com/aitrain/platform/gateway/
│       ├── interfaces/                        # 路由配置入口
│       ├── application/
│       ├── domain/
│       └── infrastructure/                    # 鉴权过滤器、限流
│
├── platform-bootstrap/                          # 模块化单体启动入口
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/aitrain/platform/
│       │   │   └── PlatformApplication.java   # Spring Boot 主类（第二阶段）
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── application-dev.yml
│       │       ├── application-prod.yml
│       │       ├── logback-spring.xml
│       │       └── db/migration/              # Flyway SQL 脚本
│       └── test/java/                         # 集成测试、E2E 测试
│
├── web-ui/                                    # Vue3 前端管理平台
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── index.html
│   ├── public/
│   └── src/
│       ├── api/                               # API 请求封装
│       ├── assets/                            # 静态资源
│       ├── components/                        # 通用组件
│       ├── layouts/                           # 布局（侧边栏、顶栏）
│       ├── router/                            # 路由+权限守卫
│       ├── stores/                            # Pinia 状态
│       ├── types/                             # TypeScript 类型
│       ├── utils/                             # 工具函数
│       └── views/                             # 页面视图
│           ├── dashboard/                     # 经营驾驶舱大屏
│           ├── crm/                           # CRM 工作台
│           ├── lms/                           # 教务中心
│           ├── finance/                       # 财务中心
│           ├── career/                        # 就业中心
│           ├── bi/                            # 数据分析
│           └── admin/                         # 系统管理
│
└── deploy/                                    # 部署配置（第十一阶段）
    ├── docker/
    │   ├── docker-compose.yml
    │   ├── Dockerfile.bootstrap
    │   ├── Dockerfile.gateway
    │   └── Dockerfile.web-ui
    ├── helm/
    │   └── ai-training-platform/
    │       ├── Chart.yaml
    │       ├── values.yaml
    │       └── templates/
    └── github-actions/
        └── ci-cd.yml
```

## DDD 分层职责

| 层 | 包名 | 职责 | 示例类 |
|----|------|------|--------|
| interfaces | `*.interfaces` | REST API、DTO、参数校验 | `LeadController`, `CreateLeadRequest` |
| application | `*.application` | 用例编排、事务边界、事件发布 | `LeadApplicationService` |
| domain | `*.domain` | 聚合根、实体、值对象、领域服务 | `Lead`, `RefundCalculator` |
| infrastructure | `*.infrastructure` | 仓储实现、MQ、外部服务 | `LeadRepositoryImpl` |

## 模块间通信规则

1. **禁止**业务模块 domain 层互相 import
2. **允许**所有模块依赖 `platform-common`
3. **允许**业务模块依赖 `platform-auth`（获取当前用户上下文）
4. **跨域协作**必须通过 RabbitMQ 领域事件
5. `platform-bootstrap` 负责组件扫描与自动配置

## 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 表名 | schema.小写下划线 | `crm.lead` |
| 实体类 | 大驼峰 | `Lead` |
| 请求 DTO | 动词+Request | `CreateLeadRequest` |
| 响应 DTO | 名词+Response/VO | `LeadDetailVO` |
| 应用服务 | XxxApplicationService | `LeadApplicationService` |
| 领域服务 | XxxDomainService | `RefundCalculatorDomainService` |
| 事件 | 过去式 | `OrderPaidEvent` |
| API 路径 | /api/v1/{domain}/{resource} | `/api/v1/crm/leads` |
