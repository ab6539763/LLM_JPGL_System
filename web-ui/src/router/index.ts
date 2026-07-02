import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/auth'
import { useAuthStore } from '@/stores/auth'
import { hasAnyPermission } from '@/utils/permission'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '经营驾驶舱', permission: 'bi:dashboard:view' },
      },
      {
        path: 'crm/leads',
        name: 'CrmLeads',
        component: () => import('@/views/crm/LeadsView.vue'),
        meta: { title: '线索管理', permission: 'crm:lead:list' },
      },
      {
        path: 'crm/opportunities',
        name: 'CrmOpportunities',
        component: () => import('@/views/crm/OpportunitiesView.vue'),
        meta: { title: '商机管理', permission: 'crm:opportunity:list' },
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('@/views/student/StudentsView.vue'),
        meta: { title: '学员管理', permission: 'student:list' },
      },
      {
        path: 'lms/courses',
        name: 'LmsCourses',
        component: () => import('@/views/lms/CoursesView.vue'),
        meta: { title: '课程管理', permission: 'lms:course:list' },
      },
      {
        path: 'lms/classes',
        name: 'LmsClasses',
        component: () => import('@/views/lms/ClassesView.vue'),
        meta: { title: '班级管理', permission: 'lms:class:list' },
      },
      {
        path: 'finance/escrow',
        name: 'FinanceEscrow',
        component: () => import('@/views/finance/EscrowView.vue'),
        meta: { title: '资金账户', permission: 'finance:escrow:view' },
      },
      {
        path: 'finance/refunds',
        name: 'FinanceRefunds',
        component: () => import('@/views/finance/RefundsView.vue'),
        meta: { title: '退费管理', permission: 'finance:refund:apply' },
      },
      {
        path: 'finance/revenue',
        name: 'FinanceRevenue',
        component: () => import('@/views/finance/RevenueView.vue'),
        meta: { title: '收入确认', permission: 'finance:revenue:list' },
      },
      {
        path: 'career/companies',
        name: 'CareerCompanies',
        component: () => import('@/views/career/CompaniesView.vue'),
        meta: { title: '合作企业', permission: 'career:company:list' },
      },
      {
        path: 'career/jobs',
        name: 'CareerJobs',
        component: () => import('@/views/career/JobsView.vue'),
        meta: { title: '招聘岗位', permission: 'career:job:list' },
      },
      {
        path: 'career/statistics',
        name: 'CareerStatistics',
        component: () => import('@/views/career/StatisticsView.vue'),
        meta: { title: '就业统计', permission: 'career:stat:view' },
      },
      {
        path: 'bi/metrics',
        name: 'BiMetrics',
        component: () => import('@/views/bi/MetricsView.vue'),
        meta: { title: '指标分析', permission: 'bi:metric:list' },
      },
      {
        path: 'bi/events',
        name: 'BiEvents',
        component: () => import('@/views/bi/EventsView.vue'),
        meta: { title: '事件明细', permission: 'bi:event:list' },
      },
      {
        path: 'admin/dicts',
        name: 'AdminDicts',
        component: () => import('@/views/admin/DictsView.vue'),
        meta: { title: '数据字典', permission: 'admin:dict:list' },
      },
      {
        path: 'admin/configs',
        name: 'AdminConfigs',
        component: () => import('@/views/admin/ConfigsView.vue'),
        meta: { title: '系统参数', permission: 'admin:config:list' },
      },
      {
        path: 'admin/compliance',
        name: 'AdminCompliance',
        component: () => import('@/views/admin/ComplianceView.vue'),
        meta: { title: '合规规则', permission: 'admin:compliance:list' },
      },
      {
        path: 'admin/audit-logs',
        name: 'AdminAuditLogs',
        component: () => import('@/views/admin/AuditLogsView.vue'),
        meta: { title: '审计日志', permission: 'admin:audit:list' },
      },
      {
        path: 'notifications/messages',
        name: 'NotificationsMessages',
        component: () => import('@/views/notification/MessagesView.vue'),
        meta: { title: '消息中心', permission: 'notification:message:list' },
      },
      {
        path: 'notifications/todos',
        name: 'NotificationsTodos',
        component: () => import('@/views/notification/TodosView.vue'),
        meta: { title: '待办事项', permission: 'notification:todo:list' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.meta.public) return true
  if (!getToken()) return { path: '/login', query: { redirect: to.fullPath } }

  const auth = useAuthStore()
  const perm = to.meta.permission as string | undefined
  if (perm && !auth.hasPermission(perm)) {
    const fallback = routes[1].children?.find((r) => {
      const p = r.meta?.permission as string | undefined
      return p && auth.hasPermission(p)
    })
    if (fallback?.path) return { path: `/${fallback.path}` }
    return { path: '/login' }
  }
  return true
})

