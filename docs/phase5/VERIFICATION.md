# 第五阶段验证指南 — 财务合规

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

## 2. 完整业务链路

### 2.1 CRM 成交（触发 order.paid → 开立资金账户）

完成线索转化、创建报名单并确认支付后，finance-service 自动：
- 创建 `payment_order`
- 开立 `escrow_account`（预收 = 订单金额）

### 2.2 自动建学员（student.created → 关联资金账户）

学员档案创建后，资金账户自动关联 `student_id`。

### 2.3 分班 + 排课 + 考勤（触发 lesson.consumed → 收入确认）

考勤标记 `PRESENT` 后，finance-service 自动：
- 扣减 `refundable_balance`，增加 `total_recognized`
- 写入 `revenue_record` 和 `escrow_ledger`
- 发布 `revenue.recognized` 事件

## 3. 查询资金账户

```bash
curl -s "http://localhost:8081/api/v1/finance/escrow/accounts/1" \
  -H "Authorization: Bearer $TOKEN" | jq

curl -s "http://localhost:8081/api/v1/finance/escrow/accounts/1/ledger" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 4. 查询收入确认

```bash
curl -s "http://localhost:8081/api/v1/finance/revenue/records?page=1&size=20" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 5. 退费试算与申请

```bash
# 试算
curl -s -X POST http://localhost:8081/api/v1/finance/refunds/calculate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"courseId":20001}' | jq

# 提交申请（冻结资金账户）
curl -s -X POST http://localhost:8081/api/v1/finance/refunds \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"courseId":20001,"reason":"个人原因"}' | jq

# 审批通过（发布 refund.approved → 学员学籍 REFUNDED）
curl -s -X POST http://localhost:8081/api/v1/finance/refunds/1/approve \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"approvedAmount":14350}' | jq
```

## 6. 单元测试

```bash
mvn test -pl finance-service,student-service -am
```

## 领域事件

| 事件 | 发布方 | 消费方 |
|------|--------|--------|
| `order.paid` | CRM | finance（开立资金账户）、student（建档） |
| `student.created` | student | finance（关联 student_id） |
| `lesson.consumed` | LMS | finance（收入确认） |
| `revenue.recognized` | finance | BI（后续阶段） |
| `refund.approved` | finance | student（学籍 REFUNDED） |

## 资金恒等式

```
refundable_balance = total_prepaid - total_recognized - total_refunded
```
