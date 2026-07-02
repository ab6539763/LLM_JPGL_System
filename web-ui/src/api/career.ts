import { request } from './request'
import type { CompanyVO, EmploymentStatisticsVO, JobPostingVO } from '@/types'

export function listCompanies() {
  return request<CompanyVO[]>({ url: '/career/companies', method: 'GET' })
}

export function listJobs(status?: string) {
  return request<JobPostingVO[]>({ url: '/career/jobs', method: 'GET', params: { status } })
}

export function listEmploymentStatistics() {
  return request<EmploymentStatisticsVO[]>({ url: '/career/statistics', method: 'GET' })
}
