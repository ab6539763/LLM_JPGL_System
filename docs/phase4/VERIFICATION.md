# 第四阶段验证指南 — 学员服务 + LMS 教务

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

## 2. CRM 成交 → 自动创建学员

完成线索转化并支付订单后，学员档案自动创建（监听 `order.paid`）：

```bash
# 查看学员列表
curl -s "http://localhost:8081/api/v1/students?page=1&size=20" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 3. 分班

```bash
# 将学员 1 分入班级 1（春季大模型实战班）
curl -s -X POST "http://localhost:8081/api/v1/students/1/enroll?classId=1" \
  -H "Authorization: Bearer $TOKEN" | jq
```

## 4. 排课

```bash
curl -s -X POST http://localhost:8081/api/v1/lms/schedules \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "classId": 1,
    "teacherId": 1,
    "classroomId": 1,
    "startTime": "2026-04-01T09:00:00",
    "endTime": "2026-04-01T11:00:00",
    "lessonIndex": 1
  }' | jq
```

## 5. 考勤课消

```bash
curl -s -X POST http://localhost:8081/api/v1/lms/attendance \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "scheduleId": 1,
    "studentId": 1,
    "status": "PRESENT"
  }' | jq
```

发布 `lesson.consumed` 事件（含幂等键），供第五阶段财务确认收入。

## 6. 作业与测评

```bash
# 创建作业
curl -s -X POST http://localhost:8081/api/v1/lms/assignments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"classId":1,"title":"Prompt工程练习","maxScore":100}' | jq

# 提交作业
curl -s -X POST http://localhost:8081/api/v1/lms/assignments/1/submit \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"content":"我的Prompt设计...","score":85}' | jq

# 创建考试
curl -s -X POST http://localhost:8081/api/v1/lms/exams \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"classId":1,"title":"大模型基础测验","maxScore":100}' | jq
```

## 7. 单元测试

```bash
mvn test -pl student-service,lms-service,platform-common -am
```

## 领域事件

| 事件 | 发布方 | 消费方 |
|------|--------|--------|
| `order.paid` | CRM | student-service（自动建档） |
| `student.created` | student-service | 就业/通知（后续） |
| `class.assigned` | student-service | 通知（后续） |
| `lesson.consumed` | lms-service | finance-service（第五阶段） |
