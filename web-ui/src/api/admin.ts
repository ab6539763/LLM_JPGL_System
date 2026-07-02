import { request } from './request'
import type {
  AuditLogVO,
  ComplianceRuleVO,
  ConfigVO,
  DictItemVO,
  DictVO,
  PageResult,
  TenantVO,
} from '@/types'

export function getCurrentTenant() {
  return request<TenantVO>({ url: '/admin/tenant/current', method: 'GET' })
}

export function listDicts() {
  return request<DictVO[]>({ url: '/admin/dicts', method: 'GET' })
}

export function listDictItems(dictId: number) {
  return request<DictItemVO[]>({ url: `/admin/dicts/${dictId}/items`, method: 'GET' })
}

export function listConfigs() {
  return request<ConfigVO[]>({ url: '/admin/configs', method: 'GET' })
}

export function updateConfig(key: string, configValue: string) {
  return request<ConfigVO>({ url: `/admin/configs/${key}`, method: 'PUT', data: { configValue } })
}

export function listComplianceRules(ruleType?: string) {
  return request<ComplianceRuleVO[]>({ url: '/admin/compliance-rules', method: 'GET', params: { ruleType } })
}

export function listAuditLogs(params: {
  pageNum?: number
  pageSize?: number
  module?: string
  action?: string
}) {
  return request<PageResult<AuditLogVO>>({ url: '/admin/audit-logs', method: 'GET', params })
}