export interface MenuItem {
  path: string
  title: string
  icon: string
  permission?: string | string[]
  children?: MenuItem[]
}

export const menuItems: MenuItem[] = [
  { path: '/dashboard', title: '经营驾驶舱', icon: 'Odometer', permission: 'bi:dashboard:view' },
  {
    path: '/crm',
    title: 'CRM 工作台',
    icon: 'User',
    permission: ['crm:lead:list', 'crm:opportunity:list'],
    children: [
      { path: '/crm/leads', title: '线索管理', icon: 'Connection', permission: 'crm:lead:list' },
      { path: '/crm/opportunities', title: '商机管理', icon: 'TrendCharts', permission: 'crm:opportunity:list' },
    ],
  },
  { path: '/students', title: '学员管理', icon: 'Reading', permission: 'student:list' },
  {
    path: '/lms',
    title: '教务中心',
    icon: 'School',
    permission: ['lms:course:list', 'lms:class:list'],
    children: [
      { path: '/lms/courses', title: '课程管理', icon: 'Notebook', permission: 'lms:course:list' },
      { path: '/lms/classes', title: '班级管理', icon: 'Collection', permission: 'lms:class:list' },
    ],
  },
  {
    path: '/finance',
    title: '财务中心',
    icon: 'Wallet',
    permission: ['finance:escrow:view', 'finance:refund:apply', 'finance:revenue:list'],
    children: [
      { path: '/finance/escrow', title: '资金账户', icon: 'Coin', permission: 'finance:escrow:view' },
      { path: '/finance/refunds', title: '退费管理', icon: 'RefreshLeft', permission: 'finance:refund:apply' },
      { path: '/finance/revenue', title: '收入确认', icon: 'Money', permission: 'finance:revenue:list' },
    ],
  },
  {
    path: '/career',
    title: '就业中心',
    icon: 'Briefcase',
    permission: ['career:company:list', 'career:job:list', 'career:stat:view'],
    children: [
      { path: '/career/companies', title: '合作企业', icon: 'OfficeBuilding', permission: 'career:company:list' },
      { path: '/career/jobs', title: '招聘岗位', icon: 'Suitcase', permission: 'career:job:list' },
      { path: '/career/statistics', title: '就业统计', icon: 'PieChart', permission: 'career:stat:view' },
    ],
  },
  {
    path: '/bi',
    title: '数据分析',
    icon: 'DataAnalysis',
    permission: ['bi:metric:list', 'bi:event:list'],
    children: [
      { path: '/bi/metrics', title: '指标分析', icon: 'Histogram', permission: 'bi:metric:list' },
      { path: '/bi/events', title: '事件明细', icon: 'List', permission: 'bi:event:list' },
    ],
  },
  {
    path: '/admin',
    title: '系统管理',
    icon: 'Setting',
    permission: ['admin:dict:list', 'admin:config:list', 'admin:compliance:list', 'admin:audit:list'],
    children: [
      { path: '/admin/dicts', title: '数据字典', icon: 'Tickets', permission: 'admin:dict:list' },
      { path: '/admin/configs', title: '系统参数', icon: 'Tools', permission: 'admin:config:list' },
      { path: '/admin/compliance', title: '合规规则', icon: 'Warning', permission: 'admin:compliance:list' },
      { path: '/admin/audit-logs', title: '审计日志', icon: 'Document', permission: 'admin:audit:list' },
    ],
  },
  {
    path: '/notifications',
    title: '通知中心',
    icon: 'Bell',
    permission: ['notification:message:list', 'notification:todo:list'],
    children: [
      { path: '/notifications/messages', title: '消息中心', icon: 'ChatDotRound', permission: 'notification:message:list' },
      { path: '/notifications/todos', title: '待办事项', icon: 'Finished', permission: 'notification:todo:list' },
    ],
  },
]

export function filterMenus(permissions: string[]): MenuItem[] {
  return menuItems
    .map((item) => {
      if (item.children) {
        const children = item.children.filter((c) =>
          hasAnyPermission(permissions, Array.isArray(c.permission) ? c.permission : [c.permission!]),
        )
        if (children.length === 0) return null
        return { ...item, children }
      }
      const perms = Array.isArray(item.permission) ? item.permission : item.permission ? [item.permission] : []
      if (perms.length > 0 && !hasAnyPermission(permissions, perms)) return null
      return item
    })
    .filter((item): item is MenuItem => item !== null)
}

export default router
