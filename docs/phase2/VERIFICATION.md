# 第二阶段验证清单

## 1. 编译

```bash
mvn clean compile -q
```

## 2. 单元测试

```bash
mvn test -pl platform-common,platform-bootstrap -am
```

## 3. 启动依赖（Docker Compose）

```bash
docker compose up -d
docker compose ps   # 全部 healthy
```

## 4. 启动应用

```bash
mvn spring-boot:run -pl platform-bootstrap -Dspring-boot.run.profiles=dev
```

## 5. 冒烟测试

```bash
# 登录
curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"tenantCode":"demo","username":"admin","password":"Admin@123456"}' | jq .

# 健康检查
curl -s http://localhost:8081/actuator/health | jq .

# Swagger UI
open http://localhost:8081/swagger-ui.html
```

## 6. 默认账号

| 字段 | 值 |
|------|-----|
| 租户编码 | demo |
| 用户名 | admin |
| 密码 | Admin@123456 |

## 7. 本阶段交付范围

- [x] Result<T> 统一返回体
- [x] 全局异常处理
- [x] 多租户 TenantContext + MyBatis 租户插件
- [x] 数据权限 DataScope 上下文
- [x] @Audited 操作审计切面
- [x] JWT + Spring Security 6 + RBAC
- [x] 用户/角色/部门/校区 API
- [x] Flyway V1~V4 迁移 + 种子数据
- [x] PlatformApplication 可启动
- [x] Testcontainers 集成测试
