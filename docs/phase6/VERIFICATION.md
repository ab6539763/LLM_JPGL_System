# 第六阶段验证指南 — 就业服务 + 通知 + 事件闭环

## 前置条件

```bash
docker compose up -d
mvn clean package -DskipTests -pl platform-bootstrap -am
java -jar platform-bootstrap/target/platform-bootstrap-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

## 1. 登录

```bash
TOKEN=$(curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"tenantCode":"demo","username":"admin","password":"Admin@123456"}' \
  | jq -r '.data.accessToken')
```

## 2. 完整事件闭环

```
CRM 成交 → order.paid → 资金账户 + 站内信
         → student.created → 建档通知
学员分班 → class.assigned → 分班通知
线索分配 → lead.assigned → 跟进待办
考勤课消 → lesson.consumed → 收入确认
全部课消 → course.completed → 结业 + 就业入口通知
投递岗位 → 就业服务 API
核实就业 → employment.recorded → 就业通知
退费申请 → refund.applied → 审批待办
退费审批 → refund.approved → 退费通知 + 学籍 REFUNDED
```

## 3. 就业服务 API

```bash
# 岗位列表（种子数据含大模型应用工程师）
curl -s "http://localhost:8081/api/v1/career/jobs" \
  -H "Authorization: Bearer $TOKEN" | jq

# 投递岗位（需学员已结业 COMPLETED）
curl -s -X POST http://localhost:8081/api/v1/career/applications \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"jobId":40101}' | jq

# 就业登记
curl -s -X POST http://localhost:8081/api/v1/career/employment-records \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"companyName":"智云科技","position":"大模型工程师","employedAt":"2026-08-01"}' | jq

# 核实就业（发布 employment.recorded）
curl -s -X POST http://localhost:8081/api/v1/career/employment-records/1/verify \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"verificationMethod":"劳动合同"}' | jq

# 生成合规就业统计
curl -s -X POST http://localhost:8081/api/v1/career/statistics/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"statPeriod":"2026-Q2"}' | jq
```

## 4. 通知中心 API

```bash
# 消息列表
curl -s "http://localhost:8081/api/v1/notifications/messages?page=1&size=20" \
  -H "Authorization: Bearer $TOKEN" | jq

# 待办列表
curl -s "http://localhost:8081/api/v1/notifications/todos?status=PENDING" \
  -H "Authorization: Bearer $TOKEN" | jq

# 标记已读
curl -s -X PUT http://localhost:8081/api/v1/notifications/messages/1/read \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 5. 单元测试

```bash
mvn test -pl career-service,notification-service,lms-service,student-service -am
```

## 新增领域事件

| 事件 | 发布方 | 消费方 |
|------|--------|--------|
| `course.completed` | lms-service | student（结业）、notification |
| `employment.recorded` | career-service | notification（后续 BI） |
| `refund.applied` | finance-service | notification（审批待办） |
| `lead.assigned` | crm-service | notification（迁至 common） |
