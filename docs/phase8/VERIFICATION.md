# 第八阶段验证指南 — Admin 系统管理 + API Gateway

## 架构

```
客户端 → Gateway :8080 → Bootstrap :8081 → 各业务模块
```

Gateway 负责 JWT 校验与路由转发；Bootstrap 模块化单体承载全部业务 API。

## 前置条件

```bash
docker compose up -d
# 终端 1：启动业务服务
mvn spring-boot:run -pl platform-bootstrap -Dspring-boot.run.profiles=dev
# 终端 2：启动网关
mvn spring-boot:run -pl gateway
```

## 1. 通过网关登录

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"tenantCode":"demo","username":"admin","password":"Admin@123456"}' \
  | jq -r '.data.accessToken')
```

## 2. Admin 系统管理 API（经网关）

```bash
# 当前租户信息
curl -s http://localhost:8080/api/v1/admin/tenant/current \
  -H "Authorization: Bearer $TOKEN" | jq

# 字典列表
curl -s http://localhost:8080/api/v1/admin/dicts \
  -H "Authorization: Bearer $TOKEN" | jq

# 系统参数列表
curl -s http://localhost:8080/api/v1/admin/configs \
  -H "Authorization: Bearer $TOKEN" | jq

# 更新参数（如线索回收天数）
curl -s -X PUT http://localhost:8080/api/v1/admin/configs/lead.recycle.days \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"configValue":"14"}' | jq

# 合规规则列表
curl -s http://localhost:8080/api/v1/admin/compliance-rules \
  -H "Authorization: Bearer $TOKEN" | jq

# 审计日志
curl -s "http://localhost:8080/api/v1/admin/audit-logs?page=1&size=20" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 3. 网关鉴权验证

```bash
# 无 Token 应返回 401
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v1/crm/leads
# 期望: 401

# 有 Token 正常转发
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v1/crm/leads \
  -H "Authorization: Bearer $TOKEN"
# 期望: 200
```

## 4. 模块职责划分

| 模块 | 职责 |
|------|------|
| platform-auth | 登录、用户/角色/部门/校区 |
| admin-service | 字典、系统参数、合规规则配置、审计日志查询 |
| gateway | JWT 校验、路由、CORS（独立进程 :8080） |

## 5. 单元测试

```bash
mvn test -pl admin-service,gateway,platform-bootstrap -am
```
