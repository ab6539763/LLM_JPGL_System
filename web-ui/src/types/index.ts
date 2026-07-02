export interface Result<T> {
  code: number
  message: string
  data: T
  traceId?: string
  timestamp?: number
}

export interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
}

export interface LoginRequest {
  tenantCode: string
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  userId: number
  tenantId: number
  username: string
  realName: string
  roles: string[]
  permissions: string[]
}

export interface LeadVO {
  id: number
  leadNo: string
  channelId: number
  channelName: string
  name: string
  mobile: string
  intendedCourseId: number
  ownerId: number
  poolType: string
  status: string
  lastFollowAt: string
  nextFollowAt: string
  recycleAt: string
  utmSource: string
  utmCampaign: string
  createdAt: string
}

export interface OpportunityVO {
  id: number
  opportunityNo: string
  leadId: number
  customerId: number
  customerName: string
  courseId: number
  courseName: string
  stage: string
  expectedAmount: number
  ownerId: number
  createdAt: string
}

export interface StudentVO {
  id: number
  studentNo: string
  leadId: number
  customerId: number
  orderId: number
  name: string
  mobile: string
  campusId: number
  courseId: number
  courseName: string
  orderAmount: number
  enrollmentStatus: string
  enrolledAt: string
  completedAt: string
  createdAt: string
}

export interface CourseVO {
  id: number
  courseCode: string
  courseName: string
  courseType: string
  totalLessons: number
  totalHours: number
  price: number
  category: string
}

export interface TrainingClassVO {
  id: number
  classCode: string
  className: string
  courseId: number
  courseName: string
  campusId: number
  teacherId: number
  capacity: number
  enrolledCount: number
  status: string
  startDate: string
  endDate: string
}

export interface EscrowAccountVO {
  id: number
  studentId: number
  totalPaid: number
  consumedAmount: number
  refundableBalance: number
  status: string
}

export interface EscrowLedgerVO {
  id: number
  studentId: number
  transactionType: string
  amount: number
  balanceAfter: number
  referenceNo: string
  remark: string
  createdAt: string
}

export interface RefundRequestVO {
  id: number
  refundNo: string
  studentId: number
  orderId: number
  applyAmount: number
  calculatedAmount: number
  approvedAmount: number
  status: string
  appliedAt: string
  approvedAt: string
}

export interface RevenueRecordVO {
  id: number
  studentId: number
  scheduleId: number
  recognizedAmount: number
  recognizedAt: string
  status: string
}

export interface CompanyVO {
  id: number
  companyName: string
  industry: string
  contactName: string
  contactPhone: string
  status: string
}

export interface JobPostingVO {
  id: number
  companyId: number
  companyName: string
  jobTitle: string
  salaryRange: string
  location: string
  status: string
  publishedAt: string
}

export interface EmploymentStatisticsVO {
  id: number
  statPeriod: string
  totalGraduates: number
  employedCount: number
  employmentRate: number
  generatedAt: string
}

export interface MetricDefinitionVO {
  id: number
  metricCode: string
  metricName: string
  formula: string
  dimensions: string
  status: number
}

export interface MetricSnapshotVO {
  id: number
  metricCode: string
  dimensionKey: string
  metricValue: number
  snapshotDate: string
  extraJson: string
}

export interface DashboardOverviewVO {
  snapshotDate: string
  kpis: Record<string, MetricSnapshotVO>
}

export interface EventFactVO {
  id: number
  eventType: string
  aggregateType: string
  aggregateId: number
  eventTime: string
  payloadJson: string
}

export interface DictVO {
  id: number
  dictCode: string
  dictName: string
  status: number
  remark: string
}

export interface DictItemVO {
  id: number
  dictId: number
  itemCode: string
  itemLabel: string
  itemValue: string
  sortOrder: number
  status: number
}

export interface ConfigVO {
  id: number
  configKey: string
  configValue: string
  configName: string
  remark: string
}

export interface ComplianceRuleVO {
  id: number
  ruleCode: string
  ruleName: string
  ruleType: string
  ruleContent: string
  status: number
}

export interface AuditLogVO {
  id: number
  module: string
  action: string
  operatorId: number
  operatorName: string
  targetType: string
  targetId: number
  detail: string
  ipAddress: string
  createdAt: string
}

export interface MessageVO {
  id: number
  title: string
  content: string
  messageType: string
  readStatus: number
  createdAt: string
}

export interface TodoVO {
  id: number
  title: string
  content: string
  status: string
  dueAt: string
  createdAt: string
}

export interface TenantVO {
  id: number
  tenantCode: string
  tenantName: string
  status: number
}
