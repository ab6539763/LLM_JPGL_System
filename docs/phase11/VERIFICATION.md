# 第十一阶段验证指南 — 部署（Docker Compose + Helm）

## 目标

- 一键 Docker Compose 全栈部署（PostgreSQL + Redis + RabbitMQ + bootstrap + gateway + web-ui）
- 多阶段 Dockerfile 构建可发布镜像
- Helm Chart 支持 Kubernetes 生产部署
- CI/CD 流水线构建镜像

## 架构

```
浏览器 → web-ui (nginx :80) → /api → gateway (:8080) → bootstrap (:8081)
                                              ↓
                                    PostgreSQL / Redis / RabbitMQ
```

## 1. Docker Compose 全栈部署

### 前置条件

- Docker 20.10+
- Docker Compose v2
- 可用内存 ≥ 4GB（Maven 构建 bootstrap 镜像）

### 启动

```bash
# 可选：复制环境变量模板
cp .env.example .env

# 构建并启动全栈（首次构建约 5–10 分钟）
docker compose -f deploy/docker/docker-compose.yml up -d --build

# 查看状态（全部 healthy 后可用）
docker compose -f deploy/docker/docker-compose.yml ps
```

### 验证

| 检查项 | 命令 / 地址 | 期望 |
|--------|-------------|------|
| 前端页面 | http://localhost:8088 | 显示登录页 |
| 登录 API | 见下方 curl | 返回 `accessToken` |
| Gateway 健康 | http://localhost:8080/actuator/health | `{"status":"UP"}` |
| Flyway 迁移 | bootstrap 日志 | 无 migration 错误 |

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"tenantCode":"demo","username":"admin","password":"Admin@123456"}' | jq .
```

默认账号：`demo` / `admin` / `Admin@123456`

### 停止与清理

```bash
docker compose -f deploy/docker/docker-compose.yml down
docker compose -f deploy/docker/docker-compose.yml down -v   # 含数据卷
```

## 2. 单独构建镜像

```bash
# 在项目根目录执行
docker build -f deploy/docker/Dockerfile.bootstrap -t ai-training-platform/bootstrap:latest .
docker build -f deploy/docker/Dockerfile.gateway -t ai-training-platform/gateway:latest .
docker build -f deploy/docker/Dockerfile.web-ui -t ai-training-platform/web-ui:latest .
```

## 3. Helm 部署（Kubernetes）

### 前置条件

- kubectl 已配置集群上下文
- Helm 3.x
- 集群内已有 PostgreSQL、Redis、RabbitMQ（或修改 values 指向托管服务）

### 安装

```bash
# 渲染模板检查
helm template atp deploy/helm/ai-training-platform

# 安装（需先构建并推送镜像，或设置 image.registry）
helm upgrade --install atp deploy/helm/ai-training-platform \
  --set jwt.secret="your-production-jwt-secret" \
  --set database.host=postgres.example.com \
  --set cache.host=redis.example.com \
  --set messageQueue.host=rabbitmq.example.com \
  --set ingress.host=atp.example.com

kubectl get pods -l app.kubernetes.io/instance=atp
```

### 本地集群快速验证（无 Ingress）

```bash
helm upgrade --install atp deploy/helm/ai-training-platform \
  --set ingress.enabled=false

kubectl port-forward svc/atp-webui 8088:80
# 浏览器访问 http://localhost:8088
```

## 4. 生产配置要点

| 配置项 | 开发默认值 | 生产要求 |
|--------|-----------|----------|
| `JWT_SECRET` | 固定字符串 | 随机 32+ 字符，存 K8s Secret |
| `DB_PASSWORD` | postgres | 托管 RDS 强密码 |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:8088` | 实际前端域名 |
| Spring Profile | `prod` | 启用 Redis/RabbitMQ 健康检查 |

`application-prod.yml` 已配置：
- bootstrap：INFO 日志、Redis/Rabbit 健康探针
- gateway：`PLATFORM_BACKEND_URI` 指向 bootstrap Service

## 5. CI/CD

| 工作流 | 路径 | 说明 |
|--------|------|------|
| CI（测试） | `.github/workflows/ci.yml` | PR/push 运行 mvn verify + Vitest |
| CI/CD（镜像） | `deploy/github-actions/ci-cd.yml` | 参考模板，可复制至 `.github/workflows/` |

启用镜像推送：配置 `REGISTRY_URL`、`REGISTRY_USERNAME`、`REGISTRY_PASSWORD` Secrets。

## 6. 与开发模式对比

| 方式 | 适用场景 | 命令 |
|------|----------|------|
| 开发模式 | 本地调试 | `docker compose up -d`（仅基础设施）+ `mvn spring-boot:run` |
| Compose 全栈 | 集成验证、演示 | `docker compose -f deploy/docker/docker-compose.yml up -d --build` |
| Helm/K8s | 生产部署 | `helm upgrade --install ...` |

## 7. 故障排查

| 现象 | 排查 |
|------|------|
| bootstrap 启动失败 | `docker compose logs bootstrap`，检查 DB 连接与 Flyway |
| 登录 502 | gateway 未就绪或 `PLATFORM_BACKEND_URI` 错误 |
| 前端 /api 404 | web-ui `GATEWAY_UPSTREAM` 未指向 gateway Service |
| K8s Pod CrashLoop | `kubectl describe pod` + `kubectl logs` |
