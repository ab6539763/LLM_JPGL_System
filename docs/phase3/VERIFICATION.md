# 第三阶段验证清单

## 1. 编译与测试

```bash
mvn clean test -pl platform-common,platform-auth,crm-service,platform-bootstrap -am
```

## 2. 启动应用

```bash
docker compose up -d   # 或本地 PostgreSQL
mvn install -DskipTests
mvn spring-boot:run -pl platform-bootstrap -Dspring-boot.run.profiles=dev
```

## 3. CRM 全流程冒烟

```bash
# 登录获取 Token
TOKEN=$(curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"tenantCode":"demo","username":"admin","password":"Admin@123456"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

# 1. 创建线索
curl -s -X POST http://localhost:8081/api/v1/crm/leads \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"name":"张三","mobile":"13900001111","channelId":10001,"assignToMe":true}'

# 2. 跟进
curl -s -X POST http://localhost:8081/api/v1/crm/leads/follow \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"leadId":<线索ID>,"followType":"CALL","content":"首次电话沟通，意向强烈"}'

# 3. 转化商机
curl -s -X POST http://localhost:8081/api/v1/crm/leads/convert \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"leadId":<线索ID>,"courseName":"大模型应用开发","expectedAmount":19800}'

# 4. 创建报名单
curl -s -X POST http://localhost:8081/api/v1/crm/orders \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"opportunityId":<商机ID>,"originalPrice":19800,"discountAmount":0}'

# 5. 确认成交（发布 order.paid 事件）
curl -s -X POST http://localhost:8081/api/v1/crm/orders/<订单ID>/pay \
  -H "Authorization: Bearer $TOKEN"
```

## 4. 合规测试

跟进内容包含「保证就业」应返回 `code: 2001`。

## 5. 领域事件

日志中应出现：
- `lead.created`
- `lead.assigned`
- `lead.converted`
- `order.paid`

## 6. 本阶段交付范围

- [x] CRM 表结构 Flyway V5/V6
- [x] 线索 CRUD、公海私海、防撞单
- [x] 跟进记录 + 敏感词合规拦截
- [x] 商机漏斗阶段
- [x] 报名单 + 确认成交
- [x] SCRM 触点
- [x] 领域事件发布
- [x] SLA 公海回收定时任务
