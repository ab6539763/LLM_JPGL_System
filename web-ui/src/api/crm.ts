import { request } from './request'
import type { LeadVO, OpportunityVO, PageResult } from '@/types'

export function listLeads(params: {
  pageNum?: number
  pageSize?: number
  poolType?: string
  status?: string
  keyword?: string
}) {
  return request<PageResult<LeadVO>>({ url: '/crm/leads', method: 'GET', params })
}

export function createLead(data: {
  name: string
  mobile: string
  channelId?: number
  intendedCourseId?: number
  utmSource?: string
  utmCampaign?: string
}) {
  return request<LeadVO>({ url: '/crm/leads', method: 'POST', data })
}

export function listOpportunities(params: { pageNum?: number; pageSize?: number; stage?: string }) {
  return request<PageResult<OpportunityVO>>({ url: '/crm/opportunities', method: 'GET', params })
}
