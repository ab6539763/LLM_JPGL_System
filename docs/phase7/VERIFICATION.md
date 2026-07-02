# 第七阶段验证指南 — BI 数据看板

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

## 2. 事件采集（自动）

业务操作会自动将领域事件写入 `bi.event_fact`：

| 业务操作 | 事件类型 |
|---------|---------|
| 创建线索 | `lead.created` |
| 线索分配 | `lead.assigned` |
| 线索转化 | `lead.converted` |
| 订单成交 | `order.paid` |
| 学员建档 | `student.created` |
| 课消 | `lesson.consumed` |
| 收入确认 | `revenue.recognized` |
| 课程结业 | `course.completed` |
| 就业核实 | `employment.recorded` |
| 退费审批 | `refund.approved` |

## 3. 生成指标快照

```bash
curl -s -X POST http://localhost:8081/api/v1/bi/snapshots/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"snapshotDate":"2026-06-28"}' | jq
```

计算 5 大 KPI：
- **CAC** — 渠道成本 / 新增线索
- **LEAD_CONVERSION_RATE** — 成交 / 线索
- **COMPLETION_RATE** — 结业 / 在读
- **REFUND_RATE** — 退费 / 成交
- **EMPLOYMENT_RATE** — 核实就业 / 结业（合规口径）

## 4. 驾驶舱总览

```bash
curl -s http://localhost:8081/api/v1/bi/dashboard/overview \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 5. 指标时序查询

```bash
curl -s "http://localhost:8081/api/v1/bi/metrics/LEAD_CONVERSION_RATE/snapshots" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 6. 事件明细（钻取）

```bash
curl -s "http://localhost:8081/api/v1/bi/events?page=1&size=20&eventType=order.paid" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 7. 单元测试

```bash
mvn test -pl bi-service,crm-service -am
```

## 架构说明

- **event_fact**：事件驱动明细层（幂等入库）
- **metric_snapshot**：预聚合 KPI 快照（支持驾驶舱）
- **career.employment_statistics**：合规就业报告（career 模块负责免责声明）
