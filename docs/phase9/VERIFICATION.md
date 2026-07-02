# 第九阶段验证指南 — Vue3 前端管理平台 + 经营驾驶舱

## 架构

```
浏览器 → Vite Dev Server :5173 → API Proxy → Gateway :8080 → Bootstrap :8081
```

开发模式下 Vite 将 `/api` 代理至 Gateway；生产构建产物位于 `web-ui/dist/`。

## 前置条件

```bash
# 1. 启动依赖
docker compose up -d

# 2. 启动后端（两个终端）
mvn spring-boot:run -pl platform-bootstrap -Dspring-boot.run.profiles=dev
mvn spring-boot:run -pl gateway

# 3. 启动前端
cd web-ui && npm install && npm run dev
```

访问 http://localhost:5173 ，使用默认账号登录：`demo` / `admin` / `Admin@123456`

## 1. 构建验证

```bash
cd web-ui
npm run build
# 期望: vue-tsc 无错误，dist/ 目录生成
```

## 2. 登录与权限

| 功能 | 验证方式 |
|------|----------|
| 登录 | 输入租户/用户名/密码，跳转至驾驶舱 |
| Token 持久化 | 刷新页面保持登录状态 |
| 路由守卫 | 未登录访问 `/dashboard` 重定向至 `/login` |
| 菜单权限 | 侧边栏按 `permissions` 动态显示模块 |

## 3. 经营驾驶舱

| 功能 | API | 页面 |
|------|-----|------|
| KPI 总览 | `GET /api/v1/bi/dashboard/overview` | `/dashboard` |
| 指标趋势图 | `GET /api/v1/bi/metrics/{code}/snapshots` | ECharts 折线图 |
| 生成快照 | `POST /api/v1/bi/snapshots/generate` | 「生成今日快照」按钮 |

五大 KPI：CAC、线索转化率、完课率、退费率、就业率。

## 4. 业务模块页面

| 模块 | 路由 | 主要 API |
|------|------|----------|
| CRM 线索 | `/crm/leads` | `GET/POST /api/v1/crm/leads` |
| CRM 商机 | `/crm/opportunities` | `GET /api/v1/crm/opportunities` |
| 学员管理 | `/students` | `GET /api/v1/students` |
| 课程/班级 | `/lms/courses`, `/lms/classes` | `GET /api/v1/lms/*` |
| 资金/退费/收入 | `/finance/*` | `GET /api/v1/finance/*` |
| 就业服务 | `/career/*` | `GET /api/v1/career/*` |
| 指标/事件 | `/bi/metrics`, `/bi/events` | `GET /api/v1/bi/*` |
| 系统管理 | `/admin/*` | `GET/PUT /api/v1/admin/*` |
| 通知中心 | `/notifications/*` | `GET/PUT /api/v1/notifications/*` |

## 5. 技术栈

- Vue 3.5 + TypeScript + Vite 6
- Element Plus（中文 locale）
- Pinia（认证状态）
- Vue Router（路由 + 权限守卫）
- Axios（统一 `Result<T>` 封装）
- ECharts 5（驾驶舱与指标图表）
- Sass

## 6. 目录结构

```
web-ui/src/
├── api/          # 按领域划分的 API 模块
├── components/   # PageHeader、StatCard 等通用组件
├── layouts/      # MainLayout（侧边栏 + 顶栏）
├── router/       # 路由定义与菜单配置
├── stores/       # Pinia auth store
├── types/        # TypeScript 类型
├── utils/        # Token 与权限工具
└── views/        # 各业务页面
```

## 7. 联调检查清单

- [ ] 登录成功并获取 JWT
- [ ] 驾驶舱 KPI 卡片展示（需先生成快照）
- [ ] CRM 线索列表加载
- [ ] 学员列表加载
- [ ] 系统参数字典可查询
- [ ] 退出登录清除 Token
